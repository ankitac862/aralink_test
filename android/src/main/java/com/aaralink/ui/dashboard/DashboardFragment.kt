package com.aaralink.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.children
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.R
import com.aaralink.databinding.FragmentDashboardBinding
import com.aaralink.databinding.ViewDashboardMetricBinding
import com.aaralink.shared.dashboard.DashboardData
import com.aaralink.shared.dashboard.DashboardMetrics
import com.aaralink.shared.dashboard.DashboardUiState
import com.aaralink.shared.models.UserRole
import com.aaralink.ui.auth.ARG_USER_ROLE
import com.aaralink.ui.common.SpacingItemDecoration
import com.google.android.material.snackbar.Snackbar
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardAndroidViewModel by viewModel()

    private val userRole: UserRole by lazy {
        val roleName = arguments?.getString(ARG_USER_ROLE) ?: UserRole.TENANT.name
        runCatching { UserRole.valueOf(roleName) }.getOrElse { UserRole.TENANT }
    }

    private val quickActionAdapter = QuickActionAdapter { action ->
        Snackbar.make(binding.root, "${action.label} tapped", Snackbar.LENGTH_SHORT).show()
    }
    private val notificationAdapter = NotificationAdapter()
    private val recentAdapter = NotificationAdapter()
    private val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecyclerViews()
        setupHeroActions()
        viewModel.load(userRole)
        observeState()
    }

    private fun setupToolbar() {
        binding.dashboardToolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_profile) {
                Snackbar.make(binding.root, getString(R.string.profile_placeholder), Snackbar.LENGTH_SHORT).show()
                true
            } else {
                false
            }
        }
    }

    private fun setupHeroActions() {
        binding.maintenanceButton.setOnClickListener {
            Snackbar.make(binding.root, binding.maintenanceButton.text, Snackbar.LENGTH_SHORT).show()
        }
        binding.payNowButton.setOnClickListener {
            Snackbar.make(binding.root, binding.payNowButton.text, Snackbar.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerViews() {
        val spacing = resources.getDimensionPixelSize(R.dimen.spacing_md)
        val smallSpacing = resources.getDimensionPixelSize(R.dimen.spacing_sm)

        binding.quickActionsRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext(), RecyclerView.HORIZONTAL, false)
            adapter = quickActionAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(SpacingItemDecoration(spacing, RecyclerView.HORIZONTAL, includeEdge = true))
            }
        }
        binding.notificationsRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(SpacingItemDecoration(smallSpacing))
            }
        }
        binding.recentRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentAdapter
            if (itemDecorationCount == 0) {
                addItemDecoration(SpacingItemDecoration(smallSpacing))
            }
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.state.collectLatest { state ->
                    when (state) {
                        is DashboardUiState.Loading -> showLoading(true)
                        is DashboardUiState.Ready -> {
                            showLoading(false)
                            bindDashboard(state.data)
                        }
                        is DashboardUiState.Error -> {
                            showLoading(false)
                            Snackbar.make(binding.root, state.reason, Snackbar.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun bindDashboard(data: DashboardData) {
        binding.greetingText.text = data.greeting
        binding.heroSubtitle.isVisible = !data.heroSubtitle.isNullOrBlank()
        binding.heroSubtitle.text = data.heroSubtitle.orEmpty()
        binding.propertyAddress.text = data.propertyAddress
        binding.rentDue.text = data.rentDue
        binding.maintenanceButton.text = data.maintenanceActionLabel
        binding.payNowButton.isVisible = data.showPayNow
        binding.payNowButton.text = data.payNowLabel ?: getString(R.string.pay_now_placeholder)
        binding.metricsCard.isVisible = data.metrics != null
        binding.metricsTitle.text = data.metricsTitle
        quickActionAdapter.submitList(data.quickActions)
        binding.actionsCard.isVisible = data.quickActions.isNotEmpty()
        binding.quickActionsTitle.text = data.quickActionsTitle
        notificationAdapter.submitList(data.notifications)
        binding.notificationsCard.isVisible = data.notifications.isNotEmpty()
        binding.notificationsTitle.text = data.notificationsTitle
        binding.recentCard.isVisible = data.showRecent && data.recentActivities.isNotEmpty()
        binding.recentTitle.text = data.recentTitle
        recentAdapter.submitList(data.recentActivities)
        bindMetrics(data.metrics)
    }

    private fun bindMetrics(metrics: DashboardMetrics?) {
        if (metrics == null) {
            binding.metricsGrid.children.forEach { child ->
                val metricBinding = ViewDashboardMetricBinding.bind(child)
                metricBinding.metricTitle.text = ""
                metricBinding.metricValue.text = ""
            }
            return
        }
        val values = listOf(
            "Total Properties" to metrics.totalProperties.toString(),
            "Active Leases" to metrics.activeLeases.toString(),
            "Occupancy" to "${metrics.occupancy}%",
            "Rent Collected" to formatCurrency(metrics.rentCollected),
            "Rent Pending" to formatCurrency(metrics.rentPending),
            "Rent Overdue" to formatCurrency(metrics.rentOverdue)
        )
        binding.metricsGrid.children
            .toList()
            .forEachIndexed { index, view ->
                val (title, value) = values[index]
                val metricBinding = ViewDashboardMetricBinding.bind(view)
                metricBinding.metricTitle.text = title
                metricBinding.metricValue.text = value
            }

    }

    private fun showLoading(isLoading: Boolean) {
        binding.dashboardProgress.isVisible = isLoading
        binding.dashboardContent.isVisible = !isLoading
    }

    private fun formatCurrency(value: Double): String = currencyFormatter.format(value)

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
