package com.noti.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.noti.app.domain.model.Priority

enum class CustomPriorityType { KEYWORD, SENDER, APP }

@Entity(tableName = "custom_priorities")
data class CustomPriorityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: CustomPriorityType,
    val value: String, // The keyword, sender name, or package name
    val priority: Priority
)
