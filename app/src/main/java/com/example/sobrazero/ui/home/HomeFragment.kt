package com.example.sobrazero.ui.home

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.sobrazero.MainActivity
import com.example.sobrazero.R
import com.example.sobrazero.data.repository.AuthRepository
import com.example.sobrazero.databinding.FragmentHomeBinding
import java.time.LocalDate
import java.time.LocalTime

class HomeFragment : Fragment(R.layout.fragment_home) {

    private val viewModel: HomeViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentHomeBinding.bind(view)

        showHeader(binding)

        val adapter = ExpiringAdapter()
        binding.recyclerExpiring.adapter = adapter

        viewModel.items.observe(viewLifecycleOwner) { items ->
            val expiring = viewModel.expiringSoon(items)
            adapter.submit(expiring)

            binding.tvExpiringCount.text = expiring.size.toString()
            if (expiring.size == 1) {
                binding.tvExpiringText.text = getString(R.string.home_expiring_one)
            } else {
                binding.tvExpiringText.text = getString(R.string.home_expiring_many)
            }

            if (expiring.isEmpty()) {
                binding.recyclerExpiring.isVisible = false
                binding.tvExpiringEmpty.isVisible = true
            } else {
                binding.recyclerExpiring.isVisible = true
                binding.tvExpiringEmpty.isVisible = false
            }
        }

        binding.tvAvatar.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_profile)
        }

        binding.btnSeeRecipes.setOnClickListener {
            (requireActivity() as MainActivity).openTab(R.id.recipesFragment)
        }

        binding.tvSeePantry.setOnClickListener {
            (requireActivity() as MainActivity).openTab(R.id.pantryFragment)
        }
    }

    private fun showHeader(binding: FragmentHomeBinding) {
        val today = LocalDate.now()
        val weekdays = resources.getStringArray(R.array.weekdays)
        val months = resources.getStringArray(R.array.months_long)
        val weekday = weekdays[today.dayOfWeek.value - 1]
        val month = months[today.monthValue - 1]
        binding.tvDate.text = getString(R.string.home_date, weekday, today.dayOfMonth, month)

        val hour = LocalTime.now().hour
        var greeting = getString(R.string.greeting_evening)
        if (hour < 12) {
            greeting = getString(R.string.greeting_morning)
        } else if (hour < 20) {
            greeting = getString(R.string.greeting_afternoon)
        }

        val user = AuthRepository().currentUser()
        var name = ""
        if (user != null) {
            name = user.name
        }

        val words = name.trim().split(" ")
        val firstName = words[0]

        if (firstName.isEmpty()) {
            binding.tvGreeting.text = greeting
        } else {
            binding.tvGreeting.text = getString(R.string.greeting_with_name, greeting, firstName)
        }

        var initials = ""
        if (firstName.isNotEmpty()) {
            initials += firstName[0]
        }
        if (words.size > 1) {
            initials += words[words.size - 1][0]
        }
        binding.tvAvatar.text = initials.uppercase()
    }
}