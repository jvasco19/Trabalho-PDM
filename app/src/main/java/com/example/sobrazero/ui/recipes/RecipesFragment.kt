package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.databinding.FragmentRecipesBinding
import com.example.sobrazero.databinding.ItemRecipeBinding

/** Lista de receitas partilhadas */
class RecipesFragment : Fragment(R.layout.fragment_recipes) {

    private val viewModel: RecipesViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipesBinding.bind(view)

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

        viewModel.recipes.observe(viewLifecycleOwner) {
            updateScreen(binding)
        }

        viewModel.pantryItems.observe(viewLifecycleOwner) {
            updateScreen(binding)
        }

        viewModel.isLoading.observe(viewLifecycleOwner) {
            updateScreen(binding)
        }

        viewModel.hasError.observe(viewLifecycleOwner) {
            updateScreen(binding)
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

    private fun updateScreen(binding: FragmentRecipesBinding) {
        val recipes = viewModel.recipes.value ?: emptyList()
        val items = viewModel.pantryItems.value ?: emptyList()
        val loading = viewModel.isLoading.value == true

        val pantryKeys = RecipeMatcher.pantryKeys(items)

        binding.recipeList.removeAllViews()
        for (recipe in recipes) {
            addRecipeRow(binding, recipe, pantryKeys)
        }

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

    private fun addRecipeRow(binding: FragmentRecipesBinding, recipe: Recipe, pantryKeys: Set<String>) {
        val row = ItemRecipeBinding.inflate(layoutInflater, binding.recipeList, false)

        row.tvRecipeName.text = recipe.title
        val have = RecipeMatcher.countHave(recipe, pantryKeys)
        val total = RecipeMatcher.countKnown(recipe)
        row.tvRecipeDetails.text = getString(R.string.recipe_list_details, recipe.timeMinutes, have, total)

        row.root.setOnClickListener {
            val args = Bundle()
            args.putString("recipeId", recipe.id)
            findNavController().navigate(R.id.action_recipes_to_detail, args)
        }

        binding.recipeList.addView(row.root)
    }
}
