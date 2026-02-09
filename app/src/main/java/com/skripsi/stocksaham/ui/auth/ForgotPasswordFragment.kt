package com.skripsi.stocksaham.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.databinding.FragmentForgotPasswordBinding

class ForgotPasswordFragment : Fragment() {

    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as StockSahamApp
        val factory = AuthViewModelFactory(app.auth, app.firestore)
        viewModel = ViewModelProvider(requireActivity(), factory)[AuthViewModel::class.java]

        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressForgot.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSend.isEnabled = !isLoading
        }

        binding.chipEmail.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tilEmail.visibility = View.VISIBLE
                binding.tilPhone.visibility = View.GONE
            }
        }
        binding.chipPhone.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tilEmail.visibility = View.GONE
                binding.tilPhone.visibility = View.VISIBLE
            }
        }

        binding.btnSend.setOnClickListener {
            if (binding.chipEmail.isChecked) {
                val email = binding.etEmail.text?.toString().orEmpty().trim()
                if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(requireContext(), "Email tidak valid", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                viewModel.sendPasswordResetEmail(email)
                val bundle = Bundle().apply { putString("email", email) }
                findNavController().navigate(
                    R.id.action_forgotPasswordFragment_to_verifyEmailFragment,
                    bundle
                )
            } else {
                val phone = binding.etPhone.text?.toString().orEmpty().trim()
                val digits = phone.filter { it.isDigit() }
                if (digits.length < 9) {
                    Toast.makeText(requireContext(), "Nomor HP tidak valid", Toast.LENGTH_SHORT)
                        .show()
                    return@setOnClickListener
                }
                val bundle = Bundle().apply {
                    putString("flow", "forgot")
                    putString("phone", phone)
                }
                findNavController().navigate(R.id.action_forgotPasswordFragment_to_phoneFragment, bundle)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


