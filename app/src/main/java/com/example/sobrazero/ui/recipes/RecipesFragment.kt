package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.local.PantryItem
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
        updateScreen(binding)
    }

    private fun updateScreen(binding: FragmentRecipesBinding) {
        val recipes = viewModel.recipes.value ?: emptyList()
        val items = viewModel.pantryItems.value ?: emptyList()
        val loading = viewModel.isLoading.value == true

        val pantryKeys = RecipeMatcher.pantryKeys(items)

        binding.recipeList.removeAllViews()
        binding.bestCard.root.isVisible = false
        binding.tvAlsoTitle.isVisible = false

        if (binding.filterSuggestions.isSelected) {
            val suggestions = viewModel.suggestions(recipes, items)
            if (suggestions.isNotEmpty()) {
                showBestRecipe(binding, suggestions[0], items, pantryKeys)
            }
            if (suggestions.size > 1) {
                binding.tvAlsoTitle.isVisible = true
            }
            for (recipe in suggestions.drop(1)) {
                addRecipeRow(binding, recipe, items, pantryKeys)
            }
        } else {
            for (recipe in recipes) {
                addRecipeRow(binding, recipe, items, pantryKeys)
            }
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

    private fun showBestRecipe(binding: FragmentRecipesBinding, recipe: Recipe, items: List<PantryItem>, pantryKeys: Set<String>) {
        val card = binding.bestCard

        card.tvBestName.text = recipe.title
        card.tvBestTime.text = getString(R.string.recipe_time_value, recipe.timeMinutes)

        val saves = RecipeMatcher.countExpiring(recipe, items)
        card.tvBestSaves.text = getString(R.string.recipe_saves_expiring, saves)
        card.tvBestSaves.isVisible = saves > 0

        val have = RecipeMatcher.countHave(recipe, pantryKeys)
        val total = RecipeMatcher.countKnown(recipe)
        card.tvBestHave.text = getString(R.string.recipe_have_count, have, total)

        var percent = 0
        if (total > 0) {
            percent = have * 100 / total
        }
        card.progressBestHave.progress = percent

        card.root.setOnClickListener {
            openRecipe(recipe)
        }
        card.root.isVisible = true
    }

    private fun addRecipeRow(binding: FragmentRecipesBinding, recipe: Recipe, items: List<PantryItem>, pantryKeys: Set<String>) {
        val row = ItemRecipeBinding.inflate(layoutInflater, binding.recipeList, false)

        row.tvRecipeName.text = recipe.title
        val have = RecipeMatcher.countHave(recipe, pantryKeys)
        val total = RecipeMatcher.countKnown(recipe)
        row.tvRecipeDetails.text = getString(R.string.recipe_list_details, recipe.timeMinutes, have, total)

        val saves = RecipeMatcher.countExpiring(recipe, items)
        row.tvRecipeSaves.text = getString(R.string.recipe_saves_expiring, saves)
        row.tvRecipeSaves.isVisible = saves > 0

        row.root.setOnClickListener {
            openRecipe(recipe)
        }

        binding.recipeList.addView(row.root)
    }

    private fun openRecipe(recipe: Recipe) {
        val args = Bundle()
        args.putString("recipeId", recipe.id)
        findNavController().navigate(R.id.action_recipes_to_detail, args)
    }
}
