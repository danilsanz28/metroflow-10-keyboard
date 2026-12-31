// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import helium314.keyboard.keyboard.KeyboardTypeface
import helium314.keyboard.latin.R

@Composable
fun Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val base = Typography()
    val selawik = KeyboardTypeface.selawikFontFamily
    val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(LocalContext.current)
        else dynamicLightColorScheme(LocalContext.current)
    } else {
        // todo (later): more colors
        if (dark) darkColorScheme(
            primary = colorResource(R.color.accent),
        )
        else lightColorScheme(
            primary = colorResource(R.color.accent)
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            displayLarge = base.displayLarge.copy(fontFamily = selawik),
            displayMedium = base.displayMedium.copy(fontFamily = selawik),
            displaySmall = base.displaySmall.copy(fontFamily = selawik),
            headlineLarge = base.headlineLarge.copy(fontFamily = selawik),
            headlineMedium = base.headlineMedium.copy(fontFamily = selawik),
            headlineSmall = base.headlineSmall.copy(fontFamily = selawik),
            titleLarge = base.titleLarge.copy(fontFamily = selawik, fontWeight = FontWeight.SemiBold),
            titleMedium = base.titleMedium.copy(fontFamily = selawik, fontWeight = FontWeight.SemiBold),
            titleSmall = base.titleSmall.copy(fontFamily = selawik, fontWeight = FontWeight.SemiBold),
            bodyLarge = base.bodyLarge.copy(fontFamily = selawik),
            bodyMedium = base.bodyMedium.copy(fontFamily = selawik),
            bodySmall = base.bodySmall.copy(fontFamily = selawik),
            labelLarge = base.labelLarge.copy(fontFamily = selawik),
            labelMedium = base.labelMedium.copy(fontFamily = selawik),
            labelSmall = base.labelSmall.copy(fontFamily = selawik),
        ),
        //shapes = Shapes(),
        content = content
    )
}

const val previewDark = true
