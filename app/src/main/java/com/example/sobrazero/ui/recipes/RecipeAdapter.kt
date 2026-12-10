package com.example.sobrazero.ui.recipes

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sobrazero.data.local.SampleRecipes
import com.example.sobrazero.databinding.ItemRecipeBinding
import android.os.Bundle
import androidx.navigation.findNavController
import com.example.sobrazero.R

class RecipeHolder(val binding: ItemRecipeBinding) : RecyclerView.ViewHolder(binding.root)

class RecipeAdapter : RecyclerView.Adapter<RecipeHolder>() {

    private val recipes = SampleRecipes.list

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

        holder.binding.tvRecipeName.text = recipe.title
        holder.binding.tvRecipeDetails.text = "${recipe.timeMinutes} min · ${recipe.ingredients.size} ingredientes"
        holder.binding.root.setOnClickListener {
            val args = Bundle()
            args.putString("recipeId", recipe.id)
            it.findNavController().navigate(R.id.action_recipes_to_detail, args)
        }
    }
}