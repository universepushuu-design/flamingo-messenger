package com.example.data.dao

import androidx.room.*
import com.example.data.entity.StatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatusDao {
    @Query("SELECT * FROM statuses WHERE expiresAt > :currentTime ORDER BY timestamp DESC")
    fun getActiveStatuses(currentTime: Long = System.currentTimeMillis()): Flow<List<StatusEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Query("DELETE FROM statuses WHERE id = :statusId")
    suspend fun deleteStatus(statusId: String)
}
