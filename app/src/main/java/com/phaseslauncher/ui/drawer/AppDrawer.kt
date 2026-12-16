package com.phaseslauncher.ui.drawer

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.os.Build
import android.view.WindowManager
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.phaseslauncher.DrawerState
import com.phaseslauncher.R
import com.phaseslauncher.data.apps.AppInfo
import com.phaseslauncher.data.apps.ProfileState
import com.phaseslauncher.data.apps.ProfileType
import com.phaseslauncher.data.search.Calculation
import com.phaseslauncher.data.search.ContactResult
import com.phaseslauncher.data.search.SettingsResult
import com.phaseslauncher.data.settings.DrawerBackground
import com.phaseslauncher.data.settings.DrawerLayout
import com.phaseslauncher.data.settings.DrawerSort
import com.phaseslauncher.ui.components.AppAction
import com.phaseslauncher.ui.components.AppTileWithMenu
import com.phaseslauncher.ui.components.LocalExternalDrag
import com.phaseslauncher.ui.components.TilePadding
import com.phaseslauncher.ui.components.dragToHome
import com.phaseslauncher.ui.components.drawerLabelStyle
import com.phaseslauncher.ui.components.label
import com.phaseslauncher.ui.components.rememberAppMenuState
import com.phaseslauncher.ui.theme.LocalDarkTheme
import java.util.function.Consumer
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun AppDrawer(
    state: DrawerState,
    query: String,
    onQueryChange: (String) -> Unit,
    onLaunch: (AppInfo, Rect?) -> Unit,
    appActions: (AppInfo) -> List<AppAction>,
    /** Shared with the home screen's swipe; pulling the drawer down moves it, releasing settles it. */
    swipe: DrawerSwipeState,
    onOpenSettings: () -> Unit,
    onSelectProfile: (ProfileType) -> Unit,
    onSetProfileQuiet: (ProfileState, Boolean) -> Unit,
    searchActions: DrawerSearchActions,
    /** Opened for searching: focus the search bar and show the keyboard. */
    openKeyboard: Boolean,
    onSortChange: (DrawerSort) -> Unit,
    modifier: Modifier = Modifier,
    look: DrawerLook = DrawerLook(),
    /**
     * The drawer stays composed while closed, so the first pull doesn't stall on building it.
     * Closing resets it the way leaving the composition used to: back at the top, no keyboard.
     */
    isOpen: Boolean = true,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val gridState = rememberLazyGridState()
    // Sideways pages: how many apps fit on one is known once the page is measured.
    var appsPerPage by remember { mutableIntStateOf(1) }
    val pagerState = rememberPagerState { (state.apps.size + appsPerPage - 1) / appsPerPage }
    val currentSwipe = rememberUpdatedState(swipe)

    // One menu at a time across the drawer, closed with it (e.g. when an app is carried out to home).
    val menuState = rememberAppMenuState()
    LaunchedEffect(isOpen) {
        if (isOpen) return@LaunchedEffect
        menuState.close()
        keyboard?.hide()
        gridState.scrollToItem(0)
        pagerState.scrollToPage(0)
    }

    LaunchedEffect(openKeyboard) {
        if (!openKeyboard) return@LaunchedEffect
        // Let the open animation start before the keyboard pushes the layout.
        delay(120)
        focusRequester.requestFocus()
        keyboard?.show()
    }

    // New query → jump back to the best match at the top.
    LaunchedEffect(query) { gridState.scrollToItem(0) }

    // Pulling down past the top of the list drags the drawer down with the finger; scrolling hides
    // the keyboard. Once the drawer is moving it takes the whole gesture, so dragging back up
    // re-opens it instead of scrolling the list.
    val pullToClose = remember {
        object : NestedScrollConnection {
            var movingDrawer = false

            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                if (available.y < 0) keyboard?.hide()
                if (!movingDrawer) return Offset.Zero
                currentSwipe.value.dragBy(available.y)
                return Offset(0f, available.y)
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || available.y <= 0f || consumed.y != 0f) return Offset.Zero
                movingDrawer = true
                keyboard?.hide()
                currentSwipe.value.dragBy(available.y)
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (!movingDrawer) return Velocity.Zero
                movingDrawer = false
                currentSwipe.value.release(available.y)
                return available
            }
        }
    }

    // The header (handle + search bar) can also be dragged down; the drawer follows it.
    val headerDragState = rememberDraggableState { delta -> currentSwipe.value.dragBy(delta) }

    val blur = look.background == DrawerBackground.Blur && rememberWindowBlurAvailable()
    if (blur) WallpaperBlur(swipe)
    val base = MaterialTheme.colorScheme.surface
    val tinted = look.tint?.let { lerp(base, it, if (LocalDarkTheme.current) 0.16f else 0.10f) } ?: base
    // Opaque enough that labels keep at least 4.5:1 contrast over a plain white or black wallpaper.
    val opacity = when {
        look.background == DrawerBackground.Solid -> 0.97f
        blur -> 0.72f
        else -> 0.82f
    }

    Surface(
        modifier = modifier
            .fillMaxSize()
            // While closed (parked off screen) focus must not land here: Android re-focuses the
            // window's first focusable after a Home press or a clearFocus, and that would be the
            // search field, bringing the keyboard up over home.
            .focusProperties { if (!isOpen) onEnter = { cancelFocusChange() } }
            .focusGroup(),
        color = tinted.copy(alpha = opacity),
        // Set explicitly: the translucent color matches no scheme color, so it can't be derived.
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        val headerDrag = Modifier
            .fillMaxWidth()
            .draggable(
                state = headerDragState,
                orientation = Orientation.Vertical,
                onDragStopped = { velocity -> swipe.release(velocity) },
            )
        val searchArea: @Composable (Modifier) -> Unit = { areaModifier ->
            Column(headerDrag.then(areaModifier)) {
                // Recreated on close: a focused field left behind would bring the keyboard back
                // when the window regains focus after a Home press.
                key(isOpen) {
                    SearchField(
                        onOpenSettings = onOpenSettings,
                        sort = state.sort,
                        onSortChange = onSortChange,
                        query = query,
                        onQueryChange = onQueryChange,
                        // Go: open the top app, or search the web when no app matches.
                        onSearch = {
                            val top = state.apps.firstOrNull()
                            if (top != null) {
                                onLaunch(top, null)
                            } else if (query.isNotBlank()) {
                                searchActions.onSearchWeb(query)
                            }
                        },
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                    )
                }
                if (state.profiles.size > 1 && query.isBlank()) {
                    ProfileTabs(state, onSelectProfile)
                }
            }
        }
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) {
            Box(headerDrag) {
                Box(
                    Modifier
                        .align(Alignment.Center)
                        .padding(top = 10.dp, bottom = 6.dp)
                        .size(width = 36.dp, height = 4.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), CircleShape),
                )
            }
            if (!look.searchAtBottom) searchArea(Modifier)

            state.selectedProfileState?.takeIf { query.isBlank() && it.type != ProfileType.Personal }?.let { profile ->
                ProfileBanner(profile, onSetProfileQuiet)
            }

            val bottomInsets = WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom)
            Box(Modifier.fillMaxWidth().weight(1f)) {
                when {
                    state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                    state.apps.isEmpty() && query.isBlank() -> Text(
                        text = stringResource(R.string.no_apps_here),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 48.dp),
                    )

                    else -> {
                        // The A-Z rail: browsing by name with enough apps to need it.
                        val showRail = look.alphabet && query.isBlank() && state.sort == DrawerSort.Name && state.apps.size > RAIL_MIN_APPS
                        val inRow = look.layout == DrawerLayout.List
                        val letters = remember(state.apps, showRail) { if (showRail) letterIndex(state.apps) else emptyList() }
                        val scope = rememberCoroutineScope()
                        // Search results always scroll down: they mix apps with contacts and settings.
                        val paged = look.sideways && look.layout == DrawerLayout.Grid && query.isBlank()
                        val dimmed = query.isBlank() && state.selectedProfileState?.isQuiet == true
                        if (paged) {
                            PagedGrid(
                                apps = state.apps,
                                suggestions = state.suggestions,
                                allAppsLabel = if (state.sort == DrawerSort.Name) stringResource(R.string.all_apps) else stringResource(R.string.all_apps_2, state.sort.label.lowercase()),
                                pagerState = pagerState,
                                onAppsPerPage = { appsPerPage = it },
                                swipe = swipe,
                                bottomPadding = if (look.searchAtBottom) 0.dp else bottomInsets.asPaddingValues().calculateBottomPadding(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 8.dp, end = if (showRail) RailWidth else 8.dp)
                                    .alpha(if (dimmed) 0.45f else 1f),
                            ) { app ->
                                AppTileWithMenu(
                                    app = app,
                                    labelStyle = drawerLabelStyle(),
                                    labelLines = DRAWER_LABEL_LINES,
                                    onClick = { bounds -> onLaunch(app, bounds) },
                                    menuState = menuState,
                                    actions = {
                                        keyboard?.hide()
                                        appActions(app)
                                    },
                                    modifier = Modifier.fillMaxWidth().dragToHome(app, LocalExternalDrag.current),
                                )
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = if (inRow) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 80.dp),
                                state = gridState,
                                contentPadding = if (look.searchAtBottom) PaddingValues(bottom = 8.dp) else bottomInsets.asPaddingValues(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 8.dp, end = if (showRail) RailWidth else 8.dp)
                                    .nestedScroll(pullToClose)
                                    // Dim a paused work profile's apps, like the stock launcher.
                                    .alpha(if (dimmed) 0.45f else 1f),
                            ) {
                                state.calculation?.let { calculation ->
                                    item(key = "calculation", span = { GridItemSpan(maxLineSpan) }) { CalculationCard(calculation) }
                                }
                                if (state.suggestions.isNotEmpty()) {
                                    item(key = "suggestedHeader", span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.suggested)) }
                                    items(state.suggestions, key = { "suggested-" + it.key }) { app ->
                                        AppTileWithMenu(
                                            app = app,
                                            labelStyle = if (inRow) listLabelStyle() else drawerLabelStyle(),
                                            iconSize = if (inRow) ListIconSize else 56.dp,
                                            inRow = inRow,
                                            labelLines = DRAWER_LABEL_LINES,
                                            onClick = { bounds -> onLaunch(app, bounds) },
                                            menuState = menuState,
                                            actions = { appActions(app) },
                                            modifier = Modifier.animateItem().dragToHome(app, LocalExternalDrag.current),
                                        )
                                    }
                                    item(key = "allHeader", span = { GridItemSpan(maxLineSpan) }) {
                                        SectionLabel(if (state.sort == DrawerSort.Name) stringResource(R.string.all_apps) else stringResource(R.string.all_apps_2, state.sort.label.lowercase()))
                                    }
                                }
                                if (query.isNotBlank() && state.apps.isEmpty() && state.calculation == null) {
                                    item(key = "noApps", span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.no_apps_match, query)) }
                                }
                                items(state.apps, key = { it.key }) { app ->
                                    AppTileWithMenu(
                                        app = app,
                                        labelStyle = if (inRow) listLabelStyle() else drawerLabelStyle(),
                                        iconSize = if (inRow) ListIconSize else 56.dp,
                                        inRow = inRow,
                                        labelLines = DRAWER_LABEL_LINES,
                                        onClick = { bounds -> onLaunch(app, bounds) },
                                        menuState = menuState,
                                        actions = {
                                            keyboard?.hide()
                                            appActions(app)
                                        },
                                        modifier = Modifier.animateItem().dragToHome(app, LocalExternalDrag.current),
                                    )
                                }
                                if (query.isNotBlank()) {
                                    searchExtras(state, query, searchActions)
                                }
                            }
                        }
                        if (showRail) {
                            // Grid items before the apps: the suggestions and their two headers.
                            val appsStart = if (state.suggestions.isNotEmpty()) state.suggestions.size + 2 else 0
                            AlphabetRail(
                                letters = letters.map { it.first },
                                onLetter = { letter ->
                                    val index = letters.firstOrNull { it.first == letter }?.second ?: return@AlphabetRail
                                    scope.launch {
                                        if (paged) pagerState.scrollToPage(index / appsPerPage) else gridState.scrollToItem(appsStart + index)
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(bottom = if (look.searchAtBottom) 0.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()),
                            )
                        }
                    }
                }
            }
            if (look.searchAtBottom) searchArea(Modifier.windowInsetsPadding(bottomInsets))
        }
    }
}

