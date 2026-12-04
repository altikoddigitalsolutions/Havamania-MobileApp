package com.havamania

import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal enum class HistoryConflictChoice { DEVICE, CLOUD }
internal data class HistoryConflictReview(val local: AiHistoryEntity, val remote: AiHistoryEntity?)
internal class HistoryReviewChanged : IOException("Kayıt değişti. Sürümleri yenileyip yeniden seç.")
internal sealed interface HistoryConflictState {
    data object Closed : HistoryConflictState
    data class Loading(val owner: String, val id: String) : HistoryConflictState
    data class Failed(val owner: String, val id: String, val message: String) : HistoryConflictState
    data class Ready(val review: HistoryConflictReview) : HistoryConflictState
    data class Applying(val review: HistoryConflictReview) : HistoryConflictState
    data class Checking(val review: HistoryConflictReview) : HistoryConflictState
}
internal class HistoryConflictController(
    scope: CoroutineScope, private val owner: () -> String,
    private val read: suspend (String, String) -> HistoryConflictReview,
    private val resolve: suspend (String, HistoryConflictReview, HistoryConflictChoice) -> Unit,
    private val onDone: () -> Unit,
    private val verify: suspend (String, HistoryConflictReview, HistoryConflictChoice) -> Boolean = { _, _, _ -> false },
    private val onUnconfirmed: () -> Unit = {},
    resolveTimeoutMillis: Long = 30000,
    verifyTimeoutMillis: Long = 10000
) {
    private val mutableState = MutableStateFlow<HistoryConflictState>(HistoryConflictState.Closed)
    val state = mutableState.asStateFlow()
    private val runner = AssistantTaskRunner(scope, owner, {}, resolveTimeoutMillis)
    private val verifier = AssistantTaskRunner(scope, owner, {}, verifyTimeoutMillis)
    fun close() { runner.reset(); verifier.reset(); mutableState.value = HistoryConflictState.Closed }
    fun open(id: String) {
        if (mutableState.value is HistoryConflictState.Applying || mutableState.value is HistoryConflictState.Checking) return
        close()
        val uid = owner()
        runner.start(onStart = { mutableState.value = HistoryConflictState.Loading(uid, id) },
            operation = { current ->
                if (current != uid) throw kotlinx.coroutines.CancellationException("History owner changed")
                val review = read(current, id)
                if (review.local.userId != current || review.local.id != id ||
                    review.remote?.let { it.userId != current || it.id != id } == true) throw HistoryReviewChanged()
                review
            }, onSuccess = { mutableState.value = HistoryConflictState.Ready(it) },
            onError = { mutableState.value = HistoryConflictState.Failed(uid, id,
                if (it is HistoryReviewChanged) it.message.orEmpty() else "Sürümler alınamadı. Yerel kaydın korunuyor.") })
    }
    fun choose(choice: HistoryConflictChoice) {
        val review = (mutableState.value as? HistoryConflictState.Ready)?.review ?: return
        if (review.remote == null || review.local.userId != owner()) return
        runner.start(onStart = { mutableState.value = HistoryConflictState.Applying(review) },
            operation = { uid ->
                if (uid != review.local.userId) throw kotlinx.coroutines.CancellationException("History owner changed")
                resolve(uid, review, choice)
            },
            onSuccess = { mutableState.value = HistoryConflictState.Closed; onDone() },
            onError = {
                if (it is HistoryReviewChanged || it is HistoryUploadConflict) {
                    mutableState.value = HistoryConflictState.Failed(review.local.userId, review.local.id,
                        "Kayıt değişmiş olabilir. Sürümleri yenileyip yeniden seç.")
                    onUnconfirmed()
                } else checkResult(review, choice)
            })
    }
    private fun checkResult(review: HistoryConflictReview, choice: HistoryConflictChoice) {
        verifier.start(onStart = { mutableState.value = HistoryConflictState.Checking(review) },
            operation = { uid ->
                if (uid != review.local.userId) throw kotlinx.coroutines.CancellationException("History owner changed")
                verify(uid, review, choice)
            }, onSuccess = { confirmed ->
                if (confirmed) { mutableState.value = HistoryConflictState.Closed; onDone() }
                else unconfirmed(review)
            }, onError = { unconfirmed(review) })
    }
    private fun unconfirmed(review: HistoryConflictReview) {
        mutableState.value = HistoryConflictState.Failed(review.local.userId, review.local.id,
            "Seçimin sonucu doğrulanamadı. Durumu yenileyip kontrol edebilirsin.")
        onUnconfirmed()
    }
}
