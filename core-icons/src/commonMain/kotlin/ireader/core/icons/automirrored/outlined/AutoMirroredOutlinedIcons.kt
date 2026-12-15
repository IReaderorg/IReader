@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.automirrored.outlined

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _Article: ImageVector? = null
val Icons.AutoMirrored.Outlined.Article: ImageVector
    get() = _Article ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.Article",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(19f, 5f)
            verticalLineToRelative(14f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            horizontalLineTo(19f)
            moveTo(19f, 3f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            lineTo(19f, 3f)
            close()
        }
        iconPath() {
            moveTo(14f, 17f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(7f)
            verticalLineTo(17f)
            close()
            moveTo(17f, 13f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(10f)
            verticalLineTo(13f)
            close()
            moveTo(17f, 9f)
            horizontalLineTo(7f)
            verticalLineTo(7f)
            horizontalLineToRelative(10f)
            verticalLineTo(9f)
            close()
        }
    }.also { _Article = it }

private var _CallSplit: ImageVector? = null
val Icons.AutoMirrored.Outlined.CallSplit: ImageVector
    get() = _CallSplit ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.CallSplit",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(14f, 4f)
            lineToRelative(2.29f, 2.29f)
            lineToRelative(-2.88f, 2.88f)
            lineToRelative(1.42f, 1.42f)
            lineToRelative(2.88f, -2.88f)
            lineTo(20f, 10f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-6f)
            close()
            moveTo(10f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(6f)
            lineToRelative(2.29f, -2.29f)
            lineToRelative(4.71f, 4.7f)
            lineTo(11f, 20f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-8.41f)
            lineToRelative(-5.29f, -5.3f)
            lineTo(10f, 4f)
            close()
        }
    }.also { _CallSplit = it }

private var _ChromeReaderMode: ImageVector? = null
val Icons.AutoMirrored.Outlined.ChromeReaderMode: ImageVector
    get() = _ChromeReaderMode ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.ChromeReaderMode",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(21f, 4f)
            lineTo(3f, 4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(13f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(18f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(23f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(3f, 19f)
            lineTo(3f, 6f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(13f)
            lineTo(3f, 19f)
            close()
            moveTo(21f, 19f)
            horizontalLineToRelative(-8f)
            lineTo(13f, 6f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(13f)
            close()
            moveTo(14f, 9.5f)
            horizontalLineToRelative(6f)
            lineTo(20f, 11f)
            horizontalLineToRelative(-6f)
            close()
            moveTo(14f, 12f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(-6f)
            close()
            moveTo(14f, 14.5f)
            horizontalLineToRelative(6f)
            lineTo(20f, 16f)
            horizontalLineToRelative(-6f)
            close()
        }
    }.also { _ChromeReaderMode = it }

private var _Help: ImageVector? = null
val Icons.AutoMirrored.Outlined.Help: ImageVector
    get() = _Help ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.Help",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(13f, 19f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15.07f, 11.25f)
            lineToRelative(-0.9f, 0.92f)
            curveTo(13.45f, 12.9f, 13f, 13.5f, 13f, 15f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-0.5f)
            curveToRelative(0f, -1.1f, 0.45f, -2.1f, 1.17f, -2.83f)
            lineToRelative(1.24f, -1.26f)
            curveToRelative(0.37f, -0.36f, 0.59f, -0.86f, 0.59f, -1.41f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            lineTo(8f, 9f)
            curveToRelative(0f, -2.21f, 1.79f, -4f, 4f, -4f)
            reflectiveCurveToRelative(4f, 1.79f, 4f, 4f)
            curveToRelative(0f, 0.88f, -0.36f, 1.68f, -0.93f, 2.25f)
            close()
        }
    }.also { _Help = it }

private var _Label: ImageVector? = null
val Icons.AutoMirrored.Outlined.Label: ImageVector
    get() = _Label ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.Label",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(17.63f, 5.84f)
            curveTo(17.27f, 5.33f, 16.67f, 5f, 16f, 5f)
            lineTo(5f, 5.01f)
            curveTo(3.9f, 5.01f, 3f, 5.9f, 3f, 7f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 1.99f, 2f, 1.99f)
            lineTo(16f, 19f)
            curveToRelative(0.67f, 0f, 1.27f, -0.33f, 1.63f, -0.84f)
            lineTo(22f, 12f)
            lineToRelative(-4.37f, -6.16f)
            close()
            moveTo(16f, 17f)
            horizontalLineTo(5f)
            verticalLineTo(7f)
            horizontalLineToRelative(11f)
            lineToRelative(3.55f, 5f)
            lineTo(16f, 17f)
            close()
        }
    }.also { _Label = it }

private var _LibraryBooks: ImageVector? = null
val Icons.AutoMirrored.Outlined.LibraryBooks: ImageVector
    get() = _LibraryBooks ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.LibraryBooks",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(4f, 6f)
            lineTo(2f, 6f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(4f, 20f)
            lineTo(4f, 6f)
            close()
            moveTo(20f, 2f)
            lineTo(8f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 16f)
            lineTo(8f, 16f)
            lineTo(8f, 4f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(12f)
            close()
            moveTo(10f, 9f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-8f)
            close()
            moveTo(10f, 12f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(10f, 6f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-8f)
            close()
        }
    }.also { _LibraryBooks = it }

private var _List: ImageVector? = null
val Icons.AutoMirrored.Outlined.List: ImageVector
    get() = _List ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.List",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 9f)
            horizontalLineToRelative(2f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 13f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 17f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            lineTo(21f, 7f)
            lineTo(7f, 7f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 9f)
            horizontalLineToRelative(2f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 13f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 17f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            lineTo(21f, 7f)
            lineTo(7f, 7f)
            close()
        }
    }.also { _List = it }

private var _MenuBook: ImageVector? = null
val Icons.AutoMirrored.Outlined.MenuBook: ImageVector
    get() = _MenuBook ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.MenuBook",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(21f, 5f)
            curveToRelative(-1.11f, -0.35f, -2.33f, -0.5f, -3.5f, -0.5f)
            curveToRelative(-1.95f, 0f, -4.05f, 0.4f, -5.5f, 1.5f)
            curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
            reflectiveCurveTo(2.45f, 4.9f, 1f, 6f)
            verticalLineToRelative(14.65f)
            curveToRelative(0f, 0.25f, 0.25f, 0.5f, 0.5f, 0.5f)
            curveToRelative(0.1f, 0f, 0.15f, -0.05f, 0.25f, -0.05f)
            curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
            curveToRelative(1.95f, 0f, 4.05f, 0.4f, 5.5f, 1.5f)
            curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
            curveToRelative(1.65f, 0f, 3.35f, 0.3f, 4.75f, 1.05f)
            curveToRelative(0.1f, 0.05f, 0.15f, 0.05f, 0.25f, 0.05f)
            curveToRelative(0.25f, 0f, 0.5f, -0.25f, 0.5f, -0.5f)
            verticalLineTo(6f)
            curveTo(22.4f, 5.55f, 21.75f, 5.25f, 21f, 5f)
            close()
            moveTo(21f, 18.5f)
            curveToRelative(-1.1f, -0.35f, -2.3f, -0.5f, -3.5f, -0.5f)
            curveToRelative(-1.7f, 0f, -4.15f, 0.65f, -5.5f, 1.5f)
            verticalLineTo(8f)
            curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
            curveToRelative(1.2f, 0f, 2.4f, 0.15f, 3.5f, 0.5f)
            verticalLineTo(18.5f)
            close()
        }
        iconPath() {
            moveTo(17.5f, 10.5f)
            curveToRelative(0.88f, 0f, 1.73f, 0.09f, 2.5f, 0.26f)
            verticalLineTo(9.24f)
            curveTo(19.21f, 9.09f, 18.36f, 9f, 17.5f, 9f)
            curveToRelative(-1.7f, 0f, -3.24f, 0.29f, -4.5f, 0.83f)
            verticalLineToRelative(1.66f)
            curveTo(14.13f, 10.85f, 15.7f, 10.5f, 17.5f, 10.5f)
            close()
        }
        iconPath() {
            moveTo(13f, 12.49f)
            verticalLineToRelative(1.66f)
            curveToRelative(1.13f, -0.64f, 2.7f, -0.99f, 4.5f, -0.99f)
            curveToRelative(0.88f, 0f, 1.73f, 0.09f, 2.5f, 0.26f)
            verticalLineTo(11.9f)
            curveToRelative(-0.79f, -0.15f, -1.64f, -0.24f, -2.5f, -0.24f)
            curveTo(15.8f, 11.66f, 14.26f, 11.96f, 13f, 12.49f)
            close()
        }
        iconPath() {
            moveTo(17.5f, 14.33f)
            curveToRelative(-1.7f, 0f, -3.24f, 0.29f, -4.5f, 0.83f)
            verticalLineToRelative(1.66f)
            curveToRelative(1.13f, -0.64f, 2.7f, -0.99f, 4.5f, -0.99f)
            curveToRelative(0.88f, 0f, 1.73f, 0.09f, 2.5f, 0.26f)
            verticalLineToRelative(-1.52f)
            curveTo(19.21f, 14.41f, 18.36f, 14.33f, 17.5f, 14.33f)
            close()
        }
    }.also { _MenuBook = it }

private var _OpenInNew: ImageVector? = null
val Icons.AutoMirrored.Outlined.OpenInNew: ImageVector
    get() = _OpenInNew ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.OpenInNew",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(19f, 19f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            horizontalLineToRelative(7f)
            verticalLineTo(3f)
            horizontalLineTo(5f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(7f)
            close()
            moveTo(14f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3.59f)
            lineToRelative(-9.83f, 9.83f)
            lineToRelative(1.41f, 1.41f)
            lineTo(19f, 6.41f)
            verticalLineTo(10f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            horizontalLineToRelative(-7f)
            close()
        }
    }.also { _OpenInNew = it }

private var _PlaylistAddCheck: ImageVector? = null
val Icons.AutoMirrored.Outlined.PlaylistAddCheck: ImageVector
    get() = _PlaylistAddCheck ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.PlaylistAddCheck",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 10f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-11f)
            close()
        }
        iconPath() {
            moveTo(3f, 6f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-11f)
            close()
        }
        iconPath() {
            moveTo(3f, 14f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-7f)
            close()
        }
        iconPath() {
            moveTo(20.59f, 11.93f)
            lineToRelative(-4.25f, 4.24f)
            lineToRelative(-2.12f, -2.12f)
            lineToRelative(-1.41f, 1.41f)
            lineToRelative(3.53f, 3.54f)
            lineToRelative(5.66f, -5.66f)
            close()
        }
    }.also { _PlaylistAddCheck = it }

