package com.havamania

import java.io.IOException
import java.lang.reflect.Proxy
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import retrofit2.Response
import okhttp3.ResponseBody.Companion.toResponseBody

class AssistantConversationDeletionTest {
    private fun api(block: (String, AssistantPhotoListRequest) -> Response<AssistantConversationDeleteReceipt>) =
        Proxy.newProxyInstance(BackendChatbotService::class.java.classLoader,
            arrayOf(BackendChatbotService::class.java)) { _, method, args ->
            check(method.name == "deleteConversation")
            block(args[0] as String, args[1] as AssistantPhotoListRequest)
        } as BackendChatbotService

    @Test fun alreadyDeletedIsAcknowledgedAndUuidIsCanonical() = runBlocking {
        val id = UUID.randomUUID().toString()
        deleteAssistantConversation(api { auth, body ->
            assertEquals("Bearer token", auth)
            assertEquals(id, body.conversation_id)
            Response.success(AssistantConversationDeleteReceipt(0, 0))
        }, id.uppercase(), { "Bearer token" }, {})
    }
    @Test fun unauthorizedRefreshesOnceWithSameConversation() = runBlocking {
        val id = UUID.randomUUID().toString()
        val calls = mutableListOf<String>()
        val refreshes = mutableListOf<Boolean>()
        deleteAssistantConversation(api { auth, body ->
            assertEquals(id, body.conversation_id); calls.add(auth)
            if (calls.size == 1) Response.error(401, "{}".toResponseBody())
            else Response.success(AssistantConversationDeleteReceipt(1, 2))
        }, id, { refreshes.add(it); if (it) "new" else "old" }, {})
        assertEquals(listOf("old", "new"), calls)
        assertEquals(listOf(false, true), refreshes)
    }
    @Test fun unavailableEndpointDoesNotDeleteFirebaseOrLocalData() = runBlocking {
        val calls = mutableListOf<String>()
        val result = runCatching { deleteHistoryAcrossServices({
            deleteAssistantConversation(api { _, _ -> calls.add("platform"); Response.error(404, "{}".toResponseBody()) },
                UUID.randomUUID().toString(), { "token" }, {})
        }, { calls.add("firebase") }, { calls.add("local") }) }
        assertTrue(result.exceptionOrNull() is IOException)
        assertEquals(listOf("platform"), calls)
    }
    @Test fun firebaseFailureRetainsLocalIntentAndBothServicesAreRetriedInOrder() = runBlocking {
        val calls = mutableListOf<String>()
        runCatching { deleteHistoryAcrossServices({ calls.add("platform") },
            { calls.add("firebase"); throw IOException() }, { calls.add("local") }) }
        assertEquals(listOf("platform", "firebase"), calls)
        deleteHistoryAcrossServices({ calls.add("platform") }, { calls.add("firebase") }, { calls.add("local") })
        assertEquals(listOf("platform", "firebase", "platform", "firebase", "local"), calls)
    }
    @Test fun invalidReceiptNeverAcknowledges() = runBlocking {
        val result = runCatching { deleteAssistantConversation(api { _, _ ->
            Response.success(AssistantConversationDeleteReceipt(0, 1)) },
            UUID.randomUUID().toString(), { "token" }, {}) }
        assertTrue(result.exceptionOrNull() is IOException)
    }
}
