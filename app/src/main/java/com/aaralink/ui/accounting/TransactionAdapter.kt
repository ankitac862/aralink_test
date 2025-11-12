package com.aaralink.ui.accounting

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemTransactionBinding
import com.aaralink.domain.model.RentTransaction
import java.util.Locale

class TransactionAdapter :
    ListAdapter<RentTransaction, TransactionAdapter.TransactionViewHolder>(DIFF) {

    var tenantNameProvider: (String) -> String = { it }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position), tenantNameProvider)
    }

    class TransactionViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(transaction: RentTransaction, tenantNameProvider: (String) -> String) {
            binding.textTransactionTenant.text = tenantNameProvider(transaction.tenantId)
            binding.textTransactionAmount.text = String.format(Locale.US, "$%.2f", transaction.amount)
            val type = if (transaction.isRent) "Rent" else "Expense"
            binding.textTransactionDetails.text = "$type • ${transaction.paymentDate}"
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<RentTransaction>() {
            override fun areItemsTheSame(oldItem: RentTransaction, newItem: RentTransaction): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: RentTransaction, newItem: RentTransaction): Boolean =
                oldItem == newItem
        }
    }
}
