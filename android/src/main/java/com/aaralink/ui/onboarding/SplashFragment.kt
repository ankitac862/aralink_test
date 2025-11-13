package com.aaralink.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.aaralink.databinding.FragmentSplashBinding
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SplashViewModel by viewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeDestination()
    }

    private fun observeDestination() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.destination.collectLatest { destination ->
                when (destination) {
                    SplashDestination.Login -> {
                        viewModel.consumeDestination()
                        findNavController().navigate(
                            com.aaralink.R.id.action_splashFragment_to_loginFragment,
                        )
                    }
                    SplashDestination.Onboarding -> {
                        viewModel.consumeDestination()
                        findNavController().navigate(
                            com.aaralink.R.id.action_splashFragment_to_onboardingFragment,
                        )
                    }
                    null -> Unit
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
