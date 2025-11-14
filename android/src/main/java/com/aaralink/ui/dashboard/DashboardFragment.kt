package com.aaralink.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentDashboardBinding
import com.aaralink.shared.dashboard.DashboardData
import com.aaralink.shared.dashboard.DashboardUiState
import com.aaralink.shared.models.UserRole
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class DashboardFragment : Fragment() {

    private val args by navArgs<DashboardFragmentArgs>()

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DashboardAndroidViewModel by viewModel()

    private lateinit var tenantQuickActionsAdapter: QuickActionAdapter
    private lateinit var tenantAnnouncementAdapter: NotificationAdapter
    private lateinit var landlordQuickActionsAdapter: QuickActionAdapter
    private lateinit var landlordNotificationAdapter: NotificationAdapter
    private lateinit var recentActivityAdapter: RecentActivityAdapter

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

        val role = runCatching { UserRole.valueOf(args.userRole) }.getOrElse { UserRole.TENANT }
        configureForRole(role)
        observeState(role)
    }

    private fun setupToolbar() {
        binding.dashboardToolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_profile -> {
                    Snackbar.make(binding.root, R.string.dashboard_profile_coming_soon, Snackbar.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupRecyclerViews() {
        tenantQuickActionsAdapter = QuickActionAdapter { action ->
            Toast.makeText(requireContext(), action.label, Toast.LENGTH_SHORT).show()
        }
        tenantAnnouncementAdapter = NotificationAdapter()
        landlordQuickActionsAdapter = QuickActionAdapter { action ->
            Toast.makeText(requireContext(), action.label, Toast.LENGTH_SHORT).show()
        }
        landlordNotificationAdapter = NotificationAdapter()
        recentActivityAdapter = RecentActivityAdapter()

        binding.tenantSection.tenantQuickActions.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = tenantQuickActionsAdapter
            setHasFixedSize(true)
        }
        binding.tenantSection.tenantAnnouncements.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = tenantAnnouncementAdapter
            isNestedScrollingEnabled = false
        }

        binding.landlordSection.landlordQuickActions.apply {
            layoutManager = GridLayoutManager(context, 3)
            adapter = landlordQuickActionsAdapter
            setHasFixedSize(true)
        }
        binding.landlordSection.landlordNotifications.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = landlordNotificationAdapter
            isNestedScrollingEnabled = false
        }
        binding.landlordSection.recentActivity.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recentActivityAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun configureForRole(role: UserRole) {
        binding.dashboardBottomNav.menu.clear()
        val menuRes = if (role == UserRole.TENANT) {
            binding.tenantSection.root.isVisible = true
            binding.landlordSection.root.isVisible = false
            R.menu.menu_bottom_tenant
        } else {
            binding.tenantSection.root.isVisible = false
            binding.landlordSection.root.isVisible = true
            R.menu.menu_bottom_landlord
        }
        binding.dashboardBottomNav.inflateMenu(menuRes)
        binding.dashboardBottomNav.selectedItemId = R.id.nav_dashboard
        binding.dashboardBottomNav.setOnItemSelectedListener { item ->
            Snackbar.make(binding.root, item.title, Snackbar.LENGTH_SHORT).show()
            true
        }
    }

    private fun observeState(role: UserRole) {
        viewModel.load(role, force = true)
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.state.collectLatest { state ->
                    when (state) {
                        DashboardUiState.Loading -> showLoading()
                        is DashboardUiState.Ready -> {
                            showContent()
                            renderDashboard(state.data, role)
                        }
                        is DashboardUiState.Error -> showError(state.reason)
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.dashboardProgress.isVisible = true
        binding.dashboardScroll.isVisible = false
        binding.dashboardError.isVisible = false
    }

    private fun showContent() {
        binding.dashboardProgress.isVisible = false
        binding.dashboardScroll.isVisible = true
        binding.dashboardError.isVisible = false
    }

    private fun showError(message: String) {
        binding.dashboardProgress.isVisible = false
        binding.dashboardScroll.isVisible = false
        binding.dashboardError.isVisible = true
        binding.dashboardError.text = message
    }

    private fun renderDashboard(data: DashboardData, role: UserRole) {
        binding.dashboardToolbar.title = data.greeting
        binding.dashboardToolbar.subtitle = data.heroSubtitle

        when (role) {
            UserRole.TENANT -> renderTenantDashboard(data)
            UserRole.LANDLORD, UserRole.PROPERTY_MANAGER -> renderLandlordDashboard(data)
        }
    }

    private fun renderTenantDashboard(data: DashboardData) = with(binding.tenantSection) {
        tenantGreeting.text = data.greeting
        tenantHeroSubtitle.isVisible = !data.heroSubtitle.isNullOrBlank()
        tenantHeroSubtitle.text = data.heroSubtitle
        propertyAddress.text = data.propertyAddress
        rentStatusText.text = data.rentDue
        dueAmount.isVisible = !data.rentDueDetail.isNullOrBlank()
        dueAmount.text = data.rentDueDetail

        maintenanceButton.text = data.maintenanceActionLabel
        payNowButton.isVisible = data.showPayNow
        payNowButton.text = data.payNowLabel

        quickActionsTitle.text = data.quickActionsTitle
        announcementsTitle.text = data.notificationsTitle

        tenantQuickActionsAdapter.submitList(data.quickActions)
        tenantAnnouncementAdapter.submitList(data.notifications)
    }

    private fun renderLandlordDashboard(data: DashboardData) = with(binding.landlordSection) {
        landlordGreeting.text = data.greeting

        binding.dashboardToolbar.subtitle = data.propertyAddress

        metricsTitle.text = data.metricsTitle.ifBlank { getString(R.string.dashboard_metrics_title) }
        rentCollectionTitle.text = getString(R.string.dashboard_rent_collection_title)
        landlordQuickActionsTitle.text = data.quickActionsTitle
        landlordNotificationsTitle.text = data.notificationsTitle
        recentActivityTitle.text = data.recentTitle

        val metrics = data.metrics
        val hasMetrics = metrics != null
        metricsTitle.isVisible = hasMetrics
        metricRow.isVisible = hasMetrics
        rentCollectionCard.isVisible = hasMetrics

        if (metrics != null) {
            metricProperties.metricValue.text = metrics.totalProperties.toString()
            metricProperties.metricLabel.text = getString(R.string.dashboard_metric_properties)
            metricLeases.metricValue.text = metrics.activeLeases.toString()
            metricLeases.metricLabel.text = getString(R.string.dashboard_metric_leases)
            metricOccupancy.metricValue.text = getString(R.string.dashboard_metric_percent, metrics.occupancy)
            metricOccupancy.metricLabel.text = getString(R.string.dashboard_metric_occupancy)

            val rentSummaryParts = data.rentDue.split(" ", limit = 2)
            rentCollectedAmount.text = rentSummaryParts.getOrNull(0) ?: data.rentDue
            val rentLabel = rentSummaryParts.getOrNull(1)
            rentCollectedLabel.isVisible = !rentLabel.isNullOrBlank()
            rentCollectedLabel.text = rentLabel ?: getString(R.string.dashboard_rent_collection_label)

            rentDonut.setMetrics(
                collected = metrics.rentCollected,
                pending = metrics.rentPending,
                overdue = metrics.rentOverdue
            )

            bindRentSegment(segmentPaid, R.color.aaralink_blue, R.string.dashboard_segment_paid,
                metrics.rentCollected, metrics)
            bindRentSegment(segmentPending, R.color.aaralink_warning, R.string.dashboard_segment_pending,
                metrics.rentPending, metrics)
            bindRentSegment(segmentOverdue, R.color.aaralink_negative, R.string.dashboard_segment_overdue,
                metrics.rentOverdue, metrics)
        }

        landlordQuickActionsAdapter.submitList(data.quickActions)
        landlordNotificationAdapter.submitList(data.notifications)
        recentActivityAdapter.submitList(data.recentActivities.takeIf { data.showRecent } ?: emptyList())
        recentActivityCard.isVisible = data.showRecent && data.recentActivities.isNotEmpty()
    }

    private fun bindRentSegment(
        segmentBinding: com.aaralink.databinding.ViewRentSegmentBinding,
        colorRes: Int,
        labelRes: Int,
        value: Double,
        metrics: com.aaralink.shared.dashboard.DashboardMetrics
    ) {
        val context = segmentBinding.root.context
        val total = metrics.rentCollected + metrics.rentPending + metrics.rentOverdue
        val percent = if (total > 0) (value / total) * 100 else 0.0
        segmentBinding.segmentLabel.text = getString(labelRes)
        segmentBinding.segmentAmount.text = getString(
            R.string.dashboard_rent_segment_value,
            value,
            percent
        )
        segmentBinding.segmentDot.background?.let { drawable ->
            DrawableCompat.setTint(DrawableCompat.wrap(drawable), ContextCompat.getColor(context, colorRes))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
