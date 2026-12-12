package com.example.sobrazero.ui

fun initials(name: String): String {
    val words = name.trim().split(" ")
    val firstName = words[0]

    var initials = ""
    if (firstName.isNotEmpty()) {
        initials += firstName[0]
    }
    if (words.size > 1) {
        initials += words[words.size - 1][0]
    }
    return initials.uppercase()
}
