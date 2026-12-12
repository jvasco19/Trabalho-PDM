package com.example.sobrazero.ui.recipes

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.databinding.FragmentRecipeDetailBinding
import com.example.sobrazero.databinding.ItemRecipeDetailIngredientBinding
import com.example.sobrazero.databinding.ItemRecipeFormStepBinding

class RecipeDetailFragment : Fragment(R.layout.fragment_recipe_detail) {

    private val viewModel: RecipeDetailViewModel by viewModels()
    private var hasAnimated = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipeDetailBinding.bind(view)
        hasAnimated = false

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

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnLike.setOnClickListener {
            viewModel.toggleLike()
        }

        binding.content.alpha = 0f

        viewModel.recipe.observe(viewLifecycleOwner) { recipe ->
            updateScreen(binding)
            if (recipe != null && !hasAnimated) {
                hasAnimated = true // NOVO
                slideUp(binding.content)
            }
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

        // foto da receita só aparece se a receita tiver uma
        val bitmap = RecipeImage.toBitmap(recipe.image)
        if (bitmap == null) {
            binding.ivRecipeImage.visibility = View.GONE
        } else {
            binding.ivRecipeImage.setImageBitmap(bitmap)
            binding.ivRecipeImage.visibility = View.VISIBLE
        }

        binding.tvDetailTitle.text = recipe.title

        if (viewModel.isLiked(recipe)) {
            binding.ivLike.setImageResource(R.drawable.ic_heart_filled)
        } else {
            binding.ivLike.setImageResource(R.drawable.ic_heart_outline)
        }
        binding.tvLikes.text = recipe.likedBy.size.toString()

        if (recipe.description.isBlank()) {
            binding.tvDescription.visibility = View.GONE
        } else {
            binding.tvDescription.visibility = View.VISIBLE
            binding.tvDescription.text = recipe.description
        }
        binding.tvTime.text = getString(R.string.recipe_time_value, recipe.timeMinutes)
        binding.tvServings.text = recipe.servings.toString()

        val saves = RecipeMatcher.countExpiring(recipe, items)
        if (saves == 0) {
            binding.boxSaves.visibility = View.GONE
        } else if (saves == 1) {
            binding.boxSaves.visibility = View.VISIBLE
            binding.tvSaves.text = getString(R.string.recipe_saves_one)
        } else {
            binding.boxSaves.visibility = View.VISIBLE
            binding.tvSaves.text = getString(R.string.recipe_saves_many, saves)
        }

        binding.listIngredients.removeAllViews()
        var lastRow: ItemRecipeDetailIngredientBinding? = null
        for (ingredient in recipe.ingredients) {
            val listIngredient = IngredientList.findByKey(ingredient.key)
            if (listIngredient == null)
                continue

            val row = ItemRecipeDetailIngredientBinding.inflate(layoutInflater, binding.listIngredients, false)
            row.tvName.text = getString(listIngredient.nameRes)
            row.tvAmount.text = ingredient.amount

            if (RecipeMatcher.isExpiring(ingredient.key, items)) {
                showTag(row, R.string.tag_expiring, R.color.sz_red, R.color.sz_red_light, R.color.sz_red)
            } else if (pantryKeys.contains(ingredient.key)) {
                showTag(row, R.string.tag_have, R.color.sz_green_dark, R.color.sz_green_light, R.color.sz_green_text)
            } else {
                showTag(row, R.string.tag_missing, R.color.sz_hint, R.color.sz_divider, R.color.sz_text_secondary)
            }

            binding.listIngredients.addView(row.root)
            lastRow = row
        }

        if (lastRow != null)
            lastRow.divider.visibility = View.GONE

        binding.listSteps.removeAllViews()
        for (i in recipe.steps.indices) {
            val row = ItemRecipeFormStepBinding.inflate(layoutInflater, binding.listSteps, false)
            row.tvNumber.text = (i + 1).toString()
            row.tvText.text = recipe.steps[i]
            row.btnRemove.visibility = View.GONE
            binding.listSteps.addView(row.root)
        }
    }

    private fun showTag(row: ItemRecipeDetailIngredientBinding, text: Int, dotColor: Int, tagColor: Int, tagTextColor: Int) {
        val context = requireContext()
        row.tvTag.text = getString(text)
        row.tvTag.setTextColor(context.getColor(tagTextColor))
        row.tvTag.backgroundTintList = ColorStateList.valueOf(context.getColor(tagColor))
        row.dot.backgroundTintList = ColorStateList.valueOf(context.getColor(dotColor))
    }

    private fun slideUp(view: View) {
        view.alpha = 0f
        view.translationY = 16 * resources.displayMetrics.density
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(550)
            .setInterpolator(PathInterpolator(0.2f, 0.8f, 0.2f, 1f))
    }
}