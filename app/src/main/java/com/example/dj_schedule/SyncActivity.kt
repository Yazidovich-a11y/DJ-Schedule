package com.example.dj_schedule

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SyncActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    //private lateinit var firebaseManager: FirebaseManager
    private lateinit var jsonManager: JsonManager
    private lateinit var tvStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync)

        supportActionBar?.hide()

        db = AppDatabase.getDatabase(this)
        //firebaseManager = FirebaseManager()
        jsonManager = JsonManager()
        tvStatus = findViewById(R.id.tvStatus)

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnSyncCloud = findViewById<Button>(R.id.btnSyncCloud)
        val btnExportJson = findViewById<Button>(R.id.btnExportJson)
        val btnImportJson = findViewById<Button>(R.id.btnImportJson)

        btnBack.setOnClickListener { finish() }

        btnSyncCloud.setOnClickListener {
            // syncWithCloud()  // ← ЗАКОММЕНТИРУЙ ПОКА
            Toast.makeText(this, "Firebase синхронизация временно отключена", Toast.LENGTH_SHORT).show()
        }

        btnExportJson.setOnClickListener {
            exportToJson()
        }

        btnImportJson.setOnClickListener {
            // Пока заглушка - можно реализовать выбор файла
            Toast.makeText(this, "Импорт из JSON - скоро будет!", Toast.LENGTH_SHORT).show()
        }
    }
/*
    private fun syncWithCloud() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                runOnUiThread {
                    tvStatus.text = "🔄 Синхронизация с облаком..."
                }

                val djDao = db.djDao()
                val localDJs = djDao.getAllDJs()

                // Загружаем диджеев из облака
                val cloudDJs = firebaseManager.loadDJsFromCloud()

                runOnUiThread {
                    tvStatus.text = "✅ Синхронизировано! Локально: ${localDJs}, Облако: ${cloudDJs.size}"
                    Toast.makeText(this@SyncActivity, "Синхронизация завершена!", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                runOnUiThread {
                    tvStatus.text = "❌ Ошибка синхронизации: ${e.message}"
                    Toast.makeText(this@SyncActivity, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
*/
    private fun exportToJson() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val djDao = db.djDao()
                val djs = djDao.getAllDJs()

                djs.collect { djList ->
                    val timestamp = SimpleDateFormat("dd-MM-yyyy_HH-mm", Locale.getDefault()).format(Date())
                    val fileName = "dj_export_$timestamp.json"
                    val file = File(getExternalFilesDir(null), fileName)

                    val success = jsonManager.exportDJsToJson(djList, file)

                    runOnUiThread {
                        if (success) {
                            tvStatus.text = "✅ JSON экспортирован: $fileName"
                            Toast.makeText(this@SyncActivity, "Файл сохранен: $fileName", Toast.LENGTH_LONG).show()
                        } else {
                            tvStatus.text = "❌ Ошибка экспорта"
                        }
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    tvStatus.text = "❌ Ошибка: ${e.message}"
                }
            }
        }
    }
}