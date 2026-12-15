package com.phaseslauncher.ui.settings

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Dock
import androidx.compose.material.icons.outlined.EditCalendar
import androidx.compose.material.icons.outlined.FitScreen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.ViewDay
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phaseslauncher.R
import com.phaseslauncher.data.settings.ClockPosition
import com.phaseslauncher.data.settings.IconSize
import com.phaseslauncher.data.settings.LauncherPrefs
import com.phaseslauncher.ui.components.label
import com.phaseslauncher.ui.home.formatDate

/** "Clock & status bar": what the top of the home screen shows, and where. */
@Composable
internal fun ClockGroup(
    prefs: LauncherPrefs,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onChooseDateFormat: () -> Unit,
) {
    GroupHeader(stringResource(R.string.clock_status_bar))
    GroupNote(
        if (prefs.showTime || prefs.showDate || prefs.showBattery || prefs.showThemeLabel) {
            stringResource(R.string.show_any_mix_at_the_top_of_the_home_screen)
        } else {
            stringResource(R.string.all_off_apps_use_the_whole_screen)
        },
    )
    Spacer(Modifier.height(8.dp))
    SettingsGroup {
        SwitchOption(
            Icons.Outlined.Schedule,
            stringResource(R.string.time),
            stringResource(R.string.large_at_the_top),
            prefs.showTime,
        ) { on -> onUpdatePrefs { it.copy(showTime = on) } }
        SwitchOption(
            Icons.Outlined.CalendarToday,
            stringResource(R.string.date),
            if (prefs.showTime) stringResource(R.string.under_the_time) else stringResource(R.string.at_the_top),
            prefs.showDate,
        ) { on -> onUpdatePrefs { it.copy(showDate = on) } }
        ChoiceOption(Icons.Outlined.EditCalendar, stringResource(R.string.date_format), formatDate(prefs.dateFormat), enabled = prefs.showDate, onClick = onChooseDateFormat)
        SwitchOption(
            Icons.Outlined.BatteryStd,
            stringResource(R.string.battery_percentage),
            if (prefs.showDate) {
                stringResource(R.string.next_to_the_date)
            } else if (prefs.showTime) {
                stringResource(R.string.under_the_time)
            } else {
                stringResource(R.string.at_the_top)
            },
            prefs.showBattery,
        ) { on -> onUpdatePrefs { it.copy(showBattery = on) } }
        SwitchOption(
            Icons.Outlined.Style,
            stringResource(R.string.theme_name),
            if (prefs.showThemeLabel) stringResource(R.string.pill_with_the_active_theme_tap_it_to_switch) else stringResource(R.string.hidden_use_the_edge_bar_to_switch_themes),
            prefs.showThemeLabel,
        ) { on -> onUpdatePrefs { it.copy(showThemeLabel = on) } }
        val anyShown = prefs.showTime || prefs.showDate || prefs.showBattery || prefs.showThemeLabel
        CardBlock {
            Text(stringResource(R.string.position), style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(8.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ClockPosition.entries.forEachIndexed { index, position ->
                    SegmentedButton(
                        selected = position == prefs.clockPosition,
                        onClick = { onUpdatePrefs { it.copy(clockPosition = position) } },
                        enabled = anyShown,
                        shape = SegmentedButtonDefaults.itemShape(index, ClockPosition.entries.size),
                    ) { Text(position.label) }
                }
            }
        }
        SwitchOption(
            Icons.Outlined.ViewDay,
            stringResource(R.string.status_bar),
            if (prefs.showStatusBar) stringResource(R.string.shown_on_the_home_screen) else stringResource(R.string.hidden_swipe_down_from_the_top_edge_to_see_it),
            prefs.showStatusBar,
        ) { on -> onUpdatePrefs { it.copy(showStatusBar = on) } }
    }
}

/** The grid part of "Home screen": dock, fitting, columns, icon size, arrangement and labels. */
@Composable
internal fun HomeGridGroup(
    prefs: LauncherPrefs,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onChooseArrangement: () -> Unit,
) = SettingsGroup {
    SwitchOption(
        Icons.Outlined.Dock,
        stringResource(R.string.dock),
        if (prefs.showDock) stringResource(R.string.favorites_at_the_bottom_of_the_home_screen) else stringResource(R.string.hidden_apps_get_the_room),
        prefs.showDock,
    ) { on -> onUpdatePrefs { it.copy(showDock = on) } }
    SwitchOption(
        Icons.Outlined.FitScreen,
        stringResource(R.string.fit_icons_to_the_screen),
        if (prefs.autoFitIcons) {
            stringResource(R.string.icons_grow_or_shrink_so_each_theme_fits_without)
        } else {
            stringResource(R.string.off_fixed_columns_and_icon_size)
        },
        prefs.autoFitIcons,
    ) { on -> onUpdatePrefs { it.copy(autoFitIcons = on) } }
    CardBlock {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.grid_columns), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                "${prefs.gridColumns}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        val range = LauncherPrefs.COLUMN_RANGE
        Slider(
            value = prefs.gridColumns.toFloat(),
            onValueChange = { value -> onUpdatePrefs { it.copy(gridColumns = value.toInt()) } },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            steps = range.last - range.first - 1,
        )
        Spacer(Modifier.height(8.dp))
        // Fitted home icons size themselves; the setting still sizes the dock.
        Text(if (prefs.autoFitIcons) stringResource(R.string.dock_icon_size) else stringResource(R.string.icon_size), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            IconSize.entries.forEachIndexed { index, size ->
                SegmentedButton(
                    selected = size == prefs.iconSize,
                    onClick = { onUpdatePrefs { it.copy(iconSize = size) } },
                    shape = SegmentedButtonDefaults.itemShape(index, IconSize.entries.size),
                ) { Text(size.label) }
            }
        }
    }
    Option(Icons.Outlined.GridView, stringResource(R.string.icon_arrangement), prefs.iconArrangement.label) {
        onChooseArrangement()
    }
    SwitchOption(Icons.AutoMirrored.Outlined.Label, stringResource(R.string.app_labels), stringResource(R.string.show_names_under_icons_on_the_home_screen), prefs.showLabels) { on ->
        onUpdatePrefs { it.copy(showLabels = on) }
    }
}
