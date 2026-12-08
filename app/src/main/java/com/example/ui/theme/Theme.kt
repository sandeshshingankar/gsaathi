package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.InterfaceLanguage

@Immutable
data class GSaathiSpacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp,
    val minTouchTarget: Dp = 48.dp,
    val contentMaxWidth: Dp = 640.dp,
    val formMaxWidth: Dp = 600.dp,
)

@Immutable
data class GSaathiExtendedColors(
    val secondaryText: Color,
    val userChatBubble: Color,
    val onUserChatBubble: Color,
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val navyCardBg: Color,
    val navyCardAccent: Color,
    val tealCardBg: Color,
    val tealCardAccent: Color,
    val scholarshipCardBg: Color,
    val scholarshipCardAccent: Color,
    val scholarshipOnAccent: Color,
    val farmerCardBg: Color,
    val farmerCardAccent: Color,
    val farmerOnAccent: Color,
    val eligibilityCardBg: Color,
    val eligibilityCardAccent: Color,
    val eligibilityOnAccent: Color,
    val applyCardBg: Color,
    val applyCardAccent: Color,
    val applyOnAccent: Color,
    val surfaceContainerLow: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
)

private val LightExtendedColors = GSaathiExtendedColors(
    secondaryText = LightSecondaryText,
    userChatBubble = LightUserChatBubble,
    onUserChatBubble = LightOnUserChatBubble,
    success = LightSuccess,
    onSuccess = LightOnSuccess,
    successContainer = LightSuccessContainer,
    onSuccessContainer = LightOnSuccessContainer,
    warning = LightWarning,
    onWarning = LightOnWarning,
    warningContainer = LightWarningContainer,
    onWarningContainer = LightOnWarningContainer,
    navyCardBg = LightPrimaryContainer,
    navyCardAccent = LightPrimary,
    tealCardBg = LightSecondaryContainer,
    tealCardAccent = LightSecondary,
    scholarshipCardBg = LightScholarshipCardBg,
    scholarshipCardAccent = LightScholarshipCardAccent,
    scholarshipOnAccent = LightScholarshipOnAccent,
    farmerCardBg = LightFarmerCardBg,
    farmerCardAccent = LightFarmerCardAccent,
    farmerOnAccent = LightFarmerOnAccent,
    eligibilityCardBg = LightEligibilityCardBg,
    eligibilityCardAccent = LightEligibilityCardAccent,
    eligibilityOnAccent = LightEligibilityOnAccent,
    applyCardBg = LightApplyCardBg,
    applyCardAccent = LightApplyCardAccent,
    applyOnAccent = LightApplyOnAccent,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
)

private val DarkExtendedColors = GSaathiExtendedColors(
    secondaryText = DarkSecondaryText,
    userChatBubble = DarkUserChatBubble,
    onUserChatBubble = DarkOnUserChatBubble,
    success = DarkSuccess,
    onSuccess = DarkOnSuccess,
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkOnSuccessContainer,
    warning = DarkWarning,
    onWarning = DarkOnWarning,
    warningContainer = DarkWarningContainer,
    onWarningContainer = DarkOnWarningContainer,
    navyCardBg = DarkPrimaryContainer,
    navyCardAccent = DarkPrimary,
    tealCardBg = DarkSecondaryContainer,
    tealCardAccent = DarkSecondary,
    scholarshipCardBg = DarkScholarshipCardBg,
    scholarshipCardAccent = DarkScholarshipCardAccent,
    scholarshipOnAccent = DarkScholarshipOnAccent,
    farmerCardBg = DarkFarmerCardBg,
    farmerCardAccent = DarkFarmerCardAccent,
    farmerOnAccent = DarkFarmerOnAccent,
    eligibilityCardBg = DarkEligibilityCardBg,
    eligibilityCardAccent = DarkEligibilityCardAccent,
    eligibilityOnAccent = DarkEligibilityOnAccent,
    applyCardBg = DarkApplyCardBg,
    applyCardAccent = DarkApplyCardAccent,
    applyOnAccent = DarkApplyOnAccent,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
)

val LocalGSaathiColors = staticCompositionLocalOf { LightExtendedColors }
val LocalGSaathiSpacing = staticCompositionLocalOf { GSaathiSpacing() }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceContainerLow,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainerLow,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
)

val GSaathiShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GSaathiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    interfaceLanguage: InterfaceLanguage = InterfaceLanguage.ENGLISH,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val spacing = GSaathiSpacing()
    val typography = gsaathiTypographyFor(interfaceLanguage)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalGSaathiColors provides extendedColors,
        LocalGSaathiSpacing provides spacing,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = GSaathiShapes,
            content = content,
        )
    }
}
