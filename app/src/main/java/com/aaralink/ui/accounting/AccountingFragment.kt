package com.aaralink.ui.accounting

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentAccountingBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import kotlinx.coroutines.launch

class AccountingFragment : Fragment(R.layout.fragment_accounting) {

    private var _binding: FragmentAccountingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }
    private val invoiceAdapter = InvoiceAdapter()
    private val transactionAdapter = TransactionAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentAccountingBinding.bind(view)

        binding.recyclerInvoices.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = invoiceAdapter
        }
        binding.recyclerTransactions.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = transactionAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.propertyMap.collect { map ->
                        invoiceAdapter.propertyNameProvider = { id -> map[id]?.name ?: "Unknown" }
                    }
                }
                launch {
                    viewModel.tenants.collect { tenants ->
                        val tenantMap = tenants.associateBy { it.id }
                        transactionAdapter.tenantNameProvider = { id -> tenantMap[id]?.name ?: "Unknown" }
                    }
                }
                launch {
                    viewModel.invoices.collect { invoices ->
                        invoiceAdapter.submitList(invoices)
                        binding.textEmptyInvoices.visibility =
                            if (invoices.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
                launch {
                    viewModel.transactions.collect { transactions ->
                        transactionAdapter.submitList(transactions)
                        binding.textEmptyTransactions.visibility =
                            if (transactions.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