/** How the drawer looks, from *Settings → App drawer*. */
data class DrawerLook(
    val background: DrawerBackground = DrawerBackground.Solid,
    /** The current phase's color to tint the drawer with, or null for none. */
    val tint: Color? = null,
    val layout: DrawerLayout = DrawerLayout.Grid,
    val alphabet: Boolean = true,
    val searchAtBottom: Boolean = false,
    /** In the grid layout, pages of apps side by side instead of one long list. */
    val sideways: Boolean = false,
)

/**
 * The grid as full pages swiped sideways, with dots for the pages below. Suggestions stay in a row
 * above. Pulling down anywhere on it pulls the drawer down, as the top of the list does.
 */
@Composable
private fun PagedGrid(
    apps: List<AppInfo>,
    suggestions: List<AppInfo>,
    allAppsLabel: String,
    pagerState: PagerState,
    onAppsPerPage: (Int) -> Unit,
    swipe: DrawerSwipeState,
    bottomPadding: Dp,
    modifier: Modifier = Modifier,
    tile: @Composable (AppInfo) -> Unit,
) {
    val labelLine = with(LocalDensity.current) { drawerLabelStyle().lineHeight.toDp() }
    val tileHeight = 56.dp + TilePadding.vertical * 2 + TilePadding.labelGap + labelLine * DRAWER_LABEL_LINES
    val currentSwipe = rememberUpdatedState(swipe)
    val pullState = rememberDraggableState { delta -> currentSwipe.value.dragBy(delta) }
    BoxWithConstraints(
        modifier.draggable(
            state = pullState,
            orientation = Orientation.Vertical,
            onDragStopped = { velocity -> currentSwipe.value.release(velocity) },
        ),
    ) {
        val columns = max(1, (maxWidth / 80.dp).toInt())
        Column(Modifier.fillMaxSize().padding(bottom = bottomPadding)) {
            if (suggestions.isNotEmpty()) {
                SectionLabel(stringResource(R.string.suggested))
                AppRow(suggestions.take(columns), columns, Modifier.height(tileHeight), tile)
                SectionLabel(allAppsLabel)
            }
            BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
                val rows = max(1, ((maxHeight - PageDotsHeight) / tileHeight).toInt())
                val perPage = rows * columns
                SideEffect { onAppsPerPage(perPage) }
                Column(Modifier.fillMaxSize()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().weight(1f)) { page ->
                        val pageApps = apps.drop(page * perPage).take(perPage).chunked(columns)
                        // Every row keeps its slot, so a part-filled last page lines up with the others.
                        Column(Modifier.fillMaxSize()) {
                            repeat(rows) { row ->
                                AppRow(pageApps.getOrNull(row).orEmpty(), columns, Modifier.weight(1f), tile)
                            }
                        }
                    }
                    PageDots(pagerState, Modifier.fillMaxWidth().height(PageDotsHeight))
                }
            }
        }
    }
}

