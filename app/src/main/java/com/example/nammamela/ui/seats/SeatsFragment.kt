package com.example.nammamela.ui.seats

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.nammamela.R
import com.example.nammamela.data.model.Seat
import com.example.nammamela.data.repository.AppRepository
import com.example.nammamela.databinding.FragmentSeatsBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class SeatsFragment : Fragment() {
    private var _binding: FragmentSeatsBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: AppRepository
    private val selectedSeatIds = mutableSetOf<String>()
    private var latestSeats: List<Seat> = emptyList()
    private var activeShowId: String = AppRepository.DEFAULT_SHOW_ID

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSeatsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = AppRepository.getInstance(requireContext())
        binding.btnBookSelected.setOnClickListener { bookSelectedSeats() }

        repository.getActiveShow().observe(viewLifecycleOwner) { show ->
            activeShowId = show?.showId ?: AppRepository.DEFAULT_SHOW_ID
            repository.getSeatsForShow(activeShowId).observe(viewLifecycleOwner) { seats ->
                latestSeats = seats
                selectedSeatIds.retainAll(seats.filterNot { it.isReserved }.map { it.seatId }.toSet())
                binding.seatContainer.removeAllViews()
                if (seats.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    updateSelectionInfo()
                    return@observe
                }
                binding.tvEmpty.visibility = View.GONE
                renderSeats(seats)
                updateSelectionInfo()
            }
        }
    }

    private fun renderSeats(seats: List<Seat>) {
        seats.groupBy { it.rowLabel }.toSortedMap().forEach { (_, rowSeats) ->
            val rowLayout = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                setPadding(0, 6, 0, 6)
            }
            rowSeats.forEach { seat ->
                rowLayout.addView(createSeatButton(seat))
            }
            binding.seatContainer.addView(rowLayout)
        }
    }

    private fun createSeatButton(seat: Seat): MaterialButton {
        return MaterialButton(
            requireContext(),
            null,
            com.google.android.material.R.attr.materialButtonOutlinedStyle
        ).apply {
            text = ""
            icon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_crop)
            iconGravity = MaterialButton.ICON_GRAVITY_TEXT_START
            iconPadding = 0
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = 4
                bottomMargin = 4
            }
            minHeight = dpToPx(40)
            insetTop = 0
            insetBottom = 0
            updateSeatAppearance(this, seat)
            setOnClickListener {
                if (seat.isReserved) {
                    Snackbar.make(binding.root, getString(R.string.seats_already_reserved), Snackbar.LENGTH_SHORT).show()
                } else {
                    toggleSelection(seat.seatId)
                }
            }
        }
    }

    private fun toggleSelection(seatId: String) {
        if (selectedSeatIds.contains(seatId)) {
            selectedSeatIds.remove(seatId)
        } else {
            selectedSeatIds.add(seatId)
        }
        renderSeats(latestSeats)
        updateSelectionInfo()
    }

    private fun updateSeatAppearance(button: MaterialButton, seat: Seat) {
        val isSelected = selectedSeatIds.contains(seat.seatId)
        val backgroundColor = when {
            seat.isReserved -> R.color.seat_booked_bg
            isSelected -> R.color.seat_selected_bg
            else -> R.color.white
        }
        val strokeColor = when {
            seat.isReserved -> R.color.error_red
            isSelected -> R.color.seat_selected
            else -> R.color.text_secondary
        }
        button.setBackgroundColor(ContextCompat.getColor(requireContext(), backgroundColor))
        button.strokeWidth = 2
        button.strokeColor = ContextCompat.getColorStateList(requireContext(), strokeColor)
        button.iconTint = ContextCompat.getColorStateList(requireContext(), strokeColor)
        button.isEnabled = !seat.isReserved
        button.alpha = if (seat.isReserved) 0.7f else 1f
    }

    private fun updateSelectionInfo() {
        val count = selectedSeatIds.size
        binding.tvSelectionInfo.text = if (count == 0) {
            getString(R.string.seats_nothing_selected)
        } else {
            getString(R.string.seats_selected_count, count)
        }
        binding.btnBookSelected.isEnabled = count > 0
    }

    private fun bookSelectedSeats() {
        val seatsToBook = latestSeats.filter { it.seatId in selectedSeatIds && !it.isReserved }
        if (seatsToBook.isEmpty()) {
            updateSelectionInfo()
            return
        }
        lifecycleScope.launch {
            seatsToBook.forEach { repository.reserveSeat(it) }
            selectedSeatIds.clear()
            updateSelectionInfo()
            Snackbar.make(
                binding.root,
                getString(R.string.seats_book_success, seatsToBook.size),
                Snackbar.LENGTH_SHORT
            ).show()
        }
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
