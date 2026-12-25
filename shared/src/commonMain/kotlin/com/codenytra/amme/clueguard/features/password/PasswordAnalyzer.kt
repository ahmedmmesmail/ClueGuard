package com.codenytra.amme.clueguard.features.password

import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.StringResource


data class PasswordAnalysis(
    val score: Int,
    val label: StringResource,
    val suggestions: List<StringResource>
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
                label = Res.string.strength_none,
                suggestions = listOf(
                    Res.string.tip_enter
                )
            )
        }

        var score = 0

        val suggestions = mutableListOf<StringResource>()

        val hasLowercase = password.any { it.isLowerCase() }
        val hasUppercase = password.any { it.isUpperCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSymbol = password.any { !it.isLetterOrDigit() }

        // Length
        if (password.length >= 8) {
            score++
        } else {
            suggestions.add(Res.string.tip_length_8)
        }

        if (password.length >= 12) {
            score++
        } else {
            suggestions.add(Res.string.tip_length_12)
        }

        // Character diversity
        if (hasLowercase && hasUppercase) {
            score++
        } else {
            suggestions.add(Res.string.tip_mixed_case)
        }

        if (hasDigit && hasSymbol) {
            score++
        } else {
            suggestions.add(Res.string.tip_digits_symbols)
        }

        // Avoid simple repeated patterns
        val hasRepeatedCharacters =
            password.length >= 3 &&
                    password.all { it == password.first() }

        if (hasRepeatedCharacters) {
            score = 0
            suggestions.add(Res.string.tip_repeated)
        }

        val label = when (score) {
            0 -> Res.string.strength_very_weak
            1 -> Res.string.strength_weak
            2 -> Res.string.strength_fair
            3 -> Res.string.strength_good
            else -> Res.string.strength_strong
        }

        if (suggestions.isEmpty()) {
            suggestions.add(Res.string.tip_all_good)
        }

        return PasswordAnalysis(
            score = score,
            label = label,
            suggestions = suggestions
        )
    }
}