package ireader.presentation.ui.reader.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import ireader.presentation.core.DropdownMenu
import kotlinx.collections.immutable.ImmutableList
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ireader.core.icons.Icons
import ireader.core.icons.automirrored.filled.FormatAlignLeft
import ireader.core.icons.automirrored.filled.FormatAlignRight
import ireader.core.icons.filled.Add
import ireader.core.icons.filled.Check
import ireader.core.icons.filled.ExpandMore
import ireader.core.icons.filled.FormatAlignCenter
import ireader.core.icons.filled.FormatAlignJustify
import ireader.core.icons.filled.Remove
import ireader.domain.models.prefs.PreferenceValues.PreferenceTextAlignment
import ireader.domain.models.reading.ReadingPreset
import ireader.i18n.localize
import ireader.i18n.resources.Res
import ireader.i18n.resources.decrease
import ireader.i18n.resources.font
import ireader.i18n.resources.increase
import ireader.i18n.resources.reading_presets
import ireader.i18n.resources.text_align
import ireader.i18n.resources.text_align_center
import ireader.i18n.resources.text_align_justify
import ireader.i18n.resources.text_align_left
import ireader.i18n.resources.text_align_right
import ireader.presentation.ui.component.components.ReaderGlassSurface

@Composable
fun ReaderTypographyControls(
    presets: ImmutableList<ReadingPreset>,
    isActive: (ReadingPreset) -> Boolean,
    onPreset: (ReadingPreset) -> Unit,
    fontName: String,
    fontPicker: @Composable (close: () -> Unit) -> Unit,
    fontSize: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    alignment: PreferenceTextAlignment,
    onAlignment: (PreferenceTextAlignment) -> Unit,
    modifier: Modifier = Modifier,
    fontSlider: @Composable () -> Unit
) {
    Column(modifier) {
        Text(
            localize(Res.string.reading_presets),
            Modifier.padding(start = 20.dp, top = 16.dp, bottom = 10.dp),
            style = MaterialTheme.typography.titleSmall
        )
        ReadingPresets(presets, isActive, onPreset)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            SizeButton(increase = false, enabled = fontSize > 8, onClick = onDecrease)
            Box(Modifier.weight(1f)) { fontSlider() }
            SizeButton(increase = true, enabled = fontSize < 40, onClick = onIncrease)
        }
        SettingLine(localize(Res.string.font)) {
            FontDropdown(fontName, fontPicker)
        }
        SettingLine(localize(Res.string.text_align)) {
            AlignmentOptions(alignment, onAlignment)
        }
    }
}

@Composable
private fun SettingLine(label: String, content: @Composable () -> Unit) {
    FlowRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.padding(horizontal = 4.dp), style = MaterialTheme.typography.bodyMedium)
        content()
    }
}

@Composable
private fun SizeButton(increase: Boolean, enabled: Boolean, onClick: () -> Unit) {
    ReaderGlassSurface(Modifier.padding(bottom = 12.dp)) {
        Box(
            Modifier.size(48.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (increase) Icons.Default.Add else Icons.Default.Remove,
                localize(if (increase) Res.string.increase else Res.string.decrease),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.38f)
            )
        }
    }
}

@Composable
private fun AlignmentOptions(current: PreferenceTextAlignment, onSelect: (PreferenceTextAlignment) -> Unit) {
    val colors = MaterialTheme.colorScheme
    ReaderGlassSurface {
        Row(Modifier.selectableGroup().padding(horizontal = 4.dp)) {
            for (option in listOf(PreferenceTextAlignment.Left, PreferenceTextAlignment.Center,
                PreferenceTextAlignment.Justify, PreferenceTextAlignment.Right)) {
                val (icon, label) = when (option) {
                    PreferenceTextAlignment.Left ->
                        Icons.AutoMirrored.Filled.FormatAlignLeft to Res.string.text_align_left
                    PreferenceTextAlignment.Center -> Icons.Default.FormatAlignCenter to Res.string.text_align_center
                    PreferenceTextAlignment.Justify -> Icons.Default.FormatAlignJustify to Res.string.text_align_justify
                    else -> Icons.AutoMirrored.Filled.FormatAlignRight to Res.string.text_align_right
                }
                val active = option == current
                Box(
                    Modifier.size(48.dp).clip(CircleShape)
                        .selectable(active, role = Role.RadioButton) { onSelect(option) }
                        .padding(4.dp).background(if (active) colors.primary else Color.Transparent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    val tint = if (active) colors.onPrimary else colors.onSurfaceVariant
                    Icon(icon, localize(label), Modifier.size(20.dp), tint = tint)
                }
            }
        }
    }
}

@Composable
private fun ReadingPresets(
    presets: ImmutableList<ReadingPreset>,
    isActive: (ReadingPreset) -> Boolean,
    onPreset: (ReadingPreset) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    LazyRow(
        modifier = Modifier.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(presets, key = { it.id }) { preset ->
            val selected = isActive(preset)
            val foreground = if (selected) colors.onPrimaryContainer else colors.onSurface
            Column(
                modifier = Modifier.width(200.dp).clip(RoundedCornerShape(20.dp))
                    .background(
                        if (selected) colors.primaryContainer else colors.surfaceContainerHigh.copy(alpha = 0.7f)
                    )
                    .selectable(selected, role = Role.RadioButton) { onPreset(preset) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 30.dp)) {
                    Text(
                        "Aa", color = foreground, fontSize = preset.fontSize.sp,
                        fontFamily = when (preset.id) {
                            "novel", "default" -> FontFamily.Serif
                            else -> FontFamily.SansSerif
                        },
                        fontWeight = FontWeight(preset.textWeight)
                    )
                    Text(
                        preset.name, Modifier.weight(1f).padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.titleSmall, color = foreground
                    )
                    if (selected) Icon(Icons.Default.Check, null, Modifier.size(18.dp), tint = foreground)
                }
                Text(
                    preset.description, minLines = 2,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (selected) foreground else colors.onSurfaceVariant
                )
            }
        }
    }
}


@Composable
private fun FontDropdown(name: String, picker: @Composable (close: () -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(24.dp)
    Box {
        ReaderGlassSurface {
            Row(
                Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { open = true }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(name, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Default.ExpandMore, null, Modifier.size(18.dp))
            }
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = shape,
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.width(304.dp)
        ) {
            // The menu measures its children with unbounded height. Bound the lazy list inside it.
            Box(Modifier.fillMaxWidth().height(344.dp)) {
                picker { open = false }
            }
        }
    }
}
