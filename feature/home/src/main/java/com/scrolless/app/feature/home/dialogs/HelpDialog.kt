/*
 * Copyright (C) 2026 Scrolless
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.scrolless.app.feature.home.dialogs

import android.accessibilityservice.AccessibilityService
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.scrolless.app.designsystem.component.AutoResizingText
import com.scrolless.app.designsystem.component.ScrollessCard
import com.scrolless.app.designsystem.icon.ScrollessIcons
import com.scrolless.app.designsystem.theme.ScrollessTheme
import com.scrolless.app.designsystem.theme.spacing
import com.scrolless.app.designsystem.tooling.DevicePreviews
import com.scrolless.app.feature.home.R
import com.scrolless.app.feature.home.BackgroundRestrictionOem
import com.scrolless.app.feature.home.openActivityAccessibilitySettings
import com.scrolless.app.feature.home.openBatterySettings
import com.scrolless.app.feature.home.openBackgroundSettings
import timber.log.Timber

@Composable
fun HelpDialog(
    accessibilityServiceClass: Class<out AccessibilityService>?,
    onDismiss: () -> Unit,
) {
    LaunchedEffect(Unit) {
        Timber.d("HelpDialog: show")
    }
    Dialog(
        onDismissRequest = {
            Timber.d("HelpDialog: dismiss request")
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        HelpDialogContent(
            accessibilityServiceClass = accessibilityServiceClass,
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun HelpDialogContent(
    accessibilityServiceClass: Class<out AccessibilityService>?,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current

    ScrollessCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MaterialTheme.spacing.large),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(MaterialTheme.spacing.extraLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AutoResizingText(
                text = "HabitRise Setup Guide",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                minFontSize = 14.sp,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            Text(
                text = "Configure these settings so HabitRise can block apps reliably in the background.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

            HelpStep(
                stepNumber = "1",
                title = "Enable Accessibility Service",
                description = "Allow HabitRise to access Accessibility settings so it can perform app-blocking functions.",
                buttonLabel = "Go to Accessibility Settings",
                onButtonClick = {
                    try {
                        context.openActivityAccessibilitySettings()
                    } catch (exception: Exception) {
                        Timber.e(exception, "HelpDialog: failed to open accessibility settings")
                    }
                },
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            HelpStep(
                stepNumber = "2",
                title = "Disable Battery Restrictions",
                description = "Set HabitRise battery usage to Unrestricted so the system does not stop its background activity.",
                buttonLabel = "Open Battery Settings",
                onButtonClick = { context.openBatterySettings() },
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

            HelpStep(
                stepNumber = "3",
                title = "Enable Autostart",
                description = "Allow HabitRise to start automatically when needed. This option depends on your device manufacturer.",
                buttonLabel = "Open Autostart Settings",
                onButtonClick = {
                    context.openBackgroundSettings(BackgroundRestrictionOem.current())
                },
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Icon(
                    painter = painterResource(id = ScrollessIcons.Close),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))
                Text(
                    text = stringResource(R.string.close),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Suppress("FunctionNaming")
@Composable
private fun HelpStep(
    stepNumber: String,
    title: String,
    description: String,
    buttonLabel: String,
    onButtonClick: () -> Unit,
) {
    ScrollessCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(MaterialTheme.spacing.medium)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stepNumber,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }

                Spacer(modifier = Modifier.width(MaterialTheme.spacing.medium))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraSmall))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

            Button(
                onClick = onButtonClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(
                    text = buttonLabel,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@DevicePreviews
@Composable
fun HelpDialogPreview() {
    ScrollessTheme {
        HelpDialogContent(
            accessibilityServiceClass = null,
            onDismiss = {},
        )
    }
}
