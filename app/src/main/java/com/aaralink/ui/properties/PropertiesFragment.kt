package com.aaralink.ui.properties

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentPropertiesBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import kotlinx.coroutines.launch

class PropertiesFragment : Fragment(R.layout.fragment_properties) {

    private var _binding: FragmentPropertiesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }
    private val propertyAdapter = PropertyAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentPropertiesBinding.bind(view)

        binding.recyclerProperties.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = propertyAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.properties.collect { properties ->
                    propertyAdapter.submitList(properties)
                    binding.textEmptyProperties.visibility =
                        if (properties.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
