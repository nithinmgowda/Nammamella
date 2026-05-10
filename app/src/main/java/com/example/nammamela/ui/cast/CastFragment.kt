package com.example.nammamela.ui.cast

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.nammamela.R
import com.example.nammamela.data.model.CastMember
import com.example.nammamela.data.repository.AppRepository
import com.example.nammamela.databinding.FragmentCastBinding
import com.google.android.material.card.MaterialCardView

class CastFragment : Fragment() {
    private var _binding: FragmentCastBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCastBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val repository = AppRepository.getInstance(requireContext())

        repository.getActiveShow().observe(viewLifecycleOwner) { show ->
            val showId = show?.showId ?: AppRepository.DEFAULT_SHOW_ID
            repository.getCastForShow(showId).observe(viewLifecycleOwner) { cast ->
                if (cast.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.castContainer.visibility = View.GONE
                    return@observe
                }
                binding.tvEmpty.visibility = View.GONE
                binding.castContainer.visibility = View.VISIBLE
                renderCastCards(cast)
            }
        }
    }

    private fun renderCastCards(cast: List<CastMember>) {
        binding.castContainer.removeAllViews()
        cast.forEach { member ->
            val card = MaterialCardView(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 12 }
                radius = 20f
                cardElevation = 2f
                setCardBackgroundColor(ContextCompat.getColor(requireContext(), R.color.dark_surface_variant))
                strokeWidth = 1
                strokeColor = ContextCompat.getColor(requireContext(), R.color.white)
            }

            val content = LinearLayout(requireContext()).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(18, 16, 18, 16)
            }

            val roleView = TextView(requireContext()).apply {
                text = member.role
                textSize = 13f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.gold_primary_variant))
            }
            val nameView = TextView(requireContext()).apply {
                text = member.name
                textSize = 19f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary))
            }
            val bioView = TextView(requireContext()).apply {
                text = member.bio
                textSize = 14f
                setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary))
            }

            content.addView(roleView)
            content.addView(nameView)
            content.addView(bioView)
            card.addView(content)
            binding.castContainer.addView(card)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
