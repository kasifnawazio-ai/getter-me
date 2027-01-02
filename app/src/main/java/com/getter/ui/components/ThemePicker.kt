package com.getter.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.getter.core.UserPreferencesManager
import com.getter.core.tr
import com.getter.ui.theme.ThemeChoice
import com.getter.ui.theme.ThemeMode

/** Displays the app's three brightness modes; colour always follows the wallpaper palette. */
@Composable
internal fun ThemePicker() {
    val choice by UserPreferencesManager.themeChoice.collectAsStateWithLifecycle()
    val modes = ThemeMode.entries

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = tr("Theme mode"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            modes.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = choice.mode == mode,
                    onClick = {
                        UserPreferencesManager.setThemeChoice(ThemeChoice(mode))
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                ) {
                    Text(tr(mode.label), maxLines = 1)
                }
            }
        }
        Text(
            text = tr("System follows your phone. Light and Dark stay selected independently."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = tr("Colours are taken from your wallpaper when available."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** The summary shown beside Appearance in the Settings list. */
@Composable
internal fun themeSummary(): String {
    val choice by UserPreferencesManager.themeChoice.collectAsStateWithLifecycle()
    return tr(choice.mode.label)
}
