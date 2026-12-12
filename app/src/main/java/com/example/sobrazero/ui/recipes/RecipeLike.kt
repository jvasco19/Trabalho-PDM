package com.example.sobrazero.ui.recipes

import android.widget.ImageView
import android.widget.TextView
import com.example.sobrazero.R
import com.example.sobrazero.data.model.Recipe

fun showLike(icon: ImageView, count: TextView, recipe: Recipe, liked: Boolean) {
    if (liked) {
        icon.setImageResource(R.drawable.ic_heart_filled)
    } else {
        icon.setImageResource(R.drawable.ic_heart_outline)
    }
    count.text = recipe.likedBy.size.toString()
}
