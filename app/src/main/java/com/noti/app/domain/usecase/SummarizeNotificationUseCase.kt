package com.noti.app.domain.usecase

import com.noti.app.data.remote.LlmApiService
import com.noti.app.data.remote.dto.LlmRequest
import com.noti.app.domain.model.NotificationItem
import javax.inject.Inject

class SummarizeNotificationUseCase @Inject constructor(
    private val llmApiService: LlmApiService
) {
    suspend operator fun invoke(
        notification: NotificationItem,
        apiKey: String,
        baseUrl: String
    ): String {
        if (apiKey.isBlank()) {
            return notification.text.take(100) + if (notification.text.length > 100) "..." else ""
        }
        // Specifically using google/flan-t5-small if on Hugging Face, otherwise generic prompt
        val model = if (baseUrl.contains("huggingface")) "google/flan-t5-small" else "gpt-4o-mini"
        
        val prompt = "Summarize this notification in one short, clear sentence: ${notification.title}: ${notification.text}"
        
        val request = LlmRequest(
            model = model,
            messages = listOf(LlmRequest.Message(role = "user", content = prompt)),
            maxTokens = 100
        )
        
        return try {
            val response = llmApiService.complete(baseUrl, "Bearer $apiKey", request)
            response.getContent().trim().removeSurrounding("\"")
        } catch (e: Exception) {
            notification.text.take(100) + "..."
        }
    }
}
