package com.noti.app.data.repository

import com.noti.app.data.local.dao.CustomPriorityDao
import com.noti.app.data.local.entity.CustomPriorityEntity
import com.noti.app.domain.repository.CustomPriorityRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class CustomPriorityRepositoryImpl @Inject constructor(
    private val dao: CustomPriorityDao
) : CustomPriorityRepository {
    override fun observeAll(): Flow<List<CustomPriorityEntity>> = dao.observeAll()
    override suspend fun getAll(): List<CustomPriorityEntity> = dao.getAll()
    override suspend fun insert(entity: CustomPriorityEntity) = dao.insert(entity)
    override suspend fun deleteById(id: Long) = dao.deleteById(id)
}
