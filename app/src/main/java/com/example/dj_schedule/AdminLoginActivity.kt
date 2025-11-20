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

class AdminLoginActivity : AppCompatActivity() {

    private val firebaseManager = FirebaseManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        supportActionBar?.hide()

        // Проверяем, не залогинен ли уже админ
        if (firebaseManager.isUserLoggedIn()) {
            goToAdminPanel()
            return
        }

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val etEmail = findViewById<EditText>(R.id.etUsername) // Переименуем в etEmail в XML позже
        val etPassword = findViewById<EditText>(R.id.etPassword)

        btnBack.setOnClickListener {
            finish()
        }

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginAdminWithFirebase(email, password)
        }

        btnRegister.setOnClickListener {
            val intent = Intent(this, AdminRegisterActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loginAdminWithFirebase(email: String, password: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val success = firebaseManager.loginAdmin(email, password)

                runOnUiThread {
                    if (success) {
                        Toast.makeText(this@AdminLoginActivity, "✅ Успешный вход!", Toast.LENGTH_SHORT).show()
                        goToAdminPanel()
                    } else {
                        Toast.makeText(this@AdminLoginActivity, "❌ Неверный email или пароль", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@AdminLoginActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun goToAdminPanel() {
        val intent = Intent(this, AdminPanelActivity::class.java)
        startActivity(intent)
        finish()
    }
}