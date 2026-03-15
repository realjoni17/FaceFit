package com.example.facefit.utils


object ValidationUtils {

    fun validateEmail(email: String): String? {
        if (email.isBlank()) return "Email is required"
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            return "Please enter a valid email"
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.isBlank()) return "Password is required"
        if (password.length < 8) return "Password must be at least 8 characters"
        if (!password.any { it.isDigit() }) return "Password must contain at least one number"
        return null
    }

    fun validateDisplayName(name: String): String? {
        if (name.isBlank()) return "Name is required"
        if (name.length < 2) return "Name must be at least 2 characters"
        if (name.length > 30) return "Name must be under 30 characters"
        return null
    }
}
