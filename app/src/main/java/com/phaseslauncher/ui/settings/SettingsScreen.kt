package com.phaseslauncher.ui.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.AddToHomeScreen
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FormatColorText
import androidx.compose.material.icons.outlined.Gradient
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.InvertColors
import androidx.compose.material.icons.outlined.Keyboard
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SettingsBackupRestore
import androidx.compose.material.icons.outlined.SettingsRemote
import androidx.compose.material.icons.outlined.SortByAlpha
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Swipe
import androidx.compose.material.icons.outlined.SwipeDown
import androidx.compose.material.icons.outlined.SwipeLeft
import androidx.compose.material.icons.outlined.SwipeUp
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.VerticalAlignBottom
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.phaseslauncher.R
import com.phaseslauncher.api.PhaseApi
import com.phaseslauncher.data.apps.AppInfo
import com.phaseslauncher.data.icons.IconPackInfo
import com.phaseslauncher.data.notifications.NotificationDotsRepository
import com.phaseslauncher.data.settings.AppearanceMode
import com.phaseslauncher.data.settings.DateFormatOption
import com.phaseslauncher.data.settings.DrawerBackground
import com.phaseslauncher.data.settings.DrawerLayout
import com.phaseslauncher.data.settings.DrawerSort
import com.phaseslauncher.data.settings.IconArrangement
import com.phaseslauncher.data.settings.LauncherPrefs
import com.phaseslauncher.data.settings.SwitcherSide
import com.phaseslauncher.data.settings.SwitcherStyle
import com.phaseslauncher.data.system.LockScreenService
import com.phaseslauncher.data.themes.Theme
import com.phaseslauncher.ui.components.label
import com.phaseslauncher.ui.editor.ColorPickerDialog
import com.phaseslauncher.ui.home.formatDate
import com.phaseslauncher.ui.onboarding.rememberDefaultHomeState
import java.time.LocalDate

