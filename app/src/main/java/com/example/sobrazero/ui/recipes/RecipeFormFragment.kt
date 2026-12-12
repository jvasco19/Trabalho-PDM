package com.example.sobrazero.ui.recipes

import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.R
import com.example.sobrazero.data.model.IngredientList
import com.example.sobrazero.data.model.RecipeIngredient
import com.example.sobrazero.databinding.FragmentRecipeFormBinding
import com.example.sobrazero.databinding.ItemRecipeFormIngredientBinding
import com.example.sobrazero.databinding.ItemRecipeFormStepBinding
import com.example.sobrazero.databinding.SheetRecipePublishedBinding
import com.google.android.material.bottomsheet.BottomSheetDialog

class RecipeFormFragment : Fragment(R.layout.fragment_recipe_form) {

    private val viewModel: RecipeFormViewModel by viewModels()

    private var time = 30
    private var servings = 4
    private var editing = false

    private var publishedSheet: BottomSheetDialog? = null

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                val text = RecipeImage.toText(requireContext(), uri)
                if (text == null) {
                    Toast.makeText(requireContext(), R.string.msg_image_error, Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.setImage(text)
                }
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentRecipeFormBinding.bind(view)

        val names = mutableListOf<String>()
        for (ingredient in IngredientList.all) {
            names.add(getString(ingredient.nameRes))
        }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
        binding.dropdownIngredient.setAdapter(adapter)

        slideUp(binding.content)

        var recipeId = ""
        val args = arguments
        if (args != null) {
            recipeId = args.getString("recipeId", "")
        }
        if (recipeId.isNotEmpty()) {
            editing = true
            binding.tvTitle.text = getString(R.string.screen_edit_recipe)
            binding.btnSave.text = getString(R.string.action_save_changes)
            binding.btnSave.setIconResource(R.drawable.ic_check)
            viewModel.load(recipeId)
        }

        showTime(binding)
        showServings(binding)

        binding.btnClose.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnPickImage.setOnClickListener {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnRemoveImage.setOnClickListener {
            viewModel.removeImage()
        }

        binding.btnTimeMinus.setOnClickListener {
            viewModel.changeTime(-5)
        }

        binding.btnTimePlus.setOnClickListener {
            viewModel.changeTime(5)
        }

        binding.btnServingsMinus.setOnClickListener {
            viewModel.changeServings(-1)
        }

        binding.btnServingsPlus.setOnClickListener {
            viewModel.changeServings(1)
        }

        binding.btnAddIngredient.setOnClickListener {
            addIngredient(binding)
        }

        binding.btnAddStep.setOnClickListener {
            val added = viewModel.addStep(binding.etStep.text.toString())
            if (added) {
                binding.etStep.setText("")
            }
        }

        binding.etTitle.doAfterTextChanged {
            updateSaveButton(binding)
        }

        binding.btnSave.setOnClickListener {
            viewModel.save(
                binding.etTitle.text.toString(),
                binding.etDescription.text.toString()
            )
        }

        viewModel.ingredients.observe(viewLifecycleOwner) { ingredients ->
            showIngredients(binding, ingredients)
            updateSaveButton(binding)
        }

        viewModel.steps.observe(viewLifecycleOwner) { steps ->
            showSteps(binding, steps)
            updateSaveButton(binding)
        }

        viewModel.image.observe(viewLifecycleOwner) { image ->
            showImage(binding, image)
        }

        viewModel.time.observe(viewLifecycleOwner) { minutes ->
            binding.tvTime.text = getString(R.string.recipe_time_value, minutes)
        }

        viewModel.servings.observe(viewLifecycleOwner) { number ->
            binding.tvServings.text = number.toString()
        }

        viewModel.recipeToFill.observe(viewLifecycleOwner) { recipe ->
            if (recipe != null) {
                binding.etTitle.setText(recipe.title)
                binding.etDescription.setText(recipe.description)
                time = recipe.timeMinutes
                servings = recipe.servings
                showTime(binding)
                showServings(binding)
                viewModel.clearRecipeToFill()
            }
        }

        viewModel.saved.observe(viewLifecycleOwner) { saved ->
            if (saved) {
                showPublished()
            }
        }
    }

    private fun showImage(binding: FragmentRecipeFormBinding, image: String) {
        val bitmap = RecipeImage.toBitmap(image)
        if (bitmap == null) {
            binding.ivImage.visibility = View.GONE
            binding.tvAddImage.visibility = View.VISIBLE
            binding.btnRemoveImage.visibility = View.GONE
        } else {
            binding.ivImage.setImageBitmap(bitmap)
            binding.ivImage.visibility = View.VISIBLE
            binding.tvAddImage.visibility = View.GONE
            binding.btnRemoveImage.visibility = View.VISIBLE
        }
    }

    private fun showTime(binding: FragmentRecipeFormBinding) {
        binding.tvTime.text = getString(R.string.recipe_time_value, time)
    }

    private fun showServings(binding: FragmentRecipeFormBinding) {
        binding.tvServings.text = servings.toString()
    }

    private fun addIngredient(binding: FragmentRecipeFormBinding) {
        val typed = binding.dropdownIngredient.text.toString().trim()

        var key = ""
        for (ingredient in IngredientList.all) {
            if (getString(ingredient.nameRes).equals(typed, ignoreCase = true)) {
                key = ingredient.key
            }
        }
        if (key.isEmpty()) {
            Toast.makeText(requireContext(), R.string.msg_ingredient_unknown, Toast.LENGTH_SHORT).show()
            return
        }

        val added = viewModel.addIngredient(key, binding.etAmount.text.toString())
        if (added) {
            binding.dropdownIngredient.setText("")
            binding.etAmount.setText("")
        } else {
            Toast.makeText(requireContext(), R.string.msg_ingredient_repeated, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showIngredients(binding: FragmentRecipeFormBinding, ingredients: List<RecipeIngredient>) {
        binding.listIngredients.removeAllViews()
        for (ingredient in ingredients) {
            val row = ItemRecipeFormIngredientBinding.inflate(layoutInflater, binding.listIngredients, false)

            val listIngredient = IngredientList.findByKey(ingredient.key)
            if (listIngredient != null) {
                row.tvName.text = getString(listIngredient.nameRes)
            }
            if (ingredient.amount.isBlank()) {
                row.tvAmount.text = getString(R.string.recipe_no_amount)
            } else {
                row.tvAmount.text = ingredient.amount
            }
            row.btnRemove.setOnClickListener {
                viewModel.removeIngredient(ingredient.key)
            }

            binding.listIngredients.addView(row.root)
        }
    }

    private fun showSteps(binding: FragmentRecipeFormBinding, steps: List<String>) {
        binding.listSteps.removeAllViews()
        for (i in steps.indices) {
            val row = ItemRecipeFormStepBinding.inflate(layoutInflater, binding.listSteps, false)
            row.tvNumber.text = (i + 1).toString()
            row.tvText.text = steps[i]
            row.btnRemove.setOnClickListener {
                viewModel.removeStep(i)
            }
            binding.listSteps.addView(row.root)
        }
    }

    private fun updateSaveButton(binding: FragmentRecipeFormBinding) {
        binding.btnSave.isEnabled = viewModel.canSave(binding.etTitle.text.toString())
    }

    private fun showPublished() {
        val sheet = BottomSheetDialog(requireContext())
        val sheetBinding = SheetRecipePublishedBinding.inflate(layoutInflater)
        sheet.setContentView(sheetBinding.root)

        if (editing) {
            sheetBinding.tvTitle.text = getString(R.string.edited_title)
            sheetBinding.tvMessage.text = getString(R.string.edited_message)
        }

        sheetBinding.btnBack.setOnClickListener {
            sheet.dismiss()
        }

        sheet.setOnDismissListener {
            findNavController().popBackStack()
        }

        sheet.show()
        publishedSheet = sheet
        pop(sheetBinding.ivCheck)
    }

    // se o ecrã rodar com o aviso aberto, fecha-o sem voltar atrás
    override fun onDestroyView() {
        super.onDestroyView()
        val sheet = publishedSheet
        if (sheet != null) {
            sheet.setOnDismissListener(null)
            sheet.dismiss()
            publishedSheet = null
        }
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

    private fun pop(view: View) {
        view.alpha = 0f
        view.scaleX = 0.4f
        view.scaleY = 0.4f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(150)
            .setDuration(500)
            .setInterpolator(OvershootInterpolator())
    }
}
