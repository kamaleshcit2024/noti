package com.noti.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_weights")
data class AppWeightEntity(
    @PrimaryKey val packageName: String,
    val weight: Float = 0.5f,
    val interactionCount: Int = 0
)

@Entity(tableName = "user_actions")
data class UserActionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val actionType: String, // OPENED, DISMISSED, REPLIED, IGNORED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "location_preferences")
data class LocationPreferenceEntity(
    @PrimaryKey val id: String, // "HOME", "WORK"
    val latitude: Double,
    val longitude: Double,
    val radius: Float = 200f // meters
)
