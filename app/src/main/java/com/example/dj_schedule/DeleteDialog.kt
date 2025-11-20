package com.example.dj_schedule

import android.app.AlertDialog
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.DialogFragment

class DeleteDialog(private val dj: DJ, private val onConfirm: () -> Unit) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return AlertDialog.Builder(requireContext())
            .setTitle("Удаление диджея")
            .setMessage("Вы уверены, что хотите удалить ${dj.name}?")
            .setPositiveButton("Удалить") { _, _ ->
                onConfirm()
            }
            .setNegativeButton("Отмена", null)
            .create()
    }
}