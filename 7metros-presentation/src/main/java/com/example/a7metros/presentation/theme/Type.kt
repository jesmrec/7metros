package com.example.a7metros.presentation.theme

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

// Set of Material typography styles to start with
val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    )
    /* Other default text styles to override
     * titleLarge = TextStyle(
     *     fontFamily = FontFamily.Default,
     *     fontWeight = FontWeight.Normal,
     *     fontSize = 22.sp,
     *     lineHeight = 28.sp,
     *     letterSpacing = 0.sp
     * ),
     * labelSmall = TextStyle(
     *     fontFamily = FontFamily.Default,
     *     fontWeight = FontWeight.Medium,
     *     fontSize = 11.sp,
     *     lineHeight = 16.sp,
     *     letterSpacing = 0.5.sp
     * )
     */
)

// Purpose-named styles for the resultados screen's match row, not Typography slots - see
// design.md's Decisions. Color is left unset here (Type.kt isn't a composable context) and
// applied at the call site via MaterialTheme.colorScheme.
val teamNameText = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Medium,
    fontSize = 14.sp,
    lineHeight = 20.sp,
)

// "tnum" gives every digit the same advance width, so differing score digit counts don't
// shift the center column's effective width from row to row.
val matchScoreText = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 24.sp,
    fontFeatureSettings = "tnum",
)

val matchStatusText = TextStyle(
    fontFamily = FontFamily.Default,
    fontWeight = FontWeight.Normal,
    fontSize = 12.sp,
    lineHeight = 16.sp,
)

// Tabular digits should keep each score's "-" separator at the same horizontal offset
// regardless of digit count - inspect this preview to confirm "9 - 10" and "22 - 20" align.
@Preview(showBackground = true)
@Composable
private fun MatchScoreTextTabularDigitsPreview() {
    Column {
        Text(text = "9 - 10", style = matchScoreText)
        Text(text = "22 - 20", style = matchScoreText)
    }
}