/** Launcher settings: a hub of grouped rows, each opening a page (phases, switcher, home screen, drawer and so on). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themes: List<Theme>,
    /** Apps on each theme (by id), counting those in folders. */
    appCounts: Map<Long, Int>,
    prefs: LauncherPrefs,
    allApps: List<AppInfo>,
    notificationDots: NotificationDotsRepository,
    onUpdatePrefs: ((LauncherPrefs) -> LauncherPrefs) -> Unit,
    onNewTheme: () -> Unit,
    onEditTheme: (Theme) -> Unit,
    onDeleteTheme: (Theme) -> Unit,
    onReorderThemes: (List<Long>) -> Unit,
    onExport: (Uri) -> Unit,
    onImport: (Uri) -> Unit,
    onRunSetup: () -> Unit,
    onClose: () -> Unit,
    loadIconPacks: suspend () -> List<IconPackInfo>,
    onAddWidget: () -> Unit,
    onImportThemeFile: (Uri) -> Unit = {},
    onPasteTheme: () -> Unit = {},
    onImportLauncher: (Uri) -> Unit = {},
    onResetSuggestions: () -> Unit = {},
    onClearHistory: () -> Unit = {},
    /** The phase on the home screen, shown at the top of the hub. */
    activeThemeId: Long? = null,
) {
    val context = LocalContext.current
    val res = LocalResources.current
    val defaultHome = rememberDefaultHomeState()
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull()
    }
    var hasDotAccess by remember { mutableStateOf(notificationDots.hasAccess()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { hasDotAccess = notificationDots.hasAccess() }

    var showHiddenApps by remember { mutableStateOf(false) }
    var showIconPacks by remember { mutableStateOf(false) }
    var explainLock by remember { mutableStateOf(false) }
    var showDateFormats by remember { mutableStateOf(false) }
    var showArrangements by remember { mutableStateOf(false) }
    var showSwitcherStyles by remember { mutableStateOf(false) }
    var showTextColors by remember { mutableStateOf(false) }
    var pickingTextColor by remember { mutableStateOf(false) }
    val iconPacks by produceState(emptyList<IconPackInfo>()) { value = loadIconPacks() }
    val appsByKey = remember(allApps) { allApps.associateBy { it.key } }
    var lockServiceOn by remember { mutableStateOf(LockScreenService.isEnabled(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { lockServiceOn = LockScreenService.isEnabled(context) }
    val contactsPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        onUpdatePrefs { it.copy(contactSearch = granted) }
    }
    var pendingImport by remember { mutableStateOf<Uri?>(null) }
    var choosingMinLaunches by remember { mutableStateOf(false) }
    val themeFileLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onImportThemeFile)
    }
    val launcherBackupLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(onImportLauncher)
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(onExport)
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        pendingImport = uri
    }

    // The caller's BackDismissible animates back out of settings. From a page, back returns to the hub.
    var page by rememberSaveable { mutableStateOf<SettingsPage?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val hubListState = rememberLazyListState()
    BackHandler(enabled = page != null) { page = null }
    val openPage: (SettingsPage) -> Unit = {
        query = ""
        page = it
    }

    val searchIndex = settingsSearchIndex()
    val activeTheme = themes.firstOrNull { it.id == activeThemeId }
    val iconPackLabel = iconPacks.firstOrNull { it.packageName == prefs.iconPack }?.label
    val summaries = mapOf(
        SettingsPage.Phases to pluralStringResource(R.plurals.phases_count, themes.size, themes.size).let { count ->
            activeTheme?.let { stringResource(R.string.settings_phases_summary, count, it.name) } ?: count
        },
        SettingsPage.Switcher to stringResource(
            R.string.settings_two_values,
            prefs.switcherStyle.label,
            stringResource(if (prefs.switcherSide == SwitcherSide.Left) R.string.left_edge else R.string.right_edge),
        ),
        SettingsPage.Automation to stringResource(if (prefs.allowExternalSwitching) R.string.on else R.string.off),
        SettingsPage.Suggestions to
            if (prefs.suggestApps || prefs.suggestSchedules || prefs.suggestSwitching) {
                stringResource(R.string.settings_suggestions_summary_on)
            } else {
                stringResource(R.string.off)
            },
        SettingsPage.Home to stringResource(
            R.string.settings_two_values,
            pluralStringResource(R.plurals.settings_columns, prefs.gridColumns, prefs.gridColumns),
            prefs.iconSize.label,
        ),
        SettingsPage.Drawer to stringResource(R.string.settings_two_values, prefs.drawerLayout.label, prefs.drawerBackground.label),
        SettingsPage.Gestures to stringResource(R.string.settings_gestures_summary, prefs.swipeUp.kind.label.replaceFirstChar { it.lowercase() }),
        SettingsPage.AppIcons to run {
            val themed = prefs.themedIcons && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
            when {
                iconPackLabel != null && themed -> stringResource(R.string.settings_icons_summary_themed, iconPackLabel)
                iconPackLabel != null -> iconPackLabel
                themed -> stringResource(R.string.themed_icons)
                else -> stringResource(R.string.settings_icons_default)
            }
        },
        SettingsPage.Appearance to prefs.appearance.label,
        SettingsPage.Backup to stringResource(R.string.settings_backup_summary),
        SettingsPage.About to (versionName?.let { stringResource(R.string.version, it) } ?: ""),
    )

    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val forward = targetState != null
            (slideInHorizontally(tween(260)) { if (forward) it / 5 else -it / 5 } + fadeIn(tween(220))) togetherWith
                (slideOutHorizontally(tween(200)) { if (forward) -it / 5 else it / 5 } + fadeOut(tween(150)))
        },
        label = "settings page",
    ) { current ->
        // Large title that collapses as the list scrolls, like the system Settings app.
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        val background = settingsBackgroundColor()
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = background,
            topBar = {
                LargeTopAppBar(
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = background, scrolledContainerColor = background),
                    title = { Text(stringResource(current?.titleRes ?: R.string.launcher_settings)) },
                    navigationIcon = {
                        IconButton(onClick = { if (current != null) page = null else onClose() }) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(if (current != null) R.string.back else R.string.close_settings),
                            )
                        }
                    },
                )
            },
        ) { padding ->
            LazyColumn(
                Modifier.fillMaxSize().padding(padding).imePadding(),
                state = if (current == null) hubListState else rememberLazyListState(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                when (current) {
                    null -> settingsHub(
                        query = query,
                        onQueryChange = { query = it },
                        searchIndex = searchIndex,
                        activeTheme = activeTheme,
                        isDefaultHome = defaultHome.isDefault,
                        onSetDefaultHome = defaultHome.request,
                        summaries = summaries,
                        onOpen = openPage,
                    )

                    SettingsPage.Phases -> {
                        val rows = themes.size + 1
                        itemsIndexed(themes, key = { _, theme -> theme.id }) { index, theme ->
                            ThemeRow(
                                theme = theme,
                                appCount = appCounts[theme.id] ?: theme.appKeys.size,
                                canMoveUp = index > 0,
                                canMoveDown = index < themes.lastIndex,
                                canDelete = themes.size > 1,
                                onMove = { delta ->
                                    val ids = themes.map { it.id }.toMutableList()
                                    ids.add(index + delta, ids.removeAt(index))
                                    onReorderThemes(ids)
                                },
                                onEdit = { onEditTheme(theme) },
                                onDelete = { onDeleteTheme(theme) },
                                shape = groupItemShape(index, rows),
                                modifier = Modifier.animateItem(),
                            )
                        }
                        item(key = "new") {
                            Option(Icons.Rounded.Add, stringResource(R.string.new_theme), shape = groupItemShape(rows - 1, rows), onClick = onNewTheme)
                        }
                        gap()
                        item {
                            SettingsGroup {
                                Option(Icons.Outlined.Download, stringResource(R.string.import_a_phase_file), stringResource(R.string.one_someone_shared_with_you)) {
                                    themeFileLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                                }
                                Option(Icons.Outlined.Link, stringResource(R.string.paste_a_phase_link), stringResource(R.string.phases_from_a_message), onClick = onPasteTheme)
                                Option(
                                    Icons.Outlined.SettingsBackupRestore,
                                    stringResource(R.string.import_from_another_launcher),
                                    stringResource(R.string.nova_novabackup_lawnchair_and_other_launcher3_ba),
                                ) { launcherBackupLauncher.launch(arrayOf("*/*")) }
                            }
                        }
                    }

                    SettingsPage.Switcher -> {
                        item { GroupNote(stringResource(R.string.swipe_from_the_bar_on_the_screen_edge_toward_the)) }
                        gap()
                        item {
                            SettingsGroup {
                                CardBlock {
                                    Text(stringResource(R.string.bar_position), style = MaterialTheme.typography.bodyLarge)
                                    Spacer(Modifier.height(8.dp))
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                        SwitcherSide.entries.forEachIndexed { index, side ->
                                            SegmentedButton(
                                                selected = side == prefs.switcherSide,
                                                onClick = { onUpdatePrefs { it.copy(switcherSide = side) } },
                                                shape = SegmentedButtonDefaults.itemShape(index, SwitcherSide.entries.size),
                                            ) { Text(if (side == SwitcherSide.Left) stringResource(R.string.left_edge) else stringResource(R.string.right_edge)) }
                                        }
                                    }
                                }
                                Option(Icons.Outlined.Swipe, stringResource(R.string.switcher_style), prefs.switcherStyle.label) {
                                    showSwitcherStyles = true
                                }
                                SwitchOption(
                                    Icons.Outlined.Search,
                                    stringResource(R.string.switcher_search),
                                    if (prefs.switcherSearch) stringResource(R.string.switcher_search_on) else stringResource(R.string.off),
                                    prefs.switcherSearch,
                                ) { on -> onUpdatePrefs { it.copy(switcherSearch = on) } }
                            }
                        }
                    }

                    SettingsPage.Automation -> {
                        item {
                            SettingsGroup {
                                SwitchOption(
                                    Icons.Outlined.SettingsRemote,
                                    stringResource(R.string.other_apps_can_switch_phases),
                                    if (prefs.allowExternalSwitching) stringResource(R.string.tasker_and_similar_apps_can_switch_phases) else stringResource(R.string.off),
                                    prefs.allowExternalSwitching,
                                ) { on -> onUpdatePrefs { it.copy(allowExternalSwitching = on) } }
                            }
                        }
                        item {
                            // Selectable, so the action and package can be copied into Tasker.
                            SelectionContainer {
                                GroupNote(
                                    stringResource(R.string.automation_apps_help, PhaseApi.ACTION_SWITCH_PHASE, context.packageName, PhaseApi.EXTRA_PHASE),
                                    Modifier.padding(top = 8.dp),
                                )
                            }
                        }
                    }

                    SettingsPage.Suggestions -> {
                        item { GroupNote(stringResource(R.string.phases_learns_from_the_apps_you_open_and_the_pha)) }
                        gap()
                        item {
                            SettingsGroup {
                                SwitchOption(
                                    Icons.AutoMirrored.Outlined.AddToHomeScreen,
                                    stringResource(R.string.apps_for_a_phase),
                                    if (prefs.suggestApps) stringResource(R.string.suggest_adding_an_app_you_keep_opening_on_a_phas) else stringResource(R.string.off),
                                    prefs.suggestApps,
                                ) { on -> onUpdatePrefs { it.copy(suggestApps = on) } }
                                ChoiceOption(
                                    Icons.Outlined.Tune,
                                    stringResource(R.string.suggest_after),
                                    pluralStringResource(R.plurals.opens_in_two_weeks, prefs.suggestionMinLaunches, prefs.suggestionMinLaunches),
                                    enabled = prefs.suggestApps,
                                ) { choosingMinLaunches = true }
                                SwitchOption(
                                    Icons.Outlined.Schedule,
                                    stringResource(R.string.schedules),
                                    if (prefs.suggestSchedules) stringResource(R.string.suggest_a_schedule_for_a_phase_you_pick_around_t) else stringResource(R.string.off),
                                    prefs.suggestSchedules,
                                ) { on -> onUpdatePrefs { it.copy(suggestSchedules = on) } }
                                SwitchOption(
                                    Icons.Outlined.SwapHoriz,
                                    stringResource(R.string.switching),
                                    if (prefs.suggestSwitching) stringResource(R.string.offer_to_switch_when_you_open_an_app_from_anothe) else stringResource(R.string.off),
                                    prefs.suggestSwitching,
                                ) { on -> onUpdatePrefs { it.copy(suggestSwitching = on) } }
                                SwitchOption(
                                    Icons.Outlined.InstallMobile,
                                    stringResource(R.string.new_apps),
                                    if (prefs.askForNewApps) stringResource(R.string.ask_which_phases_a_newly_installed_app_goes_on) else stringResource(R.string.off),
                                    prefs.askForNewApps,
                                ) { on -> onUpdatePrefs { it.copy(askForNewApps = on) } }
                            }
                        }
                        gap()
                        item {
                            SettingsGroup {
                                Option(
                                    Icons.Outlined.Restore,
                                    stringResource(R.string.show_dismissed_suggestions_again),
                                    if (prefs.dismissedSuggestions.isEmpty()) {
                                        stringResource(R.string.none_dismissed)
                                    } else {
                                        pluralStringResource(R.plurals.n_dismissed, prefs.dismissedSuggestions.size, prefs.dismissedSuggestions.size)
                                    },
                                    onClick = if (prefs.dismissedSuggestions.isEmpty()) null else onResetSuggestions,
                                )
                                Option(
                                    Icons.Outlined.DeleteSweep,
                                    stringResource(R.string.clear_activity_history),
                                    stringResource(R.string.forget_the_launches_and_switches_suggestions_lea),
                                    onClick = onClearHistory,
                                )
                            }
                        }
                    }

                    SettingsPage.Home -> {
                        item { HomeGridGroup(prefs, onUpdatePrefs, onChooseArrangement = { showArrangements = true }) }
                        gap()
                        item {
                            SettingsGroup {
                                Option(Icons.Outlined.Widgets, stringResource(R.string.add_widget), stringResource(R.string.to_the_theme_you_re_on), onClick = onAddWidget)
                                Option(Icons.Outlined.Wallpaper, stringResource(R.string.wallpaper)) {
                                    try {
                                        context.startActivity(
                                            Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), res.getString(R.string.set_wallpaper))
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                        )
                                    } catch (_: ActivityNotFoundException) {
                                    }
                                }
                            }
                        }
                        item { Column { ClockGroup(prefs, onUpdatePrefs, onChooseDateFormat = { showDateFormats = true }) } }
                    }

                    SettingsPage.Drawer -> {
                        item {
                            SettingsGroup {
                                CardBlock {
                                    Text(stringResource(R.string.drawer_layout), style = MaterialTheme.typography.bodyLarge)
                                    Spacer(Modifier.height(8.dp))
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                        DrawerLayout.entries.forEachIndexed { index, layout ->
                                            SegmentedButton(
                                                selected = layout == prefs.drawerLayout,
                                                onClick = { onUpdatePrefs { it.copy(drawerLayout = layout) } },
                                                shape = SegmentedButtonDefaults.itemShape(index, DrawerLayout.entries.size),
                                            ) { Text(layout.label, maxLines = 1) }
                                        }
                                    }
                                    if (prefs.drawerLayout == DrawerLayout.Grid) {
                                        Spacer(Modifier.height(16.dp))
                                        Text(stringResource(R.string.drawer_scroll), style = MaterialTheme.typography.bodyLarge)
                                        Spacer(Modifier.height(8.dp))
                                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                            listOf(false, true).forEachIndexed { index, sideways ->
                                                SegmentedButton(
                                                    selected = sideways == prefs.drawerSideways,
                                                    onClick = { onUpdatePrefs { it.copy(drawerSideways = sideways) } },
                                                    shape = SegmentedButtonDefaults.itemShape(index, 2),
                                                ) {
                                                    Text(stringResource(if (sideways) R.string.drawer_scroll_sideways else R.string.drawer_scroll_down), maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text(stringResource(R.string.sort_apps_by), style = MaterialTheme.typography.bodyLarge)
                                    Spacer(Modifier.height(8.dp))
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                        DrawerSort.entries.forEachIndexed { index, sort ->
                                            SegmentedButton(
                                                selected = sort == prefs.drawerSort,
                                                onClick = { onUpdatePrefs { it.copy(drawerSort = sort) } },
                                                shape = SegmentedButtonDefaults.itemShape(index, DrawerSort.entries.size),
                                            ) { Text(sort.shortLabel, maxLines = 1) }
                                        }
                                    }
                                    Spacer(Modifier.height(16.dp))
                                    Text(stringResource(R.string.drawer_background), style = MaterialTheme.typography.bodyLarge)
                                    Spacer(Modifier.height(8.dp))
                                    // Blur needs Android 12.
                                    val backgrounds = DrawerBackground.entries.filter { it != DrawerBackground.Blur || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                        backgrounds.forEachIndexed { index, background ->
                                            SegmentedButton(
                                                selected = background == prefs.drawerBackground,
                                                onClick = { onUpdatePrefs { it.copy(drawerBackground = background) } },
                                                shape = SegmentedButtonDefaults.itemShape(index, backgrounds.size),
                                            ) { Text(background.label, maxLines = 1) }
                                        }
                                    }
                                }
                            }
                        }
                        gap()
                        item {
                            SettingsGroup {
                                SwitchOption(
                                    Icons.Outlined.Lightbulb,
                                    stringResource(R.string.drawer_suggestions),
                                    if (prefs.drawerSuggestions) stringResource(R.string.drawer_suggestions_description) else stringResource(R.string.off),
                                    prefs.drawerSuggestions,
                                ) { on -> onUpdatePrefs { it.copy(drawerSuggestions = on) } }
                                SwitchOption(
                                    Icons.Outlined.Palette,
                                    stringResource(R.string.drawer_tint),
                                    stringResource(R.string.drawer_tint_description),
                                    prefs.drawerTint,
                                ) { on -> onUpdatePrefs { it.copy(drawerTint = on) } }
                                SwitchOption(
                                    Icons.Outlined.SortByAlpha,
                                    stringResource(R.string.drawer_alphabet),
                                    stringResource(R.string.drawer_alphabet_description),
                                    prefs.drawerAlphabet,
                                ) { on -> onUpdatePrefs { it.copy(drawerAlphabet = on) } }
                                SwitchOption(
                                    Icons.Outlined.VerticalAlignBottom,
                                    stringResource(R.string.drawer_search_at_bottom),
                                    stringResource(R.string.drawer_search_at_bottom_description),
                                    prefs.drawerSearchAtBottom,
                                ) { on -> onUpdatePrefs { it.copy(drawerSearchAtBottom = on) } }
                                SwitchOption(
                                    Icons.Outlined.Keyboard,
                                    stringResource(R.string.open_the_keyboard),
                                    if (prefs.drawerKeyboard) stringResource(R.string.the_drawer_opens_ready_to_search) else stringResource(R.string.tap_the_search_bar_to_search_the_search_gesture),
                                    prefs.drawerKeyboard,
                                ) { on -> onUpdatePrefs { it.copy(drawerKeyboard = on) } }
                            }
                        }
                        item { GroupHeader(stringResource(R.string.apps)) }
                        item {
                            SettingsGroup {
                                Option(
                                    Icons.Outlined.VisibilityOff,
                                    stringResource(R.string.hidden_apps),
                                    when (prefs.hiddenApps.size) {
                                        0 -> stringResource(R.string.none_hidden_long_press_an_app_in_the_drawer_to_h)
                                        else -> pluralStringResource(R.plurals.apps_hidden, prefs.hiddenApps.size, prefs.hiddenApps.size)
                                    },
                                ) { showHiddenApps = true }
                                SwitchOption(
                                    icon = Icons.Outlined.Contacts,
                                    title = stringResource(R.string.search_contacts),
                                    subtitle = when {
                                        !prefs.contactSearch -> stringResource(R.string.off)
                                        hasContactsPermission(context) -> stringResource(R.string.matching_contacts_appear_in_drawer_search)
                                        else -> stringResource(R.string.needs_permission_to_read_contacts)
                                    },
                                    checked = prefs.contactSearch && hasContactsPermission(context),
                                ) { on ->
                                    if (on && !hasContactsPermission(context)) {
                                        contactsPermission.launch(Manifest.permission.READ_CONTACTS)
                                    } else {
                                        onUpdatePrefs { it.copy(contactSearch = on) }
                                    }
                                }
                            }
                        }
                    }

                    SettingsPage.Gestures -> {
                        item { GroupNote(stringResource(R.string.on_an_empty_part_of_the_home_screen_long_press_i)) }
                        gap()
                        item {
                            SettingsGroup {
                                GestureOption(Icons.Outlined.SwipeUp, stringResource(R.string.swipe_up), prefs.swipeUp, appsByKey, lockServiceOn, { a -> onUpdatePrefs { it.copy(swipeUp = a) } }) {
                                    explainLock = true
                                }
                                GestureOption(Icons.Outlined.SwipeDown, stringResource(R.string.swipe_down), prefs.swipeDown, appsByKey, lockServiceOn, { a -> onUpdatePrefs { it.copy(swipeDown = a) } }) {
                                    explainLock = true
                                }
                                GestureOption(Icons.Outlined.TouchApp, stringResource(R.string.double_tap), prefs.doubleTap, appsByKey, lockServiceOn, { a -> onUpdatePrefs { it.copy(doubleTap = a) } }) {
                                    explainLock = true
                                }
                                SwitchOption(
                                    Icons.Outlined.SwipeLeft,
                                    stringResource(R.string.swipe_between_phases),
                                    if (prefs.swipeBetweenPhases) stringResource(R.string.swipe_between_phases_on) else stringResource(R.string.swipe_between_phases_off),
                                    prefs.swipeBetweenPhases,
                                ) { on -> onUpdatePrefs { it.copy(swipeBetweenPhases = on) } }
                            }
                        }
                    }

                    SettingsPage.AppIcons -> {
                        item {
                            SettingsGroup {
                                Option(
                                    Icons.Outlined.Palette,
                                    stringResource(R.string.icon_pack),
                                    iconPackLabel ?: if (iconPacks.isEmpty()) stringResource(R.string.none_installed_get_one_from_the_play_store) else stringResource(R.string.app_icons_none),
                                ) { showIconPacks = true }
                                val supported = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                SwitchOption(
                                    icon = Icons.Outlined.InvertColors,
                                    title = stringResource(R.string.themed_icons),
                                    subtitle = when {
                                        !supported -> stringResource(R.string.needs_android_13_or_newer)
                                        prefs.themedIcons -> stringResource(R.string.icons_take_the_color_of_the_theme_you_re_on_apps)
                                        else -> stringResource(R.string.off)
                                    },
                                    checked = prefs.themedIcons && supported,
                                    enabled = supported,
                                ) { on -> onUpdatePrefs { it.copy(themedIcons = on) } }
                                val needsAccess = prefs.notificationDots && !hasDotAccess
                                SwitchOption(
                                    icon = Icons.Outlined.Badge,
                                    title = stringResource(R.string.notification_dots),
                                    subtitle = when {
                                        needsAccess -> stringResource(R.string.needs_notification_access_tap_to_allow)
                                        prefs.notificationDots -> stringResource(R.string.a_dot_on_apps_with_new_notifications)
                                        else -> stringResource(R.string.off)
                                    },
                                    checked = prefs.notificationDots,
                                    subtitleIsWarning = needsAccess,
                                    onClick = if (needsAccess) ({ notificationDots.openAccessSettings(context) }) else null,
                                ) { on ->
                                    onUpdatePrefs { it.copy(notificationDots = on) }
                                    if (on && !hasDotAccess) notificationDots.openAccessSettings(context)
                                }
                            }
                        }
                    }

                    SettingsPage.Appearance -> {
                        item { GroupNote(stringResource(R.string.appearance_description)) }
                        gap()
                        item {
                            SettingsGroup {
                                CardBlock {
                                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                                        AppearanceMode.entries.forEachIndexed { index, mode ->
                                            SegmentedButton(
                                                selected = mode == prefs.appearance,
                                                onClick = { onUpdatePrefs { it.copy(appearance = mode) } },
                                                shape = SegmentedButtonDefaults.itemShape(index, AppearanceMode.entries.size),
                                            ) { Text(mode.label) }
                                        }
                                    }
                                }
                            }
                        }
                        item { GroupHeader(stringResource(R.string.on_the_wallpaper)) }
                        item {
                            SettingsGroup {
                                ChoiceOption(
                                    Icons.Outlined.FormatColorText,
                                    stringResource(R.string.text_color),
                                    textColorLabel(prefs.homeTextColor),
                                ) { showTextColors = true }
                                SwitchOption(
                                    Icons.Outlined.Gradient,
                                    stringResource(R.string.shade_behind_text),
                                    stringResource(R.string.shade_behind_text_summary),
                                    checked = prefs.homeTextShade,
                                ) { on -> onUpdatePrefs { it.copy(homeTextShade = on) } }
                            }
                        }
                    }

                    SettingsPage.Backup -> {
                        item {
                            SettingsGroup {
                                Option(Icons.Outlined.Upload, stringResource(R.string.back_up_themes), stringResource(R.string.save_themes_dock_and_settings_to_a_file)) {
                                    exportLauncher.launch("phases-${LocalDate.now()}.json")
                                }
                                Option(Icons.Outlined.Download, stringResource(R.string.restore_from_backup), stringResource(R.string.replaces_your_current_themes_dock_and_settings)) {
                                    importLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream"))
                                }
                                Option(Icons.Outlined.Restore, stringResource(R.string.run_setup_again), stringResource(R.string.pick_favorites_and_add_themes_from_presets), onClick = onRunSetup)
                            }
                        }
                    }

                    SettingsPage.About -> {
                        item {
                            SettingsGroup {
                                Option(Icons.Outlined.Info, stringResource(R.string.phases), versionName?.let { stringResource(R.string.version, it) }, onClick = null)
                                if (defaultHome.isDefault) {
                                    Option(Icons.Rounded.CheckCircle, stringResource(R.string.default_home_app), stringResource(R.string.phases_is_your_home_app), onClick = null)
                                } else {
                                    Option(Icons.Outlined.Home, stringResource(R.string.set_as_default_home_app), stringResource(R.string.so_the_home_button_opens_phases), onClick = defaultHome.request)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.navigationBarsPadding().height(24.dp)) }
            }
        }
    }

    if (showHiddenApps) {
        HiddenAppsSheet(
            allApps = allApps,
            hidden = prefs.hiddenApps,
            onSave = { keys ->
                showHiddenApps = false
                onUpdatePrefs { it.copy(hiddenApps = keys) }
            },
            onDismiss = { showHiddenApps = false },
        )
    }

    if (showDateFormats) {
        ChoiceDialog(
            title = stringResource(R.string.date_format),
            options = DateFormatOption.entries,
            selected = prefs.dateFormat,
            onSelect = { option -> onUpdatePrefs { it.copy(dateFormat = option) } },
            onDismiss = { showDateFormats = false },
        ) { Text(formatDate(it)) }
    }

    if (showTextColors) {
        ChoiceDialog(
            title = stringResource(R.string.text_color),
            options = TextColorChoice.entries,
            selected = TextColorChoice.of(prefs.homeTextColor),
            onSelect = { choice ->
                if (choice == TextColorChoice.Custom) {
                    pickingTextColor = true
                } else {
                    onUpdatePrefs { it.copy(homeTextColor = choice.argb) }
                }
            },
            onDismiss = { showTextColors = false },
        ) { Text(stringResource(it.labelRes)) }
    }

    if (pickingTextColor) {
        ColorPickerDialog(
            initial = prefs.homeTextColor ?: TextColorChoice.White.argb!!,
            onPick = { argb ->
                pickingTextColor = false
                onUpdatePrefs { it.copy(homeTextColor = argb) }
            },
            onDismiss = { pickingTextColor = false },
        )
    }

    if (showSwitcherStyles) {
        ChoiceDialog(
            title = stringResource(R.string.switcher_style),
            options = SwitcherStyle.entries,
            selected = prefs.switcherStyle,
            onSelect = { option -> onUpdatePrefs { it.copy(switcherStyle = option) } },
            onDismiss = { showSwitcherStyles = false },
        ) { option ->
            Column {
                Text(option.label)
                Text(
                    stringResource(option.descriptionRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showArrangements) {
        ChoiceDialog(
            title = stringResource(R.string.icon_arrangement),
            description = stringResource(R.string.icon_arrangement_description),
            options = IconArrangement.entries,
            selected = prefs.iconArrangement,
            onSelect = { option -> onUpdatePrefs { it.copy(iconArrangement = option) } },
            onDismiss = { showArrangements = false },
        ) { Text(it.label) }
    }

    if (showIconPacks) {
        ChoiceDialog(
            title = stringResource(R.string.icon_pack),
            options = listOf<String?>(null) + iconPacks.map { it.packageName },
            selected = prefs.iconPack,
            onSelect = { pack -> onUpdatePrefs { it.copy(iconPack = pack) } },
            onDismiss = { showIconPacks = false },
            footer = {
                if (iconPacks.isEmpty()) {
                    Text(
                        stringResource(R.string.icon_packs_made_for_nova_adw_or_apex_launchers_w),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
        ) { pack -> Text(iconPacks.firstOrNull { it.packageName == pack }?.label ?: stringResource(R.string.app_icons_none)) }
    }

    if (explainLock) {
        AlertDialog(
            onDismissRequest = { explainLock = false },
            title = { Text(stringResource(R.string.turn_on_screen_locking)) },
            text = {
                Text(
                    stringResource(R.string.android_only_lets_apps_lock_the_screen_through_a) + " " +
                        stringResource(R.string.on_the_next_screen_open_phases_double_tap) +
                        stringResource(R.string.it_is_used_only_to_lock_the_screen_it_can_t_read),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    explainLock = false
                    LockScreenService.openSettings(context)
                }) { Text(stringResource(R.string.open_settings)) }
            },
            dismissButton = { TextButton(onClick = { explainLock = false }) { Text(stringResource(R.string.not_now)) } },
        )
    }

    if (choosingMinLaunches) {
        ChoiceDialog(
            title = stringResource(R.string.suggest_an_app_after),
            options = LauncherPrefs.SUGGESTION_LAUNCH_CHOICES,
            selected = prefs.suggestionMinLaunches,
            onSelect = { count -> onUpdatePrefs { it.copy(suggestionMinLaunches = count) } },
            onDismiss = { choosingMinLaunches = false },
        ) { Text(pluralStringResource(R.plurals.opens_in_two_weeks, it, it)) }
    }

    pendingImport?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingImport = null },
            title = { Text(stringResource(R.string.restore_from_backup_2)) },
            text = { Text(stringResource(R.string.your_current_themes_dock_and_launcher_settings_w)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingImport = null
                    onImport(uri)
                }) { Text(stringResource(R.string.restore)) }
            },
            dismissButton = { TextButton(onClick = { pendingImport = null }) { Text(stringResource(R.string.cancel)) } },
        )
    }
}

/** Space between two groups on a page. */
private fun LazyListScope.gap() = item { Spacer(Modifier.height(12.dp)) }

private fun hasContactsPermission(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED

private val DrawerSort.shortLabel: String
    @Composable get() = when (this) {
        DrawerSort.Name -> "A\u2013Z"
        DrawerSort.MostUsed -> stringResource(R.string.most_used)
        DrawerSort.Newest -> stringResource(R.string.newest)
    }

/** The choices for the color of text on the wallpaper; [argb] is null for Automatic and Custom. */
internal enum class TextColorChoice(@StringRes val labelRes: Int, val argb: Int?) {
    Automatic(R.string.text_color_automatic, null),
    White(R.string.white, 0xFFFFFFFF.toInt()),
    Black(R.string.black, 0xFF000000.toInt()),
    Custom(R.string.custom_color, null),
    ;

    companion object {
        fun of(argb: Int?): TextColorChoice = when (argb) {
            null -> Automatic
            White.argb -> White
            Black.argb -> Black
            else -> Custom
        }
    }
}

@Composable
private fun textColorLabel(argb: Int?): String = when (val choice = TextColorChoice.of(argb)) {
    TextColorChoice.Custom -> stringResource(R.string.custom_color_hex, "%06X".format(argb!! and 0xFFFFFF))
    else -> stringResource(choice.labelRes)
}
