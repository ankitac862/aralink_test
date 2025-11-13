package com.aaralink.ui.dashboard

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemQuickActionBinding
import com.aaralink.shared.dashboard.DashboardIconKey
import com.aaralink.shared.dashboard.DashboardQuickAction

class QuickActionAdapter(
    private val iconResolver: (DashboardIconKey) -> Int,
    private val onActionClicked: (DashboardQuickAction) -> Unit,
) :
import com.aaralink.shared.dashboard.DashboardQuickAction

class QuickActionAdapter(private val onActionClicked: (DashboardQuickAction) -> Unit) :
    ListAdapter<DashboardQuickAction, QuickActionAdapter.ActionViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActionViewHolder {
        val binding = ItemQuickActionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ActionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ActionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ActionViewHolder(private val binding: ItemQuickActionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(action: DashboardQuickAction) {
            binding.actionLabel.text = action.label
            binding.actionIcon.setImageResource(iconResolver(action.icon))
            binding.root.setOnClickListener { onActionClicked(action) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<DashboardQuickAction>() {
        override fun areItemsTheSame(oldItem: DashboardQuickAction, newItem: DashboardQuickAction): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: DashboardQuickAction, newItem: DashboardQuickAction): Boolean =
            oldItem == newItem
    }
}
