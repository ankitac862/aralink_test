package com.aaralink.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemNotificationBinding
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
