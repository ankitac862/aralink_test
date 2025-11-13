package com.aaralink.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.NavOptions
import androidx.navigation.navOptions
import com.aaralink.R
import com.aaralink.databinding.FragmentRegistrationBinding
import com.aaralink.shared.models.UserRole
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class RegistrationFragment : Fragment() {

    private var _binding: FragmentRegistrationBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by sharedViewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegistrationBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToggle()
        setupListeners()
        observeState()
    }

    private val roleButtonMap: Map<Int, UserRole> by lazy {
        mapOf(
            R.id.tenantButton to UserRole.TENANT,
            R.id.propertyManagerButton to UserRole.PROPERTY_MANAGER,
            R.id.landlordButton to UserRole.LANDLORD,
        )
    }

    private fun setupToggle() {
        roleButtonMap.entries.firstOrNull { it.value == viewModel.selectedRole.value }?.key?.let { id ->
            if (binding.roleToggle.checkedButtonId != id) {
                binding.roleToggle.check(id)
            }
        }
        binding.roleToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                roleButtonMap[checkedId]?.let(viewModel::selectRole)
            }
        }
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text?.toString().orEmpty()
            val email = binding.registrationEmailInput.text?.toString().orEmpty()
            val password = binding.registrationPasswordInput.text?.toString().orEmpty()
            val phone = binding.phoneInput.text?.toString().takeIf { it?.isNotBlank() == true }
            viewModel.register(name, email, password, phone)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->
                    when (state) {
                        AuthUiState.Idle -> showLoading(false)
                        AuthUiState.Loading -> showLoading(true)
                        is AuthUiState.Success -> {
                            showLoading(false)
                            navigateToDashboard(state.session.profile.role)
                            viewModel.clearState()
                        }
                        is AuthUiState.Error -> {
                            showLoading(false)
                            Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                            viewModel.clearState()
                        }
                    }
                }
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.selectedRole.collectLatest { role ->
                    val desiredId = roleButtonMap.entries.firstOrNull { it.value == role }?.key
                    if (desiredId != null && binding.roleToggle.checkedButtonId != desiredId) {
                        binding.roleToggle.check(desiredId)
                    }
                }
            }
        }
    }

    private fun navigateToDashboard(role: UserRole) {
        val destination = R.id.dashboardFragment
        val args = bundleOf(ARG_USER_ROLE to role.name)
        val options: NavOptions = navOptions {
            popUpTo(R.id.loginFragment) { inclusive = true }
        }
        findNavController().navigate(destination, args, options)
    }

    private fun showLoading(isLoading: Boolean) {
        binding.registrationProgress.isVisible = isLoading
        binding.registerButton.isEnabled = !isLoading
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
