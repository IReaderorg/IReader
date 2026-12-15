package ireader.presentation.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.size
import ireader.core.io.FileSystem
import ireader.domain.usecases.reader.ReaderBackdrop
import ireader.domain.utils.extensions.ioDispatcher
import ireader.i18n.resources.*
import ireader.presentation.ui.component.components.Build
import ireader.presentation.ui.component.components.Components
import ireader.presentation.ui.component.components.PreferenceRow
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import ireader.presentation.ui.reader.viewmodel.ReaderScreenViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject

@Composable
internal fun ReaderBackdropImage(id: String) {
    if (id.isBlank()) return
    val files = koinInject<FileSystem>()
    val bytes by produceState<ByteArray?>(null, id) {
        value = withContext(ioDispatcher) {
            try {
                ReaderBackdrop(files).file(id)?.readBytes()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null // A settings restore can reference a photo that only exists on another device.
            }
        }
    }
    if (bytes != null) {
        AsyncImage(
            model = bytes,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
internal fun ReaderBackdropSettings(vm: ReaderScreenViewModel) {
    val strings = requireNotNull(LocalLocalizeHelper.current)
    val files = koinInject<FileSystem>()
    val backdrop = remember(files) { ReaderBackdrop(files) }
    val scope = rememberCoroutineScope()
    val id = vm.readerBackgroundId.value
    var failed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val picker = rememberFilePickerLauncher(
        type = FileKitType.Image,
        onError = { failed = true }
    ) { file ->
        if (file != null && !busy) scope.launch {
            busy = true
            failed = false
            try {
                val newId = withContext(ioDispatcher) {
                    require(file.size() <= ReaderBackdrop.MAX_BYTES)
                    backdrop.save(file.readBytes())
                }
                vm.readerBackgroundId.value = newId
                withContext(ioDispatcher) { backdrop.remove(id) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                failed = true
            } finally {
                busy = false
            }
        }
    }
    PreferenceRow(
        title = strings.localize(Res.string.reader_gallery_image),
        subtitle = strings.localize(if (id.isBlank()) Res.string.reader_pick_gallery_image else Res.string.reader_replace_gallery_image),
        onClick = { if (!busy) picker.launch() }
    )
    if (id.isNotBlank()) {
        PreferenceRow(
            title = strings.localize(Res.string.reader_remove_gallery_image),
            onClick = {
                if (!busy) {
                    vm.readerBackgroundId.value = ""
                    failed = false
                    scope.launch(ioDispatcher) { backdrop.remove(id) }
                }
            }
        )
    }
    if (failed) Text(strings.localize(Res.string.reader_gallery_error), color = MaterialTheme.colorScheme.error)
    Components.Switch(
        preference = vm.readerTextShadow,
        title = strings.localize(Res.string.reader_outline_text)
    ).Build()
}

// Render the existing layout into a tinted layer so outlines do not affect pagination or selection.
internal fun Modifier.readerShadow(preferences: ReaderTextPreferencesState): Modifier {
    if (!preferences.textShadow) return this
    return drawWithCache {
        val radius = 1.dp.toPx()
        val ink = if (preferences.textColor.luminance() > 0.45f) Color.Black else Color.White
        val shadow = Paint().apply { colorFilter = ColorFilter.tint(ink.copy(alpha = 0.85f)) }
        val bounds = Rect(Offset.Zero, size).inflate(radius)
        onDrawWithContent {
            val canvas = drawContext.canvas
            canvas.saveLayer(bounds, shadow)
            fun imprint(dx: Float, dy: Float) {
                canvas.save()
                canvas.translate(dx, dy)
                drawContent()
                canvas.restore()
            }
            imprint(-radius, 0f)
            imprint(radius, 0f)
            imprint(0f, -radius)
            imprint(0f, radius)
            canvas.restore()
            drawContent()
        }
    }
}
