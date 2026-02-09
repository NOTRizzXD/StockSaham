package com.skripsi.stocksaham.ui.prediction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.skripsi.stocksaham.databinding.FragmentPredictionBinding
import com.skripsi.stocksaham.databinding.ItemPredictionRowBinding
import com.skripsi.stocksaham.data.remote.PredictionResponse

class PredictionFragment : Fragment() {

    private var _binding: FragmentPredictionBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: PredictionViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPredictionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this)[PredictionViewModel::class.java]
        val symbol = arguments?.getString(ARG_SYMBOL) ?: "BBCA.JK"

        viewModel.loading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressPrediction.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnPredict.isEnabled = !isLoading
        }
        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) {
                Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                viewModel.clearError()
            }
        }
        viewModel.predictions.observe(viewLifecycleOwner) { list ->
            if (!list.isNullOrEmpty()) {
                binding.tvResultsTitle.visibility = View.VISIBLE
                binding.rvPredictions.visibility = View.VISIBLE
                binding.rvPredictions.layoutManager = LinearLayoutManager(requireContext())
                binding.rvPredictions.adapter = PredictionAdapter(list)
            } else {
                binding.tvResultsTitle.visibility = View.GONE
                binding.rvPredictions.visibility = View.GONE
            }
        }

        binding.numberPickerDays.minValue = 1
        binding.numberPickerDays.maxValue = 7
        binding.numberPickerDays.displayedValues = arrayOf("1 Hari", "2 Hari", "3 Hari", "4 Hari", "5 Hari", "6 Hari", "7 Hari")
        binding.numberPickerDays.value = 7

        binding.btnPredict.setOnClickListener {
            val days = binding.numberPickerDays.value
            viewModel.predict(symbol, days, "lstm")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class PredictionAdapter(
        private val items: List<PredictionResponse.DayPrediction>
    ) : androidx.recyclerview.widget.RecyclerView.Adapter<PredictionAdapter.Holder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val itemBinding = ItemPredictionRowBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return Holder(itemBinding)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = items[position]
            holder.binding.tvDay.text = "Hari ${item.day}"
            holder.binding.tvPrice.text = "Rp ${"%.0f".format(item.price)}"
        }

        override fun getItemCount(): Int = items.size

        class Holder(val binding: ItemPredictionRowBinding) :
            androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
    }

    companion object {
        private const val ARG_SYMBOL = "symbol"
        fun newInstance(symbol: String) = PredictionFragment().apply {
            arguments = Bundle().apply { putString(ARG_SYMBOL, symbol) }
        }
    }
}
