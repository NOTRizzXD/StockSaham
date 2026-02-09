package com.skripsi.stocksaham.ui.dashboard

import android.os.Bundle
import androidx.core.os.bundleOf
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.skripsi.stocksaham.R
import com.skripsi.stocksaham.StockSahamApp
import com.skripsi.stocksaham.databinding.FragmentDashboardBinding
import com.skripsi.stocksaham.databinding.ItemStockRowBinding
import com.skripsi.stocksaham.ui.ViewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: DashboardViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ViewModelFactory(requireActivity().application as StockSahamApp)
        viewModel = ViewModelProvider(this, factory)[DashboardViewModel::class.java]

        binding.tvIhsgIndex.text = "7.234,56"
        binding.tvIhsgChange.text = "+0,85%"
        binding.tvIhsgChange.setTextColor(ContextCompat.getColor(requireContext(), R.color.teal_700))

        viewModel.stockList.observe(viewLifecycleOwner) { list ->
            if (!isAdded) return@observe
            _binding?.let { b ->
                b.rvStocks.layoutManager = LinearLayoutManager(requireContext())
                b.rvStocks.adapter = StockListAdapter(list ?: emptyList()) { item ->
                    if (isAdded) {
                        findNavController().navigate(
                            R.id.action_dashboardFragment_to_stockDetailFragment,
                            bundleOf(
                                "symbol" to item.symbol,
                                "name" to item.name,
                                "price" to item.price.toFloat(),
                                "change_percent" to item.changePercent.toFloat()
                            )
                        )
                    }
                }
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { msg ->
            if (!msg.isNullOrBlank()) Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private class StockListAdapter(
        private val items: List<StockListItem>,
        private val onItemClick: (StockListItem) -> Unit
    ) : androidx.recyclerview.widget.RecyclerView.Adapter<StockListAdapter.Holder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
            val b = ItemStockRowBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return Holder(b)
        }

        override fun onBindViewHolder(holder: Holder, position: Int) {
            val item = items[position]
            holder.binding.tvSymbol.text = item.symbol
            holder.binding.tvName.text = item.name
            holder.binding.tvPrice.text = "Rp ${"%.0f".format(item.price)}"
            holder.binding.tvChange.text = "${if (item.changePercent >= 0) "+" else ""}${"%.2f".format(item.changePercent)}%"
            holder.binding.tvChange.setTextColor(
                ContextCompat.getColor(
                    holder.binding.root.context,
                    if (item.changePercent >= 0) R.color.teal_700 else R.color.danger
                )
            )
            holder.binding.root.setOnClickListener { onItemClick(item) }
        }

        override fun getItemCount(): Int = items.size

        class Holder(val binding: ItemStockRowBinding) :
            androidx.recyclerview.widget.RecyclerView.ViewHolder(binding.root)
    }
}