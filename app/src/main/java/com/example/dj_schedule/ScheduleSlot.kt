package com.example.dj_schedule

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "schedule_slots")
data class ScheduleSlot(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val djId: Long,
    val djName: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val status: String = "pending"
) : Serializable