package com.noti.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["packageName", "title", "text"], unique = true)]
)
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val summary: String? = null,
    val senderName: String? = null,
    val priorityScore: Int = 0,
    val priorityReason: String? = null,
    val userFeedback: Boolean? = null, // null = no feedback, true = correct, false = incorrect
    val userOpened: Boolean = false,
    val userReplied: Boolean = false,
    val responseTimeMs: Long? = null,
    val hourOfDay: Int = 0,
    val isDigest: Boolean = false,
    val suggestedReplies: String = "", // Comma-separated
    val timestamp: Long,
    val isRead: Boolean = false,
    val isPinned: Boolean = false,
    val priority: String = Priority.NONE.name,
    val processedByLlm: Boolean = false
) {
    fun toDomain() = NotificationItem(
        id = id,
        packageName = packageName,
        appName = appName,
        title = title,
        text = text,
        summary = summary,
        senderName = senderName,
        priorityScore = priorityScore,
        priorityReason = priorityReason,
        userFeedback = userFeedback,
        userOpened = userOpened,
        userReplied = userReplied,
        responseTimeMs = responseTimeMs,
        hourOfDay = hourOfDay,
        isDigest = isDigest,
        suggestedReplies = if (suggestedReplies.isBlank()) emptyList() else suggestedReplies.split("|"),
        timestamp = timestamp,
        isRead = isRead,
        isPinned = isPinned,
        priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.NONE),
        processedByLlm = processedByLlm
    )
}

fun NotificationItem.toEntity() = NotificationEntity(
    id = id,
    packageName = packageName,
    appName = appName,
    title = title,
    text = text,
    summary = summary,
    senderName = senderName,
    priorityScore = priorityScore,
    priorityReason = priorityReason,
    userFeedback = userFeedback,
    userOpened = userOpened,
    userReplied = userReplied,
    responseTimeMs = responseTimeMs,
    hourOfDay = hourOfDay,
    isDigest = isDigest,
    suggestedReplies = suggestedReplies.joinToString("|"),
    timestamp = timestamp,
    isRead = isRead,
    isPinned = isPinned,
    priority = priority.name,
    processedByLlm = processedByLlm
)