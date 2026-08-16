package com.noti.app.domain.model

data class NotificationItem(
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val summary: String? = null,
    val senderName: String? = null,
    val priorityScore: Int = 0,
    val priorityReason: String? = null,
    val userFeedback: Boolean? = null,
    val userOpened: Boolean = false,
    val userReplied: Boolean = false,
    val responseTimeMs: Long? = null,
    val hourOfDay: Int = 0,
    val isDigest: Boolean = false,
    val suggestedReplies: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isPinned: Boolean = false,
    val priority: Priority = Priority.NONE,
    val processedByLlm: Boolean = false
)