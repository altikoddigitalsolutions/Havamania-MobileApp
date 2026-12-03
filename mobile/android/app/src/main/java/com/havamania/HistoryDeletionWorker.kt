package com.havamania

import android.app.Application
import android.content.Context
import androidx.work.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await

class HistoryDeletionWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val auth = FirebaseAuth.getInstance()
        val owner = auth.currentUser?.uid
        if (!historyDeletionWorkMatches(inputData.getString(OWNER_HASH), owner)) return Result.success()
        owner ?: return Result.success()
        val epoch = NotificationSessionEpoch.capture()
        val app = applicationContext as Application
        return try {
            val dao = WeatherDatabase.getDatabase(app).weatherDao()
            val deletion = AccountDeletionManager.getInstance(app)
            val currentOwner = { auth.currentUser?.uid?.takeIf { NotificationSessionEpoch.capture() == epoch } }
            val processor = historyDeletionProcessor(app, dao, currentOwner)
            val decision = runHistoryDeletionAttempt(canRun = {
                currentOwner() == owner && !deletion.state.value.pending &&
                    !dao.isDeletedAccountHash(accountOwnerHash(owner))
            }) {
                HistoryOperationLock.mutex.withLock { processor.drain(owner) }
            }
            if (decision == HistoryDeletionWorkDecision.RETRY) Result.retry() else Result.success()
        } catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { Result.retry() }
    }

    companion object {
        internal const val OWNER_HASH = "history_owner_hash"
        internal fun workName(owner: String) = "history_deletion_${accountOwnerHash(owner)}"
        internal fun request(owner: String, delaySeconds: Long = 0) = OneTimeWorkRequestBuilder<HistoryDeletionWorker>()
            .setInputData(workDataOf(OWNER_HASH to accountOwnerHash(owner)))
            .setInitialDelay(delaySeconds.coerceIn(0, HISTORY_RETRY_MAX_SECONDS), TimeUnit.SECONDS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS).build()

        /** Enqueue under HistoryOperationLock BEFORE the Room intent is committed. */
        suspend fun schedule(context: Context, owner: String) {
            if (owner == "legacy") return
            val delay = HistoryDeletionRetryGate(AndroidHistoryDeletionRetryStorage(context)).remaining(owner)
            WorkManager.getInstance(context).enqueueUniqueWork(workName(owner),
                ExistingWorkPolicy.APPEND_OR_REPLACE, request(owner, delay)).await()
        }
        suspend fun reconcile(app: Application, expectedOwner: String?) {
            if (expectedOwner == null || FirebaseAuth.getInstance().currentUser?.uid != expectedOwner) return
            HistoryOperationLock.mutex.withLock {
                if (FirebaseAuth.getInstance().currentUser?.uid == expectedOwner &&
                    WeatherDatabase.getDatabase(app).weatherDao().getHistoryDeletions(expectedOwner).isNotEmpty())
                    schedule(app, expectedOwner)
            }
        }
        suspend fun cancel(context: Context, owner: String) {
            WorkManager.getInstance(context).cancelUniqueWork(workName(owner)).await()
        }
    }
}

internal fun historyDeletionProcessor(app: Application, dao: WeatherDao,
    currentOwner: () -> String?): HistoryDeletionProcessor {
    val auth = FirebaseAuth.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val repository by lazy { AiAssistantRepository() }
    val accountDeletion = AccountDeletionManager.getInstance(app)
    return HistoryDeletionProcessor(dao, currentOwner, { accountDeletion.state.value.pending },
        retryGate = HistoryDeletionRetryGate(AndroidHistoryDeletionRetryStorage(app)),
        listRemote = { owner ->
            check(auth.currentUser?.uid == owner)
            firestore.collection("users").document(owner).collection("ai_history")
                .get(Source.SERVER).await().documents.map { it.id }
        }, deletePlatform = { owner, id -> repository.deleteHistoryConversation(id, owner) },
        deleteFirebase = { owner, id ->
            check(auth.currentUser?.uid == owner)
            firestore.collection("users").document(owner).collection("ai_history").document(id).delete().await()
        })
}
