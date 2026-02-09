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
import com.skripsi.stocksaham.databinding.FragmentRegisterBinding

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as StockSahamApp
        val factory = AuthViewModelFactory(app.auth, app.firestore)
        viewModel = ViewModelProvider(requireActivity(), factory)[AuthViewModel::class.java]

        viewModel.authSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                val bundle = Bundle().apply { putString("flow", "register") }
                findNavController().navigate(R.id.action_registerFragment_to_phoneFragment, bundle)
                viewModel.clearAuthSuccess()
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressRegister.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnRegistration.isEnabled = !isLoading
            binding.btnGoogle.isEnabled = !isLoading
            binding.btnLogin.isEnabled = !isLoading
        }

        binding.btnRegistration.setOnClickListener {
            if (validateForm()) {
                val email = binding.etEmail.text?.toString().orEmpty().trim()
                val password = binding.etPassword.text?.toString().orEmpty()
                viewModel.registerWithEmail(email, password)
            }
        }

        binding.btnGoogle.setOnClickListener {
            Toast.makeText(
                requireContext(),
                "Google Sign-In belum diaktifkan",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.btnLogin.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun validateForm(): Boolean {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirmPassword.text?.toString().orEmpty()

        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilConfirmPassword.error = null

        var ok = true
        if (email.isBlank()) {
            binding.tilEmail.error = "Email wajib diisi"
            ok = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            ok = false
        }

        if (password.isBlank()) {
            binding.tilPassword.error = "Password wajib diisi"
            ok = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password minimal 6 karakter"
            ok = false
        }

        if (confirm.isBlank()) {
            binding.tilConfirmPassword.error = "Konfirmasi password wajib diisi"
            ok = false
        } else if (confirm != password) {
            binding.tilConfirmPassword.error = "Konfirmasi password tidak sama"
            ok = false
        }

        return ok
    }
}


