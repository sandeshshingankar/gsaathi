package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AttachmentItem
import com.example.data.model.InterfaceLanguage
import com.example.data.model.UserProfile
import com.example.ui.components.BottomComposer
import com.example.ui.components.GSaathiHeroLogo
import com.example.ui.components.GSaathiLogoIcon
import com.example.ui.components.UserInitialsAvatar
import com.example.ui.theme.CivicGreen
import com.example.ui.theme.CivicSaffron
import com.example.ui.theme.DeepCivicNavy
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalizedUiStrings

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    strings: LocalizedUiStrings,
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
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Subtle civic tricolor top & bottom ribbons matching the mockup
        CivicTricolorBackdrop(modifier = Modifier.fillMaxSize())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                HomeTopAppBar(
                    userProfile = userProfile,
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
                    placeholderText = strings.composerPlaceholder,
                    languageHintText = strings.composerLanguageHint,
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
                        .widthIn(max = 600.dp)
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Brand Logo & Personalized Greeting
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        GSaathiHeroLogo()
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            val greetingPrefix = when (userProfile.interfaceLanguage) {
                                InterfaceLanguage.ENGLISH -> "Hello"
                                InterfaceLanguage.MARATHI -> "नमस्कार"
                                InterfaceLanguage.HINDI -> "नमस्ते"
                            }
                            Text(
                                text = "$greetingPrefix, ${userProfile.fullName}!",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = DevanagariFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = strings.greetingSubtitle,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DevanagariFontFamily,
                                ),
                                color = extendedColors.secondaryText,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // 4 Tinted Civic Suggestion Cards (Blue, Green, Saffron, Violet)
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
                                containerColor = extendedColors.blueCardBg,
                                accentColor = extendedColors.blueCardAccent,
                                label = strings.promptScholarships,
                                onClick = { onSuggestionClick(strings.promptScholarships) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_scholarships"),
                            )
                            PromptSuggestionCard(
                                icon = Icons.Outlined.Agriculture,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                accentColor = MaterialTheme.colorScheme.secondary,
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
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                label = strings.promptEligibility,
                                onClick = { onSuggestionClick(strings.promptEligibility) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_eligibility"),
                            )
                            PromptSuggestionCard(
                                icon = Icons.Outlined.Description,
                                containerColor = extendedColors.violetContainer,
                                accentColor = extendedColors.violetAccent,
                                label = strings.promptApply,
                                onClick = { onSuggestionClick(strings.promptApply) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("prompt_card_apply"),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CivicTricolorBackdrop(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Top-right soft saffron & green tricolor curve
        val saffronTop = Path().apply {
            moveTo(w * 0.42f, h * 0.14f)
            quadraticTo(w * 0.72f, h * 0.21f, w, h * 0.085f)
            lineTo(w, h * 0.125f)
            quadraticTo(w * 0.72f, h * 0.23f, w * 0.42f, h * 0.14f)
            close()
        }
        drawPath(path = saffronTop, color = CivicSaffron.copy(alpha = 0.85f))

        val greenTop = Path().apply {
            moveTo(w * 0.40f, h * 0.14f)
            quadraticTo(w * 0.72f, h * 0.235f, w, h * 0.14f)
            lineTo(w, h * 0.165f)
            quadraticTo(w * 0.71f, h * 0.248f, w * 0.40f, h * 0.14f)
            close()
        }
        drawPath(path = greenTop, color = CivicGreen.copy(alpha = 0.85f))

        // Bottom tricolor wave (saffron + navy accent)
        val saffronBottom = Path().apply {
            moveTo(0f, h * 0.965f)
            quadraticTo(w * 0.30f, h * 0.945f, w * 0.60f, h * 0.978f)
            quadraticTo(w * 0.84f, h * 0.992f, w, h * 0.962f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = saffronBottom, color = CivicSaffron.copy(alpha = 0.82f))

        val navyBottom = Path().apply {
            moveTo(0f, h * 0.978f)
            quadraticTo(w * 0.35f, h * 0.962f, w * 0.68f, h * 0.988f)
            quadraticTo(w * 0.88f, h * 0.996f, w, h * 0.975f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = navyBottom, color = DeepCivicNavy.copy(alpha = 0.90f))
    }
}

@Composable
private fun HomeTopAppBar(
    userProfile: UserProfile,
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
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("menu_drawer_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Menu,
                    contentDescription = stringResource(R.string.cd_open_drawer),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            GSaathiLogoIcon(size = 34.dp)
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(
                onClick = onNewChat,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("new_chat_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            UserInitialsAvatar(
                initials = userProfile.initials,
                contentDescriptionText = stringResource(R.string.cd_open_profile),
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
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 114.dp),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp),
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(accentColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}
