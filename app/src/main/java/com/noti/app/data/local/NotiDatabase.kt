package com.noti.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.noti.app.data.local.dao.CustomPriorityDao
import com.noti.app.data.local.dao.NotificationDao
import com.noti.app.data.local.dao.TaskDao
import com.noti.app.data.local.dao.UserPreferenceDao
import com.noti.app.data.local.entity.AppWeightEntity
import com.noti.app.data.local.entity.CustomPriorityEntity
import com.noti.app.data.local.entity.LocationPreferenceEntity
import com.noti.app.data.local.entity.NotificationEntity
import com.noti.app.data.local.entity.TaskEntity
import com.noti.app.data.local.entity.UserActionEntity

@Database(
    entities = [
        NotificationEntity::class,
        TaskEntity::class,
        AppWeightEntity::class,
        UserActionEntity::class,
        CustomPriorityEntity::class,
        LocationPreferenceEntity::class
    ],
    version = 9,
    exportSchema = true
)
abstract class NotiDatabase : RoomDatabase() {
    abstract fun notificationDao(): NotificationDao
    abstract fun taskDao(): TaskDao
    abstract fun userPreferenceDao(): UserPreferenceDao
    abstract fun customPriorityDao(): CustomPriorityDao

    companion object {
        const val DATABASE_NAME = "noti_database"
    }
}