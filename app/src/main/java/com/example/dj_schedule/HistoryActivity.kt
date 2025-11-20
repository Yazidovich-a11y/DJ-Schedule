package com.example.dj_schedule

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class HistoryActivity : AppCompatActivity(), HistoryAdapter.OnSlotClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var db: AppDatabase

    // ★★★ ДОБАВЛЯЕМ FIREBASE MANAGER ★★★
    private val firebaseManager = FirebaseManager()
    private val TAG = "HistoryActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        supportActionBar?.hide()
        db = AppDatabase.getDatabase(this)

        setupRecyclerView()
        loadHistoryFromFirebase() // ★★★ ЗАГРУЖАЕМ ИЗ FIREBASE ★★★
    }

    override fun onResume() {
        super.onResume()
        loadHistoryFromFirebase() // ★★★ ПРИ ВОЗВРАТЕ ТОЖЕ ГРУЗИМ ИЗ FIREBASE ★★★
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.rvHistory)
        historyAdapter = HistoryAdapter(emptyList())
        historyAdapter.setOnSlotClickListener(this)

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@HistoryActivity)
            adapter = historyAdapter
        }
    }

    // ★★★ НОВЫЙ МЕТОД: ЗАГРУЗКА ИЗ FIREBASE ★★★
    private fun loadHistoryFromFirebase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "=== DEBUG: ЗАГРУЗКА ИСТОРИИ ===")

                // ★★★ ИСПОЛЬЗУЕМ ОТЛАДОЧНЫЙ МЕТОД ★★★
                val firebaseSlots = firebaseManager.debugGetAllSlots()
                Log.d(TAG, "DEBUG: Получено ${firebaseSlots.size} слотов из debug метода")

                if (firebaseSlots.isEmpty()) {
                    runOnUiThread {
                        Toast.makeText(this@HistoryActivity, "🔍 DEBUG: В Firestore 0 слотов", Toast.LENGTH_LONG).show()
                        loadHistoryFromLocal()
                    }
                    return@launch
                }

                // Конвертируем для адаптера
                val slots = firebaseSlots.map { firebaseSlot ->
                    ScheduleSlot(
                        id = 0L,
                        djId = try { firebaseSlot.djId.toLong() } catch (e: Exception) {
                            Log.e(TAG, "❌ Ошибка конвертации djId: ${firebaseSlot.djId}")
                            0L
                        },
                        djName = firebaseSlot.djName,
                        date = firebaseSlot.date,
                        startTime = firebaseSlot.startTime,
                        endTime = firebaseSlot.endTime,
                        status = firebaseSlot.status
                    )
                }

                runOnUiThread {
                    historyAdapter.updateData(slots)
                    Toast.makeText(this@HistoryActivity, "✅ Загружено ${slots.size} слотов", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ DEBUG Ошибка: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@HistoryActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                    loadHistoryFromLocal()
                }
            }
        }
    }

    // ★★★ РЕЗЕРВНЫЙ МЕТОД: ЗАГРУЗКА ИЗ ЛОКАЛЬНОЙ БАЗЫ ★★★
    private fun loadHistoryFromLocal() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val scheduleDao = db.scheduleDao()
                scheduleDao.getAllSlots().collect { slots ->
                    runOnUiThread {
                        historyAdapter.updateData(slots)
                        if (slots.isEmpty()) {
                            Toast.makeText(this@HistoryActivity, "📭 Слотов пока нет", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@HistoryActivity, "📱 Загружено ${slots.size} слотов из локальной базы", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@HistoryActivity, "❌ Ошибка загрузки: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ★★★ ОБНОВЛЕННЫЙ МЕТОД УДАЛЕНИЯ ★★★
    override fun onDeleteClick(slot: ScheduleSlot) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🗑️ Начинаем удаление слота: ${slot.djName} - ${slot.date}")

                // ★★★ 1. ИЩЕМ SLOT В FIREBASE ★★★
                val firebaseSlot = firebaseManager.findSlotByDetails(slot.djName, slot.date, slot.startTime)

                if (firebaseSlot != null) {
                    // ★★★ 2. УДАЛЯЕМ ИЗ FIREBASE ★★★
                    firebaseManager.deleteScheduleSlot(firebaseSlot.id)
                    Log.d(TAG, "✅ Слот удален из Firebase: ${firebaseSlot.id}")
                } else {
                    Log.d(TAG, "⚠️ Слот не найден в Firebase, удаляем только локально")
                }

                // ★★★ 3. УДАЛЯЕМ ИЗ ЛОКАЛЬНОЙ БАЗЫ ★★★
                val scheduleDao = db.scheduleDao()
                scheduleDao.deleteSlot(slot.id)

                runOnUiThread {
                    Toast.makeText(this@HistoryActivity, "✅ Слот удален", Toast.LENGTH_SHORT).show()
                    // ★★★ ПЕРЕЗАГРУЖАЕМ ИСТОРИЮ ★★★
                    loadHistoryFromFirebase()
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка удаления: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@HistoryActivity, "❌ Ошибка удаления: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}