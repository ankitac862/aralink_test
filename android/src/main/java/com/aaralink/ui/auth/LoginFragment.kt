package com.aaralink.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.aaralink.R
import com.aaralink.databinding.FragmentLoginBinding
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModel()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupTabs()
        setupListeners()
        observeState()
    }

    private fun setupTabs() {
        binding.tabSignUp.setOnClickListener {
            findNavController().navigate(R.id.action_login_to_registration)
        }
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            val email = binding.emailInput.text.toString()
            val password = binding.passwordInput.text.toString()
            viewModel.login(email, password)
        }

        binding.googleButton.setOnClickListener {
            viewModel.loginWithGoogle()
        }

        binding.appleButton.setOnClickListener {
            viewModel.loginWithApple()
        }

        binding.forgotPassword.setOnClickListener {
           // findNavController().navigate(R.id.action_login_to_forgotPassword)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                viewModel.uiState.collectLatest { state ->

                    binding.loginButton.isEnabled = !state.isLoading
                    binding.googleButton.isEnabled = !state.isLoading
                    binding.appleButton.isEnabled = !state.isLoading

                    if (state.session != null) {
                        findNavController().navigate(R.id.dashboardFragment)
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