@Composable
private fun AppRow(apps: List<AppInfo>, columns: Int, modifier: Modifier, tile: @Composable (AppInfo) -> Unit) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        apps.forEach { app -> Box(Modifier.weight(1f)) { tile(app) } }
        repeat(columns - apps.size) { Spacer(Modifier.weight(1f)) }
    }
}

/** A dot per page, the current one larger and in the accent color. */
@Composable
private fun PageDots(pagerState: PagerState, modifier: Modifier = Modifier) {
    val res = LocalResources.current
    val count = pagerState.pageCount
    Row(
        modifier.semantics {
            if (count > 1) contentDescription = res.getString(R.string.page_of, pagerState.currentPage + 1, count)
        },
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (count <= 1) return@Row
        repeat(count) { page ->
            val current = page == pagerState.currentPage
            Box(
                Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (current) 8.dp else 6.dp)
                    .background(
                        if (current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        CircleShape,
                    ),
            )
        }
    }
}

private val PageDotsHeight = 28.dp

/** Long names wrap onto a second line instead of being cut off; every tile keeps room for two. */
private const val DRAWER_LABEL_LINES = 2

private val ListIconSize = 40.dp

@Composable
private fun listLabelStyle() = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)

/** Whether this phone can blur what's behind a window right now (Android 12+, and off in battery saver on some phones). */
@Composable
private fun rememberWindowBlurAvailable(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
    val context = LocalContext.current
    val windowManager = remember(context) { context.getSystemService(WindowManager::class.java) }
    var enabled by remember { mutableStateOf(windowManager?.isCrossWindowBlurEnabled == true) }
    DisposableEffect(windowManager) {
        val listener = Consumer<Boolean> { enabled = it }
        windowManager?.addCrossWindowBlurEnabledListener(context.mainExecutor, listener)
        onDispose { windowManager?.removeCrossWindowBlurEnabledListener(listener) }
    }
    return enabled
}

