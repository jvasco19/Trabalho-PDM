package com.example.sobrazero.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** Um produto da despensa */
@Entity(tableName = "pantry_item")
data class PantryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val userId: String, // conta a que pertence
    val name: String,
    val brand: String? = null,
    val quantity: String? = null,
    val category: String? = null,
    val barcode: String? = null,
    val ingredientKey: String? = null, // TODO: Preencher mais tarde
    val expiryDate: Long,
    val addedAt: Long = System.currentTimeMillis()
) {
    fun daysLeft(): Long {
        return expiryDate - LocalDate.now().toEpochDay()
    }
}