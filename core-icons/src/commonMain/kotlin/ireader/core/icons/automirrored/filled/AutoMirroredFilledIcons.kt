@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.automirrored.filled

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _ArrowBack: ImageVector? = null
val Icons.AutoMirrored.Filled.ArrowBack: ImageVector
    get() = _ArrowBack ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.ArrowBack",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(20f, 11f)
            horizontalLineTo(7.83f)
            lineToRelative(5.59f, -5.59f)
            lineTo(12f, 4f)
            lineToRelative(-8f, 8f)
            lineToRelative(8f, 8f)
            lineToRelative(1.41f, -1.41f)
            lineTo(7.83f, 13f)
            horizontalLineTo(20f)
            verticalLineToRelative(-2f)
            close()
        }
    }.also { _ArrowBack = it }

private var _ArrowForward: ImageVector? = null
val Icons.AutoMirrored.Filled.ArrowForward: ImageVector
    get() = _ArrowForward ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.ArrowForward",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(12f, 4f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(16.17f, 11f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12.17f)
            lineToRelative(-5.58f, 5.59f)
            lineTo(12f, 20f)
            lineToRelative(8f, -8f)
            close()
        }
    }.also { _ArrowForward = it }

private var _ArrowForwardIos: ImageVector? = null
val Icons.AutoMirrored.Filled.ArrowForwardIos: ImageVector
    get() = _ArrowForwardIos ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.ArrowForwardIos",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(6.23f, 20.23f)
            lineToRelative(1.77f, 1.77f)
            lineToRelative(10f, -10f)
            lineToRelative(-10f, -10f)
            lineToRelative(-1.77f, 1.77f)
            lineToRelative(8.23f, 8.23f)
            close()
        }
    }.also { _ArrowForwardIos = it }

private var _Chat: ImageVector? = null
val Icons.AutoMirrored.Filled.Chat: ImageVector
    get() = _Chat ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Chat",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(20f, 2f)
            lineTo(4f, 2f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 22f)
            lineToRelative(4f, -4f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(6f, 9f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(2f)
            lineTo(6f, 11f)
            lineTo(6f, 9f)
            close()
            moveTo(14f, 14f)
            lineTo(6f, 14f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            close()
            moveTo(18f, 8f)
            lineTo(6f, 8f)
            lineTo(6f, 6f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Chat = it }

private var _ChromeReaderMode: ImageVector? = null
val Icons.AutoMirrored.Filled.ChromeReaderMode: ImageVector
    get() = _ChromeReaderMode ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.ChromeReaderMode",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(13f, 12f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(-7f)
            close()
            moveTo(13f, 9.5f)
            horizontalLineToRelative(7f)
            lineTo(20f, 11f)
            horizontalLineToRelative(-7f)
            close()
            moveTo(13f, 14.5f)
            horizontalLineToRelative(7f)
            lineTo(20f, 16f)
            horizontalLineToRelative(-7f)
            close()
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
            moveTo(21f, 19f)
            horizontalLineToRelative(-9f)
            lineTo(12f, 6f)
            horizontalLineToRelative(9f)
            verticalLineToRelative(13f)
            close()
        }
    }.also { _ChromeReaderMode = it }

private var _FormatAlignLeft: ImageVector? = null
val Icons.AutoMirrored.Filled.FormatAlignLeft: ImageVector
    get() = _FormatAlignLeft ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.FormatAlignLeft",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(15f, 15f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            close()
            moveTo(15f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            lineTo(15f, 7f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 21f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 3f)
            lineTo(3f, 3f)
            close()
        }
    }.also { _FormatAlignLeft = it }

private var _FormatAlignRight: ImageVector? = null
val Icons.AutoMirrored.Filled.FormatAlignRight: ImageVector
    get() = _FormatAlignRight ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.FormatAlignRight",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(3f, 21f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(9f, 17f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(9f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(9f, 9f)
            horizontalLineToRelative(12f)
            lineTo(21f, 7f)
            lineTo(9f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 3f)
            lineTo(3f, 3f)
            close()
        }
    }.also { _FormatAlignRight = it }

private var _Help: ImageVector? = null
val Icons.AutoMirrored.Filled.Help: ImageVector
    get() = _Help ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Help",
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

private var _HelpOutline: ImageVector? = null
val Icons.AutoMirrored.Filled.HelpOutline: ImageVector
    get() = _HelpOutline ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.HelpOutline",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(11f, 18f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f)
            reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.59f, 8f, 8f)
            reflectiveCurveToRelative(-3.59f, 8f, -8f, 8f)
            close()
            moveTo(12f, 6f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            curveToRelative(0f, 2f, -3f, 1.75f, -3f, 5f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -2.25f, 3f, -2.5f, 3f, -5f)
            curveToRelative(0f, -2.21f, -1.79f, -4f, -4f, -4f)
            close()
        }
    }.also { _HelpOutline = it }

