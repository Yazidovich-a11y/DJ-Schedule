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
import java.util.regex.Pattern

class AdminRegisterActivity : AppCompatActivity() {

    private val firebaseManager = FirebaseManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_register)

        supportActionBar?.hide()

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)

        btnBack.setOnClickListener {
            finish()
        }

        btnRegister.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            when {
                username.length < 3 -> {
                    Toast.makeText(this, "❌ Логин должен быть от 3 символов", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                !isValidEmail(email) -> {
                    Toast.makeText(this, "❌ Введите валидный email", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                password.length < 6 -> {
                    Toast.makeText(this, "❌ Пароль должен быть от 6 символов", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                password != confirmPassword -> {
                    Toast.makeText(this, "❌ Пароли не совпадают", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                else -> {
                    registerAdminWithFirebase(email, password, username)
                }
            }
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailPattern = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
        )
        return emailPattern.matcher(email).matches()
    }

    private fun registerAdminWithFirebase(email: String, password: String, username: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val success = firebaseManager.registerAdmin(email, password)

                runOnUiThread {
                    if (success) {
                        Toast.makeText(this@AdminRegisterActivity, "✅ Регистрация успешна!", Toast.LENGTH_SHORT).show()

                        // Автоматически логиним после регистрации
                        val intent = Intent(this@AdminRegisterActivity, AdminPanelActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@AdminRegisterActivity, "❌ Ошибка регистрации (email уже используется)", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@AdminRegisterActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}