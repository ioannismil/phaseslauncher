package com.phaseslauncher.ui.home

import android.content.ActivityNotFoundException
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.phaseslauncher.R
import com.phaseslauncher.ui.settings.SettingsGroup
import com.phaseslauncher.ui.settings.groupItemShape
import com.phaseslauncher.ui.settings.settingsBackgroundColor
import com.phaseslauncher.ui.settings.settingsCardColor
import com.phaseslauncher.ui.theme.SheetBarsFollowTheme
import com.phaseslauncher.ui.theme.sheetProperties

/** Opened by long-pressing empty space on the home screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeOptionsSheet(
    onOpenDrawer: () -> Unit,
    onNewTheme: () -> Unit,
    onAddWidget: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
) {
    val res = LocalResources.current
    val context = LocalContext.current

    fun setWallpaper() {
        try {
            context.startActivity(
                Intent.createChooser(Intent(Intent.ACTION_SET_WALLPAPER), res.getString(R.string.set_wallpaper))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: ActivityNotFoundException) {
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        properties = sheetProperties(tall = false),
        // Short enough to show whole; half open would hide the settings row.
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = settingsBackgroundColor(),
    ) {
        SheetBarsFollowTheme(tall = false)
        Column(
            Modifier
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                stringResource(R.string.phases),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
            val actions = listOf(
                // All apps stays reachable here, even with swipe up set to something else.
                MenuAction(Icons.Rounded.Apps, stringResource(R.string.all_apps), null, onOpenDrawer),
                MenuAction(Icons.Rounded.Add, stringResource(R.string.new_theme), null, onNewTheme),
                MenuAction(Icons.Outlined.Widgets, stringResource(R.string.add_widget), stringResource(R.string.to_the_theme_you_re_on), onAddWidget),
                MenuAction(Icons.Outlined.Wallpaper, stringResource(R.string.wallpaper), null, ::setWallpaper),
            )
            SettingsGroup {
                actions.forEachIndexed { index, action ->
                    MenuRow(action, groupItemShape(index, actions.size)) {
                        onDismiss()
                        action.onClick()
                    }
                }
            }
            SettingsGroup {
                MenuRow(
                    MenuAction(Icons.Outlined.Settings, stringResource(R.string.launcher_settings), stringResource(R.string.theme_switcher_side_themes_setup), onOpenSettings),
                    groupItemShape(0, 1),
                    chevron = true,
                ) {
                    onDismiss()
                    onOpenSettings()
                }
            }
        }
    }
}

private class MenuAction(val icon: ImageVector, val title: String, val subtitle: String?, val onClick: () -> Unit)

@Composable
private fun MenuRow(action: MenuAction, shape: Shape, chevron: Boolean = false, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(settingsCardColor())
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(action.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(action.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            action.subtitle?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (chevron) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
