package com.aaralink.onboarding

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.aaralink.R
import com.airbnb.lottie.LottieAnimationView

class SplashFragment : Fragment() {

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
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val lottieView = view.findViewById<LottieAnimationView>(R.id.lottieSplash)

        // Just in case autoPlay is disabled in XML
        lottieView.playAnimation()

        // Navigate when animation ends
        lottieView.addAnimatorListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                if (!isAdded) return   // Fragment no longer attached, avoid crash
                navigateNext()
            }
        })
    }

    private fun navigateNext() {
        val navController = findNavController()
        var hasSeenOnboarding = onboardingPreferences.hasCompletedOnboarding
        hasSeenOnboarding = true
        if (hasSeenOnboarding) {
            // Go directly to login if onboarding already done
            navController.navigate(R.id.action_splash_to_login)
        } else {
            // Go to onboarding flow
         //   navController.navigate(R.id.action_splash_to_onboarding)
        }
    }
}
