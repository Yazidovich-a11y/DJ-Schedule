package com.example.dj_schedule

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class QRScannerActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qr_scanner)

        supportActionBar?.hide()

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnManual = findViewById<Button>(R.id.btnManual)
        val tvInstruction = findViewById<TextView>(R.id.tvInstruction)

        tvInstruction.text = "📷 Функция сканирования QR-кодов\nбудет добавлена в следующем обновлении!\n\nА пока используйте ручной вход по нику."

        btnBack.setOnClickListener {
            finish()
        }

        btnManual.setOnClickListener {
            finish()
        }
    }
}