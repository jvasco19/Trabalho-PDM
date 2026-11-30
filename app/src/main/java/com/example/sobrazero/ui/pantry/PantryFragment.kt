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

        binding.chipAll.setOnClickListener {
            viewModel.filter = PantryFilter.ALL
            render(binding, adapter)
        }

        binding.chipSoon.setOnClickListener {
            viewModel.filter = PantryFilter.SOON
            render(binding, adapter)
        }

        binding.chipLater.setOnClickListener {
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

        binding.chipAll.text = getString(R.string.filter_all, items.size)
        binding.chipSoon.text = getString(R.string.filter_soon, viewModel.countSoon(items))
        binding.chipLater.text = getString(R.string.filter_later, viewModel.countLater(items))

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