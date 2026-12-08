package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Proposed Production Palette
val PrimaryNavy = Color(0xFF0A366B)
val SecondaryTeal = Color(0xFF00695C)
val SuccessGreen = Color(0xFF1B7A24)
val WarningAmber = Color(0xFFB45309)
val ErrorRed = Color(0xFFDC2626)

// Light Theme Tokens
val LightPrimary = PrimaryNavy
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFFEBF2FC)
val LightOnPrimaryContainer = Color(0xFF0A366B)

val LightSecondary = SecondaryTeal
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFE6F4F1)
val LightOnSecondaryContainer = Color(0xFF004D43)

val LightTertiary = PrimaryNavy
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFEBF2FC)
val LightOnTertiaryContainer = Color(0xFF0A366B)

val LightBackground = Color(0xFFFAFBFD)
val LightOnBackground = Color(0xFF0B1F3A)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF0B1F3A)
val LightSurfaceContainerLow = Color(0xFFF3F6FA)
val LightSurfaceContainer = Color(0xFFE8EEF7)
val LightSurfaceContainerHigh = Color(0xFFDCE5F2)
val LightOnSurfaceVariant = Color(0xFF334155)
val LightSecondaryText = Color(0xFF52637A)
val LightOutline = Color(0xFF64748B)        // >= 4.5:1 on white for interactive borders
val LightOutlineVariant = Color(0xFFD6E0EE) // Subtle card dividers

val LightUserChatBubble = Color(0xFFEBF2FC)
val LightOnUserChatBubble = Color(0xFF0B1F3A)

val LightSuccess = SuccessGreen
val LightOnSuccess = Color(0xFFFFFFFF)
val LightSuccessContainer = Color(0xFFEAF6EA)
val LightOnSuccessContainer = Color(0xFF0F5115)

val LightWarning = WarningAmber
val LightOnWarning = Color(0xFFFFFFFF)
val LightWarningContainer = Color(0xFFFFF3E0)
val LightOnWarningContainer = Color(0xFF78350F)

val LightError = ErrorRed
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFEE2E2)
val LightOnErrorContainer = Color(0xFF7F1D1D)

// Dark Theme Tokens (Accessible WCAG AA parity)
val DarkPrimary = Color(0xFF8BB8FF)
val DarkOnPrimary = Color(0xFF06254D)
val DarkPrimaryContainer = Color(0xFF153661)
val DarkOnPrimaryContainer = Color(0xFFEBF2FC)

val DarkSecondary = Color(0xFF4FD1C5)
val DarkOnSecondary = Color(0xFF00332C)
val DarkSecondaryContainer = Color(0xFF0E4740)
val DarkOnSecondaryContainer = Color(0xFFCFF7F2)

val DarkTertiary = Color(0xFF8BB8FF)
val DarkOnTertiary = Color(0xFF06254D)
val DarkTertiaryContainer = Color(0xFF153661)
val DarkOnTertiaryContainer = Color(0xFFEBF2FC)

val DarkBackground = Color(0xFF081224)
val DarkOnBackground = Color(0xFFF1F5F9)
val DarkSurface = Color(0xFF0F1D36)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkSurfaceContainerLow = Color(0xFF162745)
val DarkSurfaceContainer = Color(0xFF1D3154)
val DarkSurfaceContainerHigh = Color(0xFF28406B)
val DarkOnSurfaceVariant = Color(0xFFCBD5E1)
val DarkSecondaryText = Color(0xFFA8B8CE)   // >= 7:1 on DarkSurface
val DarkOutline = Color(0xFF94A3B8)         // >= 5.5:1 on DarkSurface
val DarkOutlineVariant = Color(0xFF2B3F63)

val DarkUserChatBubble = Color(0xFF153661)
val DarkOnUserChatBubble = Color(0xFFF1F5F9)

val DarkSuccess = Color(0xFF7CE089)
val DarkOnSuccess = Color(0xFF00390E)
val DarkSuccessContainer = Color(0xFF124D1A)
val DarkOnSuccessContainer = Color(0xFFC2F7C8)

val DarkWarning = Color(0xFFFBBF24)
val DarkOnWarning = Color(0xFF451A03)
val DarkWarningContainer = Color(0xFF5C2D09)
val DarkOnWarningContainer = Color(0xFFFEF3C7)

val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF5C0B0B)
val DarkErrorContainer = Color(0xFF7F1D1D)
val DarkOnErrorContainer = Color(0xFFFEE2E2)

// Civic Tricolor Decorative Accents (non-text backdrop waves matching GSaathi identity)
val CivicSaffronRibbon = Color(0xFFEA7600)
val CivicGreenRibbon = Color(0xFF1B7A24)
val CivicNavyRibbon = Color(0xFF0A366B)

// Accessible Home Prompt Card Palettes (Light & Dark, >= 4.5:1 badge contrast)
val LightScholarshipCardBg = Color(0xFFEBF2FC)
val LightScholarshipCardAccent = Color(0xFF0A366B)
val LightScholarshipOnAccent = Color(0xFFFFFFFF)

val LightFarmerCardBg = Color(0xFFEAF6EA)
val LightFarmerCardAccent = Color(0xFF1B7A24)
val LightFarmerOnAccent = Color(0xFFFFFFFF)

val LightEligibilityCardBg = Color(0xFFFFF1E6)
val LightEligibilityCardAccent = Color(0xFFC2410C) // 5.18:1 with white
val LightEligibilityOnAccent = Color(0xFFFFFFFF)

val LightApplyCardBg = Color(0xFFF3EEFF)
val LightApplyCardAccent = Color(0xFF6D28D9) // 6.79:1 with white
val LightApplyOnAccent = Color(0xFFFFFFFF)

val DarkScholarshipCardBg = Color(0xFF153661)
val DarkScholarshipCardAccent = Color(0xFF8BB8FF)
val DarkScholarshipOnAccent = Color(0xFF06254D)

val DarkFarmerCardBg = Color(0xFF123D18)
val DarkFarmerCardAccent = Color(0xFF7CE089)
val DarkFarmerOnAccent = Color(0xFF00390E)

val DarkEligibilityCardBg = Color(0xFF45240A)
val DarkEligibilityCardAccent = Color(0xFFFDBA74)
val DarkEligibilityOnAccent = Color(0xFF431407)

val DarkApplyCardBg = Color(0xFF2E1A5E)
val DarkApplyCardAccent = Color(0xFFC4B5FD)
val DarkApplyOnAccent = Color(0xFF2E1065)

