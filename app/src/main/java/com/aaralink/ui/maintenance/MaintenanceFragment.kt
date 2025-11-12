package com.aaralink.ui.maintenance

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentMaintenanceBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import kotlinx.coroutines.launch

class MaintenanceFragment : Fragment(R.layout.fragment_maintenance) {

    private var _binding: FragmentMaintenanceBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }
    private val maintenanceAdapter = MaintenanceAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMaintenanceBinding.bind(view)

        binding.recyclerMaintenance.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = maintenanceAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.propertyMap.collect { map ->
                        maintenanceAdapter.propertyNameProvider = { id -> map[id]?.name ?: "Unknown" }
                    }
                }
                launch {
                    viewModel.maintenance.collect { requests ->
                        maintenanceAdapter.submitList(requests)
                        binding.textEmptyMaintenance.visibility =
                            if (requests.isEmpty()) View.VISIBLE else View.GONE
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
