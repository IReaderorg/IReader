package ireader.desktop.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import ireader.domain.models.theme.ExtraColors
import ireader.i18n.LocalizeHelper
import ireader.presentation.core.toDomainColor
import ireader.presentation.core.ui.AppTab
import ireader.presentation.ui.component.HomeTabViewport
import ireader.presentation.ui.component.navigation.Material3NavigationRail
import ireader.presentation.ui.component.navigation.ModernBottomNavigationBar
import ireader.presentation.ui.component.navigation.ModernNavigationItem
import ireader.presentation.ui.component.navigation.ModernNavigationRailItem
import ireader.presentation.ui.core.theme.AppColors
import ireader.presentation.ui.core.theme.LocalLocalizeHelper
import kotlin.io.path.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes
import kotlin.test.assertEquals
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.showPage(
    selected: AppTab?,
    dark: Boolean = false,
    rtl: Boolean = false,
    fontScale: Float = 1f,
    desktop: Boolean = false,
    content: @Composable () -> Unit
) {
    val strings = LocalizeHelper()
    setContent {
        CompositionLocalProvider(
            LocalLocalizeHelper provides strings,
            LocalDensity provides Density(1f, fontScale),
            LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            val colors = when {
                // The blue night theme uses the same accent for primary and primaryContainer.
                desktop && dark -> darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF121212),
                    onSurface = Color(0xFFE3E3E3),
                    onSurfaceVariant = Color(0xFFC1C7CE),
                    primary = Color(0xFF90CAF9),
                    onPrimary = Color(0xFF00233A),
                    primaryContainer = Color(0xFF90CAF9),
                    onPrimaryContainer = Color(0xFF00233A),
                )
                dark -> darkColorScheme()
                else -> lightColorScheme()
            }
            AppColors(
                materialColors = colors,
                extraColors = ExtraColors(colors.surface.toDomainColor(), colors.onSurface.toDomainColor()),
                typography = MaterialTheme.typography,
                shape = MaterialTheme.shapes
            ) {
                val size = if (desktop) Modifier.fillMaxSize() else Modifier.size(360.dp, 760.dp)
                Row(size.testTag("preview").background(colors.surface)) {
                    if (desktop && selected != null) {
                        Material3NavigationRail {
                            AppTab.entries.forEach { tab ->
                                ModernNavigationRailItem(tab == selected, {}, tab.icon, tab.title)
                            }
                        }
                    }
                    Scaffold(
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        bottomBar = {
                            if (!desktop && selected != null) {
                                ModernBottomNavigationBar {
                                    AppTab.entries.forEach { tab ->
                                        ModernNavigationItem(tab == selected, {}, tab.icon, tab.title)
                                    }
                                }
                            }
                        }
                    ) { insets ->
                        HomeTabViewport(insets, content = content)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.snapshot(name: String, width: Int = 360, height: Int = 760): ImageBitmap {
    val bitmap = onNodeWithTag("preview").captureToImage()
    assertEquals(width, bitmap.width)
    assertEquals(height, bitmap.height)
    val output = Path("build/reports/compose-ui", "$name.png")
    output.parent.createDirectories()
    Image.makeFromBitmap(bitmap.asSkiaBitmap()).use { image ->
        requireNotNull(image.encodeToData()).use { data ->
            val bytes = data.bytes
            if (!output.exists() || !bytes.contentEquals(output.readBytes())) output.writeBytes(bytes)
        }
    }
    return bitmap
}
