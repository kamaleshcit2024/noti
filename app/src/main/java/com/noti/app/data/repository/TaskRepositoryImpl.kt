package com.noti.app.data.repository

import com.noti.app.data.local.dao.TaskDao
import com.noti.app.data.local.entity.toEntity
import com.noti.app.domain.model.Task
import com.noti.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao
) : TaskRepository {

    override fun observeAll(): Flow<List<Task>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByNotification(notificationId: Long): Flow<List<Task>> =
        dao.observeByNotification(notificationId).map { list -> list.map { it.toDomain() } }

    override suspend fun countTasksForNotification(notificationId: Long): Int =
        dao.countTasksForNotification(notificationId)

    override suspend fun insert(task: Task): Long = dao.insert(task.toEntity())

    override suspend fun update(task: Task) = dao.update(task.toEntity())

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun complete(id: Long) = dao.complete(id)
}