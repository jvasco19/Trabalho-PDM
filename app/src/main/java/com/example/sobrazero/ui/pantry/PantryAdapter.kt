package com.example.sobrazero.ui.pantry

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.example.sobrazero.R
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.databinding.ItemPantryBinding
import com.example.sobrazero.databinding.ItemPantryHeaderBinding
import java.time.LocalDate

private const val TYPE_HEADER = 0
private const val TYPE_ITEM = 1

/**
 * Liga as linhas da despensa às views da lista
 * onItemClick: o que fazer quando se toca num produto
 * */
class PantryAdapter(
    private val onItemClick: (PantryItem) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    // as views de cada tipo de linha
    class HeaderHolder(val binding: ItemPantryHeaderBinding) : RecyclerView.ViewHolder(binding.root)
    class ItemHolder(val binding: ItemPantryBinding) : RecyclerView.ViewHolder(binding.root)

    private var rows: List<PantryRow> = emptyList()

    // troca as linhas e redesenha a lista
    fun submit(newRows: List<PantryRow>) {
        rows = newRows
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return rows.size
    }

    // que tipo de linha está nesta posição
    override fun getItemViewType(position: Int): Int {
        if (rows[position].titleRes != null) {
            return TYPE_HEADER
        }
        return TYPE_ITEM
    }

    // Cria as views de uma linha nova
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        if (viewType == TYPE_HEADER) {
            return HeaderHolder(ItemPantryHeaderBinding.inflate(inflater, parent, false))
        }
        return ItemHolder(ItemPantryBinding.inflate(inflater, parent, false))
    }

    // Preenche uma linha com os dados da posição
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val row = rows[position]

        if (holder is HeaderHolder) {
            val titleRes = row.titleRes
            if (titleRes != null)
                holder.binding.tvTitle.setText(titleRes)
        }

        if (holder is ItemHolder) {
            val item = row.item
            if (item != null) {
                bindItem(holder.binding, item)
                holder.binding.root.setBackgroundResource(cardBackground(position))
            }
        }
    }
    private fun cardBackground(position: Int): Int {
        var isFirst = false
        if (position == 0 || rows[position - 1].item == null) {
            isFirst = true
        }

        var isLast = false
        if (position == rows.size - 1 || rows[position + 1].item == null) {
            isLast = true
        }

        if (isFirst && isLast) {
            return R.drawable.bg_card
        }
        if (isFirst) {
            return R.drawable.bg_card_top
        }
        if (isLast) {
            return R.drawable.bg_card_bottom
        }
        return R.drawable.bg_card_middle
    }

    private fun bindItem(binding: ItemPantryBinding, item: PantryItem) {
        val context = binding.root.context

        binding.root.setOnClickListener {
            onItemClick(item)
        }

        val date = LocalDate.ofEpochDay(item.expiryDate)
        val months = context.resources.getStringArray(R.array.months_short)
        binding.tvDay.text = date.dayOfMonth.toString()
        binding.tvMonth.text = months[date.monthValue - 1]

        binding.tvName.text = item.name
        val details = detailsText(item)
        binding.tvDetails.text = details
        binding.tvDetails.isVisible = details.isNotEmpty()

        val days = item.daysLeft()
        binding.tvDaysLeft.text = daysText(context, days)

        var textColor = R.color.sz_green_text
        var backgroundColor = R.color.sz_green_light
        var nameColor = R.color.sz_text
        var detailsColor = R.color.sz_text_secondary
        if (days < 0) {
            textColor = R.color.sz_hint
            backgroundColor = R.color.sz_divider
            nameColor = R.color.sz_hint
            detailsColor = R.color.sz_hint
        } else if (days <= 2) {
            textColor = R.color.sz_red
            backgroundColor = R.color.sz_red_light
        } else if (days <= 7) {
            textColor = R.color.sz_amber
            backgroundColor = R.color.sz_amber_light
        }

        binding.badge.backgroundTintList = ColorStateList.valueOf(context.getColor(backgroundColor))
        binding.tvDay.setTextColor(context.getColor(textColor))
        binding.tvMonth.setTextColor(context.getColor(textColor))
        binding.tvDaysLeft.setTextColor(context.getColor(textColor))
        binding.tvName.setTextColor(context.getColor(nameColor))
        binding.tvDetails.setTextColor(context.getColor(detailsColor))
    }

    private fun detailsText(item: PantryItem): String {
        val parts = mutableListOf<String>()
        if (item.category != null)
            parts.add(item.category)
        if (item.quantity != null)
            parts.add(item.quantity)

        return parts.joinToString(" · ")
    }

    private fun daysText(context: Context, days: Long): String {
        if (days < 0)
            return context.getString(R.string.days_expired)
        if (days == 0L)
            return context.getString(R.string.days_today)
        if (days == 1L)
            return context.getString(R.string.days_tomorrow)
        if (days < 60)
            return context.getString(R.string.days_left, days.toInt())

        return context.getString(R.string.months_left, (days / 30).toInt())
    }

}