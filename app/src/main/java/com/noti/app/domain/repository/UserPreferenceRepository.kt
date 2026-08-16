package com.noti.app.domain.repository

import com.noti.app.data.local.entity.AppWeightEntity
import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {
    fun observeAppWeights(): Flow<List<AppWeightEntity>>
    suspend fun getAppWeight(packageName: String): Float
    suspend fun updateAppWeight(packageName: String, delta: Float)
    suspend fun logAction(packageName: String, actionType: String)
    suspend fun setInitialWeights(packageNames: List<String>)
}
