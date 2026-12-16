package com.gusdlcj.amatl

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight

@OptIn(ExperimentalTextApi::class)
private fun vf(res: Int, w: Int) =
    Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

val DMSans = FontFamily(
    vf(R.font.dmsans, 400), vf(R.font.dmsans, 500), vf(R.font.dmsans, 600), vf(R.font.dmsans, 700)
)

val Literata = FontFamily(
    vf(R.font.literata, 400), vf(R.font.literata, 500), vf(R.font.literata, 600)
)

private fun TextStyle.dm() = copy(fontFamily = DMSans)

val AmatlTypography: Typography = Typography().let { t ->
    t.copy(
        displayLarge = t.displayLarge.dm(), displayMedium = t.displayMedium.dm(), displaySmall = t.displaySmall.dm(),
        headlineLarge = t.headlineLarge.dm(), headlineMedium = t.headlineMedium.dm(), headlineSmall = t.headlineSmall.dm(),
        titleLarge = t.titleLarge.dm(), titleMedium = t.titleMedium.dm(), titleSmall = t.titleSmall.dm(),
        bodyLarge = t.bodyLarge.dm(), bodyMedium = t.bodyMedium.dm(), bodySmall = t.bodySmall.dm(),
        labelLarge = t.labelLarge.dm(), labelMedium = t.labelMedium.dm(), labelSmall = t.labelSmall.dm()
    )
}
