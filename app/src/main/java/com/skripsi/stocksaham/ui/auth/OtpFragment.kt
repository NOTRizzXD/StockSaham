package com.skripsi.stocksaham.ui.auth

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.databinding.FragmentOtpBinding

class OtpFragment : Fragment() {

    private var _binding: FragmentOtpBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel
    private var phoneFlow: AuthViewModel.PhoneFlow = AuthViewModel.PhoneFlow.LOGIN

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentOtpBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as StockSahamApp
        val factory = AuthViewModelFactory(app.auth, app.firestore)
        viewModel = ViewModelProvider(requireActivity(), factory)[AuthViewModel::class.java]

        val flowString = arguments?.getString("flow") ?: "login"
        phoneFlow = when (flowString) {
            "register" -> AuthViewModel.PhoneFlow.REGISTER
            "forgot" -> AuthViewModel.PhoneFlow.FORGOT
            else -> AuthViewModel.PhoneFlow.LOGIN
        }

        viewModel.authSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                when (phoneFlow) {
                    AuthViewModel.PhoneFlow.REGISTER -> {
                        findNavController().navigate(R.id.action_otpFragment_to_registerSuccessFragment)
                    }
                    AuthViewModel.PhoneFlow.LOGIN -> {
                        findNavController().navigate(R.id.action_global_homeFragment)
                    }
                    AuthViewModel.PhoneFlow.FORGOT -> {
                        findNavController().popBackStack(R.id.loginFragment, false)
                    }
                }
                viewModel.clearAuthSuccess()
            }
        }
        viewModel.needNewPassword.observe(viewLifecycleOwner) { need ->
            if (need) {
                showNewPasswordDialog()
                viewModel.clearNeedNewPassword()
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressOtp.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnVerify.isEnabled = !isLoading
        }

        setupOtpAutoNext()

        binding.btnVerify.setOnClickListener { trySubmitOtp() }
    }

    private fun trySubmitOtp() {
        val code = listOf(
            binding.etOtp1.text?.toString().orEmpty(),
            binding.etOtp2.text?.toString().orEmpty(),
            binding.etOtp3.text?.toString().orEmpty(),
            binding.etOtp4.text?.toString().orEmpty(),
            binding.etOtp5.text?.toString().orEmpty(),
            binding.etOtp6.text?.toString().orEmpty()
        ).joinToString("")
        if (code.length != 6) {
            Toast.makeText(requireContext(), "OTP harus 6 digit", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.verifyPhoneCode(code, phoneFlow)
    }

    private fun setupOtpAutoNext() {
        val fields = listOf(
            binding.etOtp1,
            binding.etOtp2,
            binding.etOtp3,
            binding.etOtp4,
            binding.etOtp5,
            binding.etOtp6
        )
        for (i in fields.indices) {
            val current = fields[i]
            val next = fields.getOrNull(i + 1)
            val prev = fields.getOrNull(i - 1)

            current.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    val text = s?.toString().orEmpty()
                    if (text.length == 1 && next != null) {
                        next.requestFocus()
                    }
                    if (current == binding.etOtp1 && text.length == 6 && text.all { it.isDigit() }) {
                        for (j in 0 until 6) {
                            fields[j].setText(text[j].toString())
                        }
                        fields[5].requestFocus()
                        trySubmitOtp()
                        return@afterTextChanged
                    }
                    if (current == binding.etOtp6 && text.length == 1) {
                        trySubmitOtp()
                    }
                }
            })

            current.setOnKeyListener { _, keyCode, event ->
                if (keyCode == KeyEvent.KEYCODE_DEL && event.action == KeyEvent.ACTION_DOWN) {
                    if (current.text?.isEmpty() == true && prev != null) {
                        prev.requestFocus()
                        prev.setText("")
                        true
                    } else false
                } else false
            }
        }
    }

    private fun showNewPasswordDialog() {
        val input = EditText(requireContext())
        input.hint = "Password baru"
        AlertDialog.Builder(requireContext())
            .setTitle("Atur Password Baru")
            .setView(input)
            .setPositiveButton("Simpan") { _, _ ->
                val pwd = input.text?.toString().orEmpty()
                if (pwd.length < 6) {
                    Toast.makeText(
                        requireContext(),
                        "Password minimal 6 karakter",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    viewModel.updatePassword(pwd)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


