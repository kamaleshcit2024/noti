package com.noti.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.noti.app.domain.model.Priority
import com.noti.app.domain.model.Task

@Entity(
    tableName = "tasks",
    foreignKeys = [
        ForeignKey(
            entity = NotificationEntity::class,
            parentColumns = ["id"],
            childColumns = ["notificationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("notificationId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val notificationId: Long,
    val title: String,
    val description: String = "",
    val deadline: Long? = null,
    val priority: String = Priority.NONE.name,
    val isCompleted: Boolean = false,
    val recommendation: String = ""
) {
    fun toDomain() = Task(
        id = id,
        notificationId = notificationId,
        title = title,
        description = description,
        deadline = deadline,
        priority = runCatching { Priority.valueOf(priority) }.getOrDefault(Priority.NONE),
        isCompleted = isCompleted,
        recommendation = recommendation
    )
}

fun Task.toEntity() = TaskEntity(
    id = id,
    notificationId = notificationId,
    title = title,
    description = description,
    deadline = deadline,
    priority = priority.name,
    isCompleted = isCompleted,
    recommendation = recommendation
)