package com.aaralink.ui.properties

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.R
import com.aaralink.databinding.ItemPropertyBinding
import com.aaralink.domain.model.Property

class PropertyAdapter : ListAdapter<Property, PropertyAdapter.PropertyViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PropertyViewHolder {
        val binding = ItemPropertyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PropertyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PropertyViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class PropertyViewHolder(
        private val binding: ItemPropertyBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(property: Property) {
            binding.textPropertyName.text = property.name
            binding.textPropertyAddress.text = property.address
            val context = binding.root.context
            binding.textPropertyStatus.text = if (property.isActive) {
                context.getString(R.string.status_active)
            } else {
                context.getString(R.string.status_inactive)
            }
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Property>() {
            override fun areItemsTheSame(oldItem: Property, newItem: Property): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Property, newItem: Property): Boolean = oldItem == newItem
        }
    }
}
