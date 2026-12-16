package com.phaseslauncher.ui.editor

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.phaseslauncher.R
import com.phaseslauncher.ui.theme.contentColorOn

private val Rainbow = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)

/**
 * The swatch after the preset colors. Shows the phase's own color when it isn't a preset,
 * otherwise a rainbow ring; tapping it opens [ColorPickerDialog].
 */
@Composable
internal fun CustomColorSwatch(color: Int, isCustom: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Brush.sweepGradient(Rainbow))
            .padding(if (isCustom) 3.dp else 4.dp)
            .clip(CircleShape)
            .background(if (isCustom) Color(color) else MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) { selected = isCustom },
        contentAlignment = Alignment.Center,
    ) {
        val description = stringResource(R.string.custom_color)
        if (isCustom) {
            Icon(Icons.Rounded.Check, contentDescription = description, tint = contentColorOn(Color(color)))
        } else {
            Icon(
                Icons.Outlined.Palette,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Pick any color by hue, saturation and brightness, or type its hex code. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ColorPickerDialog(initial: Int, onPick: (Int) -> Unit, onDismiss: () -> Unit) {
    val start = remember(initial) { FloatArray(3).also { AndroidColor.colorToHSV(initial, it) } }
    var hue by rememberSaveable { mutableFloatStateOf(start[0]) }
    var saturation by rememberSaveable { mutableFloatStateOf(start[1]) }
    var brightness by rememberSaveable { mutableFloatStateOf(start[2]) }
    val argb = AndroidColor.HSVToColor(floatArrayOf(hue, saturation, brightness))
    var hex by rememberSaveable { mutableStateOf(toHex(argb)) }

    fun fromSliders(h: Float = hue, s: Float = saturation, v: Float = brightness) {
        hue = h
        saturation = s
        brightness = v
        hex = toHex(AndroidColor.HSVToColor(floatArrayOf(h, s, v)))
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.custom_color)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                    )
                    Spacer(Modifier.width(16.dp))
                    OutlinedTextField(
                        value = hex,
                        onValueChange = { typed ->
                            val clean = typed.removePrefix("#").filter { it.isLetterOrDigit() }.take(6).uppercase()
                            hex = clean
                            parseHex(clean)?.let { parsed ->
                                val hsv = FloatArray(3).also { AndroidColor.colorToHSV(parsed, it) }
                                hue = hsv[0]
                                saturation = hsv[1]
                                brightness = hsv[2]
                            }
                        },
                        label = { Text(stringResource(R.string.hex_code)) },
                        prefix = { Text("#") },
                        singleLine = true,
                        isError = parseHex(hex) == null,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            keyboardType = KeyboardType.Ascii,
                            autoCorrectEnabled = false,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))
                GradientSlider(
                    label = stringResource(R.string.hue),
                    value = hue / 360f,
                    brush = Brush.horizontalGradient(Rainbow),
                    onValueChange = { fromSliders(h = it * 360f) },
                )
                GradientSlider(
                    label = stringResource(R.string.saturation),
                    value = saturation,
                    brush = Brush.horizontalGradient(
                        listOf(hsv(hue, 0f, brightness), hsv(hue, 1f, brightness)),
                    ),
                    onValueChange = { fromSliders(s = it) },
                )
                GradientSlider(
                    label = stringResource(R.string.brightness),
                    value = brightness,
                    brush = Brush.horizontalGradient(listOf(Color.Black, hsv(hue, saturation, 1f))),
                    onValueChange = { fromSliders(v = it) },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onPick(argb) }, enabled = parseHex(hex) != null) { Text(stringResource(R.string.done)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

/** A labelled slider whose track shows the colors it moves through. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradientSlider(label: String, value: Float, brush: Brush, onValueChange: (Float) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.semantics { contentDescription = label },
            track = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(CircleShape)
                        .background(brush)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                )
            },
        )
    }
}

private fun hsv(h: Float, s: Float, v: Float) = Color(AndroidColor.HSVToColor(floatArrayOf(h, s, v)))

private fun toHex(argb: Int) = "%06X".format(argb and 0xFFFFFF)

/** The opaque color for a 6-digit hex code, or null if [text] isn't one. */
internal fun parseHex(text: String): Int? {
    if (text.length != 6 || !text.all { it in '0'..'9' || it.uppercaseChar() in 'A'..'F' }) return null
    return (0xFF000000 or text.toLong(16)).toInt()
}
