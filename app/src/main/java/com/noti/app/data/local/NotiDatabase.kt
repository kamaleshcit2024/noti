package com.noti.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.noti.app.data.local.dao.NotificationDao
import com.noti.app.data.local.dao.TaskDao
import com.noti.app.data.local.entity.NotificationEntity
import com.noti.app.data.local.entity.TaskEntity

@Database(
    entities = [NotificationEntity::class, TaskEntity::class],
    version = 1,
    exportSchema = true
)
abstract class NotiDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao
    abstract fun taskDao(): TaskDao

    companion object {
        const val DATABASE_NAME = "noti_database"
    }
}