private var _Send: ImageVector? = null
val Icons.AutoMirrored.Outlined.Send: ImageVector
    get() = _Send ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.Send",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(4.01f, 6.03f)
            lineToRelative(7.51f, 3.22f)
            lineToRelative(-7.52f, -1f)
            lineToRelative(0.01f, -2.22f)
            moveToRelative(7.5f, 8.72f)
            lineTo(4f, 17.97f)
            verticalLineToRelative(-2.22f)
            lineToRelative(7.51f, -1f)
            moveTo(2.01f, 3f)
            lineTo(2f, 10f)
            lineToRelative(15f, 2f)
            lineToRelative(-15f, 2f)
            lineToRelative(0.01f, 7f)
            lineTo(23f, 12f)
            lineTo(2.01f, 3f)
            close()
        }
    }.also { _Send = it }

private var _Sort: ImageVector? = null
val Icons.AutoMirrored.Outlined.Sort: ImageVector
    get() = _Sort ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.Sort",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 18f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2f)
            lineTo(3f, 16f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Sort = it }

private var _TrendingUp: ImageVector? = null
val Icons.AutoMirrored.Outlined.TrendingUp: ImageVector
    get() = _TrendingUp ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.TrendingUp",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(16f, 6f)
            lineToRelative(2.29f, 2.29f)
            lineToRelative(-4.88f, 4.88f)
            lineToRelative(-4f, -4f)
            lineTo(2f, 16.59f)
            lineTo(3.41f, 18f)
            lineToRelative(6f, -6f)
            lineToRelative(4f, 4f)
            lineToRelative(6.3f, -6.29f)
            lineTo(22f, 12f)
            verticalLineTo(6f)
            horizontalLineToRelative(-6f)
            close()
        }
    }.also { _TrendingUp = it }

