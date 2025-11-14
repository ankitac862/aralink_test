package com.aaralink.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.R
import com.aaralink.databinding.ItemRecentActivityBinding
import com.aaralink.shared.dashboard.DashboardNotification

class RecentActivityAdapter :
    ListAdapter<DashboardNotification, RecentActivityAdapter.ActivityViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val binding = ItemRecentActivityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ActivityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ActivityViewHolder(private val binding: ItemRecentActivityBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(activity: DashboardNotification) {
            binding.activityTitle.text = activity.title
            binding.activityDate.text = activity.date
            binding.activityAmount.text = activity.message

            val context = binding.root.context
            val colorRes = when {
                activity.message.trim().startsWith("-") -> R.color.aaralink_negative
                activity.message.trim().startsWith("+") -> R.color.aaralink_positive
                else -> R.color.aaralink_text_secondary
            }
            binding.activityAmount.setTextColor(ContextCompat.getColor(context, colorRes))
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<DashboardNotification>() {
        override fun areItemsTheSame(
            oldItem: DashboardNotification,
            newItem: DashboardNotification
        ): Boolean = oldItem.id == newItem.id

        override fun areContentsTheSame(
            oldItem: DashboardNotification,
            newItem: DashboardNotification
        ): Boolean = oldItem == newItem
    }
}
