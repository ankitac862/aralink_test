package com.aaralink.ui.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment


class DashboardFragment : Fragment() {
//
//    private val args by navArgs<DashboardFragmentArgs>()
//
//    private var landlordBinding: FragmentDashboardLandlordBinding? = null
//    private var tenantBinding: FragmentDashboardTenantBinding? = null
//
//    override fun onCreateView(
//        inflater: LayoutInflater,
//        container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View {
//
//        return when (args.userRole) {
//            UserRole.LANDLORD.name,
//            UserRole.PROPERTY_MANAGER.name -> {
//                val binding = FragmentDashboardLandlordBinding.inflate(inflater, container, false)
//                landlordBinding = binding
//                binding.root
//            }
//            else -> {
//                val binding = FragmentDashboardTenantBinding.inflate(inflater, container, false)
//                tenantBinding = binding
//                binding.root
//            }
//        }
//    }
//
//    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
//        super.onViewCreated(view, savedInstanceState)
//
//        when (args.userRole) {
//
//            UserRole.LANDLORD.name,
//            UserRole.PROPERTY_MANAGER.name -> {
//                setupLandlordDashboard()
//            }
//
//            UserRole.TENANT.name -> {
//                setupTenantDashboard()
//            }
//        }
//    }
//
//    private fun setupLandlordDashboard() {
//        val binding = landlordBinding ?: return
//
//        // TODO connect to KMP DashboardViewModel
//        binding.textGreeting.text = "Hello, Alex"
//        binding.metricPropertiesValue.text = "12"
//        binding.metricLeasesValue.text = "10"
//        binding.metricOccupancyValue.text = "83%"
//    }
//
//    private fun setupTenantDashboard() {
//        val binding = tenantBinding ?: return
//
//        binding.tenantGreeting.text = "Hello, John"
//        binding.propertyAddress.text = "123 Main Street, Apt 4B"
//        binding.rentStatusText.text = "Rent is Due Soon"
//        binding.dueAmount.text = "$1,200.00 due on July 1st"
//    }
//
//    override fun onDestroyView() {
//        super.onDestroyView()
//        landlordBinding = null
//        tenantBinding = null
//    }
}
