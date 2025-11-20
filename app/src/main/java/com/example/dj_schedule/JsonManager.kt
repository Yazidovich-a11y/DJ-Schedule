package com.example.dj_schedule

import com.google.gson.Gson
import java.io.File
import java.io.FileOutputStream

class JsonManager {
    private val gson = Gson()

    // Экспорт диджеев в JSON файл
    fun exportDJsToJson(djs: List<DJ>, file: File): Boolean {
        return try {
            val jsonString = gson.toJson(djs)
            FileOutputStream(file).use { fos ->
                fos.write(jsonString.toByteArray())
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    // Импорт диджеев из JSON файла
    fun importDJsFromJson(file: File): List<DJ> {
        return try {
            val jsonString = file.readText()
            val djArray = gson.fromJson(jsonString, Array<DJ>::class.java)
            djArray.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // Конвертировать список диджеев в JSON строку
    fun convertToJson(djs: List<DJ>): String {
        return gson.toJson(djs)
    }

    // Конвертировать JSON строку в список диджеев
    fun convertFromJson(json: String): List<DJ> {
        return try {
            val djArray = gson.fromJson(json, Array<DJ>::class.java)
            djArray.toList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}