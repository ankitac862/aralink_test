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
import androidx.navigation.navOptions
import com.aaralink.R
import com.aaralink.databinding.FragmentLoginBinding
import com.aaralink.shared.models.UserRole
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AuthViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text?.toString().orEmpty()
            val password = binding.passwordInput.text?.toString().orEmpty()
            viewModel.login(email, password)
        }
        binding.otpButton.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_otp)
        }
        binding.registerText.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registration)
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
                viewModel.storedCredentials.collectLatest { credentials ->
                    if (credentials != null) {
                        binding.emailInput.setText(credentials.email)
                        binding.passwordInput.setText(credentials.password)
                    }
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.isVisible = isLoading
        binding.loginButton.isEnabled = !isLoading
        binding.otpButton.isEnabled = !isLoading
    }

    private fun navigateToDashboard(role: UserRole) {
        val args = bundleOf(ARG_USER_ROLE to role.name)
        val options = navOptions {
            popUpTo(R.id.loginFragment) { inclusive = true }
        }
        findNavController().navigate(R.id.dashboardFragment, args, options)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
