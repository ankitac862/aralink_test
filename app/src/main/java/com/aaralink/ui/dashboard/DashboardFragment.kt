package com.aaralink.ui.dashboard

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.aaralink.R
import com.aaralink.databinding.FragmentDashboardBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.launch

class DashboardFragment : Fragment(R.layout.fragment_dashboard) {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentDashboardBinding.bind(view)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.CANADA)
                viewModel.dashboardState.collect { state ->
                    binding.textPropertyCount.text =
                        getString(R.string.dashboard_properties, state.propertyCount)
                    binding.textTenantCount.text =
                        getString(R.string.dashboard_tenants, state.tenantCount)
                    binding.textMaintenance.text =
                        getString(R.string.dashboard_maintenance, state.openMaintenance)
                    binding.textApplicants.text =
                        getString(R.string.dashboard_applicants, state.applicantsPending)
                    binding.textOutstanding.text =
                        getString(
                            R.string.dashboard_outstanding,
                            currencyFormatter.format(state.rentOutstanding)
                        )
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
