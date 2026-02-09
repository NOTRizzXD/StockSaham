package com.skripsi.stocksaham.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.databinding.FragmentPhoneBinding

class PhoneFragment : Fragment() {

    private var _binding: FragmentPhoneBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhoneBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as StockSahamApp
        val factory = AuthViewModelFactory(app.auth, app.firestore)
        viewModel = ViewModelProvider(requireActivity(), factory)[AuthViewModel::class.java]

        val flow = arguments?.getString("flow") ?: "login"
        val presetPhone = arguments?.getString("phone")
        if (!presetPhone.isNullOrBlank()) {
            binding.etPhone.setText(presetPhone)
        } else {
            binding.etPhone.requestFocus()
        }
        binding.tilPhone.error = null

        viewModel.verificationId.observe(viewLifecycleOwner) { vid ->
            if (!vid.isNullOrBlank()) {
                val bundle = Bundle().apply {
                    putString("flow", flow)
                    putString("phone", binding.etPhone.text?.toString().orEmpty())
                }
                findNavController().navigate(R.id.action_phoneFragment_to_otpFragment, bundle)
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                val msg = if (message.contains("EPERM", ignoreCase = true) ||
                    message.contains("socket", ignoreCase = true) ||
                    message.contains("recaptcha", ignoreCase = true)
                ) {
                    "$message\n\nCoba di perangkat fisik atau emulator dengan Google Play. Pastikan SHA-1 di Firebase Console sudah ditambahkan."
                } else message
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressPhone.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnValidate.isEnabled = !isLoading
        }

        binding.etPhone.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                binding.btnValidate.performClick()
                true
            } else false
        }

        binding.btnValidate.setOnClickListener {
            val phone = binding.etPhone.text?.toString().orEmpty().trim()
            binding.tilPhone.error = null
            when {
                phone.isBlank() -> {
                    binding.tilPhone.error = "Masukkan nomor telepon"
                    return@setOnClickListener
                }
                else -> {
                    val digits = phone.filter { it.isDigit() }
                    if (digits.length < 10) {
                        binding.tilPhone.error = "Nomor minimal 10 digit (contoh: 08123456789)"
                        return@setOnClickListener
                    }
                    if (digits.length > 13) {
                        binding.tilPhone.error = "Nomor terlalu panjang"
                        return@setOnClickListener
                    }
                }
            }
            val e164 = formatToE164(phone)
            viewModel.startPhoneVerification(requireActivity(), e164)
        }
    }

    private fun formatToE164(input: String): String {
        val digits = input.filter { it.isDigit() }
        return if (digits.startsWith("62")) {
            "+$digits"
        } else if (digits.startsWith("0")) {
            "+62${digits.drop(1)}"
        } else {
            "+62$digits"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


