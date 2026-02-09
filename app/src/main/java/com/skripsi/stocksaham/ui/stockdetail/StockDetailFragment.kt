package com.skripsi.stocksaham.ui.stockdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.databinding.FragmentStockDetailBinding

class StockDetailFragment : Fragment() {

    private var _binding: FragmentStockDetailBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStockDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val symbol = arguments?.getString(ARG_SYMBOL) ?: "BBCA.JK"
        val name = arguments?.getString(ARG_NAME) ?: symbol
        val price = arguments?.getFloat(ARG_PRICE)?.toDouble() ?: 0.0
        val changePercent = arguments?.getFloat(ARG_CHANGE_PERCENT)?.toDouble() ?: 0.0

        binding.tvName.text = name
        binding.tvPrice.text = "Rp ${"%.0f".format(price)}"
        binding.tvChange.text = "${if (changePercent >= 0) "+" else ""}${"%.2f".format(changePercent)}%"
        binding.tvChange.setTextColor(
            ContextCompat.getColor(
                requireContext(),
                if (changePercent >= 0) R.color.teal_700 else R.color.danger
            )
        )

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Analisis"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("News"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Orderbook"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Key Statistics"))

        binding.btnPredict.setOnClickListener {
            findNavController().navigate(
                R.id.predictionFragment,
                Bundle().apply { putString("symbol", symbol) }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_SYMBOL = "symbol"
        private const val ARG_NAME = "name"
        private const val ARG_PRICE = "price"
        private const val ARG_CHANGE_PERCENT = "change_percent"
        fun newInstance(symbol: String, name: String, price: Double, changePercent: Double) =
            StockDetailFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_SYMBOL, symbol)
                    putString(ARG_NAME, name)
                    putDouble(ARG_PRICE, price)
                    putDouble(ARG_CHANGE_PERCENT, changePercent)
                }
            }
    }
}
