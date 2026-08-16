package com.noti.app.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LlmResponse(
    val id: String = "",
    val choices: List<Choice> = emptyList()
) {
    @Serializable
    data class Choice(val message: Message = Message())

    @Serializable
    data class Message(val content: String = "")

    fun getContent(): String = choices.firstOrNull()?.message?.content ?: ""
}

@Serializable
data class ExtractionResult(
    val tasks: List<ExtractedTask> = emptyList(),
    val summary: String = "",
    @SerialName("overall_urgency") val overallUrgency: String = "NONE",
    val recommendation: String = ""
) {
    @Serializable
    data class ExtractedTask(
        val title: String = "",
        val description: String = "",
        val deadline: String = "",
        val urgency: String = "NONE"
    )
}