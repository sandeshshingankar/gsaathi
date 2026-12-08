package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ApplicationStatus
import com.example.data.model.SchemeApplication
import com.example.ui.theme.LocalGSaathiColors
import com.example.ui.theme.LocalGSaathiSpacing
import com.example.ui.theme.LocalizedUiStrings
import kotlinx.coroutines.launch

@Composable
fun MyApplicationsScreen(
    applications: List<SchemeApplication>,
    strings: LocalizedUiStrings,
    onBack: () -> Unit,
    onDiscoverSchemes: () -> Unit,
    onAskHelpForApplication: (SchemeApplication) -> Unit,
    onAdvanceStatus: (SchemeApplication) -> Unit,
    onDeleteApplication: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalGSaathiColors.current
    val spacing = LocalGSaathiSpacing.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var viewingApp by remember { mutableStateOf<SchemeApplication?>(null) }
    var trackingApp by remember { mutableStateOf<SchemeApplication?>(null) }
    var pendingDeleteApp by remember { mutableStateOf<SchemeApplication?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("applications_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.cdNavigateBack,
                        )
                    }
                    Text(
                        text = strings.myApplications,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .widthIn(max = spacing.contentMaxWidth),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "applications_prototype_notice") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.warningContainer,
                        border = BorderStroke(1.dp, extendedColors.warning.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = null,
                                tint = extendedColors.onWarningContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.applicationsPrototypeNotice,
                                style = MaterialTheme.typography.labelMedium,
                                color = extendedColors.onWarningContainer,
                            )
                        }
                    }
                }

                if (applications.isEmpty()) {
                    item(key = "applications_empty") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Assignment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp),
                                )
                                Text(
                                    text = strings.applicationsEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = strings.applicationsEmptyBody,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extendedColors.secondaryText,
                                    textAlign = TextAlign.Center,
                                )
                                Button(
                                    onClick = onDiscoverSchemes,
                                    modifier = Modifier.heightIn(min = 48.dp),
                                ) {
                                    Text(strings.discoverSchemes)
                                }
                            }
                        }
                    }
                } else {
                    items(applications, key = { it.id }) { app ->
                        val (badgeBg, badgeFg, statusIcon) = when (app.status) {
                            ApplicationStatus.APPROVED -> Triple(
                                extendedColors.successContainer,
                                extendedColors.onSuccessContainer,
                                Icons.Outlined.CheckCircle,
                            )
                            ApplicationStatus.ACTION_REQUIRED -> Triple(
                                extendedColors.warningContainer,
                                extendedColors.onWarningContainer,
                                Icons.Outlined.WarningAmber,
                            )
                            ApplicationStatus.IN_REVIEW -> Triple(
                                MaterialTheme.colorScheme.secondaryContainer,
                                MaterialTheme.colorScheme.onSecondaryContainer,
                                Icons.Outlined.Schedule,
                            )
                            ApplicationStatus.SUBMITTED -> Triple(
                                MaterialTheme.colorScheme.primaryContainer,
                                MaterialTheme.colorScheme.onPrimaryContainer,
                                Icons.AutoMirrored.Outlined.Send,
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = badgeBg,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Icon(
                                                imageVector = statusIcon,
                                                contentDescription = null,
                                                tint = badgeFg,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                text = strings.localizeStatus(app.status),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = badgeFg,
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteApp = app },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("delete_app_${app.id}"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = strings.cdDeleteApplication,
                                            tint = MaterialTheme.colorScheme.error,
                                        )
                                    }
                                }

                                Text(
                                    text = app.schemeName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${app.portalName} • ${strings.referenceLabel}: ${app.referenceId}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = extendedColors.secondaryText,
                                )
                                Text(
                                    text = "${strings.nextStepLabel}: ${app.nextStep}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = app.deadlineLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { viewingApp = app },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("view_app_${app.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.viewApplication,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Button(
                                        onClick = { trackingApp = app },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("track_app_${app.id}"),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Timeline,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = strings.trackApplicationAction,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    viewingApp?.let { app ->
        AlertDialog(
            onDismissRequest = { viewingApp = null },
            title = { Text(strings.applicationDetailsTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(app.schemeName, style = MaterialTheme.typography.titleMedium)
                    Text("${strings.referenceLabel}: ${app.referenceId}", style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.officialPortalReference}: ${app.portalName}", style = MaterialTheme.typography.bodyMedium)
                    Text("${strings.nextStepLabel}: ${app.nextStep}", style = MaterialTheme.typography.bodyMedium)
                    Text(app.deadlineLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extendedColors.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = strings.applicationsPrototypeNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.secondaryText,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewingApp = null
                        onAskHelpForApplication(app)
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.askGSaathi)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { viewingApp = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.close)
                }
            },
        )
    }

    trackingApp?.let { app ->
        val steps = listOf(
            ApplicationStatus.SUBMITTED,
            ApplicationStatus.IN_REVIEW,
            ApplicationStatus.APPROVED,
        )
        val activeIdx = when (app.status) {
            ApplicationStatus.SUBMITTED -> 0
            ApplicationStatus.ACTION_REQUIRED, ApplicationStatus.IN_REVIEW -> 1
            ApplicationStatus.APPROVED -> 2
        }

        AlertDialog(
            onDismissRequest = { trackingApp = null },
            title = { Text(strings.applicationTrackerTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(app.schemeName, style = MaterialTheme.typography.titleMedium)
                    Text("${strings.referenceLabel}: ${app.referenceId}", style = MaterialTheme.typography.labelMedium)

                    steps.forEachIndexed { idx, stepStatus ->
                        val reached = idx <= activeIdx
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (reached) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (reached) extendedColors.success else extendedColors.secondaryText,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = strings.localizeStatus(stepStatus),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (reached) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = if (reached) MaterialTheme.colorScheme.onSurface else extendedColors.secondaryText,
                            )
                        }
                    }

                    if (app.status == ApplicationStatus.ACTION_REQUIRED) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = extendedColors.warningContainer,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "${strings.localizeStatus(ApplicationStatus.ACTION_REQUIRED)}: ${app.nextStep}",
                                style = MaterialTheme.typography.labelMedium,
                                color = extendedColors.onWarningContainer,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (app.status != ApplicationStatus.APPROVED) {
                    Button(
                        onClick = {
                            onAdvanceStatus(app)
                            trackingApp = null
                            scope.launch { snackbarHostState.showSnackbar(strings.statusUpdatedSnackbar) }
                        },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(strings.updateStatusPrototype)
                    }
                } else {
                    Button(
                        onClick = { trackingApp = null },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(strings.done)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { trackingApp = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.close)
                }
            },
        )
    }

    pendingDeleteApp?.let { app ->
        AlertDialog(
            onDismissRequest = { pendingDeleteApp = null },
            title = { Text(strings.deleteApplicationTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(app.schemeName, style = MaterialTheme.typography.labelLarge)
                    Text(strings.deleteApplicationMessage, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteApplication(app.id)
                        pendingDeleteApp = null
                        scope.launch {
                            snackbarHostState.showSnackbar(strings.applicationDeletedSnackbar)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.delete)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteApp = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(strings.cancel)
                }
            },
        )
    }
}