private var _KeyboardArrowLeft: ImageVector? = null
val Icons.AutoMirrored.Filled.KeyboardArrowLeft: ImageVector
    get() = _KeyboardArrowLeft ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.KeyboardArrowLeft",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(15.41f, 16.59f)
            lineTo(10.83f, 12f)
            lineToRelative(4.58f, -4.59f)
            lineTo(14f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(6f, 6f)
            lineToRelative(1.41f, -1.41f)
            close()
        }
    }.also { _KeyboardArrowLeft = it }

private var _KeyboardArrowRight: ImageVector? = null
val Icons.AutoMirrored.Filled.KeyboardArrowRight: ImageVector
    get() = _KeyboardArrowRight ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.KeyboardArrowRight",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(8.59f, 16.59f)
            lineTo(13.17f, 12f)
            lineTo(8.59f, 7.41f)
            lineTo(10f, 6f)
            lineToRelative(6f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(-1.41f, -1.41f)
            close()
        }
    }.also { _KeyboardArrowRight = it }

private var _Label: ImageVector? = null
val Icons.AutoMirrored.Filled.Label: ImageVector
    get() = _Label ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Label",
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
        }
    }.also { _Label = it }

private var _Login: ImageVector? = null
val Icons.AutoMirrored.Filled.Login: ImageVector
    get() = _Login ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Login",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(11f, 7f)
            lineTo(9.6f, 8.4f)
            lineToRelative(2.6f, 2.6f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10.2f)
            lineToRelative(-2.6f, 2.6f)
            lineTo(11f, 17f)
            lineToRelative(5f, -5f)
            lineTo(11f, 7f)
            close()
            moveTo(20f, 19f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(8f)
            verticalLineTo(19f)
            close()
        }
    }.also { _Login = it }

private var _Logout: ImageVector? = null
val Icons.AutoMirrored.Filled.Logout: ImageVector
    get() = _Logout ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Logout",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(17f, 7f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(18.17f, 11f)
            horizontalLineTo(8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10.17f)
            lineToRelative(-2.58f, 2.58f)
            lineTo(17f, 17f)
            lineToRelative(5f, -5f)
            close()
            moveTo(4f, 5f)
            horizontalLineToRelative(8f)
            verticalLineTo(3f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineTo(5f)
            close()
        }
    }.also { _Logout = it }

private var _MenuBook: ImageVector? = null
val Icons.AutoMirrored.Filled.MenuBook: ImageVector
    get() = _MenuBook ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.MenuBook",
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

private var _Note: ImageVector? = null
val Icons.AutoMirrored.Filled.Note: ImageVector
    get() = _Note ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Note",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(22f, 10f)
            lineToRelative(-6f, -6f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12.01f)
            curveToRelative(0f, 1.1f, 0.9f, 1.99f, 2f, 1.99f)
            lineToRelative(16f, -0.01f)
            curveToRelative(1.1f, 0f, 2f, -0.89f, 2f, -1.99f)
            verticalLineToRelative(-8f)
            close()
            moveTo(15f, 5.5f)
            lineToRelative(5.5f, 5.5f)
            lineTo(15f, 11f)
            lineTo(15f, 5.5f)
            close()
        }
    }.also { _Note = it }

private var _Send: ImageVector? = null
val Icons.AutoMirrored.Filled.Send: ImageVector
    get() = _Send ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Send",
        autoMirror = true,
    ) {
        iconPath() {
            moveTo(2.01f, 21f)
            lineTo(23f, 12f)
            lineTo(2.01f, 3f)
            lineTo(2f, 10f)
            lineToRelative(15f, 2f)
            lineToRelative(-15f, 2f)
            close()
        }
    }.also { _Send = it }

private var _Sort: ImageVector? = null
val Icons.AutoMirrored.Filled.Sort: ImageVector
    get() = _Sort ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.Sort",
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
val Icons.AutoMirrored.Filled.TrendingUp: ImageVector
    get() = _TrendingUp ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.TrendingUp",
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
            close()
        }
    }.also { _TrendingUp = it }

private var _VolumeUp: ImageVector? = null
val Icons.AutoMirrored.Filled.VolumeUp: ImageVector
    get() = _VolumeUp ?: buildMaterialIcon(
        name = "AutoMirrored.Filled.VolumeUp",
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
            reflectiveCurveToRelative(-2.99f, -7.86f, -7f, -8.77f)
            close()
        }
    }.also { _VolumeUp = it }

