@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.filled

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _Image: ImageVector? = null
val Icons.Filled.Image: ImageVector
    get() = _Image ?: buildMaterialIcon(
        name = "Filled.Image",
    ) {
        iconPath() {
            moveTo(21f, 19f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            close()
            moveTo(8.5f, 13.5f)
            lineToRelative(2.5f, 3.01f)
            lineTo(14.5f, 12f)
            lineToRelative(4.5f, 6f)
            horizontalLineTo(5f)
            lineToRelative(3.5f, -4.5f)
            close()
        }
    }.also { _Image = it }

private var _ImportContacts: ImageVector? = null
val Icons.Filled.ImportContacts: ImageVector
    get() = _ImportContacts ?: buildMaterialIcon(
        name = "Filled.ImportContacts",
    ) {
        iconPath() {
            moveTo(17.5f, 4.5f)
            curveToRelative(-1.95f, 0f, -4.05f, 0.4f, -5.5f, 1.5f)
            curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
            reflectiveCurveTo(2.45f, 4.9f, 1f, 6f)
            verticalLineToRelative(14.65f)
            curveToRelative(0f, 0.65f, 0.73f, 0.45f, 0.75f, 0.45f)
            curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
            curveToRelative(1.95f, 0f, 4.05f, 0.4f, 5.5f, 1.5f)
            curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
            curveToRelative(1.65f, 0f, 3.35f, 0.3f, 4.75f, 1.05f)
            curveTo(22.66f, 21.26f, 23f, 20.86f, 23f, 20.6f)
            verticalLineTo(6f)
            curveTo(21.51f, 4.88f, 19.37f, 4.5f, 17.5f, 4.5f)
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
    }.also { _ImportContacts = it }

private var _Info: ImageVector? = null
val Icons.Filled.Info: ImageVector
    get() = _Info ?: buildMaterialIcon(
        name = "Filled.Info",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(13f, 17f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            close()
            moveTo(13f, 9f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Info = it }

private var _InstallMobile: ImageVector? = null
val Icons.Filled.InstallMobile: ImageVector
    get() = _InstallMobile ?: buildMaterialIcon(
        name = "Filled.InstallMobile",
    ) {
        iconPath() {
            moveTo(17f, 18f)
            horizontalLineTo(7f)
            verticalLineTo(6f)
            horizontalLineToRelative(7f)
            verticalLineTo(1f)
            horizontalLineTo(7f)
            curveTo(5.9f, 1f, 5f, 1.9f, 5f, 3f)
            verticalLineToRelative(18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(-2f)
            verticalLineTo(18f)
            close()
        }
        iconPath() {
            moveTo(18f, 14f)
            lineToRelative(5f, -5f)
            lineToRelative(-1.41f, -1.41f)
            lineToRelative(-2.59f, 2.58f)
            lineToRelative(0f, -7.17f)
            lineToRelative(-2f, 0f)
            lineToRelative(0f, 7.17f)
            lineToRelative(-2.59f, -2.58f)
            lineToRelative(-1.41f, 1.41f)
            close()
        }
    }.also { _InstallMobile = it }

private var _Key: ImageVector? = null
val Icons.Filled.Key: ImageVector
    get() = _Key ?: buildMaterialIcon(
        name = "Filled.Key",
    ) {
        iconPath() {
            moveTo(21f, 10f)
            horizontalLineToRelative(-8.35f)
            curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
            curveToRelative(-3.31f, 0f, -6f, 2.69f, -6f, 6f)
            reflectiveCurveToRelative(2.69f, 6f, 6f, 6f)
            curveToRelative(2.61f, 0f, 4.83f, -1.67f, 5.65f, -4f)
            horizontalLineTo(13f)
            lineToRelative(2f, 2f)
            lineToRelative(2f, -2f)
            lineToRelative(2f, 2f)
            lineToRelative(4f, -4.04f)
            lineTo(21f, 10f)
            close()
            moveTo(7f, 15f)
            curveToRelative(-1.65f, 0f, -3f, -1.35f, -3f, -3f)
            curveToRelative(0f, -1.65f, 1.35f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.35f, 3f, 3f)
            curveTo(10f, 13.65f, 8.65f, 15f, 7f, 15f)
            close()
        }
    }.also { _Key = it }

private var _KeyboardArrowDown: ImageVector? = null
val Icons.Filled.KeyboardArrowDown: ImageVector
    get() = _KeyboardArrowDown ?: buildMaterialIcon(
        name = "Filled.KeyboardArrowDown",
    ) {
        iconPath() {
            moveTo(7.41f, 8.59f)
            lineTo(12f, 13.17f)
            lineToRelative(4.59f, -4.58f)
            lineTo(18f, 10f)
            lineToRelative(-6f, 6f)
            lineToRelative(-6f, -6f)
            lineToRelative(1.41f, -1.41f)
            close()
        }
    }.also { _KeyboardArrowDown = it }

private var _KeyboardArrowUp: ImageVector? = null
val Icons.Filled.KeyboardArrowUp: ImageVector
    get() = _KeyboardArrowUp ?: buildMaterialIcon(
        name = "Filled.KeyboardArrowUp",
    ) {
        iconPath() {
            moveTo(7.41f, 15.41f)
            lineTo(12f, 10.83f)
            lineToRelative(4.59f, 4.58f)
            lineTo(18f, 14f)
            lineToRelative(-6f, -6f)
            lineToRelative(-6f, 6f)
            close()
        }
    }.also { _KeyboardArrowUp = it }

private var _Label: ImageVector? = null
val Icons.Filled.Label: ImageVector
    get() = _Label ?: buildMaterialIcon(
        name = "Filled.Label",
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

private var _Language: ImageVector? = null
val Icons.Filled.Language: ImageVector
    get() = _Language ?: buildMaterialIcon(
        name = "Filled.Language",
    ) {
        iconPath() {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(18.92f, 8f)
            horizontalLineToRelative(-2.95f)
            curveToRelative(-0.32f, -1.25f, -0.78f, -2.45f, -1.38f, -3.56f)
            curveToRelative(1.84f, 0.63f, 3.37f, 1.91f, 4.33f, 3.56f)
            close()
            moveTo(12f, 4.04f)
            curveToRelative(0.83f, 1.2f, 1.48f, 2.53f, 1.91f, 3.96f)
            horizontalLineToRelative(-3.82f)
            curveToRelative(0.43f, -1.43f, 1.08f, -2.76f, 1.91f, -3.96f)
            close()
            moveTo(4.26f, 14f)
            curveTo(4.1f, 13.36f, 4f, 12.69f, 4f, 12f)
            reflectiveCurveToRelative(0.1f, -1.36f, 0.26f, -2f)
            horizontalLineToRelative(3.38f)
            curveToRelative(-0.08f, 0.66f, -0.14f, 1.32f, -0.14f, 2f)
            curveToRelative(0f, 0.68f, 0.06f, 1.34f, 0.14f, 2f)
            lineTo(4.26f, 14f)
            close()
            moveTo(5.08f, 16f)
            horizontalLineToRelative(2.95f)
            curveToRelative(0.32f, 1.25f, 0.78f, 2.45f, 1.38f, 3.56f)
            curveToRelative(-1.84f, -0.63f, -3.37f, -1.9f, -4.33f, -3.56f)
            close()
            moveTo(8.03f, 8f)
            lineTo(5.08f, 8f)
            curveToRelative(0.96f, -1.66f, 2.49f, -2.93f, 4.33f, -3.56f)
            curveTo(8.81f, 5.55f, 8.35f, 6.75f, 8.03f, 8f)
            close()
            moveTo(12f, 19.96f)
            curveToRelative(-0.83f, -1.2f, -1.48f, -2.53f, -1.91f, -3.96f)
            horizontalLineToRelative(3.82f)
            curveToRelative(-0.43f, 1.43f, -1.08f, 2.76f, -1.91f, 3.96f)
            close()
            moveTo(14.34f, 14f)
            lineTo(9.66f, 14f)
            curveToRelative(-0.09f, -0.66f, -0.16f, -1.32f, -0.16f, -2f)
            curveToRelative(0f, -0.68f, 0.07f, -1.35f, 0.16f, -2f)
            horizontalLineToRelative(4.68f)
            curveToRelative(0.09f, 0.65f, 0.16f, 1.32f, 0.16f, 2f)
            curveToRelative(0f, 0.68f, -0.07f, 1.34f, -0.16f, 2f)
            close()
            moveTo(14.59f, 19.56f)
            curveToRelative(0.6f, -1.11f, 1.06f, -2.31f, 1.38f, -3.56f)
            horizontalLineToRelative(2.95f)
            curveToRelative(-0.96f, 1.65f, -2.49f, 2.93f, -4.33f, 3.56f)
            close()
            moveTo(16.36f, 14f)
            curveToRelative(0.08f, -0.66f, 0.14f, -1.32f, 0.14f, -2f)
            curveToRelative(0f, -0.68f, -0.06f, -1.34f, -0.14f, -2f)
            horizontalLineToRelative(3.38f)
            curveToRelative(0.16f, 0.64f, 0.26f, 1.31f, 0.26f, 2f)
            reflectiveCurveToRelative(-0.1f, 1.36f, -0.26f, 2f)
            horizontalLineToRelative(-3.38f)
            close()
        }
    }.also { _Language = it }

private var _LastPage: ImageVector? = null
val Icons.Filled.LastPage: ImageVector
    get() = _LastPage ?: buildMaterialIcon(
        name = "Filled.LastPage",
    ) {
        iconPath() {
            moveTo(5.59f, 7.41f)
            lineTo(10.18f, 12f)
            lineToRelative(-4.59f, 4.59f)
            lineTo(7f, 18f)
            lineToRelative(6f, -6f)
            lineToRelative(-6f, -6f)
            close()
            moveTo(16f, 6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _LastPage = it }

private var _LibraryBooks: ImageVector? = null
val Icons.Filled.LibraryBooks: ImageVector
    get() = _LibraryBooks ?: buildMaterialIcon(
        name = "Filled.LibraryBooks",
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
            moveTo(19f, 11f)
            lineTo(9f, 11f)
            lineTo(9f, 9f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 15f)
            lineTo(9f, 15f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 7f)
            lineTo(9f, 7f)
            lineTo(9f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _LibraryBooks = it }

private var _LightMode: ImageVector? = null
val Icons.Filled.LightMode: ImageVector
    get() = _LightMode ?: buildMaterialIcon(
        name = "Filled.LightMode",
    ) {
        iconPath() {
            moveTo(12f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            reflectiveCurveToRelative(5f, -2.24f, 5f, -5f)
            reflectiveCurveTo(14.76f, 7f, 12f, 7f)
            lineTo(12f, 7f)
            close()
            moveTo(2f, 13f)
            lineToRelative(2f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineToRelative(-2f, 0f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveTo(1.45f, 13f, 2f, 13f)
            close()
            moveTo(20f, 13f)
            lineToRelative(2f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            lineToRelative(-2f, 0f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveTo(19.45f, 13f, 20f, 13f)
            close()
            moveTo(11f, 2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineTo(2f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveTo(11f, 1.45f, 11f, 2f)
            close()
            moveTo(11f, 20f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            curveTo(11.45f, 19f, 11f, 19.45f, 11f, 20f)
            close()
            moveTo(5.99f, 4.58f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            lineToRelative(1.06f, 1.06f)
            curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.41f, 0f)
            reflectiveCurveToRelative(0.39f, -1.03f, 0f, -1.41f)
            lineTo(5.99f, 4.58f)
            close()
            moveTo(18.36f, 16.95f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            lineToRelative(1.06f, 1.06f)
            curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.41f, 0f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            lineTo(18.36f, 16.95f)
            close()
            moveTo(19.42f, 5.99f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.06f, 1.06f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            reflectiveCurveToRelative(1.03f, 0.39f, 1.41f, 0f)
            lineTo(19.42f, 5.99f)
            close()
            moveTo(7.05f, 18.36f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0f, -1.41f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.06f, 1.06f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.03f, 0f, 1.41f)
            reflectiveCurveToRelative(1.03f, 0.39f, 1.41f, 0f)
            lineTo(7.05f, 18.36f)
            close()
        }
    }.also { _LightMode = it }

private var _Lightbulb: ImageVector? = null
val Icons.Filled.Lightbulb: ImageVector
    get() = _Lightbulb ?: buildMaterialIcon(
        name = "Filled.Lightbulb",
    ) {
        iconPath() {
            moveTo(9f, 21f)
            curveToRelative(0f, 0.5f, 0.4f, 1f, 1f, 1f)
            horizontalLineToRelative(4f)
            curveToRelative(0.6f, 0f, 1f, -0.5f, 1f, -1f)
            verticalLineToRelative(-1f)
            lineTo(9f, 20f)
            verticalLineToRelative(1f)
            close()
            moveTo(12f, 2f)
            curveTo(8.1f, 2f, 5f, 5.1f, 5f, 9f)
            curveToRelative(0f, 2.4f, 1.2f, 4.5f, 3f, 5.7f)
            lineTo(8f, 17f)
            curveToRelative(0f, 0.5f, 0.4f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.6f, 0f, 1f, -0.5f, 1f, -1f)
            verticalLineToRelative(-2.3f)
            curveToRelative(1.8f, -1.3f, 3f, -3.4f, 3f, -5.7f)
            curveToRelative(0f, -3.9f, -3.1f, -7f, -7f, -7f)
            close()
        }
    }.also { _Lightbulb = it }

private var _Link: ImageVector? = null
val Icons.Filled.Link: ImageVector
    get() = _Link ?: buildMaterialIcon(
        name = "Filled.Link",
    ) {
        iconPath() {
            moveTo(3.9f, 12f)
            curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
            horizontalLineToRelative(4f)
            lineTo(11f, 7f)
            lineTo(7f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-1.9f)
            lineTo(7f, 15.1f)
            curveToRelative(-1.71f, 0f, -3.1f, -1.39f, -3.1f, -3.1f)
            close()
            moveTo(8f, 13f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            lineTo(8f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(17f, 7f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(1.9f)
            horizontalLineToRelative(4f)
            curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
            reflectiveCurveToRelative(-1.39f, 3.1f, -3.1f, 3.1f)
            horizontalLineToRelative(-4f)
            lineTo(13f, 17f)
            horizontalLineToRelative(4f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
            close()
        }
    }.also { _Link = it }

private var _List: ImageVector? = null
val Icons.Filled.List: ImageVector
    get() = _List ?: buildMaterialIcon(
        name = "Filled.List",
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
        }
    }.also { _List = it }

private var _LocalFireDepartment: ImageVector? = null
val Icons.Filled.LocalFireDepartment: ImageVector
    get() = _LocalFireDepartment ?: buildMaterialIcon(
        name = "Filled.LocalFireDepartment",
    ) {
        iconPath() {
            moveTo(12f, 12.9f)
            lineToRelative(-2.13f, 2.09f)
            curveTo(9.31f, 15.55f, 9f, 16.28f, 9f, 17.06f)
            curveTo(9f, 18.68f, 10.35f, 20f, 12f, 20f)
            reflectiveCurveToRelative(3f, -1.32f, 3f, -2.94f)
            curveToRelative(0f, -0.78f, -0.31f, -1.52f, -0.87f, -2.07f)
            lineTo(12f, 12.9f)
            close()
        }
        iconPath() {
            moveTo(16f, 6f)
            lineToRelative(-0.44f, 0.55f)
            curveTo(14.38f, 8.02f, 12f, 7.19f, 12f, 5.3f)
            verticalLineTo(2f)
            curveToRelative(0f, 0f, -8f, 4f, -8f, 11f)
            curveToRelative(0f, 2.92f, 1.56f, 5.47f, 3.89f, 6.86f)
            curveTo(7.33f, 19.07f, 7f, 18.1f, 7f, 17.06f)
            curveToRelative(0f, -1.32f, 0.52f, -2.56f, 1.47f, -3.5f)
            lineTo(12f, 10.1f)
            lineToRelative(3.53f, 3.47f)
            curveToRelative(0.95f, 0.93f, 1.47f, 2.17f, 1.47f, 3.5f)
            curveToRelative(0f, 1.02f, -0.31f, 1.96f, -0.85f, 2.75f)
            curveToRelative(1.89f, -1.15f, 3.29f, -3.06f, 3.71f, -5.3f)
            curveTo(20.52f, 10.97f, 18.79f, 7.62f, 16f, 6f)
            close()
        }
    }.also { _LocalFireDepartment = it }

private var _Lock: ImageVector? = null
val Icons.Filled.Lock: ImageVector
    get() = _Lock ?: buildMaterialIcon(
        name = "Filled.Lock",
    ) {
        iconPath() {
            moveTo(18f, 8f)
            horizontalLineToRelative(-1f)
            lineTo(17f, 6f)
            curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
            reflectiveCurveTo(7f, 3.24f, 7f, 6f)
            verticalLineToRelative(2f)
            lineTo(6f, 8f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 10f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 17f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            close()
            moveTo(15.1f, 8f)
            lineTo(8.9f, 8f)
            lineTo(8.9f, 6f)
            curveToRelative(0f, -1.71f, 1.39f, -3.1f, 3.1f, -3.1f)
            curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Lock = it }

private var _LockReset: ImageVector? = null
val Icons.Filled.LockReset: ImageVector
    get() = _LockReset ?: buildMaterialIcon(
        name = "Filled.LockReset",
    ) {
        iconPath() {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            horizontalLineTo(1f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            horizontalLineTo(6f)
            curveToRelative(0f, -3.86f, 3.14f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.14f, 7f, 7f)
            reflectiveCurveToRelative(-3.14f, 7f, -7f, 7f)
            curveToRelative(-1.9f, 0f, -3.62f, -0.76f, -4.88f, -1.99f)
            lineTo(6.7f, 18.42f)
            curveTo(8.32f, 20.01f, 10.55f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveTo(17.97f, 3f, 13f, 3f)
            close()
            moveTo(15f, 11f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            verticalLineToRelative(1f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-3f)
            curveTo(16f, 11.45f, 15.55f, 11f, 15f, 11f)
            close()
            moveTo(14f, 11f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            verticalLineTo(11f)
            close()
        }
    }.also { _LockReset = it }

private var _Login: ImageVector? = null
val Icons.Filled.Login: ImageVector
    get() = _Login ?: buildMaterialIcon(
        name = "Filled.Login",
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

private var _Male: ImageVector? = null
val Icons.Filled.Male: ImageVector
    get() = _Male ?: buildMaterialIcon(
        name = "Filled.Male",
    ) {
        iconPath() {
            moveTo(9.5f, 11f)
            curveToRelative(1.93f, 0f, 3.5f, 1.57f, 3.5f, 3.5f)
            reflectiveCurveTo(11.43f, 18f, 9.5f, 18f)
            reflectiveCurveTo(6f, 16.43f, 6f, 14.5f)
            reflectiveCurveTo(7.57f, 11f, 9.5f, 11f)
            close()
            moveTo(9.5f, 9f)
            curveTo(6.46f, 9f, 4f, 11.46f, 4f, 14.5f)
            reflectiveCurveTo(6.46f, 20f, 9.5f, 20f)
            reflectiveCurveToRelative(5.5f, -2.46f, 5.5f, -5.5f)
            curveToRelative(0f, -1.16f, -0.36f, -2.23f, -0.97f, -3.12f)
            lineTo(18f, 7.42f)
            verticalLineTo(10f)
            horizontalLineToRelative(2f)
            verticalLineTo(4f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2.58f)
            lineToRelative(-3.97f, 3.97f)
            curveTo(11.73f, 9.36f, 10.66f, 9f, 9.5f, 9f)
            close()
        }
    }.also { _Male = it }

private var _Memory: ImageVector? = null
val Icons.Filled.Memory: ImageVector
    get() = _Memory ?: buildMaterialIcon(
        name = "Filled.Memory",
    ) {
        iconPath() {
            moveTo(15f, 9f)
            lineTo(9f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            lineTo(15f, 9f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(21f, 11f)
            lineTo(21f, 9f)
            horizontalLineToRelative(-2f)
            lineTo(19f, 7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-2f)
            lineTo(15f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 3f)
            lineTo(9f, 3f)
            verticalLineToRelative(2f)
            lineTo(7f, 5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(2f)
            lineTo(3f, 9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(3f, 13f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            close()
            moveTo(17f, 17f)
            lineTo(7f, 17f)
            lineTo(7f, 7f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(10f)
            close()
        }
    }.also { _Memory = it }

private var _Menu: ImageVector? = null
val Icons.Filled.Menu: ImageVector
    get() = _Menu ?: buildMaterialIcon(
        name = "Filled.Menu",
    ) {
        iconPath() {
            moveTo(3f, 18f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 16f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
        }
    }.also { _Menu = it }

private var _MenuBook: ImageVector? = null
val Icons.Filled.MenuBook: ImageVector
    get() = _MenuBook ?: buildMaterialIcon(
        name = "Filled.MenuBook",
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

private var _ModelTraining: ImageVector? = null
val Icons.Filled.ModelTraining: ImageVector
    get() = _ModelTraining ?: buildMaterialIcon(
        name = "Filled.ModelTraining",
    ) {
        iconPath() {
            moveTo(15.5f, 13.5f)
            curveToRelative(0f, 2f, -2.5f, 3.5f, -2.5f, 5f)
            horizontalLineToRelative(-2f)
            curveToRelative(0f, -1.5f, -2.5f, -3f, -2.5f, -5f)
            curveToRelative(0f, -1.93f, 1.57f, -3.5f, 3.5f, -3.5f)
            horizontalLineToRelative(0f)
            curveTo(13.93f, 10f, 15.5f, 11.57f, 15.5f, 13.5f)
            close()
            moveTo(13f, 19.5f)
            horizontalLineToRelative(-2f)
            verticalLineTo(21f)
            horizontalLineToRelative(2f)
            verticalLineTo(19.5f)
            close()
            moveTo(19f, 13f)
            curveToRelative(0f, 1.68f, -0.59f, 3.21f, -1.58f, 4.42f)
            lineToRelative(1.42f, 1.42f)
            curveTo(20.18f, 17.27f, 21f, 15.23f, 21f, 13f)
            curveToRelative(0f, -2.74f, -1.23f, -5.19f, -3.16f, -6.84f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(17.99f, 8.86f, 19f, 10.82f, 19f, 13f)
            close()
            moveTo(16f, 5f)
            lineToRelative(-4f, -4f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 0f, 0f, 0f, 0f, 0f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            curveToRelative(0f, 2.23f, 0.82f, 4.27f, 2.16f, 5.84f)
            lineToRelative(1.42f, -1.42f)
            curveTo(5.59f, 16.21f, 5f, 14.68f, 5f, 13f)
            curveToRelative(0f, -3.86f, 3.14f, -7f, 7f, -7f)
            curveToRelative(0f, 0f, 0f, 0f, 0f, 0f)
            verticalLineToRelative(3f)
            lineTo(16f, 5f)
            close()
        }
    }.also { _ModelTraining = it }

private var _MoreHoriz: ImageVector? = null
val Icons.Filled.MoreHoriz: ImageVector
    get() = _MoreHoriz ?: buildMaterialIcon(
        name = "Filled.MoreHoriz",
    ) {
        iconPath() {
            moveTo(6f, 10f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(18f, 10f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 10f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _MoreHoriz = it }

private var _MoreVert: ImageVector? = null
val Icons.Filled.MoreVert: ImageVector
    get() = _MoreVert ?: buildMaterialIcon(
        name = "Filled.MoreVert",
    ) {
        iconPath() {
            moveTo(12f, 8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            close()
            moveTo(12f, 10f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 16f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _MoreVert = it }

