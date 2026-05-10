package com.example.nammamela.ui.manager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.nammamela.R
import com.example.nammamela.data.repository.AppRepository
import com.example.nammamela.databinding.DialogAddShowBinding
import com.example.nammamela.databinding.FragmentManagerDashboardBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ManagerDashboardFragment : Fragment() {

    private var _binding: FragmentManagerDashboardBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: AppRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentManagerDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = AppRepository.getInstance(requireContext())

        setupToolbarMenu()
        setupButtonListeners()
    }

    private fun setupToolbarMenu() {
        binding.toolbar.inflateMenu(R.menu.menu_dashboard)
        binding.toolbar.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_logout -> {
                    performLogout()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupButtonListeners() {
        binding.btnPostShow.setOnClickListener {
            showAddShowDialog()
        }

        binding.btnManageCast.setOnClickListener {
            findNavController().navigate(R.id.castFragment)
        }

        binding.btnResetSeats.setOnClickListener {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Reset all seats?")
                .setMessage("This will mark all rows as available for booking.")
                .setPositiveButton("Reset") { _, _ ->
                    lifecycleScope.launch {
                        val currentShowId = repository.getActiveShow().value?.showId ?: AppRepository.DEFAULT_SHOW_ID
                        repository.resetSeats(currentShowId)
                        Snackbar.make(binding.root, "Seat map reset", Snackbar.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        binding.btnFanWall.setOnClickListener {
            findNavController().navigate(R.id.fanWallFragment)
        }
    }

    private fun showAddShowDialog() {
        val dialogBinding = DialogAddShowBinding.inflate(layoutInflater)
        MaterialAlertDialogBuilder(requireContext(), R.style.Theme_Nammamela_Dialog)
            .setTitle(getString(R.string.add_show_title))
            .setView(dialogBinding.root)
            .setPositiveButton(getString(R.string.add_show_action)) { _, _ ->
                val title = dialogBinding.etShowTitle.text?.toString()?.trim().orEmpty()
                val genre = dialogBinding.etGenre.text?.toString()?.trim().orEmpty()
                val duration = dialogBinding.etDuration.text?.toString()?.trim().orEmpty()
                val startTime = dialogBinding.etStartTime.text?.toString()?.trim().orEmpty()
                val description = dialogBinding.etDescription.text?.toString()?.trim().orEmpty()

                if (title.isBlank()) {
                    Snackbar.make(binding.root, R.string.add_show_title_required, Snackbar.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    repository.addShow(
                        title = title,
                        genre = genre.ifBlank { "Folk Drama" },
                        duration = duration.ifBlank { "2h" },
                        startTime = startTime.ifBlank { "Tonight 8:00 PM" },
                        description = description.ifBlank { "A special stage performance for tonight." }
                    )
                    Snackbar.make(binding.root, R.string.add_show_success, Snackbar.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun performLogout() {
        findNavController().popBackStack(R.id.homeFragment, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