/**
 * Blurs the wallpaper behind the launcher's window as the drawer comes up; home's own items fade
 * out meanwhile, so only the wallpaper is behind the drawer. Uses blur-behind: background blur
 * only works on translucent windows, which a launcher's isn't. Each change is a window update,
 * so the radius moves in a few steps rather than every frame.
 */
@Composable
private fun WallpaperBlur(swipe: DrawerSwipeState) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val window = (LocalView.current.context as? Activity)?.window ?: return
    val maxRadius = with(LocalDensity.current) { MaxBlur.roundToPx() }
    fun setRadius(radius: Int) {
        if (radius > 0) {
            window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
        }
        window.attributes = window.attributes.apply { blurBehindRadius = radius }
    }
    LaunchedEffect(window, swipe) {
        snapshotFlow { (swipe.progress.coerceIn(0f, 1f) * BLUR_STEPS).roundToInt() }
            .collect { step -> setRadius(maxRadius * step / BLUR_STEPS) }
    }
    DisposableEffect(window) { onDispose { setRadius(0) } }
}

private const val BLUR_STEPS = 8
private val MaxBlur = 40.dp

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    sort: DrawerSort,
    onSortChange: (DrawerSort) -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text(stringResource(R.string.search_apps_contacts_settings), maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.clear_search))
                }
            } else {
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.drawer_options))
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, shape = RoundedCornerShape(16.dp)) {
                        Text(
                            stringResource(R.string.sort_apps_by),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                        DrawerSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                leadingIcon = { RadioButton(selected = option == sort, onClick = null) },
                                onClick = {
                                    menuOpen = false
                                    onSortChange(option)
                                },
                            )
                        }
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.launcher_settings)) },
                            leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                            onClick = {
                                menuOpen = false
                                onOpenSettings()
                            },
                        )
                    }
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(onGo = { onSearch() }),
    )
}

