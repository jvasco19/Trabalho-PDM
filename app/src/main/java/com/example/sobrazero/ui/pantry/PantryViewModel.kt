package com.example.sobrazero.ui.pantry

import android.app.Application
import com.example.sobrazero.R
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.data.repository.PantryRepository

enum class PantryFilter {
    ALL,
    SOON, // proximos 7 dias (inclui os expirados)
    LATER
}

class PantryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PantryRepository(application)

    val items: LiveData<List<PantryItem>> = repository.getAll()

    var query = ""
    var filter = PantryFilter.ALL

    fun isSoon(item: PantryItem): Boolean {
        return item.daysLeft() <= 7
    }

    fun countSoon(items: List<PantryItem>): Int {
        var count = 0
        for (item in items) {
            if (isSoon(item))
                count++
        }
        return count
    }

    fun countLater(items: List<PantryItem>): Int {
        return items.size - countSoon(items)
    }

    fun buildRows(items: List<PantryItem>): List<PantryRow> {
        val expired = mutableListOf<PantryItem>()
        val soon = mutableListOf<PantryItem>()
        val later = mutableListOf<PantryItem>()

        for (item in items) {
            if(!matchesQuery(item))
                continue

            val days = item.daysLeft()
            if (days < 0)
                expired.add(item)
            else if (days <= 7)
                soon.add(item)
            else
                later.add(item)
        }

        val rows = mutableListOf<PantryRow>()
        if (filter != PantryFilter.LATER){
            addSection(rows, R.string.section_expired, expired)
            addSection(rows, R.string.section_soon, soon)
        }
        if (filter != PantryFilter.SOON) {
            addSection(rows, R.string.section_later, later)
        }
        return rows
    }


    // O produto corresponde à pesquisa
    private fun matchesQuery(item: PantryItem): Boolean {
        val text = query.trim()
        if (text.isEmpty())
            return true

        if (item.name.contains(text, ignoreCase = true))
            return true

        val brand = item.brand
        if (brand != null && brand.contains(text, ignoreCase = true))
            return true

        return false
    }

    private fun addSection(rows: MutableList<PantryRow>, titleRes: Int, sectionItems: List<PantryItem>) {
        if (sectionItems.isEmpty())
            return

        rows.add(PantryRow(titleRes = titleRes))
        for (item in sectionItems) {
            rows.add(PantryRow(item = item))
        }
    }
}