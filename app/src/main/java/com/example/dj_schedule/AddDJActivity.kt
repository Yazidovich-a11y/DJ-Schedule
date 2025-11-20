package com.example.dj_schedule

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AddDJActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private val firebaseManager = FirebaseManager()
    private val TAG = "AddDJActivity"

    // ★★★ ОБЪЯВЛЯЕМ EditText КАК ПОЛЯ КЛАССА ★★★
    private lateinit var etDJName: EditText
    private lateinit var etTelegram: EditText
    private lateinit var etPhone: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_dj)

        supportActionBar?.hide()
        db = AppDatabase.getDatabase(this)

        // ★★★ ИНИЦИАЛИЗИРУЕМ EditText В onCreate ★★★
        etDJName = findViewById(R.id.etDJName)
        etTelegram = findViewById(R.id.etTelegram)
        etPhone = findViewById(R.id.etPhone)

        // Находим кнопки
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnAddDJ = findViewById<Button>(R.id.btnAddDJ)

        // Кнопка назад
        btnBack.setOnClickListener {
            finish()
        }

        // Кнопка добавления диджея
        btnAddDJ.setOnClickListener {
            val name = etDJName.text.toString().trim()
            val telegram = etTelegram.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || telegram.isEmpty()) {
                Toast.makeText(this, "Заполните имя и телеграм", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Показываем что кнопка нажата
            Toast.makeText(this, "Добавляем DJ...", Toast.LENGTH_SHORT).show()
            Log.d(TAG, "Нажата кнопка добавления: $name, $telegram")

            addDJToDatabase(name, telegram, phone)
        }
    }

    private fun addDJToDatabase(name: String, telegram: String, phone: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "Начало добавления DJ в Firebase: $name")

                val djDao = db.djDao()

                // 1. СОЗДАЕМ ДЛЯ FIREBASE
                val firebaseDJ = FirebaseDJ(
                    name = name,
                    telegram = telegram,
                    phone = phone,
                    isActive = true
                )

                Log.d(TAG, "FirebaseDJ создан: $firebaseDJ")

                // 2. СОХРАНЯЕМ В FIREBASE
                val firebaseId = firebaseManager.addDJ(firebaseDJ)
                Log.d(TAG, "Успешно сохранено в Firebase, ID: $firebaseId")

                // 3. СОХРАНЯЕМ В ЛОКАЛЬНУЮ БАЗУ
                val newDJ = DJ(
                    name = name,
                    telegram = telegram,
                    phone = phone
                )
                djDao.insertDJ(newDJ)
                Log.d(TAG, "Успешно сохранено в локальную базу")

                runOnUiThread {
                    Toast.makeText(this@AddDJActivity, "✅ Диджей $name добавлен в ОБЛАКО!", Toast.LENGTH_SHORT).show()
                    // ★★★ ТЕПЕРЬ МОЖЕМ ИСПОЛЬЗОВАТЬ etDJName и др. ★★★
                    etDJName.text.clear()
                    etTelegram.text.clear()
                    etPhone.text.clear()
                }

            } catch (e: Exception) {
                Log.e(TAG, "ОШИБКА при добавлении DJ", e)
                runOnUiThread {
                    Toast.makeText(this@AddDJActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}