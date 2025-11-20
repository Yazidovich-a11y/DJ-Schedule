package com.example.dj_schedule

import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class DJLoginActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private val CAMERA_PERMISSION_CODE = 100
    private val firebaseManager = FirebaseManager()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dj_login)

        supportActionBar?.hide()
        db = AppDatabase.getDatabase(this)

        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnScanQR = findViewById<Button>(R.id.btnScanQR)
        val etDJName = findViewById<EditText>(R.id.etDJName)

        btnBack.setOnClickListener {
            finish()
        }

        btnLogin.setOnClickListener {
            val djName = etDJName.text.toString().trim()

            if (djName.isEmpty()) {
                Toast.makeText(this, "Введите ваш никнейм", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            checkDJAndLogin(djName)
        }

        btnScanQR.setOnClickListener {
            checkCameraPermissionAndScan()
        }
    }

    private fun checkCameraPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) {
            startQRScanner()
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.CAMERA),
                CAMERA_PERMISSION_CODE
            )
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startQRScanner()
            } else {
                Toast.makeText(this, "❌ Нужно разрешение на камеру для сканирования QR", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startQRScanner() {
        val intent = Intent(this, QRScannerActivity::class.java)
        startActivityForResult(intent, 1)
    }

    private fun checkDJAndLogin(djName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // ★★★ ИЩЕМ DJ В FIREBASE ★★★
                val firebaseDJ = firebaseManager.findDJByName(djName)

                runOnUiThread {
                    if (firebaseDJ != null && firebaseDJ.isActive) {
                        Toast.makeText(this@DJLoginActivity, "✅ Добро пожаловать, ${firebaseDJ.name}!", Toast.LENGTH_SHORT).show()

                        // ★★★ СОЗДАЕМ ЛОКАЛЬНЫЙ DJ ОБЪЕКТ ★★★
                        val localDJ = DJ(
                            id = 0L,
                            name = firebaseDJ.name,
                            telegram = firebaseDJ.telegram,
                            phone = firebaseDJ.phone,
                            isActive = firebaseDJ.isActive
                        )

                        val intent = Intent(this@DJLoginActivity, DJCabinetActivity::class.java)
                        intent.putExtra("DJ", localDJ)
                        intent.putExtra("FIREBASE_DJ_ID", firebaseDJ.id) // ★★★ ПЕРЕДАЕМ FIREBASE ID ★★★
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@DJLoginActivity, "❌ Диджей не найден или неактивен", Toast.LENGTH_SHORT).show()
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@DJLoginActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == RESULT_OK && data != null) {
            val djId = data.getLongExtra("DJ_ID", -1)
            if (djId != -1L) {
                handleQRResult(djId)
            }
        }
    }



    fun handleQRResult(djId: Long) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val djDao = db.djDao()
                val dj = djDao.getDJById(djId)

                runOnUiThread {
                    if (dj != null && dj.isActive) {
                        Toast.makeText(this@DJLoginActivity, "✅ Добро пожаловать, ${dj.name}!", Toast.LENGTH_SHORT).show()

                        val intent = Intent(this@DJLoginActivity, DJCabinetActivity::class.java)
                        intent.putExtra("DJ", dj)
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this@DJLoginActivity, "❌ Диджей не найден", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@DJLoginActivity, "❌ Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

}