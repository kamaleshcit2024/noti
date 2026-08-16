package com.noti.app.domain.repository

import com.noti.app.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeAll(): Flow<List<Task>>
    fun observeByNotification(notificationId: Long): Flow<List<Task>>
    suspend fun countTasksForNotification(notificationId: Long): Int
    suspend fun insert(task: Task): Long
    suspend fun update(task: Task)
    suspend fun delete(id: Long)
    suspend fun complete(id: Long)
}