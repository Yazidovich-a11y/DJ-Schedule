package com.example.dj_schedule

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class HistoryAdapter(private var slots: List<ScheduleSlot>) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    interface OnSlotClickListener {
        fun onDeleteClick(slot: ScheduleSlot)
    }

    private var listener: OnSlotClickListener? = null

    fun setOnSlotClickListener(listener: OnSlotClickListener) {
        this.listener = listener
    }

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDJName: TextView = itemView.findViewById(R.id.tvDJName)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvStatusText: TextView = itemView.findViewById(R.id.tvStatusText)
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvTelegram: TextView = itemView.findViewById(R.id.tvTelegram)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_slot_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val slot = slots[position]

        holder.tvDJName.text = slot.djName
        holder.tvDate.text = getSmartDate(slot.date)
        holder.tvTime.text = "${slot.startTime} - ${slot.endTime}"
        holder.tvTelegram.text = "@${slot.djName.toLowerCase().replace(" ", "")}"

        // Устанавливаем статус и цвет
        val statusInfo = getSmartStatus(slot.date, slot.startTime, slot.endTime, slot.status)
        holder.tvStatus.text = statusInfo.emoji
        holder.tvStatusText.text = statusInfo.text
        holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, statusInfo.color))

        // Анимации кнопок
        holder.btnDelete.setOnClickListener {
            holder.btnDelete.animate().scaleX(0.8f).scaleY(0.8f).setDuration(100).withEndAction {
                holder.btnDelete.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                listener?.onDeleteClick(slot)
            }.start()
        }

        // Анимация всего элемента
        holder.itemView.setOnClickListener {
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
        }
    }

    override fun getItemCount(): Int = slots.size

    fun updateData(newSlots: List<ScheduleSlot>) {
        slots = newSlots
        notifyDataSetChanged()
    }

    private fun getSmartDate(dateString: String): String {
        return try {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val slotDate = dateFormat.parse(dateString)
            val today = Calendar.getInstance()
            val slotCalendar = Calendar.getInstance().apply { time = slotDate }

            when {
                isSameDay(today, slotCalendar) -> "🎯 СЕГОДНЯ"
                isTomorrow(today, slotCalendar) -> "🚀 ЗАВТРА"
                isYesterday(today, slotCalendar) -> "📅 ВЧЕРА"
                else -> dateString
            }
        } catch (e: Exception) {
            dateString
        }
    }

    private fun getSmartStatus(dateString: String, startTime: String, endTime: String, originalStatus: String): StatusInfo {
        return try {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val slotStart = dateFormat.parse("$dateString $startTime")
            val slotEnd = dateFormat.parse("$dateString $endTime")
            val now = Date()

            // Сначала проверяем статус из базы
            when (originalStatus) {
                "confirmed" -> StatusInfo("✅", "Подтвержден", android.R.color.holo_green_light)
                "cancelled" -> StatusInfo("❌", "Отменен", android.R.color.holo_red_light)
                else -> {
                    // pending - проверяем дату и время
                    when {
                        now.after(slotEnd) -> StatusInfo("📅", "Прошел (не подтвержден)", android.R.color.darker_gray)
                        now.after(slotStart) && now.before(slotEnd) -> StatusInfo("🎵", "Идет сейчас", android.R.color.holo_purple)
                        isToday(dateString) -> StatusInfo("🎯", "Сегодня (ожидание)", android.R.color.holo_orange_light)
                        now.before(slotStart) -> StatusInfo("⏳", "Ожидание", android.R.color.holo_blue_light)
                        else -> StatusInfo("⏳", "Ожидание", android.R.color.holo_orange_light)
                    }
                }
            }
        } catch (e: Exception) {
            StatusInfo("⏳", "Ожидание", android.R.color.holo_orange_light)
        }
    }

    private fun isToday(dateString: String): Boolean {
        return try {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
            val slotDate = dateFormat.parse(dateString)
            val today = Calendar.getInstance()
            val slotCalendar = Calendar.getInstance().apply { time = slotDate }
            isSameDay(today, slotCalendar)
        } catch (e: Exception) {
            false
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.MONTH) == cal2.get(Calendar.MONTH) &&
                cal1.get(Calendar.DAY_OF_MONTH) == cal2.get(Calendar.DAY_OF_MONTH)
    }

    private fun isTomorrow(today: Calendar, slotDate: Calendar): Boolean {
        val tomorrow = Calendar.getInstance().apply {
            time = today.time
            add(Calendar.DAY_OF_MONTH, 1)
        }
        return isSameDay(tomorrow, slotDate)
    }

    private fun isYesterday(today: Calendar, slotDate: Calendar): Boolean {
        val yesterday = Calendar.getInstance().apply {
            time = today.time
            add(Calendar.DAY_OF_MONTH, -1)
        }
        return isSameDay(yesterday, slotDate)
    }

    data class StatusInfo(val emoji: String, val text: String, val color: Int)
}