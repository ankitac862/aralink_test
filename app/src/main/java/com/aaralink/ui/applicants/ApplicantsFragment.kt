package com.aaralink.ui.applicants

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.aaralink.R
import com.aaralink.databinding.FragmentApplicantsBinding
import com.aaralink.presentation.AaralinkViewModel
import com.aaralink.presentation.AaralinkViewModelFactory
import kotlinx.coroutines.launch

class ApplicantsFragment : Fragment(R.layout.fragment_applicants) {

    private var _binding: FragmentApplicantsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AaralinkViewModel by activityViewModels { AaralinkViewModelFactory() }
    private val applicantAdapter = ApplicantAdapter()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentApplicantsBinding.bind(view)

        binding.recyclerApplicants.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = applicantAdapter
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.applicants.collect { applicants ->
                    applicantAdapter.submitList(applicants)
                    binding.textEmptyApplicants.visibility =
                        if (applicants.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
