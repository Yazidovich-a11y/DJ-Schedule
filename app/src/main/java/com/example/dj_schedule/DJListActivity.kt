package com.example.dj_schedule

import android.content.ContentValues.TAG
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class DJListActivity : AppCompatActivity(), DJAdapter.OnDJClickListener {

    private lateinit var recyclerView: RecyclerView
    private lateinit var djAdapter: DJAdapter
    private lateinit var db: AppDatabase

    // ★★★ ДОБАВЛЯЕМ FIREBASE MANAGER ★★★
    private val firebaseManager = FirebaseManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        println("🎯 DJListActivity ЗАПУЩЕН!")

        try {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_dj_list)
            println("✅ layout установлен!")

            supportActionBar?.hide()
            println("✅ ActionBar скрыт!")

            db = AppDatabase.getDatabase(this)
            println("✅ База данных подключена!")

            // Находим кнопку добавления
            val btnAddDJ = findViewById<Button>(R.id.btnAddDJ)
            btnAddDJ.setOnClickListener {
                val intent = Intent(this, AddDJActivity::class.java)
                startActivity(intent)
            }

            // Настройка RecyclerView
            setupRecyclerView()

            // ★★★ ЗАГРУЖАЕМ ИЗ FIREBASE ★★★
            loadDJsFromFirebase()

        } catch (e: Exception) {
            println("❌ КРИТИЧЕСКАЯ ОШИБКА В DJListActivity: ${e.message}")
            e.printStackTrace()
            Toast.makeText(this, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onResume() {
        super.onResume()
        // ★★★ ПРИ ВОЗВРАТЕ ТОЖЕ ГРУЗИМ ИЗ FIREBASE ★★★
        loadDJsFromFirebase()
    }

    private fun setupRecyclerView() {
        recyclerView = findViewById(R.id.rvDJs)
        djAdapter = DJAdapter(emptyList())
        djAdapter.setOnDJClickListener(this)

        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@DJListActivity)
            adapter = djAdapter
        }
    }

    // ★★★ ПРОСТОЙ И РАБОЧИЙ МЕТОД ★★★
    private fun loadDJsFromFirebase() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                println("🎯 DJListActivity: Загружаем DJ из Firebase...")

                firebaseManager.getAllDJs().collect { firebaseDJs ->
                    println("✅ DJListActivity: Получили ${firebaseDJs.size} DJ из Flow")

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
                        djAdapter.updateData(djs)
                        if (djs.isEmpty()) {
                            Toast.makeText(this@DJListActivity, "📭 В облаке нет DJ", Toast.LENGTH_SHORT).show()
                            loadDJsFromLocal()
                        } else {
                            Toast.makeText(this@DJListActivity, "✅ ${djs.size} DJ из облака", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

            } catch (e: Exception) {
                println("❌ DJListActivity: Ошибка: ${e.message}")
                runOnUiThread {
                    Toast.makeText(this@DJListActivity, "❌ Ошибка облака", Toast.LENGTH_SHORT).show()
                    loadDJsFromLocal()
                }
            }
        }
    }

    // ★★★ СТАРЫЙ МЕТОД: ЗАГРУЗКА ИЗ ЛОКАЛЬНОЙ БАЗЫ (РЕЗЕРВНЫЙ) ★★★
    private fun loadDJsFromLocal() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val djDao = db.djDao()
                djDao.getAllDJs().collect { djs ->
                    runOnUiThread {
                        djAdapter.updateData(djs)
                        Toast.makeText(this@DJListActivity, "📱 Загружено ${djs.size} DJ из локальной базы", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@DJListActivity, "❌ Ошибка загрузки: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // ★★★ ОБНОВЛЯЕМ УДАЛЕНИЕ ДЛЯ FIREBASE ★★★
    override fun onDeleteClick(dj: DJ) {
        val deleteDialog = DeleteDialog(dj) {
            deleteDJ(dj)
        }
        deleteDialog.show(supportFragmentManager, "delete_dialog")
    }

    private fun deleteDJ(dj: DJ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d(TAG, "🗑️ Начинаем удаление DJ: ${dj.name}")

                // ★★★ 1. ИЩЕМ DJ В FIREBASE ★★★
                val firebaseDJ = firebaseManager.findDJByNameAndTelegram(dj.name, dj.telegram)

                if (firebaseDJ != null) {
                    // ★★★ 2. УДАЛЯЕМ ИЗ FIREBASE ★★★
                    firebaseManager.deleteDJ(firebaseDJ.id)
                    Log.d(TAG, "✅ Удален из Firebase: ${firebaseDJ.id}")
                } else {
                    Log.d(TAG, "⚠️ DJ не найден в Firebase, удаляем только локально")
                }

                // ★★★ 3. УДАЛЯЕМ ИЗ ЛОКАЛЬНОЙ БАЗЫ ★★★
                val djDao = db.djDao()
                djDao.deleteDJ(dj.id)

                runOnUiThread {
                    Toast.makeText(this@DJListActivity, "✅ Диджей ${dj.name} удален", Toast.LENGTH_SHORT).show()
                    // ★★★ ПЕРЕЗАГРУЖАЕМ СПИСОК ★★★
                    loadDJsFromFirebase()
                }

            } catch (e: Exception) {
                Log.e(TAG, "❌ Ошибка удаления: ${e.message}", e)
                runOnUiThread {
                    Toast.makeText(this@DJListActivity, "❌ Ошибка удаления: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Обработчик редактирования диджея
    override fun onEditClick(dj: DJ) {
        val intent = Intent(this, EditDJActivity::class.java)
        intent.putExtra("DJ", dj)
        startActivity(intent)
    }
}