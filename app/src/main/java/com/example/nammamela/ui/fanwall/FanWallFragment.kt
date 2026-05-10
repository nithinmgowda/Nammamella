package com.example.nammamela.ui.fanwall

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.nammamela.data.repository.AppRepository
import com.example.nammamela.databinding.FragmentFanWallBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FanWallFragment : Fragment() {
    private var _binding: FragmentFanWallBinding? = null
    private val binding get() = _binding!!
    private lateinit var repository: AppRepository
    private var activeShowId: String = AppRepository.DEFAULT_SHOW_ID

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFanWallBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = AppRepository.getInstance(requireContext())

        binding.btnPostMessage.setOnClickListener {
            val text = binding.etMessage.text.toString().trim()
            if (text.isNotBlank()) {
                lifecycleScope.launch {
                    repository.postFanMessage(activeShowId, text)
                    binding.etMessage.text?.clear()
                }
            }
        }

        repository.getActiveShow().observe(viewLifecycleOwner) { show ->
            activeShowId = show?.showId ?: AppRepository.DEFAULT_SHOW_ID
            repository.getMessagesForShow(activeShowId).observe(viewLifecycleOwner) { messages ->
                if (messages.isEmpty()) {
                    binding.tvEmpty.visibility = View.VISIBLE
                    binding.tvMessages.visibility = View.GONE
                    return@observe
                }
                binding.tvEmpty.visibility = View.GONE
                binding.tvMessages.visibility = View.VISIBLE
                binding.tvMessages.text = messages.joinToString("\n\n") {
                    "[${formatTime(it.timestamp)}] ${it.performerTag}: ${it.message}"
                }
            }
        }
    }

    private fun formatTime(ts: Long): String {
        return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(ts))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
