package com.phaseslauncher.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.SettingsRemote
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phaseslauncher.R
import com.phaseslauncher.data.settings.AppearanceMode
import com.phaseslauncher.data.settings.DrawerBackground
import com.phaseslauncher.data.settings.DrawerLayout
import com.phaseslauncher.data.settings.SwitcherStyle
import com.phaseslauncher.data.themes.Theme
import com.phaseslauncher.ui.components.label
import com.phaseslauncher.ui.theme.contentColorOn
import com.phaseslauncher.ui.theme.imageVector

/** The pages the settings hub leads to, each with its own coloured icon. */
internal enum class SettingsPage(@StringRes val titleRes: Int, val icon: ImageVector, val color: Color) {
    Phases(R.string.themes, Icons.Outlined.Layers, Color(0xFF3B6FE0)),
    Switcher(R.string.theme_switcher, Icons.Outlined.Swipe, Color(0xFF7B57D6)),
    Automation(R.string.automation_apps, Icons.Outlined.SettingsRemote, Color(0xFFB85A00)),
    Suggestions(R.string.suggestions, Icons.Outlined.Lightbulb, Color(0xFF8A6D00)),
    Home(R.string.home_screen, Icons.Outlined.Home, Color(0xFF1E8452)),
    Drawer(R.string.app_drawer, Icons.Outlined.Apps, Color(0xFF0A7A90)),
    Gestures(R.string.gestures, Icons.Outlined.TouchApp, Color(0xFFC0396C)),
    AppIcons(R.string.settings_icons, Icons.Outlined.Palette, Color(0xFF5560D8)),
    Appearance(R.string.appearance, Icons.Outlined.Contrast, Color(0xFF5F6370)),
    Backup(R.string.settings_backup_restore, Icons.Outlined.SettingsBackupRestore, Color(0xFF5F6370)),
    About(R.string.about, Icons.Outlined.Info, Color(0xFF5F6370)),
}

/** The hub's groups, in order: phases first, then how things look and behave, then your data. */
private val HubGroups = listOf(
    listOf(SettingsPage.Phases, SettingsPage.Switcher, SettingsPage.Automation, SettingsPage.Suggestions),
    listOf(SettingsPage.Home, SettingsPage.Drawer, SettingsPage.Gestures, SettingsPage.AppIcons, SettingsPage.Appearance),
    listOf(SettingsPage.Backup, SettingsPage.About),
)

/** A setting the hub's search can find, and the page it is on. */
internal data class SettingsSearchEntry(val title: String, val page: SettingsPage)

/** The settings hub: search, the active phase, then a row for each page with its current values. */
internal fun LazyListScope.settingsHub(
    query: String,
    onQueryChange: (String) -> Unit,
    searchIndex: List<SettingsSearchEntry>,
    activeTheme: Theme?,
    isDefaultHome: Boolean,
    onSetDefaultHome: () -> Unit,
    summaries: Map<SettingsPage, String>,
    onOpen: (SettingsPage) -> Unit,
) {
    item(key = "search") { SettingsSearchField(query, onQueryChange) }

    val needle = query.trim()
    if (needle.isNotEmpty()) {
        val results = searchIndex.filter { it.title.contains(needle, ignoreCase = true) }
        if (results.isEmpty()) {
            item(key = "none") { GroupNote(stringResource(R.string.settings_no_results, needle), Modifier.padding(top = 8.dp)) }
        } else {
            itemsIndexed(results, key = { _, entry -> "result:${entry.page}:${entry.title}" }) { index, entry ->
                HubRow(
                    page = entry.page,
                    title = entry.title,
                    subtitle = stringResource(entry.page.titleRes),
                    shape = groupItemShape(index, results.size),
                    onClick = { onOpen(entry.page) },
                )
            }
        }
        return
    }

    if (activeTheme != null) {
        item(key = "phase") { ActivePhaseCard(activeTheme) { onOpen(SettingsPage.Phases) } }
    }
    if (!isDefaultHome) {
        item(key = "default-home") {
            Option(
                Icons.Outlined.Home,
                stringResource(R.string.set_as_default_home_app),
                stringResource(R.string.settings_default_home_prompt),
                shape = RoundedCornerShape(24.dp),
                onClick = onSetDefaultHome,
            )
        }
    }
    HubGroups.forEachIndexed { groupIndex, pages ->
        itemsIndexed(pages, key = { _, page -> page.name }) { index, page ->
            HubRow(
                page = page,
                title = stringResource(page.titleRes),
                subtitle = summaries[page],
                shape = groupItemShape(index, pages.size),
                onClick = { onOpen(page) },
                modifier = Modifier.padding(top = if (index == 0 && groupIndex > 0) 14.dp else 0.dp),
            )
        }
    }
}

