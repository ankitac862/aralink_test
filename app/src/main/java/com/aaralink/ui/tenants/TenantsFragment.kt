package com.aaralink.ui.tenants

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentTenantsBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import kotlinx.coroutines.launch

class TenantsFragment : Fragment(R.layout.fragment_tenants) {

    private var _binding: FragmentTenantsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }
    private val tenantAdapter = TenantAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentTenantsBinding.bind(view)

        binding.recyclerTenants.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = tenantAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.propertyMap.collect { map ->
                        tenantAdapter.propertyNameProvider = { id -> map[id]?.name ?: "Unknown" }
                    }
                }
                launch {
                    viewModel.tenants.collect { tenants ->
                        tenantAdapter.submitList(tenants)
                        binding.textEmptyTenants.visibility =
                            if (tenants.isEmpty()) View.VISIBLE else View.GONE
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
