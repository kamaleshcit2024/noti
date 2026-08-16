package com.noti.app.domain.usecase

import com.noti.app.data.remote.LlmApiService
import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.domain.model.NotificationItem
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

class GenerateSmartRepliesUseCase @Inject constructor(
    private val llmApiService: LlmApiService
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend operator fun invoke(
        notification: NotificationItem,
        apiKey: String,
        baseUrl: String
    ): List<String> {
        if (apiKey.isBlank() || !isMessagingApp(notification.packageName)) return emptyList()

        val prompt = """
            Generate 3 extremely short (1-3 words) suggested replies to this message.
            Title: ${notification.title}
            Text: ${notification.text}
            
            Return ONLY a JSON array of strings. Example: ["Got it", "On my way", "No thanks"]
        """.trimIndent()

        val request = LlmRequest(
            model = "gpt-4o-mini",
            messages = listOf(LlmRequest.Message(role = "user", content = prompt)),
            maxTokens = 50
        )

        return try {
            val response = llmApiService.complete(baseUrl, "Bearer $apiKey", request)
            val content = response.getContent().trim()
            val cleanJson = content.substringAfter("[").substringBeforeLast("]")
            val wrappedJson = "[$cleanJson]"
            json.parseToJsonElement(wrappedJson).jsonArray.map { it.jsonPrimitive.content }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun isMessagingApp(pkg: String): Boolean {
        val messaging = listOf("whatsapp", "slack", "teams", "messages", "telegram", "discord", "messenger")
        return messaging.any { pkg.lowercase().contains(it) }
    }
}
