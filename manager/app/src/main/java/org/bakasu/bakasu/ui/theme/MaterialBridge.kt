package org.bakasu.bakasu.ui.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import com.materialkolor.dynamicColorScheme

/**
 * Transitional Material 3 theme for screens that have not been migrated to MIUIX yet.
 *
 * It is fed by the same seed color as the MIUIX theme, so unmigrated screens keep matching the
 * MIUIX palette. Delete this file once the last screen moves over.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun MaterialBridge(
    seedColor: Int,
    darkTheme: Boolean,
    themeConfig: ThemeConfig,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(seedColor, darkTheme, themeConfig.dynamicPaletteStyle, themeConfig.dynamicColorSpec) {
        dynamicColorScheme(
            seedColor = Color(seedColor),
            isDark = darkTheme,
            style = themeConfig.dynamicPaletteStyle,
            specVersion = themeConfig.dynamicColorSpec,
        )
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = materialTypography(themeConfig, darkTheme),
        content = content,
    )
}

/** Default M3 typography, with an outline shadow on every style while high-contrast mode is on. */
@Composable
private fun materialTypography(themeConfig: ThemeConfig, darkTheme: Boolean): Typography {
    val typography = Typography()
    if (!themeConfig.isHighContrastMode) return typography

    val shadow = Shadow(
        offset = Offset(1.5f, 1.5f),
        blurRadius = 0f,
        color = if (darkTheme) Color.Black.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f),
    )
    fun TextStyle.outlined() = copy(shadow = shadow)

    return typography.copy(
        displayLarge = typography.displayLarge.outlined(),
        displayMedium = typography.displayMedium.outlined(),
        displaySmall = typography.displaySmall.outlined(),
        headlineLarge = typography.headlineLarge.outlined(),
        headlineMedium = typography.headlineMedium.outlined(),
        headlineSmall = typography.headlineSmall.outlined(),
        titleLarge = typography.titleLarge.outlined(),
        titleMedium = typography.titleMedium.outlined(),
        titleSmall = typography.titleSmall.outlined(),
        bodyLarge = typography.bodyLarge.outlined(),
        bodyMedium = typography.bodyMedium.outlined(),
        bodySmall = typography.bodySmall.outlined(),
        labelLarge = typography.labelLarge.outlined(),
        labelMedium = typography.labelMedium.outlined(),
        labelSmall = typography.labelSmall.outlined(),
        displayLargeEmphasized = typography.displayLargeEmphasized.outlined(),
        displayMediumEmphasized = typography.displayMediumEmphasized.outlined(),
        displaySmallEmphasized = typography.displaySmallEmphasized.outlined(),
        headlineLargeEmphasized = typography.headlineLargeEmphasized.outlined(),
        headlineMediumEmphasized = typography.headlineMediumEmphasized.outlined(),
        headlineSmallEmphasized = typography.headlineSmallEmphasized.outlined(),
        titleLargeEmphasized = typography.titleLargeEmphasized.outlined(),
        titleMediumEmphasized = typography.titleMediumEmphasized.outlined(),
        titleSmallEmphasized = typography.titleSmallEmphasized.outlined(),
        bodyLargeEmphasized = typography.bodyLargeEmphasized.outlined(),
        bodyMediumEmphasized = typography.bodyMediumEmphasized.outlined(),
        bodySmallEmphasized = typography.bodySmallEmphasized.outlined(),
        labelLargeEmphasized = typography.labelLargeEmphasized.outlined(),
        labelMediumEmphasized = typography.labelMediumEmphasized.outlined(),
        labelSmallEmphasized = typography.labelSmallEmphasized.outlined(),
    )
}
