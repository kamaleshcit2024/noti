package com.noti.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LlmRequest(
    val model: String,
    val messages: List<Message>,
    @SerialName("max_tokens") val maxTokens: Int = 600,
    val temperature: Double = 0.1
) {
    @Serializable
    data class Message(val role: String, val content: String)
}