@Composable
private fun ProfileTabs(state: DrawerState, onSelect: (ProfileType) -> Unit) {
    val selectedIndex = state.profiles.indexOfFirst { it.type == state.selectedProfile }.coerceAtLeast(0)
    SecondaryTabRow(
        selectedTabIndex = selectedIndex,
        containerColor = Color.Transparent,
        modifier = Modifier.padding(horizontal = 16.dp),
    ) {
        state.profiles.forEach { profile ->
            Tab(
                selected = profile.type == state.selectedProfile,
                onClick = { onSelect(profile.type) },
                text = { Text(profile.type.title) },
                icon = { Icon(profile.type.icon, contentDescription = null, modifier = Modifier.size(20.dp)) },
            )
        }
    }
}

/** Work profile paused / private space locked, with the button to change it. */
@Composable
private fun ProfileBanner(profile: ProfileState, onSetQuiet: (ProfileState, Boolean) -> Unit) {
    val res = LocalResources.current
    val (text, action) = when {
        profile.type == ProfileType.Work && profile.isQuiet -> stringResource(R.string.work_apps_are_paused) to stringResource(R.string.turn_on)
        profile.type == ProfileType.Work -> null to stringResource(R.string.pause_work_apps)
        profile.isQuiet -> stringResource(R.string.private_space_is_locked) to stringResource(R.string.unlock)
        else -> null to stringResource(R.string.lock_private_space)
    }
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .then(
                if (text != null) {
                    Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(start = 16.dp)
                } else {
                    Modifier
                },
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (text != null) Arrangement.SpaceBetween else Arrangement.End,
    ) {
        if (text != null) {
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        TextButton(onClick = { onSetQuiet(profile, !profile.isQuiet) }) { Text(action) }
    }
}

private val ProfileType.title: String
    @Composable get() = when (this) {
        ProfileType.Personal -> stringResource(R.string.personal)
        ProfileType.Work -> stringResource(R.string.work)
        ProfileType.Private -> stringResource(R.string.private_profile)
    }

private val ProfileType.icon: ImageVector
    get() = when (this) {
        ProfileType.Personal -> Icons.Outlined.Person
        ProfileType.Work -> Icons.Outlined.Work
        ProfileType.Private -> Icons.Outlined.Lock
    }

/** Callbacks for the non-app search results. */
class DrawerSearchActions(
    val onOpenContact: (ContactResult) -> Unit,
    val onOpenSettings: (SettingsResult) -> Unit,
    val onSearchWeb: (String) -> Unit,
    val onAllowContacts: () -> Unit,
    val onDeclineContacts: () -> Unit,
)

/** Contacts, settings pages and a web search, below the matching apps. */
private fun LazyGridScope.searchExtras(state: DrawerState, query: String, actions: DrawerSearchActions) {
    if (state.contacts.isNotEmpty()) {
        item(key = "contactsHeader", span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.contacts)) }
        items(state.contacts, key = { "contact-" + it.id }, span = { GridItemSpan(maxLineSpan) }) { contact ->
            ResultRow(
                leading = { ContactAvatar(contact) },
                title = contact.name,
                onClick = { actions.onOpenContact(contact) },
            )
        }
    }
    if (state.askContactsPermission) {
        item(key = "contactsPrompt", span = { GridItemSpan(maxLineSpan) }) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .padding(start = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stringResource(R.string.search_your_contacts_too),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = actions.onDeclineContacts) { Text(stringResource(R.string.no_thanks)) }
                TextButton(onClick = actions.onAllowContacts) { Text(stringResource(R.string.allow)) }
            }
        }
    }
    if (state.settingsResults.isNotEmpty()) {
        item(key = "settingsHeader", span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.settings)) }
        items(state.settingsResults, key = { "settings-" + it.action }, span = { GridItemSpan(maxLineSpan) }) { result ->
            ResultRow(
                leading = { Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(28.dp)) },
                title = result.title,
                onClick = { actions.onOpenSettings(result) },
            )
        }
    }
    item(key = "web", span = { GridItemSpan(maxLineSpan) }) {
        ResultRow(
            leading = { Icon(Icons.Outlined.TravelExplore, contentDescription = null, modifier = Modifier.size(28.dp)) },
            title = stringResource(R.string.search_the_web_for, query.trim()),
            onClick = { actions.onSearchWeb(query.trim()) },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(start = 12.dp, top = 20.dp, bottom = 8.dp)
            .semantics { heading() },
    )
}

