package com.noti.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.noti.app.data.local.entity.AppWeightEntity
import com.noti.app.data.local.entity.UserActionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferenceDao {

    @Query("SELECT * FROM app_weights")
    fun observeAllWeights(): Flow<List<AppWeightEntity>>

    @Query("SELECT * FROM app_weights WHERE packageName = :packageName")
    suspend fun getWeight(packageName: String): AppWeightEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeight(entity: AppWeightEntity)

    @Update
    suspend fun updateWeight(entity: AppWeightEntity)

    @Insert
    suspend fun logAction(entity: UserActionEntity)

    @Query("SELECT COUNT(*) FROM user_actions WHERE packageName = :packageName AND actionType = :action")
    suspend fun getActionCount(packageName: String, action: String): Int

    @Query("SELECT * FROM location_preferences")
    fun observeLocations(): Flow<List<com.noti.app.data.local.entity.LocationPreferenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocation(entity: com.noti.app.data.local.entity.LocationPreferenceEntity)

    @Query("SELECT * FROM location_preferences WHERE id = :id")
    suspend fun getLocation(id: String): com.noti.app.data.local.entity.LocationPreferenceEntity?
}