private var _ViewList: ImageVector? = null
val Icons.AutoMirrored.Outlined.ViewList: ImageVector
    get() = _ViewList ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.ViewList",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(18f)
            verticalLineTo(5f)
            horizontalLineTo(3f)
            close()
            moveTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            verticalLineTo(7f)
            horizontalLineTo(7f)
            close()
            moveTo(5f, 13f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            close()
            moveTo(5f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            verticalLineTo(15f)
            close()
            moveTo(19f, 17f)
            horizontalLineTo(9f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(10f)
            verticalLineTo(17f)
            close()
            moveTo(19f, 13f)
            horizontalLineTo(9f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(10f)
            verticalLineTo(13f)
            close()
            moveTo(19f, 9f)
            horizontalLineTo(9f)
            verticalLineTo(7f)
            horizontalLineToRelative(10f)
            verticalLineTo(9f)
            close()
        }
    }.also { _ViewList = it }

private var _VolumeMute: ImageVector? = null
val Icons.AutoMirrored.Outlined.VolumeMute: ImageVector
    get() = _VolumeMute ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.VolumeMute",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(14f, 8.83f)
            verticalLineToRelative(6.34f)
            lineTo(11.83f, 13f)
            horizontalLineTo(9f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2.83f)
            lineTo(14f, 8.83f)
            moveTo(16f, 4f)
            lineToRelative(-5f, 5f)
            horizontalLineTo(7f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(4f)
            lineToRelative(5f, 5f)
            verticalLineTo(4f)
            close()
        }
    }.also { _VolumeMute = it }

private var _VolumeUp: ImageVector? = null
val Icons.AutoMirrored.Outlined.VolumeUp: ImageVector
    get() = _VolumeUp ?: buildMaterialIcon(
        name = "AutoMirrored.Outlined.VolumeUp",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(4f)
            lineToRelative(5f, 5f)
            lineTo(12f, 4f)
            lineTo(7f, 9f)
            lineTo(3f, 9f)
            close()
            moveTo(10f, 8.83f)
            verticalLineToRelative(6.34f)
            lineTo(7.83f, 13f)
            lineTo(5f, 13f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2.83f)
            lineTo(10f, 8.83f)
            close()
            moveTo(16.5f, 12f)
            curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
            verticalLineToRelative(8.05f)
            curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f)
            close()
            moveTo(14f, 3.23f)
            verticalLineToRelative(2.06f)
            curveToRelative(2.89f, 0.86f, 5f, 3.54f, 5f, 6.71f)
            reflectiveCurveToRelative(-2.11f, 5.85f, -5f, 6.71f)
            verticalLineToRelative(2.06f)
            curveToRelative(4.01f, -0.91f, 7f, -4.49f, 7f, -8.77f)
            curveToRelative(0f, -4.28f, -2.99f, -7.86f, -7f, -8.77f)
            close()
        }
    }.also { _VolumeUp = it }

