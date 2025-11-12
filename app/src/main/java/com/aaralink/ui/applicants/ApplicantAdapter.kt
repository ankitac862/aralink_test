package com.aaralink.ui.applicants

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.aaralink.databinding.ItemApplicantBinding
import com.aaralink.domain.model.Applicant

class ApplicantAdapter : ListAdapter<Applicant, ApplicantAdapter.ApplicantViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApplicantViewHolder {
        val binding = ItemApplicantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ApplicantViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ApplicantViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ApplicantViewHolder(
        private val binding: ItemApplicantBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(applicant: Applicant) {
            binding.textApplicantName.text = applicant.name
            binding.textApplicantContact.text = "${applicant.email} · ${applicant.phone}"
            val status = applicant.status.name.replace(Regex("([a-z])([A-Z])"), "$1 $2")
            binding.textApplicantStatus.text = "Status: ${status.replaceFirstChar { it.uppercase() }}"
        }
    }

    private companion object {
        val DIFF = object : DiffUtil.ItemCallback<Applicant>() {
            override fun areItemsTheSame(oldItem: Applicant, newItem: Applicant): Boolean = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Applicant, newItem: Applicant): Boolean = oldItem == newItem
        }
    }
}
