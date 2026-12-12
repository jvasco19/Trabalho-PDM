package com.example.sobrazero.ui.home

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.sobrazero.R
import com.example.sobrazero.data.local.PantryItem
import com.example.sobrazero.databinding.ItemExpiringBinding
import androidx.core.view.isVisible

class ExpiringHolder(val binding: ItemExpiringBinding) : RecyclerView.ViewHolder(binding.root)

class ExpiringAdapter : RecyclerView.Adapter<ExpiringHolder>() {

    private var items: List<PantryItem> = emptyList()

    fun submit(newItems: List<PantryItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpiringHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemExpiringBinding.inflate(inflater, parent, false)
        return ExpiringHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpiringHolder, position: Int) {
        val item = items[position]
        val binding = holder.binding
        val context = binding.root.context
        val days = item.daysLeft()

        binding.tvName.text = item.name

        if (item.quantity == null) {
            binding.tvQuantity.isVisible = false
        } else {
            binding.tvQuantity.text = item.quantity
            binding.tvQuantity.isVisible = true
        }

        if (days == 0L) {
            binding.tvWhen.text = context.getString(R.string.expiring_today)
        } else if (days == 1L) {
            binding.tvWhen.text = context.getString(R.string.expiring_tomorrow)
        } else {
            binding.tvWhen.text = context.getString(R.string.expiring_in_days, days.toInt())
        }

        var textColor = R.color.sz_amber
        var backgroundColor = R.color.sz_amber_light
        if (days <= 2) {
            textColor = R.color.sz_red
            backgroundColor = R.color.sz_red_light
        }
        binding.tvWhen.setTextColor(context.getColor(textColor))
        binding.tvWhen.backgroundTintList = ColorStateList.valueOf(context.getColor(backgroundColor))

        val percent = ((7 - days) * 100 / 7).toInt()
        binding.progress.progress = percent
        binding.progress.setIndicatorColor(context.getColor(textColor))
    }
}