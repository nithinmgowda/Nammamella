package com.example.nammamela.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.nammamela.R
import com.example.nammamela.data.repository.AppRepository
import com.example.nammamela.databinding.FragmentHomeBinding
import com.example.nammamela.ui.auth.PinDialogFragment
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: AppRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = AppRepository.getInstance(requireContext())

        lifecycleScope.launch { repository.seedIfNeeded() }
        binding.toolbar.inflateMenu(R.menu.menu_home_toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == R.id.action_settings) {
                showPinDialog()
                true
            } else false
        }

        repository.getActiveShow().observe(viewLifecycleOwner) { show ->
            if (show == null) {
                binding.emptyState.visibility = View.VISIBLE
                binding.contentGroup.visibility = View.GONE
                return@observe
            }

            binding.emptyState.visibility = View.GONE
            binding.contentGroup.visibility = View.VISIBLE
            binding.tvTitle.text = show.title
            binding.tvMeta.text = "${show.genre} • ${show.duration} • ${show.startTime}"
            binding.tvDescription.text = show.description
            if (show.posterUri.isNotBlank()) {
                Glide.with(this).load(show.posterUri).centerCrop().into(binding.ivPoster)
            } else {
                binding.ivPoster.setImageResource(R.drawable.ic_launcher_foreground)
            }
        }
    }

    private fun showPinDialog() {
        PinDialogFragment().apply {
            onPinVerified = {
                findNavController().navigate(R.id.action_homeFragment_to_managerDashboardFragment)
            }
        }.show(parentFragmentManager, PinDialogFragment.TAG)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
