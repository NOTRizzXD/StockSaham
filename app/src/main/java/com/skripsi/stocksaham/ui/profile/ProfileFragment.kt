package com.skripsi.stocksaham.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.skripsi.stocksaham.data.MlBackendPreferences
import com.skripsi.stocksaham.data.remote.MlApiClient
import com.skripsi.stocksaham.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val prefs = MlBackendPreferences(requireContext())
        binding.etUrlBackend.setText(prefs.getBaseUrl())
        binding.btnSaveUrlBackend.setOnClickListener {
            val url = binding.etUrlBackend.text?.toString()?.trim().orEmpty()
            prefs.setBaseUrl(url)
            MlApiClient.resetClient()
            Toast.makeText(requireContext(), if (url.isEmpty()) "Pakai URL default." else "URL backend disimpan.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
