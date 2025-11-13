package com.aaralink.ui.dashboard

import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import androidx.core.graphics.drawable.DrawableCompat
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemNotificationBinding
import com.aaralink.shared.dashboard.DashboardIconKey
import com.aaralink.shared.dashboard.DashboardNotification
import com.aaralink.shared.dashboard.DashboardTone

class NotificationAdapter(
    private val showAmounts: Boolean,
    private val iconResolver: (DashboardIconKey) -> Int,
    private val toneResolver: (DashboardTone) -> Int,
) :
import com.aaralink.shared.dashboard.DashboardNotification

class NotificationAdapter :
    ListAdapter<DashboardNotification, NotificationAdapter.NotificationViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = ItemNotificationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class NotificationViewHolder(private val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(notification: DashboardNotification) {
            binding.notificationTitle.text = notification.title
            binding.notificationMessage.text = notification.message
            binding.notificationDate.apply {
                text = notification.date
                visibility = if (notification.date.isBlank()) View.GONE else View.VISIBLE
            }
            val iconRes = iconResolver(notification.icon)
            binding.notificationIcon.setImageResource(iconRes)
            tintBackground(binding.notificationIconBackground.background, toneResolver(notification.tone))
            val amount = notification.amount
            binding.notificationAmount.apply {
                text = amount.orEmpty()
                visibility = if (showAmounts && !amount.isNullOrBlank()) View.VISIBLE else View.GONE
                setTextColor(toneResolver(notification.tone))
            }
        }

        private fun tintBackground(drawable: Drawable?, color: Int) {
            drawable ?: return
            val wrapped = DrawableCompat.wrap(drawable)
            DrawableCompat.setTint(wrapped, color)
            binding.notificationDate.text = notification.date
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<DashboardNotification>() {
        override fun areItemsTheSame(oldItem: DashboardNotification, newItem: DashboardNotification): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DashboardNotification, newItem: DashboardNotification): Boolean =
            oldItem == newItem
    }
}
