package com.havamania

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.coroutines.coroutineContext
import java.util.UUID
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job

internal enum class AiHistoryListStatus { LOADING, READY, FAILED }

class AiHistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val currentUid: String get() = auth.currentUser?.uid ?: "legacy"
    private val accountTasks = com.havamania.AccountTaskScope(viewModelScope) { currentUid }
    private val dao = WeatherDatabase.getDatabase(application).weatherDao()
    private val historyDeletion = historyDeletionProcessor(application, dao) { currentUid }
    private val detailLoader = AiHistoryDetailLoader(viewModelScope, dao::observeHistoryDetailDeletion) { currentUid }
    internal val detailState = detailLoader.state
    private val _detailOwner = MutableStateFlow(currentUid)
    internal val detailOwner = _detailOwner.asStateFlow()

    internal suspend fun ensureDetailAvailable(owner: String, id: String) = detailLoader.ensureAvailable(owner, id)

    fun loadDetail(id: String) {
        detailLoader.load(id) { owner ->
            readVisibleHistoryDetail(isDeleted = { dao.hasHistoryDeletion(owner, id) }) {
                dao.getAiHistoryItem(id, owner) ?: if (owner == "legacy") null else {
                    val document = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                        .collection("users").document(owner).collection("ai_history").document(id)
                        .get(com.google.firebase.firestore.Source.SERVER).await()
                    if (!document.exists()) null else document.toObject(AiHistoryEntity::class.java)
                        ?.copy(id = document.id, userId = owner)
                        ?: error("History document could not be decoded")
                }
            }
        }
    }

    private val _confirmedEmptyOwner = MutableStateFlow<String?>(null)
    val confirmedEmptyOwner = _confirmedEmptyOwner.asStateFlow()

    private val _historyItems = MutableStateFlow<List<AiHistorySummary>>(emptyList())
    val historyItems: StateFlow<List<AiHistorySummary>> = _historyItems.asStateFlow()
    private val _listStatus = MutableStateFlow(AiHistoryListStatus.LOADING)
    internal val listStatus = _listStatus.asStateFlow()
    private val _syncFailed = MutableStateFlow(false)
    internal val syncFailed = _syncFailed.asStateFlow()

    fun retryHistorySync() {
        val owner = currentUid
        if (owner != "legacy" && _syncFailed.value && !_deleting.value) observeFirestoreHistory(owner)
    }

    private val saveController = HistorySaveController(viewModelScope) { currentUid }
    internal val saveState = saveController.state
    fun resetSaveState() = saveController.reset()

    private val historyMutex = Mutex()
    private val mutationMutex = HistoryOperationLock.mutex
    private val _deleting = MutableStateFlow(false)
    val deleting = _deleting.asStateFlow()
    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError = _deleteError.asStateFlow()
    private var retryDelete: (() -> Unit)? = null
    private val deleteRunner = AssistantTaskRunner(viewModelScope, { currentUid }, { _deleting.value = it }, 30_000)
    private val deletionCompletion = HistoryDeletionCompletionTracker { currentUid }
    private val deletionRecoveryCompletion = HistoryDeletionCompletionTracker { currentUid }
    private var deletionCompletionJob: Job? = null
    fun retryDeletion() { observeDeletionCompletions(); retryDelete?.invoke() }

    private fun observeDeletionCompletions() {
        deletionCompletionJob?.cancel()
        deletionCompletionJob = accountTasks.launch { owner ->
            try {
                dao.observePendingHistoryDeletionIds(owner).combine(_deleting) { _, busy -> busy }
                    .combine(_uploading) { busy, uploading -> busy || uploading }.collect { busy ->
                    if (!busy) {
                        deletionCompletion.reconcile(owner,
                        isPending = { id -> dao.getHistoryDeletions(owner).any { it.recordId == id } },
                        canComplete = { !_deleting.value && !_uploading.value }, onCompleted = {
                            _deleteError.value = null
                            retryDelete = null
                            loadHistoryForUid(owner)
                        })
                        deletionRecoveryCompletion.reconcile(owner,
                            isPending = { dao.getHistoryDeletions(owner).isNotEmpty() },
                            canComplete = { !_deleting.value && !_uploading.value && _uploadError.value != null },
                            onCompleted = { _uploadError.value = null; loadHistoryForUid(owner) })
                    }
                }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (_: Exception) { android.util.Log.w("HistoryDeletion", "Deletion status could not be refreshed") }
        }
    }

    private val _uploading = MutableStateFlow(false)
    val uploading = _uploading.asStateFlow()
    private val _uploadError = MutableStateFlow<String?>(null)
    val uploadError = _uploadError.asStateFlow()
    private val uploadRunner = AssistantTaskRunner(viewModelScope, { currentUid }, { _uploading.value = it }, 60_000)

    fun retryPendingUploads() {
        if (_deleting.value) return
        uploadRunner.start(
            onStart = { _uploadError.value = null; deletionRecoveryCompletion.reset() },
            operation = { uid ->
                var conflict: HistoryUploadConflict? = null
                mutationMutex.withLock {
                    val requests = dao.getHistoryDeletions(uid)
                    ensureHistoryOwner(uid)
                    if (requests.isNotEmpty()) deletionRecoveryCompletion.begin(uid, "", accepted = true)
                    for (request in requests) {
                        coroutineContext.ensureActive()
                        finishHistoryDeletion(uid, request.recordId)
                        // A confirmed full-history deletion also acknowledges the individual requests.
                        if (request.recordId.isEmpty()) break
                    }
                    // From here onward failures belong to uploads, not background deletion recovery.
                    deletionRecoveryCompletion.reset()
                    conflict = runHistoryUploadBatch(dao.getPendingAiHistoryIds(uid)) upload@ { id ->
                        coroutineContext.ensureActive()
                        if (_deleting.value || uid != currentUid) throw CancellationException("History session changed")
                        val pending = dao.getAiHistoryItem(id, uid) ?: return@upload
                        if (!pending.pendingUpload || uid == "legacy") return@upload
                        uploadHistory(pending)
                    }
                }
                if (uid != "legacy") observeFirestoreHistory(uid)
                loadHistoryForUid(uid)
                conflict?.let { throw it }
            },
            onSuccess = {},
            onError = {
                _uploadError.value = if (it is HistoryDeletionWaiting || it is HistoryUploadConflict) it.message
                    else "Bekleyen kayıt veya silme işlemleri tamamlanamadı. Tekrar deneyebilirsin."
                loadHistory()
            }
        )
    }

    private suspend fun ensureHistoryOwner(uid: String) {
        coroutineContext.ensureActive()
        check(uid == currentUid)
    }

    private suspend fun uploadHistory(item: AiHistoryEntity, reviewedRemote: AiHistoryEntity? = null) {
        ensureHistoryOwner(item.userId)
        HistorySnapshotWrites.fence.write {
            val job = coroutineContext[Job]
            uploadHistoryTransaction(com.google.firebase.firestore.FirebaseFirestore.getInstance(), item,
                checkOwner = {
                    if (job?.isActive != true || item.userId != currentUid)
                        throw CancellationException("History upload session changed")
                }, reviewedRemote = reviewedRemote)
            ensureHistoryOwner(item.userId)
            dao.acknowledgeAiHistory(item.id, item.userId, item.updatedAt)
        }
    }

    private val conflictController = HistoryConflictController(viewModelScope, { currentUid },
        read = { uid, id ->
            mutationMutex.withLock {
                ensureHistoryOwner(uid)
                val local = dao.getAiHistoryItem(id, uid) ?: throw HistoryReviewChanged()
                if (!local.pendingUpload || dao.hasHistoryDeletion(uid, id)) throw HistoryReviewChanged()
                val job = coroutineContext[Job]
                val remote = readHistoryRemote(com.google.firebase.firestore.FirebaseFirestore.getInstance(), uid, id) {
                    if (job?.isActive != true || uid != currentUid) throw CancellationException("History session changed")
                }
                ensureHistoryOwner(uid)
                if (dao.getAiHistoryItem(id, uid) != local) throw HistoryReviewChanged()
                HistoryConflictReview(local, remote)
            }
        }, resolve = { uid, review, choice ->
            if (uid != review.local.userId) throw CancellationException("History owner changed")
            mutationMutex.withLock {
                ensureHistoryOwner(uid)
                val remote = review.remote ?: throw HistoryReviewChanged()
                if (choice == HistoryConflictChoice.CLOUD) {
                    val job = coroutineContext[Job]
                    val latest = readHistoryRemote(com.google.firebase.firestore.FirebaseFirestore.getInstance(), uid, remote.id) {
                        if (job?.isActive != true || uid != currentUid) throw CancellationException("History session changed")
                    }
                    if (!historyContentEquals(latest, remote)) throw HistoryReviewChanged()
                    ensureHistoryOwner(uid)
                    HistorySnapshotWrites.fence.write {
                        dao.resolveReviewedHistory(review.local, remote, false)
                    }
                } else {
                    val prepared = dao.resolveReviewedHistory(review.local, remote, true)
                    uploadHistory(prepared, remote)
                }
            }
        }, onDone = {
            if (_uploadError.value == HistoryUploadConflict().message) _uploadError.value = null
            observeFirestoreHistory(currentUid)
            loadHistory()
        }, verify = { uid, review, choice ->
            mutationMutex.withLock {
                if (uid != review.local.userId) throw CancellationException("History owner changed")
                ensureHistoryOwner(uid)
                val job = coroutineContext[Job]
                verifyHistoryResolution(review, choice,
                    readLocal = {
                        if (dao.isDeletedAccountHash(accountOwnerHash(uid)) || dao.hasHistoryDeletion(uid, review.local.id)) null
                        else dao.getAiHistoryItem(review.local.id, uid)
                    }, readRemote = {
                        readHistoryRemote(com.google.firebase.firestore.FirebaseFirestore.getInstance(), uid, review.local.id) {
                            if (job?.isActive != true || uid != currentUid) throw CancellationException("History owner changed")
                        }
                    }, acknowledge = { expected ->
                        if (!dao.confirmReviewedHistoryUpload(expected)) throw HistoryReviewChanged()
                    }, checkOwner = { ensureHistoryOwner(uid) })
            }
        }, onUnconfirmed = { loadHistory() })
    internal val conflictState = conflictController.state
    fun reviewHistory(id: String) { if (currentUid != "legacy" && !_deleting.value && !_uploading.value) conflictController.open(id) }
    fun closeHistoryReview() = conflictController.close()
    internal fun chooseHistoryVersion(choice: HistoryConflictChoice) = conflictController.choose(choice)

    private val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val newUid = firebaseAuth.currentUser?.uid ?: "legacy"
        accountTasks.reset()
        // Firebase also invokes this listener for the initial, unchanged session.
        // Cancelling that first read would leave Loading without a new effect key.
        if (_detailOwner.value != newUid) detailLoader.reset()
        uploadRunner.reset()
        _uploadError.value = null
        deleteRunner.reset()
        deletionCompletion.reset()
        deletionRecoveryCompletion.reset()
        saveController.reset()
        conflictController.close()
        retryDelete = null
        _deleteError.value = null
        _detailOwner.value = newUid
        clearEpoch++
        _confirmedEmptyOwner.value = null
        _syncFailed.value = false
        _listStatus.value = AiHistoryListStatus.LOADING
        _historyItems.value = emptyList()
        observeFirestoreHistory(newUid)
        loadHistoryForUid(newUid)
        retryPendingUploads()
        observeDeletionCompletions()
    }

    private var historyListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var historyObservation: Any? = null
    private var historyReadJob: Job? = null
    @Volatile private var clearEpoch = 0

    init {
        auth.addAuthStateListener(authListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authListener)
        historyListener?.remove()
        historyObservation = null
        detailLoader.reset()
        deletionCompletionJob?.cancel()
        uploadRunner.reset()
        _uploadError.value = null
        deleteRunner.reset()
        deletionCompletion.reset()
        deletionRecoveryCompletion.reset()
        saveController.reset()
        conflictController.close()
        retryDelete = null
        _deleteError.value = null
    }

    private fun observeFirestoreHistory(uid: String) {
        if (uid != currentUid) return
        historyListener?.remove()
        historyListener = null
        historyObservation = null
        if (uid == "legacy") return

        _syncFailed.value = false
        val observationEpoch = clearEpoch
        val observation = Any()
        historyObservation = observation
        fun isCurrentObservation() =
            historyObservation === observation && uid == currentUid && observationEpoch == clearEpoch
        fun reportSyncFailure() {
            if (!isCurrentObservation()) return
            historyObservation = null
            historyListener?.remove()
            historyListener = null
            _confirmedEmptyOwner.value = null
            _syncFailed.value = true
        }
        historyListener = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("users").document(uid).collection("ai_history")
            .addSnapshotListener(com.google.firebase.firestore.MetadataChanges.INCLUDE) { snapshot, e ->
                if (!isCurrentObservation()) return@addSnapshotListener
                if (e != null) {
                    reportSyncFailure()
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val writeStamp = HistorySnapshotWrites.fence.capture()
                    accountTasks.launch launch@ {
                        if (!isCurrentObservation()) return@launch
                        historyMutex.withLock {
                            coroutineContext.ensureActive()
                            if (!isCurrentObservation()) return@launch
                            // Cache/latency-compensated events cannot establish server absence.
                            if (!snapshot.metadata.isFromCache && !snapshot.metadata.hasPendingWrites()) {
                                var confirmsAbsence = false
                                try {
                                    val documents = snapshot.documents
                                    val items = documents.map { doc ->
                                        checkNotNull(doc.toObject(AiHistoryEntity::class.java)) {
                                            "History document could not be decoded"
                                        }.copy(id = doc.id, userId = uid)
                                    }
                                    mutationMutex.withLock {
                                        coroutineContext.ensureActive()
                                        if (!isCurrentObservation()) return@launch
                                        confirmsAbsence = HistorySnapshotWrites.fence.accepts(writeStamp)
                                        dao.reconcileAiHistory(uid, items, documents.map { it.id }.toSet(),
                                            allowAbsence = confirmsAbsence)
                                    }
                                } catch (cancelled: CancellationException) {
                                    throw cancelled
                                } catch (_: Exception) {
                                    coroutineContext.ensureActive()
                                    reportSyncFailure()
                                    return@launch
                                }
                                coroutineContext.ensureActive()
                                if (!isCurrentObservation()) return@launch
                                _confirmedEmptyOwner.value = if (confirmsAbsence && snapshot.isEmpty) uid else null
                            }

                        }
                        if (isCurrentObservation()) loadHistoryForUid(uid)
                    }
                }
            }
    }

    fun loadHistoryForUid(uid: String) {
        if (uid != currentUid) return
        val epoch = clearEpoch
        historyReadJob?.cancel()
        historyReadJob = accountTasks.launch launch@ {
            if (epoch != clearEpoch) return@launch
            if (_listStatus.value == AiHistoryListStatus.FAILED) _listStatus.value = AiHistoryListStatus.LOADING
            val items = try {
                dao.getVisibleAiHistory(uid)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                coroutineContext.ensureActive()
                if (uid == currentUid && epoch == clearEpoch) {
                    _listStatus.value = AiHistoryListStatus.FAILED
                }
                return@launch
            }
            coroutineContext.ensureActive()
            if (uid != currentUid || epoch != clearEpoch) return@launch
            _historyItems.value = items
            _listStatus.value = AiHistoryListStatus.READY
            if (uid != "legacy" && historyListener == null && !_deleting.value && !_syncFailed.value) {
                observeFirestoreHistory(uid)
            }
        }
    }

    fun loadHistory() {
        loadHistoryForUid(currentUid)
    }

    fun addHistoryItem(
        id: String? = null,
        title: String,
        summary: String,
        messages: List<AltikodChatMessage>,
        cityName: String?
    ) {
        saveController.save(id) { uid, finalId ->
            mutationMutex.withLock {
                ensureHistoryOwner(uid)
                val now = System.currentTimeMillis()
                val item = dao.saveAiHistoryRevision(
                    AiHistoryEntity(
                        id = finalId, userId = uid, title = title, summary = summary,
                        messages = messages, cityName = cityName, timestamp = now, updatedAt = now,
                        pendingUpload = uid != "legacy"
                    )
                )
                loadHistoryForUid(uid)
                if (uid != "legacy") {
                    uploadHistory(item)
                    observeFirestoreHistory(uid)
                }
                coroutineContext.ensureActive()
                loadHistoryForUid(uid)
            }
        }
    }

    private suspend fun finishHistoryDeletion(uid: String, recordId: String) = historyDeletion.finish(uid, recordId)

    fun deleteItem(id: String) = deleteHistory(id)

    fun clearAll() = deleteHistory(null)

    private fun deleteHistory(id: String?, enqueue: Boolean = true) {
        val recordId = id.orEmpty()
        val requestOwner = currentUid
        var needsEnqueue = enqueue
        var completionTicket: HistoryDeletionCompletionTracker.Ticket? = null
        deleteRunner.start(
            onStart = {
                completionTicket = deletionCompletion.begin(requestOwner, recordId, accepted = !needsEnqueue)
                _deleteError.value = null
                retryDelete = { if (currentUid == requestOwner) deleteHistory(id, enqueue = needsEnqueue) }
                clearEpoch++
                historyListener?.remove()
                historyListener = null
            },
            operation = { uid ->
                if (uid != requestOwner) throw CancellationException("Deletion account changed")
                val operationEpoch = clearEpoch
                try {
                    mutationMutex.withLock {
                        if (needsEnqueue) {
                            // Persist WorkManager first while holding the same lock used by its drain.
                            // The worker cannot scan an empty queue before this Room write completes.
                            HistoryDeletionWorker.schedule(getApplication(), uid)
                            ensureHistoryOwner(uid)
                            dao.enqueueHistoryDeletion(uid, id)
                            needsEnqueue = false
                            completionTicket?.let(deletionCompletion::accept)
                        }
                        // Another screen can finish a queued deletion while this error is still visible.
                        dao.finishQueuedHistoryDeletion(uid, recordId) {
                            loadHistoryForUid(uid)
                            finishHistoryDeletion(uid, recordId)
                        }
                        coroutineContext.ensureActive()
                        loadHistoryForUid(uid)
                    }
                } finally {
                    if (uid == currentUid && operationEpoch == clearEpoch) observeFirestoreHistory(uid)
                }
            },
            onSuccess = { retryDelete = null },
            onError = {
                _deleteError.value = if (it is HistoryDeletionWaiting) it.message
                    else "Silme işleminin tamamlandığı doğrulanamadı. Bağlantını kontrol edip tekrar deneyebilirsin."
            }
        )
    }
}
