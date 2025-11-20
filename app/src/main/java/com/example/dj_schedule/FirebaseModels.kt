package com.example.dj_schedule

import java.io.Serializable

// ★★★ ОТДЕЛЬНЫЕ МОДЕЛИ ДЛЯ FIREBASE ★★★
data class FirebaseDJ(
    val id: String = "", // Для Firebase используем String ID
    val name: String,
    val telegram: String,
    val phone: String = "",
    val isActive: Boolean = true
) : Serializable

data class FirebaseScheduleSlot(
    val id: String = "", // Для Firebase используем String ID
    val djId: String,    // Теперь String вместо Long
    val djName: String,
    val date: String,
    val startTime: String,
    val endTime: String,
    val status: String = "pending"
) : Serializable