/** "= result" for a search that's arithmetic or a unit conversion. Tap to copy the result. */
@Composable
private fun CalculationCard(calculation: Calculation) {
    val res = LocalResources.current
    val context = LocalContext.current
    Surface(
        onClick = {
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard?.setPrimaryClip(ClipData.newPlainText(res.getString(R.string.result), calculation.result))
            // Android 13+ shows its own confirmation.
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) Toast.makeText(context, res.getString(R.string.copied), Toast.LENGTH_SHORT).show()
        },
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
    ) {
        Row(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Calculate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    calculation.expression,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "= ${calculation.result}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Outlined.ContentCopy,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private const val RAIL_MIN_APPS = 20
private val RailWidth = 28.dp

/** Each first letter (# for anything else) and the index of its first app. */
private fun letterIndex(apps: List<AppInfo>): List<Pair<String, Int>> {
    val seen = LinkedHashMap<String, Int>()
    apps.forEachIndexed { index, app ->
        val first = app.label.firstOrNull()
        val letter = if (first != null && first.isLetter()) first.uppercase() else "#"
        seen.putIfAbsent(letter, index)
    }
    return seen.entries.map { it.key to it.value }
}

/**
 * Letters down the drawer's edge: drag along them (or tap one) to jump to the apps starting with
 * that letter. A bubble shows the letter beside the finger. Hidden from screen readers, which
 * scroll the list directly.
 */
@Composable
private fun AlphabetRail(letters: List<String>, onLetter: (String) -> Unit, modifier: Modifier = Modifier) {
    if (letters.isEmpty()) return
    val haptics = LocalHapticFeedback.current
    var active by remember { mutableStateOf<String?>(null) }
    var fingerY by remember { mutableFloatStateOf(0f) }
    var railHeight by remember { mutableIntStateOf(1) }
    val currentOnLetter by rememberUpdatedState(onLetter)

    fun pick(y: Float) {
        fingerY = y
        val letter = letters[(y / railHeight * letters.size).toInt().coerceIn(0, letters.lastIndex)]
        if (letter != active) {
            active = letter
            haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
            currentOnLetter(letter)
        }
    }

    Box(modifier) {
        Column(
            Modifier
                .width(RailWidth)
                .padding(vertical = 8.dp)
                .onSizeChanged { railHeight = it.height.coerceAtLeast(1) }
                .pointerInput(letters) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        pick(down.position.y)
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            change.consume()
                            pick(change.position.y)
                        }
                        active = null
                    }
                }
                .clearAndSetSemantics { },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            letters.forEach { letter ->
                Text(
                    letter,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (letter == active) FontWeight.Bold else FontWeight.Medium,
                    color = if (letter == active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
        active?.let { letter ->
            val bubble = 56.dp
            Box(
                Modifier
                    // Takes no room in the rail, so the letters don't shift while it shows.
                    .layout { measurable, _ ->
                        val placeable = measurable.measure(Constraints.fixed(bubble.roundToPx(), bubble.roundToPx()))
                        layout(0, 0) {
                            placeable.place(-(bubble + 12.dp).roundToPx(), (fingerY - placeable.height / 2f).roundToInt())
                        }
                    }
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 28.dp, bottomEnd = 6.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(letter, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
    }
}

@Composable
private fun ResultRow(leading: @Composable () -> Unit, title: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { leading() }
        Spacer(Modifier.width(16.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ContactAvatar(contact: ContactResult) {
    val context = LocalContext.current
    val photo by produceState<ImageBitmap?>(null, contact.photoUri) {
        value = contact.photoUri?.let { uri ->
            withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
            }
        }
    }
    Box(
        Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        val image = photo
        if (image != null) {
            Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.matchParentSize())
        } else {
            Text(
                contact.name.firstOrNull()?.uppercase() ?: "?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