@Composable
private fun SettingsSearchField(query: String, onQueryChange: (String) -> Unit) {
    val card = settingsCardColor()
    TextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = { Text(stringResource(R.string.settings_search)) },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear_search))
                }
            }
        },
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = card,
            unfocusedContainerColor = card,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
    )
}

/** The phase you're on, in the theme's primary container colour. Tapping it opens Phases. */
@Composable
private fun ActivePhaseCard(theme: Theme, onManage: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val accent = Color(theme.accentColor)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.primaryContainer)
            .clickable(onClick = onManage)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
            Icon(theme.icon.imageVector, contentDescription = null, tint = contentColorOn(accent))
        }
        Spacer(Modifier.size(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.settings_active_phase),
                style = MaterialTheme.typography.labelLarge,
                color = colors.onPrimaryContainer,
            )
            Text(
                theme.name,
                style = MaterialTheme.typography.titleLarge,
                color = colors.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        FilledTonalButton(
            onClick = onManage,
            colors = ButtonDefaults.filledTonalButtonColors(containerColor = colors.onPrimaryContainer, contentColor = colors.primaryContainer),
        ) { Text(stringResource(R.string.settings_manage)) }
    }
}

/** A hub row: coloured icon, title, current value and a chevron. */
@Composable
private fun HubRow(
    page: SettingsPage,
    title: String,
    subtitle: String?,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(settingsCardColor())
            .clickable(onClick = onClick)
            .heightIn(min = 72.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(40.dp).clip(CircleShape).background(page.color), contentAlignment = Alignment.Center) {
            Icon(page.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Every setting by name, and the page it is on, for the hub's search. Page names are included too. */
@Composable
internal fun settingsSearchIndex(): List<SettingsSearchEntry> {
    val byPage = mapOf(
        SettingsPage.Phases to listOf(R.string.new_theme, R.string.import_a_phase_file, R.string.paste_a_phase_link, R.string.import_from_another_launcher),
        SettingsPage.Switcher to listOf(R.string.bar_position, R.string.switcher_style, R.string.switcher_search),
        SettingsPage.Automation to listOf(R.string.other_apps_can_switch_phases),
        SettingsPage.Suggestions to listOf(
            R.string.apps_for_a_phase,
            R.string.suggest_after,
            R.string.schedules,
            R.string.switching,
            R.string.new_apps,
            R.string.show_dismissed_suggestions_again,
            R.string.clear_activity_history,
        ),
        SettingsPage.Home to listOf(
            R.string.dock,
            R.string.fit_icons_to_the_screen,
            R.string.grid_columns,
            R.string.icon_size,
            R.string.icon_arrangement,
            R.string.app_labels,
            R.string.add_widget,
            R.string.wallpaper,
            R.string.clock_status_bar,
            R.string.time,
            R.string.date,
            R.string.date_format,
            R.string.battery_percentage,
            R.string.theme_name,
            R.string.status_bar,
        ),
        SettingsPage.Drawer to listOf(
            R.string.drawer_layout,
            R.string.drawer_scroll,
            R.string.sort_apps_by,
            R.string.drawer_background,
            R.string.drawer_suggestions,
            R.string.drawer_tint,
            R.string.drawer_alphabet,
            R.string.drawer_search_at_bottom,
            R.string.open_the_keyboard,
            R.string.hidden_apps,
            R.string.search_contacts,
        ),
        SettingsPage.Gestures to listOf(R.string.swipe_up, R.string.swipe_down, R.string.double_tap, R.string.swipe_between_phases),
        SettingsPage.AppIcons to listOf(R.string.icon_pack, R.string.themed_icons, R.string.notification_dots),
        SettingsPage.Appearance to listOf(R.string.text_color, R.string.shade_behind_text),
        SettingsPage.Backup to listOf(R.string.back_up_themes, R.string.restore_from_backup, R.string.run_setup_again),
        SettingsPage.About to listOf(R.string.set_as_default_home_app),
    )
    // The choices too, so "blurred" or "dark" finds the page they're picked on.
    val choices = DrawerLayout.entries.map { SettingsSearchEntry(it.label, SettingsPage.Drawer) } +
        DrawerBackground.entries.map { SettingsSearchEntry(it.label, SettingsPage.Drawer) } +
        AppearanceMode.entries.map { SettingsSearchEntry(it.label, SettingsPage.Appearance) } +
        SwitcherStyle.entries.map { SettingsSearchEntry(it.label, SettingsPage.Switcher) }
    return (
        byPage.flatMap { (page, titles) ->
            (listOf(page.titleRes) + titles).map { SettingsSearchEntry(stringResource(it), page) }
        } + choices
        ).distinctBy { it.title to it.page }
}
