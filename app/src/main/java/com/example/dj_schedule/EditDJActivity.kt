package com.example.dj_schedule

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EditDJActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var currentDJ: DJ

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_dj)

        supportActionBar?.hide()
        db = AppDatabase.getDatabase(this)

        // Получаем данные диджея из Intent
        currentDJ = intent.getSerializableExtra("DJ") as DJ

        // Находим элементы
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val etDJName = findViewById<EditText>(R.id.etDJName)
        val etTelegram = findViewById<EditText>(R.id.etTelegram)
        val etPhone = findViewById<EditText>(R.id.etPhone)

        // Заполняем поля текущими данными
        etDJName.setText(currentDJ.name)
        etTelegram.setText(currentDJ.telegram)
        etPhone.setText(currentDJ.phone)

        // Анимация появления
        btnSave.alpha = 0f
        btnSave.animate().alpha(1f).setDuration(500).start()

        // Кнопка назад
        btnBack.setOnClickListener {
            finish()
        }

        // Кнопка сохранения
        btnSave.setOnClickListener {
            val name = etDJName.text.toString().trim()
            val telegram = etTelegram.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || telegram.isEmpty()) {
                Toast.makeText(this, "Заполните имя и телеграм", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Анимация нажатия
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                updateDJ(name, telegram, phone)
            }.start()
        }
    }

    private fun updateDJ(name: String, telegram: String, phone: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val djDao = db.djDao()

                // Обновляем диджея
                val updatedDJ = currentDJ.copy(
                    name = name,
                    telegram = telegram,
                    phone = phone
                )

                djDao.updateDJ(updatedDJ)

                runOnUiThread {
                    Toast.makeText(this@EditDJActivity, "✅ Диджей $name обновлен!", Toast.LENGTH_SHORT).show()
                    finish()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@EditDJActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}