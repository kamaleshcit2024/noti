package com.noti.app.domain.repository

import com.noti.app.data.local.entity.CustomPriorityEntity
import kotlinx.coroutines.flow.Flow

interface CustomPriorityRepository {
    fun observeAll(): Flow<List<CustomPriorityEntity>>
    suspend fun getAll(): List<CustomPriorityEntity>
    suspend fun insert(entity: CustomPriorityEntity)
    suspend fun deleteById(id: Long)
}
