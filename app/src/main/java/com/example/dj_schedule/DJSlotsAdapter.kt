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

class DJSlotsAdapter(private var slots: List<ScheduleSlot>) : RecyclerView.Adapter<DJSlotsAdapter.DJSlotViewHolder>() {

    interface OnSlotActionListener {
        fun onConfirmSlot(slot: ScheduleSlot)
        fun onCancelSlot(slot: ScheduleSlot)
    }

    private var listener: OnSlotActionListener? = null

    fun setOnSlotActionListener(listener: OnSlotActionListener) {
        this.listener = listener
    }

    class DJSlotViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        val tvTime: TextView = itemView.findViewById(R.id.tvTime)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val btnConfirm: Button = itemView.findViewById(R.id.btnConfirm)
        val btnCancel: Button = itemView.findViewById(R.id.btnCancel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DJSlotViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dj_slot, parent, false)
        return DJSlotViewHolder(view)
    }

    override fun onBindViewHolder(holder: DJSlotViewHolder, position: Int) {
        val slot = slots[position]

        holder.tvDate.text = getSmartDate(slot.date)
        holder.tvTime.text = "${slot.startTime} - ${slot.endTime}"

        // Умный статус на основе даты, времени и текущего статуса
        val statusInfo = getSmartStatus(slot)
        holder.tvStatus.text = statusInfo.text
        holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, statusInfo.color))

        // Управление видимостью кнопок
        setupButtonsVisibility(holder, slot, statusInfo)

        setupButtonActions(holder, slot)
        setupItemAnimation(holder)
    }

    override fun getItemCount(): Int = slots.size

    fun updateData(newSlots: List<ScheduleSlot>) {
        slots = newSlots
        notifyDataSetChanged()
    }

    private fun getSmartStatus(slot: ScheduleSlot): StatusInfo {
        return when (slot.status) {
            "confirmed" -> StatusInfo("✅ Подтвержден", android.R.color.holo_green_light)
            "cancelled" -> StatusInfo("❌ Отменен", android.R.color.holo_red_light)
            else -> {
                // pending - проверяем дату и время
                if (isSlotPassed(slot.date, slot.endTime)) {
                    StatusInfo("📅 Прошел (не подтвержден)", android.R.color.darker_gray)
                } else if (isSlotToday(slot.date)) {
                    StatusInfo("🎯 Сегодня!", android.R.color.holo_orange_light)
                } else {
                    StatusInfo("⏳ Ожидание", android.R.color.holo_blue_light)
                }
            }
        }
    }

    private fun setupButtonsVisibility(holder: DJSlotViewHolder, slot: ScheduleSlot, statusInfo: StatusInfo) {
        when {
            // Если слот уже прошел - скрываем все кнопки
            isSlotPassed(slot.date, slot.endTime) -> {
                holder.btnConfirm.visibility = View.GONE
                holder.btnCancel.visibility = View.GONE
            }
            // Если слот отменен - СКРЫВАЕМ ВСЕ КНОПКИ (отмена окончательная)
            slot.status == "cancelled" -> {
                holder.btnConfirm.visibility = View.GONE
                holder.btnCancel.visibility = View.GONE
            }
            // Если слот подтвержден - показываем только отмену
            slot.status == "confirmed" -> {
                holder.btnConfirm.visibility = View.GONE
                holder.btnCancel.visibility = View.VISIBLE
            }
            // Если слот сегодня и в ожидании - показываем обе кнопки
            isSlotToday(slot.date) && slot.status == "pending" -> {
                holder.btnConfirm.visibility = View.VISIBLE
                holder.btnCancel.visibility = View.VISIBLE
            }
            // Если слот в будущем и в ожидании - показываем только отмену
            else -> {
                holder.btnConfirm.visibility = View.GONE
                holder.btnCancel.visibility = View.VISIBLE
            }
        }
    }

    private fun setupButtonActions(holder: DJSlotViewHolder, slot: ScheduleSlot) {
        // Кнопка подтверждения
        holder.btnConfirm.setOnClickListener {
            holder.btnConfirm.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                holder.btnConfirm.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                listener?.onConfirmSlot(slot)
            }.start()
        }

        // Кнопка отмены
        holder.btnCancel.setOnClickListener {
            holder.btnCancel.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                holder.btnCancel.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
                listener?.onCancelSlot(slot)
            }.start()
        }
    }

    private fun setupItemAnimation(holder: DJSlotViewHolder) {
        holder.itemView.setOnClickListener {
            it.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
                it.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
            }.start()
        }
    }

    private fun isSlotPassed(dateString: String, endTime: String): Boolean {
        return try {
            val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            val slotDateTime = dateFormat.parse("$dateString $endTime")
            val now = Date()
            now.after(slotDateTime)
        } catch (e: Exception) {
            false
        }
    }

    private fun isSlotToday(dateString: String): Boolean {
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

    data class StatusInfo(val text: String, val color: Int)
}