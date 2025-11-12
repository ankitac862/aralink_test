package com.aaralink.ui.maintenance

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemMaintenanceBinding
import com.aaralink.domain.model.MaintenanceRequest

class MaintenanceAdapter :
    ListAdapter<MaintenanceRequest, MaintenanceAdapter.MaintenanceViewHolder>(DIFF) {

    var propertyNameProvider: (String) -> String = { it }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaintenanceViewHolder {
        val binding = ItemMaintenanceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MaintenanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MaintenanceViewHolder, position: Int) {
        holder.bind(getItem(position), propertyNameProvider)
    }

    class MaintenanceViewHolder(
        private val binding: ItemMaintenanceBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(request: MaintenanceRequest, propertyNameProvider: (String) -> String) {
            binding.textMaintenanceProperty.text =
                "${propertyNameProvider(request.propertyId)} - ${request.unitName}"
            binding.textMaintenanceDescription.text = request.description
            val status = request.status.name.replace(Regex("([a-z])([A-Z])"), "$1 $2")
            binding.textMaintenanceStatus.text = "Status: ${status.replaceFirstChar { it.uppercase() }}"
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<MaintenanceRequest>() {
            override fun areItemsTheSame(oldItem: MaintenanceRequest, newItem: MaintenanceRequest): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: MaintenanceRequest, newItem: MaintenanceRequest): Boolean =
                oldItem == newItem
        }
    }
}
