package com.example.dj_schedule

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {

    @Insert
    suspend fun insertSlot(slot: ScheduleSlot)

    @Query("SELECT * FROM schedule_slots ORDER BY date DESC, startTime DESC")
    fun getAllSlots(): Flow<List<ScheduleSlot>>

    @Query("SELECT * FROM schedule_slots WHERE djId = :djId ORDER BY date DESC")
    fun getSlotsByDJ(djId: Long): Flow<List<ScheduleSlot>>

    @Query("SELECT * FROM schedule_slots WHERE date = :date ORDER BY startTime")
    fun getSlotsByDate(date: String): Flow<List<ScheduleSlot>>

    @Update
    suspend fun updateSlot(slot: ScheduleSlot)

    @Query("DELETE FROM schedule_slots WHERE id = :slotId")
    suspend fun deleteSlot(slotId: Long)

    @Query("SELECT * FROM schedule_slots WHERE status = 'pending'")
    fun getPendingSlots(): Flow<List<ScheduleSlot>>
}