package com.aaralink.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aaralink.R
import com.aaralink.onboarding.OnboardingPreferences
import com.google.android.material.button.MaterialButton

class OnboardingFragment : Fragment() {

    private lateinit var onboardingPreferences: OnboardingPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onboardingPreferences = OnboardingPreferences(requireContext())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_onboarding, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val getStartedButton: MaterialButton = view.findViewById(R.id.buttonGetStarted)
        getStartedButton.setOnClickListener {
            onboardingPreferences.hasCompletedOnboarding = true
          //  findNavController().navigate(R.id.action_onboarding_to_login)
        }
    }
}
