package com.aaralink.ui.dashboard

import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.graphics.drawable.DrawableCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentDashboardBinding
import com.aaralink.databinding.ViewDashboardMetricBinding
import com.aaralink.shared.dashboard.DashboardData
import com.aaralink.shared.dashboard.DashboardIconKey
import com.aaralink.shared.dashboard.DashboardUiState
import com.aaralink.shared.dashboard.DashboardTone
import com.aaralink.shared.models.UserRole
import com.aaralink.ui.auth.ARG_USER_ROLE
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
    private var managerFabExpanded = false

    private val userRole: UserRole by lazy {
        val roleName = arguments?.getString(ARG_USER_ROLE) ?: UserRole.TENANT.name
        runCatching { UserRole.valueOf(roleName) }.getOrElse { UserRole.TENANT }
    }

    private val tenantQuickActionAdapter = QuickActionAdapter(::iconFor) { action ->
        Snackbar.make(binding.root, "${action.label} tapped", Snackbar.LENGTH_SHORT).show()
    }
    private val managerQuickActionAdapter = QuickActionAdapter(::iconFor) { action ->
        Snackbar.make(binding.root, "${action.label} tapped", Snackbar.LENGTH_SHORT).show()
    }
    private val notificationAdapter = NotificationAdapter(
        showAmounts = false,
        iconResolver = ::iconFor,
        toneResolver = ::toneColor,
    )
    private val recentAdapter = NotificationAdapter(
        showAmounts = true,
        iconResolver = ::iconFor,
        toneResolver = ::toneColor,
    )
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
        setupManagerFab()
        viewModel.load(userRole)
        observeState()
    }

    private fun setupToolbar() {
        binding.notificationButton.setOnClickListener {
            Snackbar.make(binding.root, getString(R.string.notifications), Snackbar.LENGTH_SHORT).show()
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

    private fun setupManagerFab() {
        binding.managerPrimaryFab.setOnClickListener {
            toggleManagerFab()
        }
        binding.addPropertyFab.setOnClickListener {
            handleManagerAction(getString(R.string.dashboard_add_property))
        }
        binding.addTenantFab.setOnClickListener {
            handleManagerAction(getString(R.string.dashboard_add_tenant))
        }
        binding.logExpenseFab.setOnClickListener {
            handleManagerAction(getString(R.string.dashboard_log_expense))
        }
    }

    private fun setupRecyclerViews() {
        binding.quickActionsRecycler.apply {
            layoutManager = GridLayoutManager(requireContext(), 4)
            adapter = tenantQuickActionAdapter
        }
        binding.notificationsRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = notificationAdapter
        }
        binding.managerQuickActionsRecycler.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = managerQuickActionAdapter
        }
        binding.recentRecycler.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = recentAdapter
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
        val isTenant = userRole == UserRole.TENANT
        binding.tenantContent.isVisible = isTenant
        binding.tenantBottomNav.isVisible = isTenant
        binding.managerContent.isVisible = !isTenant
        binding.managerBottomNav.isVisible = !isTenant
        if (isTenant) {
            collapseManagerFab()
        }
        binding.managerFabGroup.isVisible = !isTenant
        if (!isTenant) {
            binding.managerFabActions.isVisible = managerFabExpanded
        }

        binding.greetingText.text = data.greeting
        binding.heroSubtitle.isVisible = !data.heroSubtitle.isNullOrBlank()
        binding.heroSubtitle.text = data.heroSubtitle.orEmpty()
        binding.notificationBadge.isVisible = data.notifications.isNotEmpty() && isTenant

        if (isTenant) {
            bindTenantContent(data)
        } else {
            bindManagerContent(data)
        }
    }

    private fun bindTenantContent(data: DashboardData) {
        binding.propertyAddress.text = data.propertyAddress
        binding.propertySecondary.isVisible = !data.propertySecondary.isNullOrBlank()
        binding.propertySecondary.text = data.propertySecondary.orEmpty()
        binding.rentDue.text = data.rentStatus
        binding.rentDetail.text = data.rentDetail
        tintIndicator(binding.rentStatusIndicator.background, toneColor(data.rentTone))
        binding.maintenanceButton.text = data.maintenanceActionLabel
        binding.payNowButton.isVisible = data.showPayNow
        binding.payNowButton.text = data.payNowLabel ?: getString(R.string.pay_now_placeholder)
        val hasQuickActions = data.quickActions.isNotEmpty()
        binding.quickActionsTitle.text = data.quickActionsTitle
        binding.quickActionsTitle.isVisible = hasQuickActions
        binding.quickActionsRecycler.isVisible = hasQuickActions
        tenantQuickActionAdapter.submitList(data.quickActions)
        binding.notificationsTitle.text = data.notificationsTitle
        binding.notificationsTitle.isVisible = data.notifications.isNotEmpty()
        binding.notificationsRecycler.isVisible = data.notifications.isNotEmpty()
        notificationAdapter.submitList(data.notifications)
    }

    private fun bindManagerContent(data: DashboardData) {
        val managerActions = data.quickActions
        binding.managerQuickActionsTitle.text = data.quickActionsTitle
        binding.managerQuickActionsTitle.isVisible = managerActions.isNotEmpty()
        binding.managerQuickActionsRecycler.isVisible = managerActions.isNotEmpty()
        managerQuickActionAdapter.submitList(managerActions)
        binding.rentCollectionTitle.text = data.rentCollectionTitle
        binding.rentCollectionAmount.text = data.rentStatus
        binding.rentCollectionSubtitle.text = data.rentDetail
        binding.rentCollectionCard.isVisible = data.rentDistribution != null
        bindRentLegend(data.rentDistribution)
        binding.summaryGrid.isVisible = data.summaryMetrics.isNotEmpty()
        bindSummaryMetrics(data.summaryMetrics)
        binding.recentTitle.text = data.recentTitle
        binding.recentRecycler.isVisible = data.showRecent && data.recentActivities.isNotEmpty()
        recentAdapter.submitList(data.recentActivities)
    }

    private fun toggleManagerFab() {
        managerFabExpanded = !managerFabExpanded
        binding.managerFabActions.isVisible = managerFabExpanded
        binding.managerPrimaryFab.animate()
            .rotation(if (managerFabExpanded) 45f else 0f)
            .setDuration(180L)
            .start()
    }

    private fun collapseManagerFab() {
        managerFabExpanded = false
        binding.managerFabActions.isVisible = false
        binding.managerPrimaryFab.animate().rotation(0f).setDuration(180L).start()
        binding.managerPrimaryFab.rotation = 0f
    }

    private fun handleManagerAction(label: String) {
        Snackbar.make(binding.root, label, Snackbar.LENGTH_SHORT).show()
        collapseManagerFab()
    }

    private fun showLoading(isLoading: Boolean) {
        binding.dashboardProgress.isVisible = isLoading
        binding.dashboardContent.isVisible = !isLoading
    }

    private fun formatCurrency(value: Double): String = currencyFormatter.format(value)

    private fun bindSummaryMetrics(metrics: List<com.aaralink.shared.dashboard.DashboardSummaryMetric>) {
        val grid = binding.summaryGrid
        metrics.forEachIndexed { index, metric ->
            if (index < grid.childCount) {
                val metricBinding = ViewDashboardMetricBinding.bind(grid.getChildAt(index))
                metricBinding.metricTitle.text = metric.label
                metricBinding.metricValue.text = metric.value
            }
        }
    }

    private fun bindRentLegend(distribution: com.aaralink.shared.dashboard.DashboardRentDistribution?) {
        val legendContainer = binding.rentLegend
        legendContainer.removeAllViews()
        distribution ?: return
        val entries = listOf(
            Triple(getString(R.string.rent_collected_label), distribution.collected, DashboardTone.SUCCESS),
            Triple(getString(R.string.rent_pending_label), distribution.pending, DashboardTone.WARNING),
            Triple(getString(R.string.rent_overdue_label), distribution.overdue, DashboardTone.DANGER),
        )
        entries.forEach { (label, amount, tone) ->
            val row = layoutInflater.inflate(R.layout.view_rent_legend_item, legendContainer, false)
            val indicator = row.findViewById<View>(R.id.legendIndicator)
            val title = row.findViewById<TextView>(R.id.legendLabel)
            val value = row.findViewById<TextView>(R.id.legendValue)
            tintIndicator(indicator.background, toneColor(tone))
            title.text = label
            value.text = formatCurrency(amount)
            legendContainer.addView(row)
        }
    }

    private fun tintIndicator(drawable: Drawable?, color: Int) {
        drawable ?: return
        DrawableCompat.setTint(DrawableCompat.wrap(drawable), color)
    }

    private fun iconFor(icon: DashboardIconKey): Int = when (icon) {
        DashboardIconKey.DOCUMENT -> R.drawable.ic_icon_document
        DashboardIconKey.SUPPORT -> R.drawable.ic_icon_headset
        DashboardIconKey.FOLDER -> R.drawable.ic_icon_folder
        DashboardIconKey.RULES -> R.drawable.ic_icon_gavel
        DashboardIconKey.PROPERTY -> R.drawable.ic_icon_property
        DashboardIconKey.GROUP -> R.drawable.ic_icon_group
        DashboardIconKey.MAINTENANCE -> R.drawable.ic_icon_tools
        DashboardIconKey.ACCOUNTING -> R.drawable.ic_icon_receipt
        DashboardIconKey.APPLICANTS -> R.drawable.ic_icon_person_add
        DashboardIconKey.LEASES -> R.drawable.ic_icon_assignment
        DashboardIconKey.POOL -> R.drawable.ic_icon_pool
        DashboardIconKey.BUG -> R.drawable.ic_icon_bug
        DashboardIconKey.PAYMENT -> R.drawable.ic_icon_payment
        DashboardIconKey.EXPENSE -> R.drawable.ic_icon_expense
    }

    private fun toneColor(tone: DashboardTone): Int = when (tone) {
        DashboardTone.PRIMARY -> requireContext().getColor(R.color.aaralink_blue)
        DashboardTone.SUCCESS -> requireContext().getColor(R.color.aaralink_success)
        DashboardTone.WARNING -> requireContext().getColor(R.color.aaralink_warning)
        DashboardTone.DANGER -> requireContext().getColor(R.color.aaralink_danger)
        DashboardTone.MUTED -> requireContext().getColor(R.color.aaralink_text_secondary)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        managerFabExpanded = false
        _binding = null
    }
}
