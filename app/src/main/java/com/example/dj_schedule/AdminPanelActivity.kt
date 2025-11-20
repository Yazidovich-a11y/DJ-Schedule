package com.example.dj_schedule

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.Toast

class AdminPanelActivity : AppCompatActivity() {

    private val firebaseManager = FirebaseManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_panel)

        supportActionBar?.hide()

        val btnDJs = findViewById<Button>(R.id.btnDJs)
        val btnSchedule = findViewById<Button>(R.id.btnSchedule)
        val btnHistory = findViewById<Button>(R.id.btnHistory)
        val btnLogout = findViewById<Button>(R.id.btnLogout) // ★★★ ДОБАВИМ КНОПКУ ВЫХОДА ★★★

        btnDJs.setOnClickListener {
            val intent = Intent(this, DJListActivity::class.java)
            startActivity(intent)
        }

        btnSchedule.setOnClickListener {
            val intent = Intent(this, ScheduleActivity::class.java)
            startActivity(intent)
        }

        btnHistory.setOnClickListener {
            val intent = Intent(this, HistoryActivity::class.java)
            startActivity(intent)
        }

        btnLogout.setOnClickListener {
            firebaseManager.logout()
            Toast.makeText(this, "👋 До свидания!", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, AdminLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            finish()
        }
    }
}