package com.aaralink.ui.tenants

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemTenantBinding
import com.aaralink.domain.model.Tenant

class TenantAdapter : ListAdapter<Tenant, TenantAdapter.TenantViewHolder>(DIFF) {

    var propertyNameProvider: (String) -> String = { it }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TenantViewHolder {
        val binding = ItemTenantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TenantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TenantViewHolder, position: Int) {
        holder.bind(getItem(position), propertyNameProvider)
    }

    class TenantViewHolder(
        private val binding: ItemTenantBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(tenant: Tenant, propertyNameProvider: (String) -> String) {
            binding.textTenantName.text = tenant.name
            binding.textTenantContact.text = "${tenant.email} · ${tenant.phone}"
            binding.textTenantProperty.text = "Property: ${propertyNameProvider(tenant.propertyId)}"
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Tenant>() {
            override fun areItemsTheSame(oldItem: Tenant, newItem: Tenant): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Tenant, newItem: Tenant): Boolean = oldItem == newItem
        }
    }
}
