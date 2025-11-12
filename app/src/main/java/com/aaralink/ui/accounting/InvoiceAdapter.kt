package com.aaralink.ui.accounting

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemInvoiceBinding
import com.aaralink.domain.model.Invoice
import java.util.Locale

class InvoiceAdapter : ListAdapter<Invoice, InvoiceAdapter.InvoiceViewHolder>(DIFF) {

    var propertyNameProvider: (String) -> String = { it }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InvoiceViewHolder {
        val binding = ItemInvoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return InvoiceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: InvoiceViewHolder, position: Int) {
        holder.bind(getItem(position), propertyNameProvider)
    }

    class InvoiceViewHolder(private val binding: ItemInvoiceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(invoice: Invoice, propertyNameProvider: (String) -> String) {
            binding.textInvoiceVendor.text = "${invoice.vendor} · ${propertyNameProvider(invoice.propertyId)}"
            binding.textInvoiceAmount.text = String.format(Locale.US, "$%.2f", invoice.amount)
            val service = invoice.serviceDate
            val payment = invoice.paymentDate ?: "Pending"
            binding.textInvoiceDates.text = "Service: $service · Paid: $payment"
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Invoice>() {
            override fun areItemsTheSame(oldItem: Invoice, newItem: Invoice): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Invoice, newItem: Invoice): Boolean = oldItem == newItem
        }
    }
}
