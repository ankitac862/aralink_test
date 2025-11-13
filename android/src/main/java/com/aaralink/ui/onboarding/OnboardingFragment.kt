package com.aaralink.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.aaralink.R
import com.aaralink.databinding.FragmentOnboardingBinding
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.viewModel

class OnboardingFragment : Fragment() {

    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    private val viewModel: OnboardingViewModel by viewModel()
    private var pageCallback: ViewPager2.OnPageChangeCallback? = null
    private var tabMediator: TabLayoutMediator? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentOnboardingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observePages()
    }

    private fun observePages() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.pages.collectLatest { pages ->
                val adapter = OnboardingAdapter(pages)
                binding.onboardingPager.adapter = adapter
                tabMediator?.detach()
                tabMediator = TabLayoutMediator(binding.onboardingIndicators, binding.onboardingPager) { _, _ -> }
                tabMediator?.attach()
                updateButton(0, pages.lastIndex)
                pageCallback?.let { binding.onboardingPager.unregisterOnPageChangeCallback(it) }
                pageCallback = object : ViewPager2.OnPageChangeCallback() {
                    override fun onPageSelected(position: Int) {
                        updateButton(position, pages.lastIndex)
                    }
                }
                binding.onboardingPager.registerOnPageChangeCallback(pageCallback!!)
                binding.primaryButton.setOnClickListener {
                    val current = binding.onboardingPager.currentItem
                    if (current == pages.lastIndex) {
                        viewModel.markCompleted()
                        findNavController().navigate(R.id.action_onboardingFragment_to_loginFragment)
                    } else {
                        binding.onboardingPager.setCurrentItem(current + 1, true)
                    }
                }
                binding.skipButton.setOnClickListener {
                    viewModel.markCompleted()
                    findNavController().navigate(R.id.action_onboardingFragment_to_loginFragment)
                }
            }
        }
    }

    private fun updateButton(position: Int, lastIndex: Int) {
        binding.primaryButton.text = if (position == lastIndex) {
            getString(R.string.onboarding_get_started)
        } else {
            getString(R.string.onboarding_next)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        pageCallback?.let { binding.onboardingPager.unregisterOnPageChangeCallback(it) }
        pageCallback = null
        tabMediator?.detach()
        tabMediator = null
        _binding = null
    }
}
