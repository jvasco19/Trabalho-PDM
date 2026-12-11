package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.databinding.FragmentRecipeDetailBinding

class RecipeDetailFragment : Fragment(R.layout.fragment_recipe_detail) {

    private val viewModel: RecipeDetailViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipeDetailBinding.bind(view)

        var recipeId = ""
        val args = arguments
        if (args != null){
            recipeId = args.getString("recipeId", "")
        }
        if (recipeId.isEmpty()) {
            findNavController().popBackStack()
            return
        }
        viewModel.load(recipeId)

        viewModel.recipe.observe(viewLifecycleOwner) {
            updateScreen(binding)
        }

        viewModel.pantryItems.observe(viewLifecycleOwner) {
            updateScreen(binding)
        }

        viewModel.notFound.observe(viewLifecycleOwner) { notFound ->
            if(notFound) {
                Toast.makeText(requireContext(), R.string.msg_recipe_not_found, Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    private fun updateScreen(binding: FragmentRecipeDetailBinding) {
        val recipe = viewModel.recipe.value
        if (recipe == null)
            return

        val items = viewModel.pantryItems.value ?: emptyList()
        val pantryKeys = RecipeMatcher.pantryKeys(items)

        binding.tvDetailTitle.text = recipe.title
        binding.tvDetailInfo.text = getString(R.string.recipe_detail_info, recipe.timeMinutes, recipe.servings, recipe.authorName)

        var ingredientsText = ""
        for (ingredient in recipe.ingredients) {
            val listIngredient = IngredientList.findByKey(ingredient.key)
            if (listIngredient == null)
                continue

            val name = getString(listIngredient.nameRes)
            if (pantryKeys.contains(ingredient.key)) {
                ingredientsText += getString(R.string.recipe_ingredient_have, name, ingredient.amount) + "\n"
            } else {
                ingredientsText += getString(R.string.recipe_ingredient_missing, name, ingredient.amount) + "\n"
            }
        }
        binding.tvIngredients.text = ingredientsText

        // Numerar os passos
        var stepsText = ""
        var number = 1
        for (step in recipe.steps) {
            stepsText += getString(R.string.recipe_step, number, step) + "\n"
            number++
        }
        binding.tvSteps.text = stepsText
    }
}