package com.example.sobrazero.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sobrazero.databinding.ItemRecipeBinding
import com.example.sobrazero.R
import com.example.sobrazero.data.model.Recipe

class RecipeHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

class RecipeAdapter(
    private val onRecipeClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipeHolder>() {

    private var recipes: List<Recipe> = emptyList()
    private var pantryKeys: Set<String> = emptySet()

    fun submit(newRecipes: List<Recipe>, newPantryKeys: Set<String>) {
        recipes = newRecipes
        pantryKeys = newPantryKeys
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return recipes.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemRecipeBinding.inflate(inflater, parent, false)
        return RecipeHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeHolder, position: Int) {
        val recipe = recipes[position]
        val context = holder.binding.root.context

        holder.binding.tvRecipeName.text = recipe.title
        val have = RecipeMatcher.countHave(recipe, pantryKeys)
        val total = RecipeMatcher.countKnown(recipe)
        holder.binding.tvRecipeDetails.text =
            context.getString(R.string.recipe_list_details, recipe.timeMinutes, have, total)

        holder.binding.root.setOnClickListener {
            onRecipeClick(recipe)
        }
    }
}