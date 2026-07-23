package com.noti.app.domain.model

data class Task(
    val id: Long = 0,
    val notificationId: Long,
    val title: String,
    val description: String = "",
    val deadline: Long? = null,
    val priority: Priority = Priority.NONE,
    val isCompleted: Boolean = false,
    val recommendation: String = ""
)