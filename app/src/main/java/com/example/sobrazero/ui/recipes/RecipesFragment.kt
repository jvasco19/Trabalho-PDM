package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.sobrazero.R
import com.example.sobrazero.databinding.FragmentRecipesBinding

/** Lista de receitas partilhadas */
class RecipesFragment : Fragment(R.layout.fragment_recipes) {

    private val viewModel: RecipesViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipesBinding.bind(view)

        val adapter = RecipeAdapter(
            onRecipeClick = { recipe ->
                val args = Bundle()
                args.putString("recipeId", recipe.id)
                findNavController().navigate(R.id.action_recipes_to_detail, args)
            }
        )

        binding.btnShareRecipe.setOnClickListener {
            findNavController().navigate(R.id.action_recipes_to_form)
        }

        selectFilter(binding, binding.filterSuggestions)

        binding.filterSuggestions.setOnClickListener {
            selectFilter(binding, binding.filterSuggestions)
        }

        binding.filterOfficial.setOnClickListener {
            selectFilter(binding, binding.filterOfficial)
        }

        binding.filterCommunity.setOnClickListener {
            selectFilter(binding, binding.filterCommunity)
        }

        binding.filterMine.setOnClickListener {
            selectFilter(binding, binding.filterMine)
        }

        binding.recipeList.layoutManager = LinearLayoutManager(requireContext())
        binding.recipeList.adapter = adapter

        viewModel.recipes.observe(viewLifecycleOwner) {
            updateScreen(binding, adapter)
        }

        viewModel.pantryItems.observe(viewLifecycleOwner) {
            updateScreen(binding, adapter)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            updateScreen(binding, adapter)
        }

        viewModel.hasError.observe(viewLifecycleOwner) {
            updateScreen(binding, adapter)
        }
    }

    // Volta a carregar sempre que o ecrã aparece
    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    private fun selectFilter(binding: FragmentRecipesBinding, filter: View) {
        binding.filterSuggestions.isSelected = filter == binding.filterSuggestions
        binding.filterOfficial.isSelected = filter == binding.filterOfficial
        binding.filterCommunity.isSelected = filter == binding.filterCommunity
        binding.filterMine.isSelected = filter == binding.filterMine
    }

    private fun updateScreen(binding: FragmentRecipesBinding, adapter: RecipeAdapter) {
        val recipes = viewModel.recipes.value ?: emptyList()
        val items = viewModel.pantryItems.value ?: emptyList()
        val loading = viewModel.isLoading.value == true

        adapter.submit(recipes, RecipeMatcher.pantryKeys(items))

        binding.progress.isVisible = loading && recipes.isEmpty()

        if (recipes.isEmpty() && !loading) {
            if (viewModel.hasError.value == true) {
                binding.tvEmpty.text = getString(R.string.msg_recipes_error)
            } else {
                binding.tvEmpty.text = getString(R.string.recipes_empty)
            }
            binding.tvEmpty.isVisible = true
        } else {
            binding.tvEmpty.isVisible = false
        }
    }
}