package com.codenytra.amme.clueguard.features.password


data class PasswordAnalysis(
    val score: Int,
    val label: String,
    val suggestions: List<String>
) {
    val progress: Float
        get() = score / 4f

    val isStrong: Boolean
        get() = score >= 3
}

object PasswordAnalyzer {

    fun analyze(password: String): PasswordAnalysis {

        if (password.isEmpty()) {
            return PasswordAnalysis(
                score = 0,
                label = "No password",
                suggestions = listOf(
                    "Enter a password to analyze its strength."
                )
            )
        }

        var score = 0

        val suggestions = mutableListOf<String>()

        val hasLowercase = password.any { it.isLowerCase() }
        val hasUppercase = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        // Length
        if (password.length >= 8) {
            score++
        } else {
            suggestions.add("Use at least 8 characters.")
        }

        if (password.length >= 12) {
            score++
        } else {
            suggestions.add("Try using 12 or more characters.")
        }

        // Character diversity
        if (hasLowercase && hasUppercase) {
            score++
        } else {
            suggestions.add("Mix uppercase and lowercase letters.")
        }

        if (hasDigit && hasSymbol) {
            score++
        } else {
            suggestions.add("Include numbers and special symbols.")
        }

        // Avoid simple repeated patterns
        val hasRepeatedCharacters =
            password.length >= 3 &&
                    password.all { it == password.first() }

        if (hasRepeatedCharacters) {
            score = 0
            suggestions.add("Avoid repeating the same character.")
        }

        val label = when (score) {
            0 -> "Very Weak"
            1 -> "Weak"
            2 -> "Fair"
            3 -> "Good"
            else -> "Strong"
        }

        if (suggestions.isEmpty()) {
            suggestions.add("Your password meets all basic strength checks.")
        }

        return PasswordAnalysis(
            score = score,
            label = label,
            suggestions = suggestions
        )
    }
}