package com.example.dj_schedule

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Убираем ActionBar
        supportActionBar?.hide()

        // Находим кнопки
        val btnAdmin = findViewById<Button>(R.id.btnAdmin)
        val btnDJ = findViewById<Button>(R.id.btnDJ)

        // Кнопка "ДЛЯ МЕНЯ" (АДМИН)
        btnAdmin.setOnClickListener {
            val intent = Intent(this, AdminLoginActivity::class.java)
            startActivity(intent)
        }

        // Кнопка "ДЛЯ ДИДЖЕЕВ"
        btnDJ.setOnClickListener {
            val intent = Intent(this, DJLoginActivity::class.java)
            startActivity(intent)
        }
    }
}