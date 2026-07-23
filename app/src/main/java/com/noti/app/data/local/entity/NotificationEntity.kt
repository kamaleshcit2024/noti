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
    timestamp = timestamp,
    isRead = isRead,
    isPinned = isPinned,
    priority = priority.name,
    processedByLlm = processedByLlm
)