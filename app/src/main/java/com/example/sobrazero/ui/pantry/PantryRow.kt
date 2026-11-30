package com.example.sobrazero.ui.pantry

import com.example.sobrazero.data.local.PantryItem

/** Uma linha da lista da despensa */
data class PantryRow(
    val titleRes: Int? = null,
    val item: PantryItem? = null
)
