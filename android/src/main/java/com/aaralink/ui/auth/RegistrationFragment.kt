package com.aaralink.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.aaralink.R
import com.aaralink.databinding.FragmentRegistrationBinding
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

    private fun setupToggle() {
        binding.roleToggle.check(R.id.landlordButton)
    }

    private fun setupListeners() {
        binding.registerButton.setOnClickListener {
            val name = binding.nameInput.text?.toString().orEmpty()
            val email = binding.registrationEmailInput.text?.toString().orEmpty()
            val password = binding.registrationPasswordInput.text?.toString().orEmpty()
            val phone = binding.phoneInput.text?.toString().takeIf { it?.isNotBlank() == true }
            val isLandlord = binding.roleToggle.checkedButtonId == R.id.landlordButton
            viewModel.register(name, email, password, isLandlord, phone)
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
                            findNavController().navigate(R.id.action_registration_to_dashboard)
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
