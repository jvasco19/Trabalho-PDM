package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import com.example.sobrazero.R
import com.example.sobrazero.data.local.SampleRecipes
import com.example.sobrazero.databinding.FragmentRecipeDetailBinding

class RecipeDetailFragment : Fragment(R.layout.fragment_recipe_detail) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipeDetailBinding.bind(view)

        val recipeId = arguments?.getString("recipeId")
        if (recipeId == null) {
            return
        }

        val recipe = SampleRecipes.findById(recipeId)
        if (recipe == null) {
            return
        }

        binding.tvDetailTitle.text = recipe.title
        binding.tvDetailInfo.text = "${recipe.timeMinutes} min · ${recipe.ingredients.size} ingredientes"

        var ingredientsText = ""
        for (ingredient in recipe.ingredients) {
            ingredientsText += "• ${ingredient.amount} ${ingredient.key}\n"
        }
        binding.tvIngredients.text = ingredientsText

        var stepsText = ""
        var number = 1
        for (step in recipe.steps) {
            stepsText += "$number. $step\n"
            number++
        }
        binding.tvSteps.text = stepsText
    }
}