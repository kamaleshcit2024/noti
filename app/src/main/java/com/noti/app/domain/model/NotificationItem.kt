package com.noti.app.domain.model

data class NotificationItem(
    val id: Long = 0,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isPinned: Boolean = false,
    val priority: Priority = Priority.NONE,
    val processedByLlm: Boolean = false
)