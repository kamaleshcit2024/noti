package com.noti.app.data.local.dao

import androidx.room.*
import com.noti.app.data.local.entity.CustomPriorityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomPriorityDao {
    @Query("SELECT * FROM custom_priorities")
    fun observeAll(): Flow<List<CustomPriorityEntity>>

    @Query("SELECT * FROM custom_priorities")
    suspend fun getAll(): List<CustomPriorityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CustomPriorityEntity)

    @Delete
    suspend fun delete(entity: CustomPriorityEntity)

    @Query("DELETE FROM custom_priorities WHERE id = :id")
    suspend fun deleteById(id: Long)
}
