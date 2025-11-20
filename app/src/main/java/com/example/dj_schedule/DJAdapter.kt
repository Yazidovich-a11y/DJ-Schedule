package com.example.dj_schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class DJAdapter(private var djs: List<DJ>) : RecyclerView.Adapter<DJAdapter.DJViewHolder>() {

    // Интерфейс для обработки кликов
    interface OnDJClickListener {
        fun onEditClick(dj: DJ)
        fun onDeleteClick(dj: DJ)
    }

    private var listener: OnDJClickListener? = null

    fun setOnDJClickListener(listener: OnDJClickListener) {
        this.listener = listener
    }

    // ViewHolder для элемента списка
    class DJViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val itemLayout: View = itemView.findViewById(R.id.itemLayout)
        val tvAvatar: TextView = itemView.findViewById(R.id.tvAvatar)
        val tvDJName: TextView = itemView.findViewById(R.id.tvDJName)
        val tvTelegram: TextView = itemView.findViewById(R.id.tvTelegram)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    // Создание нового ViewHolder
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DJViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dj, parent, false)
        return DJViewHolder(view)
    }

    // Привязка данных к ViewHolder
    override fun onBindViewHolder(holder: DJViewHolder, position: Int) {
        val dj = djs[position]

        holder.tvDJName.text = dj.name
        holder.tvTelegram.text = dj.telegram

        // Берем первую букву имени для аватара
        val firstLetter = dj.name.take(1).uppercase()
        holder.tvAvatar.text = firstLetter

        // Статус активности
        holder.tvStatus.text = if (dj.isActive) "✅" else "❌"

        // Анимация при нажатии на весь элемент
        holder.itemLayout.setOnClickListener {
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
        }

        // Обработчик кнопки редактирования
        holder.btnEdit.setOnClickListener {
            holder.btnEdit.animate().rotation(360f).setDuration(300).start()
            listener?.onEditClick(dj)
        }

        // Обработчик кнопки удаления
        holder.btnDelete.setOnClickListener {
            holder.btnDelete.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).withEndAction {
                holder.btnDelete.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
            listener?.onDeleteClick(dj)
        }
    }

    // Количество элементов
    override fun getItemCount(): Int = djs.size

    // Обновление данных списка
    fun updateData(newDJs: List<DJ>) {
        djs = newDJs
        notifyDataSetChanged()
    }
}