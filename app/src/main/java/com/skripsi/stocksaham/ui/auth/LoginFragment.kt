package com.skripsi.stocksaham.ui.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.databinding.FragmentLoginBinding

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: AuthViewModel
    private var googleSignInClient: GoogleSignInClient? = null

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account?.idToken?.let { token ->
                    viewModel.signInWithGoogle(token)
                } ?: run {
                    Toast.makeText(requireContext(), "Google Sign-In gagal", Toast.LENGTH_SHORT).show()
                }
            } catch (e: ApiException) {
                Toast.makeText(
                    requireContext(),
                    "Google Sign-In gagal: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val app = requireActivity().application as StockSahamApp
        val factory = AuthViewModelFactory(app.auth, app.firestore)
        viewModel = ViewModelProvider(requireActivity(), factory)[AuthViewModel::class.java]

        val webClientId = getString(R.string.google_web_client_id)
        if (webClientId == "YOUR_WEB_CLIENT_ID" || webClientId.isBlank()) {
            binding.btnGoogle.setOnClickListener {
                Toast.makeText(
                    requireContext(),
                    "Google Sign-In: set google_web_client_id di strings.xml",
                    Toast.LENGTH_LONG
                ).show()
            }
        } else {
            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(webClientId)
                .requestEmail()
                .build()
            googleSignInClient = GoogleSignIn.getClient(requireActivity(), gso)
            binding.btnGoogle.setOnClickListener {
                googleSignInLauncher.launch(googleSignInClient!!.signInIntent)
            }
        }

        viewModel.authSuccess.observe(viewLifecycleOwner) { success ->
            if (success) {
                findNavController().navigate(R.id.action_global_homeFragment)
                viewModel.clearAuthSuccess()
            }
        }
        viewModel.error.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            }
        }
        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressLogin.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = !isLoading
            binding.btnRegistration.isEnabled = !isLoading
            binding.btnPhoneLogin.isEnabled = !isLoading
            binding.btnGoogle.isEnabled = !isLoading
        }

        binding.btnLogin.setOnClickListener {
            if (validateForm()) {
                val email = binding.etEmail.text?.toString().orEmpty().trim()
                val password = binding.etPassword.text?.toString().orEmpty()
                viewModel.loginWithEmail(email, password)
            }
        }

        binding.btnRegistration.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        binding.tvForgotPassword.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_forgotPasswordFragment)
        }

        binding.btnPhoneLogin.setOnClickListener {
            val bundle = Bundle().apply { putString("flow", "login") }
            findNavController().navigate(R.id.action_loginFragment_to_phoneFragment, bundle)
        }
    }

    private fun validateForm(): Boolean {
        val email = binding.etEmail.text?.toString().orEmpty().trim()
        val password = binding.etPassword.text?.toString().orEmpty()

        binding.tilEmail.error = null
        binding.tilPassword.error = null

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

        return ok
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}


