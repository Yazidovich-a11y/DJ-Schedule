package com.example.dj_schedule

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class DJQRActivity : AppCompatActivity() {

    private lateinit var currentDJ: DJ

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dj_qr)

        supportActionBar?.hide()

        // Получаем диджея из Intent
        currentDJ = intent.getSerializableExtra("DJ") as DJ

        initViews()
        generateQRCode()
    }

    private fun initViews() {
        val tvDJName = findViewById<TextView>(R.id.tvDJName)
        val ivQRCode = findViewById<ImageView>(R.id.ivQRCode)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnShare = findViewById<Button>(R.id.btnShare)

        tvDJName.text = "📷 QR-код для ${currentDJ.name}"

        btnBack.setOnClickListener {
            finish()
        }

        /*btnShare.setOnClickListener {
            shareQRCode()
        }*/
    }

    private fun generateQRCode() {
        try {
            val ivQRCode = findViewById<ImageView>(R.id.ivQRCode)

            // ★★★ ИСПОЛЬЗУЕМ FIREBASE ID ВМЕСТО ROOM ID ★★★
            val firebaseDjId = intent.getStringExtra("FIREBASE_DJ_ID") ?: ""

            // Создаем уникальную ссылку с Firebase ID
            val qrContent = if (firebaseDjId.isNotEmpty()) {
                "djschedule://dj/$firebaseDjId"
            } else {
                // Резервный вариант с именем
                "djschedule://dj/name/${currentDJ.name}"
            }

            val writer = QRCodeWriter()
            val bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)

            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }

            ivQRCode.setImageBitmap(bitmap)

        } catch (e: Exception) {
            Toast.makeText(this, "❌ Ошибка создания QR-кода", Toast.LENGTH_SHORT).show()
        }
    }
}