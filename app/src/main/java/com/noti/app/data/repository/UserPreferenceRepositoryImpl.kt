package com.noti.app.data.repository

import com.noti.app.data.local.dao.UserPreferenceDao
import com.noti.app.data.local.entity.AppWeightEntity
import com.noti.app.data.local.entity.UserActionEntity
import com.noti.app.domain.repository.UserPreferenceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserPreferenceRepositoryImpl @Inject constructor(
    private val dao: UserPreferenceDao
) : UserPreferenceRepository {

    override fun observeAppWeights(): Flow<List<AppWeightEntity>> = dao.observeAllWeights()

    override suspend fun getAppWeight(packageName: String): Float {
        return dao.getWeight(packageName)?.weight ?: 0.5f
    }

    override suspend fun updateAppWeight(packageName: String, delta: Float) {
        val current = dao.getWeight(packageName) ?: AppWeightEntity(packageName)
        val newWeight = (current.weight + delta).coerceIn(0.0f, 1.0f)
        dao.insertWeight(current.copy(weight = newWeight, interactionCount = current.interactionCount + 1))
    }

    override suspend fun logAction(packageName: String, actionType: String) {
        dao.logAction(UserActionEntity(packageName = packageName, actionType = actionType))
        
        // Update weight based on action
        val delta = when (actionType) {
            "OPENED", "REPLIED" -> 0.05f
            "DISMISSED" -> -0.01f
            "IGNORED" -> -0.02f
            else -> 0f
        }
        if (delta != 0f) updateAppWeight(packageName, delta)
    }

    override suspend fun setInitialWeights(packageNames: List<String>) {
        packageNames.forEach { pkg ->
            dao.insertWeight(AppWeightEntity(packageName = pkg, weight = 0.9f))
        }
    }

    override fun observeLocations(): Flow<List<com.noti.app.data.local.entity.LocationPreferenceEntity>> =
        dao.observeLocations()

    override suspend fun setLocation(id: String, lat: Double, lon: Double) {
        dao.insertLocation(com.noti.app.data.local.entity.LocationPreferenceEntity(id, lat, lon))
    }

    override suspend fun getLocation(id: String): com.noti.app.data.local.entity.LocationPreferenceEntity? =
        dao.getLocation(id)
}
