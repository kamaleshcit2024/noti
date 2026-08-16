package com.noti.app.data.repository

import com.noti.app.data.local.dao.NotificationDao
import com.noti.app.data.local.entity.toEntity
import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import com.noti.app.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val dao: NotificationDao
) : NotificationRepository {

    override fun observeAll(): Flow<List<NotificationItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeByPriority(priority: Priority): Flow<List<NotificationItem>> =
        dao.observeByPriority(priority.name).map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: Long): NotificationItem? =
        dao.getById(id)?.toDomain()

    override suspend fun getAll(): List<NotificationItem> =
        dao.getAll().map { it.toDomain() }

    override suspend fun insert(item: NotificationItem): Long =
        dao.insert(item.toEntity())

    override suspend fun update(item: NotificationItem) =
        dao.update(item.toEntity())

    override suspend fun delete(id: Long) = dao.delete(id)

    override suspend fun markRead(id: Long) = dao.markRead(id)

    override suspend fun getUnprocessed(): List<NotificationItem> =
        dao.getUnprocessed().map { it.toDomain() }
}