package com.noti.app.domain.repository

import com.noti.app.domain.model.NotificationItem
import com.noti.app.domain.model.Priority
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observeAll(): Flow<List<NotificationItem>>
    fun observeByPriority(priority: Priority): Flow<List<NotificationItem>>
    suspend fun getById(id: Long): NotificationItem?
    suspend fun getAll(): List<NotificationItem>
    suspend fun insert(item: NotificationItem): Long
    suspend fun update(item: NotificationItem)
    suspend fun delete(id: Long)
    suspend fun markRead(id: Long)
    suspend fun getUnprocessed(): List<NotificationItem>
}