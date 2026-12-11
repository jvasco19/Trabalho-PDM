package com.example.sobrazero.ui.pantry

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sobrazero.R
import com.example.sobrazero.databinding.FragmentPantryBinding

/** Lista de produtos da despensa */
class PantryFragment : Fragment(R.layout.fragment_pantry) {

    private val viewModel: PantryViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPantryBinding.bind(view)

        // Lista vertical com o adapter
        val adapter = PantryAdapter(
            onItemClick = { item ->
                val args = Bundle()
                args.putLong("productId", item.id)
                findNavController().navigate(R.id.action_pantry_to_product, args)
            }
        )
        binding.recyclerPantry.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerPantry.adapter = adapter

        binding.etSearch.doAfterTextChanged { text ->
            viewModel.query = text.toString()
            render(binding, adapter)
        }

        binding.filterAll.setOnClickListener {
            viewModel.filter = PantryFilter.ALL
            render(binding, adapter)
        }

        binding.filterSoon.setOnClickListener {
            viewModel.filter = PantryFilter.SOON
            render(binding, adapter)
        }

        binding.filterLater.setOnClickListener {
            viewModel.filter = PantryFilter.LATER
            render(binding, adapter)
        }

        // sempre que a tabela muda
        viewModel.items.observe(viewLifecycleOwner) {
            render(binding, adapter)
        }
    }

    private fun render(binding: FragmentPantryBinding, adapter: PantryAdapter) {
        val items = viewModel.items.value ?: emptyList()

        binding.tvCountAll.text = items.size.toString()
        binding.tvCountSoon.text = viewModel.countSoon(items).toString()
        binding.tvCountLater.text = viewModel.countLater(items).toString()

        binding.filterAll.isSelected = viewModel.filter == PantryFilter.ALL
        binding.filterSoon.isSelected = viewModel.filter == PantryFilter.SOON
        binding.filterLater.isSelected = viewModel.filter == PantryFilter.LATER

        val rows = viewModel.buildRows(items)
        adapter.submit(rows)

        if (items.isEmpty()) {
            binding.tvEmpty.text = getString(R.string.pantry_empty)
            binding.tvEmpty.isVisible = true
        } else if (rows.isEmpty()) {
            binding.tvEmpty.text = getString(R.string.pantry_no_results)
            binding.tvEmpty.isVisible = true
        } else {
            binding.tvEmpty.isVisible = false
        }
    }
}