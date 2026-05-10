package com.example.nammamela.ui.auth

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import androidx.fragment.app.DialogFragment
import com.example.nammamela.R
import com.example.nammamela.databinding.DialogPinBinding
import com.example.nammamela.utils.Constants
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class PinDialogFragment : DialogFragment() {

    private var _binding: DialogPinBinding? = null
    private val binding get() = _binding!!

    var onPinVerified: (() -> Unit)? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        _binding = DialogPinBinding.inflate(LayoutInflater.from(requireContext()))

        val dialog = MaterialAlertDialogBuilder(requireContext(), R.style.Theme_Nammamela_Dialog)
            .setView(binding.root)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        binding.btnConfirmPin.setOnClickListener {
            val enteredPin = binding.etPin.text.toString().trim()

            if (enteredPin.length != 4) {
                binding.tilPin.error = getString(R.string.error_invalid_pin_format)
                return@setOnClickListener
            }

            if (enteredPin == Constants.MANAGER_PIN) {
                binding.tilPin.error = null
                dismiss()
                onPinVerified?.invoke()
            } else {
                binding.tilPin.error = null
                binding.etPin.text?.clear()
                Snackbar.make(binding.root, R.string.error_wrong_pin, Snackbar.LENGTH_SHORT)
                    .setBackgroundTint(
                        resources.getColor(R.color.error_red, requireContext().theme)
                    )
                    .show()
            }
        }

        return dialog
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "PinDialogFragment"
    }
}
