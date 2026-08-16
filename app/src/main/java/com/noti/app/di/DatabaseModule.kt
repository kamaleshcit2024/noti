package com.noti.app.di

import android.content.Context
import androidx.room.Room
import com.noti.app.data.local.NotiDatabase
import com.noti.app.data.local.dao.CustomPriorityDao
import com.noti.app.data.local.dao.NotificationDao
import com.noti.app.data.local.dao.TaskDao
import com.noti.app.data.local.dao.UserPreferenceDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NotiDatabase =
        Room.databaseBuilder(context, NotiDatabase::class.java, NotiDatabase.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideNotificationDao(db: NotiDatabase): NotificationDao = db.notificationDao()

    @Provides
    fun provideTaskDao(db: NotiDatabase): TaskDao = db.taskDao()

    @Provides
    fun provideUserPreferenceDao(db: NotiDatabase): UserPreferenceDao = db.userPreferenceDao()

    @Provides
    fun provideCustomPriorityDao(db: NotiDatabase): CustomPriorityDao = db.customPriorityDao()
}
