package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import android.view.animation.PathInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.model.Recipe
import com.example.sobrazero.databinding.FragmentRecipesBinding
import com.example.sobrazero.databinding.ItemRecipeBinding
import com.example.sobrazero.databinding.SheetRecipeOptionsBinding
import com.example.sobrazero.ui.initials
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** Lista de receitas partilhadas */
class RecipesFragment : Fragment(R.layout.fragment_recipes) {

    private val viewModel: RecipesViewModel by viewModels()

    private var contentShown = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipesBinding.bind(view)

        slideUp(binding.header, 0)
        slideUp(binding.filters, 40)

        contentShown = false
        binding.content.alpha = 0f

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

        viewModel.recipes.observe(viewLifecycleOwner) { recipes ->
            updateScreen(binding)
            if (recipes.isNotEmpty() && !contentShown) {
                contentShown = true
                slideUp(binding.content, 80)
            }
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

        var shown = recipes
        var emptyMessage = R.string.recipes_empty

        if (binding.filterSuggestions.isSelected) {
            shown = RecipeMatcher.suggestions(recipes, items)
            if (shown.isNotEmpty()) {
                showBestRecipe(binding, shown[0], items, pantryKeys)
            }
            if (shown.size > 1) {
                binding.tvAlsoTitle.isVisible = true
            }
            for (recipe in shown.drop(1)) {
                addRecipeRow(binding, recipe, items, pantryKeys, false, false)
            }
        } else {
            var showAuthor = false
            var showMenu = false
            if (binding.filterOfficial.isSelected) {
                shown = viewModel.official(recipes)
                emptyMessage = R.string.recipes_empty_official
            } else if (binding.filterCommunity.isSelected) {
                shown = viewModel.community(recipes)
                emptyMessage = R.string.recipes_empty_community
                showAuthor = true
            } else {
                shown = viewModel.mine(recipes)
                emptyMessage = R.string.recipes_empty_mine
                showMenu = true
            }
            for (recipe in shown) {
                addRecipeRow(binding, recipe, items, pantryKeys, showAuthor, showMenu)
            }
        }

        binding.progress.isVisible = loading && recipes.isEmpty()

        if (shown.isEmpty() && !loading) {
            if (viewModel.hasError.value == true) {
                binding.tvEmpty.text = getString(R.string.msg_recipes_error)
            } else {
                binding.tvEmpty.text = getString(emptyMessage)
            }
            binding.tvEmpty.isVisible = true
        } else {
            binding.tvEmpty.isVisible = false
        }
    }

    private fun showBestRecipe(binding: FragmentRecipesBinding, recipe: Recipe, items: List<PantryItem>, pantryKeys: Set<String>) {
        val card = binding.bestCard

        RecipeImage.show(recipe.image, card.ivBestImage, card.ivBestIcon)
        card.tvBestName.text = recipe.title
        showLike(card.ivBestLike, card.tvBestLikes, recipe)
        card.btnBestLike.setOnClickListener {
            viewModel.toggleLike(recipe)
        }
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
        card.progressBestHave.setProgressCompat(percent, true)

        card.root.setOnClickListener {
            openRecipe(recipe)
        }
        card.root.isVisible = true
    }

    private fun addRecipeRow(binding: FragmentRecipesBinding, recipe: Recipe, items: List<PantryItem>, pantryKeys: Set<String>, showAuthor: Boolean, showMenu: Boolean) {
        val row = ItemRecipeBinding.inflate(layoutInflater, binding.recipeList, false)

        RecipeImage.show(recipe.image, row.ivRecipeImage, row.ivRecipeIcon)
        row.tvRecipeName.text = recipe.title
        showLike(row.ivRecipeLike, row.tvRecipeLikes, recipe)
        row.btnRecipeLike.setOnClickListener {
            viewModel.toggleLike(recipe)
        }
        val have = RecipeMatcher.countHave(recipe, pantryKeys)
        val total = RecipeMatcher.countKnown(recipe)
        row.tvRecipeDetails.text = getString(R.string.recipe_list_details, recipe.timeMinutes, have, total)

        val saves = RecipeMatcher.countExpiring(recipe, items)
        row.tvRecipeSaves.text = getString(R.string.recipe_saves_expiring, saves)
        row.tvRecipeSaves.isVisible = saves > 0

        if (showAuthor) {
            row.tvAuthorInitials.text = initials(recipe.authorName)
            row.tvAuthorName.text = recipe.authorName
            row.authorRow.isVisible = true
        }

        if (showMenu) {
            row.btnMore.isVisible = true
            row.btnMore.setOnClickListener {
                showOptions(recipe)
            }
        }

        row.root.setOnClickListener {
            openRecipe(recipe)
        }

        binding.recipeList.addView(row.root)
    }

    private fun showOptions(recipe: Recipe) {
        val sheet = BottomSheetDialog(requireContext(), R.style.ThemeOverlay_SobraZero_Sheet)
        val sheetBinding = SheetRecipeOptionsBinding.inflate(layoutInflater)
        sheet.setContentView(sheetBinding.root)

        sheetBinding.tvRecipeName.text = recipe.title

        sheetBinding.btnEdit.setOnClickListener {
            sheet.dismiss()
            val args = Bundle()
            args.putString("recipeId", recipe.id)
            findNavController().navigate(R.id.action_recipes_to_form, args)
        }

        sheetBinding.btnDelete.setOnClickListener {
            sheet.dismiss()
            confirmDelete(recipe)
        }

        sheetBinding.btnCancel.setOnClickListener {
            sheet.dismiss()
        }

        sheet.show()
    }

    private fun confirmDelete(recipe: Recipe) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.recipe_delete_title)
            .setMessage(getString(R.string.recipe_delete_message, recipe.title))
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_erase) { _, _ ->
                viewModel.delete(recipe)
            }
            .show()
    }

    private fun openRecipe(recipe: Recipe) {
        val args = Bundle()
        args.putString("recipeId", recipe.id)
        findNavController().navigate(R.id.action_recipes_to_detail, args)
    }

    private fun showLike(icon: ImageView, count: TextView, recipe: Recipe) {
        if (viewModel.isLiked(recipe)) {
            icon.setImageResource(R.drawable.ic_heart_filled)
        } else {
            icon.setImageResource(R.drawable.ic_heart_outline)
        }
        count.text = recipe.likedBy.size.toString()
    }

    private fun slideUp(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = 16 * resources.displayMetrics.density
        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(550)
            .setInterpolator(PathInterpolator(0.2f, 0.8f, 0.2f, 1f))
    }
}
