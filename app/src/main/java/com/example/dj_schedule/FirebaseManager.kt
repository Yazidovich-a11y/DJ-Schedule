package com.example.dj_schedule

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.ktx.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class FirebaseManager {
    private val db: FirebaseFirestore = Firebase.firestore
    private val auth: FirebaseAuth = Firebase.auth

    // Коллекции
    private val DJS_COLLECTION = "djs"
    private val SCHEDULE_COLLECTION = "schedule_slots"

    // ===== DJ Operations =====
    suspend fun addDJ(dj: FirebaseDJ): String {
        val data = hashMapOf(
            "name" to dj.name,
            "telegram" to dj.telegram,
            "phone" to dj.phone,
            "isActive" to dj.isActive
        )
        val docRef = db.collection(DJS_COLLECTION).add(data).await()
        return docRef.id
    }

    // ★★★ ИСПРАВЛЕННЫЙ МЕТОД getAllDJs ★★★
    fun getAllDJs(): Flow<List<FirebaseDJ>> = flow {
        try {
            println("🔥 FirebaseManager: Начинаем загрузку DJ...")

            // ★★★ УБИРАЕМ ФИЛЬТР isActive для теста ★★★
            val querySnapshot = db.collection(DJS_COLLECTION)
                .orderBy("name")
                .get()
                .await()

            println("✅ FirebaseManager: Получено ${querySnapshot.documents.size} документов")

            val djs = querySnapshot.documents.map { doc ->
                val name = doc.getString("name") ?: "No Name"
                val telegram = doc.getString("telegram") ?: "No Telegram"
                val phone = doc.getString("phone") ?: ""
                val isActive = doc.getBoolean("isActive") ?: true

                println("📄 FirebaseManager: Документ ${doc.id} - $name, $telegram")

                FirebaseDJ(
                    id = doc.id,
                    name = name,
                    telegram = telegram,
                    phone = phone,
                    isActive = isActive
                )
            }

            println("✅ FirebaseManager: Всего сконвертировано ${djs.size} DJ")
            emit(djs)

        } catch (e: Exception) {
            println("❌ FirebaseManager: Ошибка: ${e.message}")
            e.printStackTrace()
            emit(emptyList())
        }
    }

    suspend fun getDJById(djId: String): FirebaseDJ? {
        val document = db.collection(DJS_COLLECTION).document(djId).get().await()
        return if (document.exists()) {
            FirebaseDJ(
                id = document.id,
                name = document.getString("name") ?: "",
                telegram = document.getString("telegram") ?: "",
                phone = document.getString("phone") ?: "",
                isActive = document.getBoolean("isActive") ?: true
            )
        } else {
            null
        }
    }

    suspend fun updateDJ(djId: String, dj: FirebaseDJ) {
        val data = hashMapOf(
            "name" to dj.name,
            "telegram" to dj.telegram,
            "phone" to dj.phone,
            "isActive" to dj.isActive
        )
        db.collection(DJS_COLLECTION).document(djId).set(data).await()
    }

    suspend fun deleteDJ(djId: String) {
        db.collection(DJS_COLLECTION).document(djId).delete().await()
    }

    // ===== Schedule Operations =====
    suspend fun addScheduleSlot(slot: FirebaseScheduleSlot): String {
        val data = hashMapOf(
            "djId" to slot.djId,
            "djName" to slot.djName,
            "date" to slot.date,
            "startTime" to slot.startTime,
            "endTime" to slot.endTime,
            "status" to slot.status
        )
        val docRef = db.collection(SCHEDULE_COLLECTION).add(data).await()
        return docRef.id
    }

    fun getAllScheduleSlots(): Flow<List<FirebaseScheduleSlot>> = flow {
        try {
            val querySnapshot = db.collection(SCHEDULE_COLLECTION)
                .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .orderBy("startTime", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            val slots = querySnapshot.documents.map { doc ->
                FirebaseScheduleSlot(
                    id = doc.id,
                    djId = doc.getString("djId") ?: "",
                    djName = doc.getString("djName") ?: "",
                    date = doc.getString("date") ?: "",
                    startTime = doc.getString("startTime") ?: "",
                    endTime = doc.getString("endTime") ?: "",
                    status = doc.getString("status") ?: "pending"
                )
            }
            emit(slots)
        } catch (e: Exception) {
            Log.e("FirebaseManager", "❌ Ошибка загрузки слотов: ${e.message}", e)
            emit(emptyList())
        }
    }

    fun getSlotsByDJ(djId: String): Flow<List<FirebaseScheduleSlot>> = flow {
        try {
            Log.d("FirebaseManager", "🔄 Загружаем слоты для DJ: $djId")

            val querySnapshot = db.collection(SCHEDULE_COLLECTION)
                .whereEqualTo("djId", djId)
                .orderBy("date", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .orderBy("startTime", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .await()

            Log.d("FirebaseManager", "✅ Получено ${querySnapshot.documents.size} слотов для DJ $djId")

            val slots = querySnapshot.documents.map { doc ->
                FirebaseScheduleSlot(
                    id = doc.id,
                    djId = doc.getString("djId") ?: "",
                    djName = doc.getString("djName") ?: "",
                    date = doc.getString("date") ?: "",
                    startTime = doc.getString("startTime") ?: "",
                    endTime = doc.getString("endTime") ?: "",
                    status = doc.getString("status") ?: "pending"
                )
            }
            emit(slots)
        } catch (e: Exception) {
            Log.e("FirebaseManager", "❌ Ошибка загрузки слотов DJ: ${e.message}", e)
            emit(emptyList())
        }
    }

    suspend fun getSlotsByDate(date: String): List<FirebaseScheduleSlot> {
        val querySnapshot = db.collection(SCHEDULE_COLLECTION)
            .whereEqualTo("date", date)
            .orderBy("startTime")
            .get()
            .await()

        return querySnapshot.documents.map { doc ->
            FirebaseScheduleSlot(
                id = doc.id,
                djId = doc.getString("djId") ?: "",
                djName = doc.getString("djName") ?: "",
                date = doc.getString("date") ?: "",
                startTime = doc.getString("startTime") ?: "",
                endTime = doc.getString("endTime") ?: "",
                status = doc.getString("status") ?: "pending"
            )
        }
    }

    suspend fun updateScheduleSlot(slotId: String, slot: FirebaseScheduleSlot) {
        val data = hashMapOf(
            "djId" to slot.djId,
            "djName" to slot.djName,
            "date" to slot.date,
            "startTime" to slot.startTime,
            "endTime" to slot.endTime,
            "status" to slot.status
        )
        db.collection(SCHEDULE_COLLECTION).document(slotId).set(data).await()
    }

    suspend fun deleteScheduleSlot(slotId: String) {
        db.collection(SCHEDULE_COLLECTION).document(slotId).delete().await()
    }

    suspend fun getPendingSlots(): List<FirebaseScheduleSlot> {
        val querySnapshot = db.collection(SCHEDULE_COLLECTION)
            .whereEqualTo("status", "pending")
            .get()
            .await()

        return querySnapshot.documents.map { doc ->
            FirebaseScheduleSlot(
                id = doc.id,
                djId = doc.getString("djId") ?: "",
                djName = doc.getString("djName") ?: "",
                date = doc.getString("date") ?: "",
                startTime = doc.getString("startTime") ?: "",
                endTime = doc.getString("endTime") ?: "",
                status = doc.getString("status") ?: "pending"
            )
        }
    }

    suspend fun updateSlotStatus(slotId: String, newStatus: String) {
        db.collection(SCHEDULE_COLLECTION).document(slotId)
            .update("status", newStatus).await()
    }

    // ===== Authentication =====
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    suspend fun loginAdmin(email: String, password: String): Boolean {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun registerAdmin(email: String, password: String): Boolean {
        return try {
            auth.createUserWithEmailAndPassword(email, password).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    fun logout() {
        auth.signOut()
    }

    // ===== Конвертеры между Room и Firebase моделями =====
    fun convertToFirebaseDJ(dj: DJ): FirebaseDJ {
        return FirebaseDJ(
            id = if (dj.id == 0L) "" else dj.id.toString(),
            name = dj.name,
            telegram = dj.telegram,
            phone = dj.phone,
            isActive = dj.isActive
        )
    }

    fun convertToFirebaseScheduleSlot(slot: ScheduleSlot): FirebaseScheduleSlot {
        return FirebaseScheduleSlot(
            id = if (slot.id == 0L) "" else slot.id.toString(),
            djId = slot.djId.toString(),
            djName = slot.djName,
            date = slot.date,
            startTime = slot.startTime,
            endTime = slot.endTime,
            status = slot.status
        )
    }
    // ★★★ МЕТОД ДЛЯ ПОИСКА DJ ПО ДАННЫМ ★★★
    suspend fun findDJByNameAndTelegram(name: String, telegram: String): FirebaseDJ? {
        val querySnapshot = db.collection(DJS_COLLECTION)
            .whereEqualTo("name", name)
            .whereEqualTo("telegram", telegram)
            .get()
            .await()

        return if (querySnapshot.documents.isNotEmpty()) {
            val doc = querySnapshot.documents[0]
            FirebaseDJ(
                id = doc.id,
                name = doc.getString("name") ?: "",
                telegram = doc.getString("telegram") ?: "",
                phone = doc.getString("phone") ?: "",
                isActive = doc.getBoolean("isActive") ?: true
            )
        } else {
            null
        }
    }
    suspend fun findDJByName(name: String): FirebaseDJ? {
        val querySnapshot = db.collection(DJS_COLLECTION)
            .whereEqualTo("name", name)
            .whereEqualTo("isActive", true)
            .get()
            .await()

        return if (querySnapshot.documents.isNotEmpty()) {
            val doc = querySnapshot.documents[0]
            FirebaseDJ(
                id = doc.id,
                name = doc.getString("name") ?: "",
                telegram = doc.getString("telegram") ?: "",
                phone = doc.getString("phone") ?: "",
                isActive = doc.getBoolean("isActive") ?: true
            )
        } else {
            null
        }
    }
    // ★★★ МЕТОД ДЛЯ ПОИСКА SLOT ПО DJ ID И ДАТЕ ★★★
    suspend fun findSlotByDJAndDetails(djId: String, date: String, startTime: String): FirebaseScheduleSlot? {
        val querySnapshot = db.collection(SCHEDULE_COLLECTION)
            .whereEqualTo("djId", djId)
            .whereEqualTo("date", date)
            .whereEqualTo("startTime", startTime)
            .get()
            .await()

        return if (querySnapshot.documents.isNotEmpty()) {
            val doc = querySnapshot.documents[0]
            FirebaseScheduleSlot(
                id = doc.id,
                djId = doc.getString("djId") ?: "",
                djName = doc.getString("djName") ?: "",
                date = doc.getString("date") ?: "",
                startTime = doc.getString("startTime") ?: "",
                endTime = doc.getString("endTime") ?: "",
                status = doc.getString("status") ?: "pending"
            )
        } else {
            null
        }
    }
    suspend fun findDJById(djId: String): FirebaseDJ? {
        return try {
            val document = db.collection(DJS_COLLECTION).document(djId).get().await()
            if (document.exists()) {
                FirebaseDJ(
                    id = document.id,
                    name = document.getString("name") ?: "",
                    telegram = document.getString("telegram") ?: "",
                    phone = document.getString("phone") ?: "",
                    isActive = document.getBoolean("isActive") ?: true
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    // ★★★ МЕТОД ДЛЯ ПОИСКА SLOT ПО ДАННЫМ ★★★
    suspend fun findSlotByDetails(djName: String, date: String, startTime: String): FirebaseScheduleSlot? {
        val querySnapshot = db.collection(SCHEDULE_COLLECTION)
            .whereEqualTo("djName", djName)
            .whereEqualTo("date", date)
            .whereEqualTo("startTime", startTime)
            .get()
            .await()

        return if (querySnapshot.documents.isNotEmpty()) {
            val doc = querySnapshot.documents[0]
            FirebaseScheduleSlot(
                id = doc.id,
                djId = doc.getString("djId") ?: "",
                djName = doc.getString("djName") ?: "",
                date = doc.getString("date") ?: "",
                startTime = doc.getString("startTime") ?: "",
                endTime = doc.getString("endTime") ?: "",
                status = doc.getString("status") ?: "pending"
            )
        } else {
            null
        }
    }

    // ★★★ ОТЛАДОЧНЫЙ МЕТОД ДЛЯ ПРОВЕРКИ СЛОТОВ ★★★
    suspend fun debugGetAllSlots(): List<FirebaseScheduleSlot> {
        return try {
            Log.d("FirebaseManager", "=== DEBUG: Проверка слотов в Firestore ===")

            // Получаем ВСЕ слоты без фильтров
            val querySnapshot = db.collection(SCHEDULE_COLLECTION).get().await()

            Log.d("FirebaseManager", "DEBUG: Найдено ${querySnapshot.documents.size} документов в коллекции schedule_slots")

            // Выводим подробную информацию о каждом документе
            querySnapshot.documents.forEachIndexed { index, doc ->
                Log.d("FirebaseManager", "DEBUG: Слот $index - ID: ${doc.id}")
                Log.d("FirebaseManager", "DEBUG:   Данные: ${doc.data}")
            }

            val slots = querySnapshot.documents.map { doc ->
                FirebaseScheduleSlot(
                    id = doc.id,
                    djId = doc.getString("djId") ?: "NO_DJ_ID",
                    djName = doc.getString("djName") ?: "NO_DJ_NAME",
                    date = doc.getString("date") ?: "NO_DATE",
                    startTime = doc.getString("startTime") ?: "NO_START_TIME",
                    endTime = doc.getString("endTime") ?: "NO_END_TIME",
                    status = doc.getString("status") ?: "NO_STATUS"
                )
            }

            Log.d("FirebaseManager", "DEBUG: Сконвертировано ${slots.size} слотов")
            slots

        } catch (e: Exception) {
            Log.e("FirebaseManager", "DEBUG: Критическая ошибка: ${e.message}", e)
            emptyList()
        }
    }
    // ★★★ ОТЛАДОЧНЫЙ МЕТОД ДЛЯ ПРОВЕРКИ СЛОТОВ DJ ★★★
    suspend fun debugGetSlotsByDJ(djId: String): List<FirebaseScheduleSlot> {
        return try {
            Log.d("FirebaseManager", "=== DEBUG: Проверка слотов для DJ: $djId ===")

            // Получаем ВСЕ слоты без фильтров для диагностики
            val allSlotsQuery = db.collection(SCHEDULE_COLLECTION).get().await()
            Log.d("FirebaseManager", "DEBUG: Всего слотов в базе: ${allSlotsQuery.documents.size}")

            // Выводим все слоты для диагностики
            allSlotsQuery.documents.forEachIndexed { index, doc ->
                val slotDjId = doc.getString("djId") ?: "NO_DJ_ID"
                val slotDjName = doc.getString("djName") ?: "NO_DJ_NAME"
                Log.d("FirebaseManager", "DEBUG: Слот $index - DJ ID: $slotDjId, DJ Name: $slotDjName, Данные: ${doc.data}")
            }

            // Теперь получаем слоты конкретного DJ
            val querySnapshot = db.collection(SCHEDULE_COLLECTION)
                .whereEqualTo("djId", djId)
                .get()
                .await()

            Log.d("FirebaseManager", "DEBUG: Найдено слотов для DJ $djId: ${querySnapshot.documents.size}")

            val slots = querySnapshot.documents.map { doc ->
                FirebaseScheduleSlot(
                    id = doc.id,
                    djId = doc.getString("djId") ?: "NO_DJ_ID",
                    djName = doc.getString("djName") ?: "NO_DJ_NAME",
                    date = doc.getString("date") ?: "NO_DATE",
                    startTime = doc.getString("startTime") ?: "NO_START_TIME",
                    endTime = doc.getString("endTime") ?: "NO_END_TIME",
                    status = doc.getString("status") ?: "NO_STATUS"
                )
            }

            Log.d("FirebaseManager", "DEBUG: Сконвертировано ${slots.size} слотов для DJ $djId")
            slots

        } catch (e: Exception) {
            Log.e("FirebaseManager", "DEBUG: Критическая ошибка: ${e.message}", e)
            emptyList()
        }
    }
}