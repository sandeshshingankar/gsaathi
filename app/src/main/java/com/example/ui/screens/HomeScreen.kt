package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AttachmentItem
import com.example.data.model.UserProfile
import com.example.ui.components.BottomComposer
import com.example.ui.components.GSaathiBrandLockup
import com.example.ui.components.GSaathiHeroLogo
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.theme.CivicGreenRibbon
import com.example.ui.theme.CivicNavyRibbon
import com.example.ui.theme.CivicSaffronRibbon
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalGSaathiSpacing
import com.example.ui.theme.LocalizedUiStrings
import com.example.ui.theme.fontFamilyForText

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    isOnline: Boolean,
    composerText: String,
    pendingAttachment: AttachmentItem?,
    isGenerating: Boolean,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onOpenProfile: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onComposerTextChange: (String) -> Unit,
    onClearAttachment: () -> Unit,
    onAttachClick: () -> Unit,
    onVoiceClick: () -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    val spacing = LocalGSaathiSpacing.current
    val scrollState = rememberScrollState()
    val isDarkSurface = MaterialTheme.colorScheme.background.luminance() < 0.2f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Subtle civic tricolor edge ribbons matching the GSaathi brand design
        CivicTricolorBackdrop(
            isDark = isDarkSurface,
            modifier = Modifier.fillMaxSize(),
        )

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                HomeTopAppBar(
                    userProfile = userProfile,
                    strings = strings,
                    onOpenDrawer = onOpenDrawer,
                    onNewChat = onNewChat,
                    onOpenProfile = onOpenProfile,
                )
            },
            bottomBar = {
                BottomComposer(
                    text = composerText,
                    onTextChange = onComposerTextChange,
                    pendingAttachment = pendingAttachment,
                    onClearAttachment = onClearAttachment,
                    onAttachClick = onAttachClick,
                    onVoiceClick = onVoiceClick,
                    onSendClick = onSendClick,
                    isGenerating = isGenerating,
                    strings = strings,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(scrollState),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = spacing.formMaxWidth)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    AnimatedVisibility(
                        visible = !isOnline,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = extendedColors.warningContainer,
                            border = BorderStroke(1.dp, extendedColors.warning.copy(alpha = 0.30f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CloudOff,
                                    contentDescription = null,
                                    tint = extendedColors.onWarningContainer,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "${strings.offlineBannerTitle} • ${strings.offlineBannerBody}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extendedColors.onWarningContainer,
                                )
                            }
                        }
                    }

                    // Brand Hero & Friendly Welcome
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        GSaathiHeroLogo(contentDescriptionText = strings.cdGSaathiLogo)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val greetingText = "${strings.greetingPrefix}, ${userProfile.fullName}!"
                            Text(
                                text = greetingText,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = fontFamilyForText(greetingText, userProfile.interfaceLanguage),
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = strings.greetingSubtitle,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = fontFamilyForText(strings.greetingSubtitle, userProfile.interfaceLanguage),
                                ),
                                color = extendedColors.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Four Accessible Prompt Cards (Blue, Green, Orange, Violet matching GSaathi identity)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PromptSuggestionCard(
                                icon = Icons.Outlined.School,
                                containerColor = extendedColors.scholarshipCardBg,
                                accentColor = extendedColors.scholarshipCardAccent,
                                onAccentColor = extendedColors.scholarshipOnAccent,
                                label = strings.promptScholarships,
                                onClick = { onSuggestionClick(strings.promptScholarships) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_scholarships"),
                            )
                            PromptSuggestionCard(
                                icon = Icons.Outlined.Agriculture,
                                containerColor = extendedColors.farmerCardBg,
                                accentColor = extendedColors.farmerCardAccent,
                                onAccentColor = extendedColors.farmerOnAccent,
                                label = strings.promptFarmers,
                                onClick = { onSuggestionClick(strings.promptFarmers) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_farmers"),
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            PromptSuggestionCard(
                                icon = Icons.Outlined.FactCheck,
                                containerColor = extendedColors.eligibilityCardBg,
                                accentColor = extendedColors.eligibilityCardAccent,
                                onAccentColor = extendedColors.eligibilityOnAccent,
                                label = strings.promptEligibility,
                                onClick = { onSuggestionClick(strings.promptEligibility) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_eligibility"),
                            )
                            PromptSuggestionCard(
                                icon = Icons.Outlined.Description,
                                containerColor = extendedColors.applyCardBg,
                                accentColor = extendedColors.applyCardAccent,
                                onAccentColor = extendedColors.applyOnAccent,
                                label = strings.promptApply,
                                onClick = { onSuggestionClick(strings.promptApply) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_apply"),
                            )
                        }
                    }

                    Text(
                        text = strings.independentDisclaimer,
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CivicTricolorBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val waveAlpha = if (isDark) 0.42f else 0.85f
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Top-right soft saffron & green tricolor curve matching design mockup
        val saffronTop = Path().apply {
            moveTo(w * 0.42f, h * 0.14f)
            quadraticTo(w * 0.72f, h * 0.21f, w, h * 0.085f)
            lineTo(w, h * 0.125f)
            quadraticTo(w * 0.72f, h * 0.23f, w * 0.42f, h * 0.14f)
            close()
        }
        drawPath(path = saffronTop, color = CivicSaffronRibbon.copy(alpha = waveAlpha))

        val greenTop = Path().apply {
            moveTo(w * 0.40f, h * 0.14f)
            quadraticTo(w * 0.72f, h * 0.235f, w, h * 0.14f)
            lineTo(w, h * 0.165f)
            quadraticTo(w * 0.71f, h * 0.248f, w * 0.40f, h * 0.14f)
            close()
        }
        drawPath(path = greenTop, color = CivicGreenRibbon.copy(alpha = waveAlpha))

        // Bottom tricolor wave (saffron + deep navy anchor)
        val saffronBottom = Path().apply {
            moveTo(0f, h * 0.968f)
            quadraticTo(w * 0.30f, h * 0.948f, w * 0.60f, h * 0.978f)
            quadraticTo(w * 0.84f, h * 0.992f, w, h * 0.964f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = saffronBottom, color = CivicSaffronRibbon.copy(alpha = waveAlpha))

        val navyBottom = Path().apply {
            moveTo(0f, h * 0.980f)
            quadraticTo(w * 0.35f, h * 0.964f, w * 0.68f, h * 0.988f)
            quadraticTo(w * 0.88f, h * 0.996f, w, h * 0.976f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = navyBottom, color = CivicNavyRibbon.copy(alpha = if (isDark) 0.55f else 0.92f))
    }
}

@Composable
private fun HomeTopAppBar(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("menu_drawer_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = strings.cdOpenDrawer,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            GSaathiBrandLockup(
                contentDescriptionText = strings.cdGSaathiLogo,
                symbolSize = 32.dp,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            OutlinedButton(
                onClick = onNewChat,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("new_chat_button"),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = strings.newChat,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
            UserInitialsAvatar(
                initials = userProfile.initials,
                contentDescriptionText = strings.cdOpenProfile,
                onClick = onOpenProfile,
                modifier = Modifier.testTag("profile_avatar_button"),
            )
        }
    }
}

@Composable
private fun PromptSuggestionCard(
    icon: ImageVector,
    containerColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 118.dp),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = fontFamilyForText(label),
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = onAccentColor,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}
