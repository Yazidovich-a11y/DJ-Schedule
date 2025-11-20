package com.example.dj_schedule

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "djs")
data class DJ(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val telegram: String,
    val phone: String = "",
    val isActive: Boolean = true
) : Serializable