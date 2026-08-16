package com.noti.app.di

import com.noti.app.data.repository.CustomPriorityRepositoryImpl
import com.noti.app.data.repository.NotificationRepositoryImpl
import com.noti.app.data.repository.TaskRepositoryImpl
import com.noti.app.data.repository.UserPreferenceRepositoryImpl
import com.noti.app.domain.repository.CustomPriorityRepository
import com.noti.app.domain.repository.NotificationRepository
import com.noti.app.domain.repository.TaskRepository
import com.noti.app.domain.repository.UserPreferenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        impl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(
        impl: TaskRepositoryImpl
    ): TaskRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferenceRepository(
        impl: UserPreferenceRepositoryImpl
    ): UserPreferenceRepository

    @Binds
    @Singleton
    abstract fun bindCustomPriorityRepository(
        impl: CustomPriorityRepositoryImpl
    ): CustomPriorityRepository
}
