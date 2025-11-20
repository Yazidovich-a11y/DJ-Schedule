package com.example.dj_schedule

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import java.text.SimpleDateFormat
import java.util.*

class ScheduleActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var spinnerDJs: Spinner
    private lateinit var btnSelectDate: Button
    private lateinit var btnStartTime: Button
    private lateinit var btnEndTime: Button
    private lateinit var btnCreateSlot: Button

    private val calendar = Calendar.getInstance()
    private var selectedDJ: DJ? = null
    private var selectedDate: String = ""
    private var selectedStartTime: String = "19:00"
    private var selectedEndTime: String = "21:00"

    // ★★★ ДОБАВЛЯЕМ FIREBASE MANAGER ★★★
    private val firebaseManager = FirebaseManager()
    private val TAG = "ScheduleActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)

        supportActionBar?.hide()
        db = AppDatabase.getDatabase(this)

        initViews()
        loadDJsFromFirebase() // ★★★ ЗАГРУЖАЕМ ИЗ FIREBASE ★★★
        setupDateAndTimePickers()
    }

    private fun initViews() {
        spinnerDJs = findViewById(R.id.spinnerDJs)
        btnSelectDate = findViewById(R.id.btnSelectDate)
        btnStartTime = findViewById(R.id.btnStartTime)
        btnEndTime = findViewById(R.id.btnEndTime)
        btnCreateSlot = findViewById(R.id.btnCreateSlot)

        btnCreateSlot.setOnClickListener {
            createScheduleSlot()
        }
    }

    // ★★★ НОВЫЙ МЕТОД: ЗАГРУЗКА DJ ИЗ FIREBASE ★★★
    private fun loadDJsFromFirebase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🔄 Загружаем DJ из Firebase для расписания...")

                firebaseManager.getAllDJs().collect { firebaseDJs ->
                    val djs = firebaseDJs.map { firebaseDJ ->
                        DJ(
                            id = 0L,
                            name = firebaseDJ.name,
                            telegram = firebaseDJ.telegram,
                            phone = firebaseDJ.phone,
                            isActive = firebaseDJ.isActive
                        )
                    }

                    runOnUiThread {
                        if (djs.isEmpty()) {
                            val emptyList = listOf("❌ Нет диджеев в облаке")
                            val adapter = ArrayAdapter(this@ScheduleActivity, android.R.layout.simple_spinner_item, emptyList)
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            spinnerDJs.adapter = adapter
                            Toast.makeText(this@ScheduleActivity, "📭 В облаке нет DJ", Toast.LENGTH_SHORT).show()
                        } else {
                            val djNames = djs.map { "🎧 ${it.name} (@${it.telegram})" }
                            val adapter = ArrayAdapter(this@ScheduleActivity, android.R.layout.simple_spinner_item, djNames)
                            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                            spinnerDJs.adapter = adapter

                            spinnerDJs.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                                override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                                    if (position >= 0 && position < djs.size) {
                                        selectedDJ = djs[position]
                                        Log.d(TAG, "✅ Выбран DJ: ${selectedDJ?.name}")
                                    }
                                }
                                override fun onNothingSelected(parent: AdapterView<*>) {}
                            }

                            Toast.makeText(this@ScheduleActivity, "✅ Загружено ${djs.size} DJ из облака", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка загрузки DJ: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@ScheduleActivity, "❌ Ошибка облака", Toast.LENGTH_SHORT).show()
                    loadDJsFromLocal() // ★★★ РЕЗЕРВ: ГРУЗИМ ИЗ ЛОКАЛЬНОЙ БАЗЫ ★★★
                }
            }
        }
    }

    // ★★★ РЕЗЕРВНЫЙ МЕТОД: ЗАГРУЗКА ИЗ ЛОКАЛЬНОЙ БАЗЫ ★★★
    private fun loadDJsFromLocal() {
        CoroutineScope(Dispatchers.IO).launch {
            val djDao = db.djDao()
            djDao.getAllDJs().collect { djs ->
                runOnUiThread {
                    if (djs.isEmpty()) {
                        val emptyList = listOf("❌ Нет диджеев")
                        val adapter = ArrayAdapter(this@ScheduleActivity, android.R.layout.simple_spinner_item, emptyList)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerDJs.adapter = adapter
                    } else {
                        val djNames = djs.map { "🎧 ${it.name} (@${it.telegram})" }
                        val adapter = ArrayAdapter(this@ScheduleActivity, android.R.layout.simple_spinner_item, djNames)
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                        spinnerDJs.adapter = adapter

                        spinnerDJs.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                            override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                                if (position >= 0 && position < djs.size) {
                                    selectedDJ = djs[position]
                                }
                            }
                            override fun onNothingSelected(parent: AdapterView<*>) {}
                        }
                    }
                }
            }
        }
    }

    private fun setupDateAndTimePickers() {
        // Date Picker
        btnSelectDate.setOnClickListener {
            val datePicker = DatePickerDialog(
                this,
                { _, year, month, day ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, day)

                    val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                    selectedDate = dateFormat.format(calendar.time)
                    btnSelectDate.text = selectedDate
                    Log.d(TAG, "📅 Выбрана дата: $selectedDate")
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePicker.show()
        }

        // Start Time Picker
        btnStartTime.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hour, minute ->
                    selectedStartTime = String.format("%02d:%02d", hour, minute)
                    btnStartTime.text = selectedStartTime
                    Log.d(TAG, "⏰ Выбрано время начала: $selectedStartTime")
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        }

        // End Time Picker
        btnEndTime.setOnClickListener {
            val timePicker = TimePickerDialog(
                this,
                { _, hour, minute ->
                    selectedEndTime = String.format("%02d:%02d", hour, minute)
                    btnEndTime.text = selectedEndTime
                    Log.d(TAG, "⏰ Выбрано время окончания: $selectedEndTime")
                },
                calendar.get(Calendar.HOUR_OF_DAY) + 2,
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        }
    }

    private fun createScheduleSlot() {
        val dj = selectedDJ
        val date = selectedDate
        val startTime = selectedStartTime
        val endTime = selectedEndTime

        if (dj == null || date.isEmpty()) {
            Toast.makeText(this, "❌ Выберите диджея и дату", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🎯 Создаем слот для ${dj.name} на $date $startTime-$endTime")

                // ★★★ НАХОДИМ FIREBASE ID ДЛЯ ЭТОГО DJ ★★★
                val firebaseDJ = firebaseManager.findDJByName(dj.name)

                if (firebaseDJ == null) {
                    runOnUiThread {
                        Toast.makeText(this@ScheduleActivity, "❌ Ошибка: DJ не найден в Firebase", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                // ★★★ 1. СОЗДАЕМ ДЛЯ FIREBASE С ПРАВИЛЬНЫМ DJ ID ★★★
                val firebaseSlot = FirebaseScheduleSlot(
                    djId = firebaseDJ.id, // ★★★ ИСПОЛЬЗУЕМ FIREBASE ID ★★★
                    djName = dj.name,
                    date = date,
                    startTime = startTime,
                    endTime = endTime,
                    status = "pending"
                )

                // ★★★ 2. СОХРАНЯЕМ В FIREBASE ★★★
                val firebaseId = firebaseManager.addScheduleSlot(firebaseSlot)
                Log.d(TAG, "✅ Слот сохранен в Firebase: $firebaseId")

                // ★★★ 3. СОХРАНЯЕМ В ЛОКАЛЬНУЮ БАЗУ ★★★
                val scheduleDao = db.scheduleDao()
                val slot = ScheduleSlot(
                    djId = dj.id,
                    djName = dj.name,
                    date = date,
                    startTime = startTime,
                    endTime = endTime,
                    status = "pending"
                )
                scheduleDao.insertSlot(slot)

                runOnUiThread {
                    Toast.makeText(this@ScheduleActivity, "✅ Слот создан в облаке для ${dj.name}!", Toast.LENGTH_SHORT).show()

                    val intent = Intent(this@ScheduleActivity, AdminPanelActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка создания слота: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@ScheduleActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}