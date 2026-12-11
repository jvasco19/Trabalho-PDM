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
import com.example.sobrazero.databinding.ItemRecipeIngredientBinding
import com.example.sobrazero.databinding.ItemRecipeStepBinding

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
        binding.tvTime.text = getString(R.string.recipe_time_value, recipe.timeMinutes)
        binding.tvServings.text = recipe.servings.toString()

        binding.ingredientList.removeAllViews()
        for (ingredient in recipe.ingredients) {
            val listIngredient = IngredientList.findByKey(ingredient.key)
            if (listIngredient == null)
                continue

            val row = ItemRecipeIngredientBinding.inflate(layoutInflater, binding.ingredientList, false)
            row.tvName.text = getString(listIngredient.nameRes)
            row.tvAmount.text = ingredient.amount
            row.tvTag.visibility = View.GONE
            row.dot.alpha = if (pantryKeys.contains(ingredient.key)) 1f else 0.3f
            binding.ingredientList.addView(row.root)
        }

        binding.stepList.removeAllViews()
        var number = 1
        for (step in recipe.steps) {
            val row = ItemRecipeStepBinding.inflate(layoutInflater, binding.stepList, false)
            row.tvNumber.text = number.toString()
            row.tvText.text = step
            binding.stepList.addView(row.root)
            number++
        }
    }
}