package com.havamania

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlin.coroutines.cancellation.CancellationException
import retrofit2.Response

internal class AssistantTokenUnavailable : Exception()

/** At most one explicit 401 refresh. Privacy is re-read before every send; timeouts never retry. */
internal suspend fun assistantAskExchange(
    owner: String, original: BackendChatbotAskRequest,
    currentOwner: () -> String?, token: suspend (Boolean) -> String?,
    pendingWithdrawal: suspend () -> Boolean, healthBlocked: suspend () -> Boolean,
    personalizationEnabled: suspend () -> Boolean,
    send: suspend (String, BackendChatbotAskRequest) -> Response<BackendChatbotAskResponse>
): Response<BackendChatbotAskResponse> {
    suspend fun ensureOwner() {
        currentCoroutineContext().ensureActive()
        if (owner != currentOwner()) throw CancellationException("Assistant account changed")
    }
    var request = original
    suspend fun prepare(): BackendChatbotAskRequest {
        ensureOwner()
        if (pendingWithdrawal()) { ensureOwner(); throw AssistantConsentRequiredException() }
        val personalize = personalizationEnabled()
        val health = healthBlocked()
        ensureOwner()
        // Withdrawal can begin while the preceding DataStore reads suspend.
        if (pendingWithdrawal()) { ensureOwner(); throw AssistantConsentRequiredException() }
        ensureOwner()
        request = applyAssistantHealthPrivacy(request.copy(
            personalization_enabled = request.personalization_enabled && personalize), health)
        return request
    }
    suspend fun validateResponse(response: Response<BackendChatbotAskResponse>) {
        try {
            ensureOwner()
            val pending = pendingWithdrawal()
            ensureOwner()
            if (pending) throw AssistantConsentRequiredException()
        } catch (error: Throwable) {
            response.errorBody()?.close()
            throw error
        }
    }
    ensureOwner()
    var bearer = token(false)?.takeIf { it.isNotBlank() } ?: throw AssistantTokenUnavailable()
    ensureOwner()
    var response = send("Bearer $bearer", prepare())
    validateResponse(response)
    if (response.code() == 401) {
        response.errorBody()?.close()
        bearer = token(true)?.takeIf { it.isNotBlank() } ?: throw AssistantTokenUnavailable()
        ensureOwner()
        response = send("Bearer $bearer", prepare())
        validateResponse(response)
    }
    return response
}
