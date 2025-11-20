package com.example.dj_schedule

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class DJCabinetActivity : AppCompatActivity(), DJSlotsAdapter.OnSlotActionListener {

    private lateinit var currentDJ: DJ
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: DJSlotsAdapter
    private lateinit var tvWelcome: TextView
    private lateinit var btnQR: Button

    private val firebaseManager = FirebaseManager()
    private var firebaseDJId: String = ""
    private val TAG = "DJCabinetActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dj_cabinet)

        supportActionBar?.hide()

        // Получаем диджея из Intent
        currentDJ = intent.getSerializableExtra("DJ") as DJ
        firebaseDJId = intent.getStringExtra("FIREBASE_DJ_ID") ?: ""

        Log.d(TAG, "🎯 Открыт ЛК для: ${currentDJ.name}, Firebase ID: $firebaseDJId")

        initViews()
        setupRecyclerView()
        loadDJSlotsFromFirebase()
    }

    override fun onResume() {
        super.onResume()
        loadDJSlotsFromFirebase()
    }

    private fun initViews() {
        tvWelcome = findViewById(R.id.tvWelcome)
        btnQR = findViewById(R.id.btnQR)
        recyclerView = findViewById(R.id.rvDJSlots)

        tvWelcome.text = "🎧 Добро пожаловать, ${currentDJ.name}!"

        btnQR.setOnClickListener {
            showQRCode()
        }
    }

    private fun setupRecyclerView() {
        adapter = DJSlotsAdapter(emptyList())
        adapter.setOnSlotActionListener(this)

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@DJCabinetActivity)
            adapter = this@DJCabinetActivity.adapter
        }
    }

    // ★★★ ИСПРАВЛЕННЫЙ МЕТОД: ЗАГРУЗКА СЛОТОВ ИЗ FIREBASE ★★★
    private fun loadDJSlotsFromFirebase() {
        if (firebaseDJId.isEmpty()) {
            Toast.makeText(this, "❌ Ошибка: ID DJ не найден", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🔄 Загружаем слоты для DJ: $firebaseDJId")

                firebaseManager.getSlotsByDJ(firebaseDJId).collect { firebaseSlots ->
                    Log.d(TAG, "✅ Получено ${firebaseSlots.size} слотов из Firebase")

                    // ★★★ ИСПРАВЛЕННАЯ КОНВЕРТАЦИЯ - БЕЗ Room ID ★★★
                    val slots = firebaseSlots.map { firebaseSlot ->
                        ScheduleSlot(
                            id = 0L, // Не используем в Firebase
                            djId = 0L, // Не используем в Firebase
                            djName = firebaseSlot.djName,
                            date = firebaseSlot.date,
                            startTime = firebaseSlot.startTime,
                            endTime = firebaseSlot.endTime,
                            status = firebaseSlot.status
                        )
                    }

                    runOnUiThread {
                        adapter.updateData(slots)
                        if (slots.isEmpty()) {
                            Toast.makeText(this@DJCabinetActivity, "📭 У вас пока нет слотов", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@DJCabinetActivity, "✅ Загружено ${slots.size} слотов", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка загрузки из Firebase: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@DJCabinetActivity, "❌ Ошибка облака", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ★★★ ИСПРАВЛЕННЫЙ МЕТОД ПОДТВЕРЖДЕНИЯ СЛОТА ★★★
    override fun onConfirmSlot(slot: ScheduleSlot) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "✅ Подтверждаем слот: ${slot.djName} - ${slot.date} ${slot.startTime}")

                // ★★★ ИЩЕМ SLOT В FIREBASE ПО ДАННЫМ ★★★
                val firebaseSlot = firebaseManager.findSlotByDetails(slot.djName, slot.date, slot.startTime)

                if (firebaseSlot != null) {
                    // ★★★ ОБНОВЛЯЕМ В FIREBASE ★★★
                    firebaseManager.updateSlotStatus(firebaseSlot.id, "confirmed")
                    Log.d(TAG, "✅ Слот подтвержден в Firebase: ${firebaseSlot.id}")

                    runOnUiThread {
                        Toast.makeText(this@DJCabinetActivity, "✅ Слот подтвержден!", Toast.LENGTH_SHORT).show()
                        loadDJSlotsFromFirebase() // Обновляем список
                    }
                } else {
                    Log.e(TAG, "❌ Слот не найден в Firebase")
                    runOnUiThread {
                        Toast.makeText(this@DJCabinetActivity, "❌ Слот не найден в облаке", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка подтверждения: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@DJCabinetActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // ★★★ ИСПРАВЛЕННЫЙ МЕТОД ОТМЕНЫ СЛОТА ★★★
    override fun onCancelSlot(slot: ScheduleSlot) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "❌ Отменяем слот: ${slot.djName} - ${slot.date} ${slot.startTime}")

                // ★★★ ИЩЕМ SLOT В FIREBASE ПО ДАННЫМ ★★★
                val firebaseSlot = firebaseManager.findSlotByDetails(slot.djName, slot.date, slot.startTime)

                if (firebaseSlot != null) {
                    // ★★★ ОБНОВЛЯЕМ В FIREBASE ★★★
                    firebaseManager.updateSlotStatus(firebaseSlot.id, "cancelled")
                    Log.d(TAG, "✅ Слот отменен в Firebase: ${firebaseSlot.id}")

                    runOnUiThread {
                        Toast.makeText(this@DJCabinetActivity, "❌ Слот отменен", Toast.LENGTH_SHORT).show()
                        loadDJSlotsFromFirebase() // Обновляем список
                    }
                } else {
                    Log.e(TAG, "❌ Слот не найден в Firebase")
                    runOnUiThread {
                        Toast.makeText(this@DJCabinetActivity, "❌ Слот не найден в облаке", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка отмены: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@DJCabinetActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showQRCode() {
        val intent = Intent(this, DJQRActivity::class.java)
        intent.putExtra("DJ", currentDJ)
        intent.putExtra("FIREBASE_DJ_ID", firebaseDJId)
        startActivity(intent)
    }
}