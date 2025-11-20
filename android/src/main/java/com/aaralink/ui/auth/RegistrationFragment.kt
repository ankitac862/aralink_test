package com.aaralink.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.aaralink.R
import com.aaralink.databinding.FragmentRegistrationBinding
import com.aaralink.shared.models.UserRole
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class RegistrationFragment : Fragment() {

    private var _binding: FragmentRegistrationBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModel()

    private var selectedRole = UserRole.TENANT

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

        setupTabs()
        setupRoleSelector()
        setupListeners()
        observeState()
    }

    private fun setupTabs() {
        binding.tabLogin.setOnClickListener {
            findNavController().navigate(R.id.action_registration_to_login)
        }
    }

    private fun setupRoleSelector() {
        binding.roleToggle.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (!isChecked) return@addOnButtonCheckedListener

            selectedRole = when (checkedId) {
                binding.landlordButton.id -> UserRole.LANDLORD
                binding.managerButton.id -> UserRole.PROPERTY_MANAGER
                else -> UserRole.TENANT
            }
        }
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text.toString()
            val email = binding.emailInput.text.toString()
            val password = binding.passwordInput.text.toString()



            viewModel.register(name, email, password, selectedRole)
        }

        binding.googleButton.setOnClickListener {
            viewModel.registerWithGoogle(selectedRole)
        }

        binding.appleButton.setOnClickListener {
            viewModel.registerWithApple(selectedRole)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->

                    binding.registerButton.isEnabled = !state.isLoading
                    binding.googleButton.isEnabled = !state.isLoading
                    binding.appleButton.isEnabled = !state.isLoading

                    if (state.session != null) {
                        val args = bundleOf("role" to selectedRole.name)
                        findNavController().navigate(R.id.dashboardFragment, args)
                        viewModel.clearState()
                    }

                    state.errorMessage?.let {
                        Snackbar.make(binding.root, it, Snackbar.LENGTH_LONG).show()
                        viewModel.clearState()
                    }
                }
            }
        }
    }
}
