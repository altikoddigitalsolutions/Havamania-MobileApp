package com.havamania

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET

@Serializable
data class BackendChatbotAskRequest(
    val question: String,
    val request_id: String? = null,
    val consent_version: Int? = null,
    val health_consent: Boolean = false,
    val health_consent_version: Int? = null,
    val conversation_id: String? = null,
    val mode: String = "genel",
    val tone: String? = null,
    val personalization_enabled: Boolean = false,
    val selected_interests: List<String>? = null,
    val context: AssistantClientContext? = null,
    val attachment_ids: List<String>? = null
)

@Serializable
data class BackendChatbotAskResponse(
    val answer: String,
    val conversation_id: String? = null,
    val message_id: String? = null,
    val disclaimer: String? = null,
    val used_messages_today: Int,
    val remaining_messages_today: Int,
    val is_premium: Boolean
)

@Serializable
data class AssistantAttachmentReceipt(val attachment_id: String, val media_type: String, val size: Int)

@Serializable
data class AssistantPhotoReadRequest(val attachment_id: String, val variant: String)
@Serializable
data class AssistantPhotoListRequest(val conversation_id: String)
@Serializable
data class AssistantHistoryPhoto(val attachment_id: String, val message_id: String? = null,
    val media_type: String, val size: Int, val created_at: String)
@Serializable
data class AssistantConversationPhotos(val conversation_id: String, val photos: List<AssistantHistoryPhoto>)

@Serializable
data class AssistantConversationDeleteReceipt(val deleted_conversations: Int, val deleted_photos: Int)

interface BackendChatbotService : BackendFcmService {
    @POST("v1/chatbot/delete-conversation")
    suspend fun deleteConversation(@Header("Authorization") authorization: String,
        @Body request: AssistantPhotoListRequest): Response<AssistantConversationDeleteReceipt>

    @retrofit2.http.Streaming
    @POST("v1/chatbot/photo")
    suspend fun readPhoto(@Header("Authorization") authorization: String,
        @Body request: AssistantPhotoReadRequest): Response<okhttp3.ResponseBody>

    @POST("v1/chatbot/photos")
    suspend fun listPhotos(@Header("Authorization") authorization: String,
        @Body request: AssistantPhotoListRequest): Response<AssistantConversationPhotos>

    @retrofit2.http.Multipart
    @POST("v1/chatbot/attachments")
    suspend fun uploadPhoto(@Header("Authorization") authorization: String,
        @retrofit2.http.Part file: okhttp3.MultipartBody.Part): Response<AssistantAttachmentReceipt>

    @GET("v1/chatbot/consent")
    suspend fun consent(@Header("Authorization") authorization: String): Response<AssistantConsentDocument>

    @POST("v1/chatbot/consent")
    suspend fun updateConsent(@Header("Authorization") authorization: String,
        @Body request: AssistantConsentUpdate): Response<AssistantConsentUpdateResult>

    @GET("v1/account/deletion/availability")
    suspend fun deletionAvailability(): Response<AccountDeletionAvailability>

    @POST("v1/account/deletion")
    suspend fun deleteAccount(
        @Header("Authorization") authorization: String?,
        @Body request: AccountDeletionRequest
    ): Response<AccountDeletionResponse>

    @POST("v1/chatbot/ask")
    suspend fun ask(
        @Header("Authorization") authorization: String,
        @Body request: BackendChatbotAskRequest
    ): Response<BackendChatbotAskResponse>
}

@Serializable
data class AssistantConsentUpdateResult(val assistant_accepted: Boolean, val health_accepted: Boolean)

@Serializable
data class AccountDeletionRequest(val continuation_key: String)

@Serializable
data class AccountDeletionResponse(val status: String)

@Serializable
data class AccountDeletionAvailability(val available: Boolean)

object BackendChatbotFactory {
    private val json = Json { ignoreUnknownKeys = true }

    fun create(): BackendChatbotService = createAt("https://api.havamania.com/")

    internal fun createAt(baseUrl: String): BackendChatbotService {
        val logger = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            // Uploads are not idempotent. Only explicit, identity-preserving retries are allowed.
            .retryOnConnectionFailure(false)
            .callTimeout(75, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor { chain -> chain.proceed(chain.request().newBuilder()
                .header("X-App-Version", BuildConfig.VERSION_NAME).build()) }
            .addInterceptor(logger)
            .connectTimeout(10, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(65, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BackendChatbotService::class.java)
    }
}
