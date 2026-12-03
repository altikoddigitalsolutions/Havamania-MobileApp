package com.havamania

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal suspend fun readVisibleHistoryDetail(
    isDeleted: suspend () -> Boolean,
    read: suspend () -> AiHistoryEntity?
): AiHistoryEntity? {
    if (isDeleted()) return null
    val item = read() ?: return null
    return if (isDeleted()) null else item
}

internal sealed interface AiHistoryDetailState {
    data object Loading : AiHistoryDetailState
    data class Ready(val item: AiHistoryEntity) : AiHistoryDetailState
    data object Missing : AiHistoryDetailState
    data object Failed : AiHistoryDetailState
}

internal class AiHistoryDetailLoader(
    scope: CoroutineScope,
    private val observeDeletion: ((String, String) -> Flow<Boolean>)? = null,
    private val owner: () -> String
) {
    private val mutableState = MutableStateFlow<AiHistoryDetailState>(AiHistoryDetailState.Loading)
    val state = mutableState.asStateFlow()
    private var selectedId: String? = null
    private val runner = AssistantTaskRunner(scope, owner, {}, 20_000)
    private val deletion = observeDeletion?.let { source ->
        AssistantConversationDeletionObserver(scope, owner, { selectedId.orEmpty() }, source,
            onDeleted = ::markMissing, onError = ::markFailed)
    }
    fun reset() {
        deletion?.reset(); selectedId = null
        runner.reset(); mutableState.value = AiHistoryDetailState.Loading
    }
    fun markMissing() {
        deletion?.reset(); runner.reset(); mutableState.value = AiHistoryDetailState.Missing
    }
    private fun markFailed() {
        deletion?.reset(); runner.reset(); mutableState.value = AiHistoryDetailState.Failed
    }
    fun load(id: String? = null, read: suspend (String) -> AiHistoryEntity?) {
        deletion?.reset(); selectedId = id
        runner.reset()
        runner.start(
            onStart = { mutableState.value = AiHistoryDetailState.Loading },
            operation = read,
            onSuccess = { mutableState.value = if (it == null) AiHistoryDetailState.Missing else AiHistoryDetailState.Ready(it) },
            onError = { mutableState.value = AiHistoryDetailState.Failed }
        )
        if (id != null) deletion?.watch(owner(), id)
    }

    suspend fun ensureAvailable(expectedOwner: String, id: String) {
        val source = observeDeletion ?: throw CancellationException("History visibility is not observed")
        ensureAssistantConversationAvailable(expectedOwner, id, owner, {
            val item = (mutableState.value as? AiHistoryDetailState.Ready)?.item
            if (item?.userId == expectedOwner && item.id == id) selectedId.orEmpty() else ""
        }, { source(expectedOwner, id).first() }, ::markMissing)
    }
}
