package com.codenytra.amme.clueguard.features.password


import clueguard.shared.generated.resources.*
import org.jetbrains.compose.resources.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ClueGuardRed = Color(0xFFFF2D42)
private val ClueGuardDarkRed = Color(0xFF98111E)

@Composable
fun PasswordStrengthIndicator(
    analysis: PasswordAnalysis,
    modifier: Modifier = Modifier
) {
    val strengthColor = when (analysis.score) {
        0, 1 -> ClueGuardRed
        2 -> Color(0xFFFFA726)
        3 -> Color(0xFF8BC34A)
        else -> Color(0xFF4CAF50)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(Res.string.strength_title),
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                text = stringResource(analysis.label),
                style = MaterialTheme.typography.labelLarge,
                color = strengthColor
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(4) { index ->

                val active = index < analysis.score

                Spacer(
                    modifier = Modifier
                        .weight(1f)
                        .height(7.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (active) strengthColor
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                )
            }
        }

        if (analysis.suggestions.isNotEmpty()) {

            Text(
                text = stringResource(Res.string.strength_suggestions),
                style = MaterialTheme.typography.titleSmall
            )

            analysis.suggestions.forEach { suggestion ->

                Row(
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "•",
                        color = ClueGuardRed
                    )

                    Spacer(Modifier.width(8.dp))

                    Text(
                        text = stringResource(suggestion),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}