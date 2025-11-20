package com.example.dj_schedule

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DJDao {
    @Insert
    suspend fun insertDJ(dj: DJ)

    @Query("SELECT * FROM djs WHERE isActive = 1 ORDER BY name")
    fun getAllDJs(): Flow<List<DJ>>

    @Query("SELECT * FROM djs WHERE id = :djId")
    suspend fun getDJById(djId: Long): DJ?

    @Update
    suspend fun updateDJ(dj: DJ)

    @Query("UPDATE djs SET isActive = 0 WHERE id = :djId")
    suspend fun deleteDJ(djId: Long)
}