@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.filled

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _AccessTime: ImageVector? = null
val Icons.Filled.AccessTime: ImageVector
    get() = _AccessTime ?: buildMaterialIcon(
        name = "Filled.AccessTime",
    ) {
        iconPath() {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
        iconPath() {
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }.also { _AccessTime = it }

private var _AccountCircle: ImageVector? = null
val Icons.Filled.AccountCircle: ImageVector
    get() = _AccountCircle ?: buildMaterialIcon(
        name = "Filled.AccountCircle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 6f)
            curveToRelative(1.93f, 0f, 3.5f, 1.57f, 3.5f, 3.5f)
            reflectiveCurveTo(13.93f, 13f, 12f, 13f)
            reflectiveCurveToRelative(-3.5f, -1.57f, -3.5f, -3.5f)
            reflectiveCurveTo(10.07f, 6f, 12f, 6f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-2.03f, 0f, -4.43f, -0.82f, -6.14f, -2.88f)
            curveTo(7.55f, 15.8f, 9.68f, 15f, 12f, 15f)
            reflectiveCurveToRelative(4.45f, 0.8f, 6.14f, 2.12f)
            curveTo(16.43f, 19.18f, 14.03f, 20f, 12f, 20f)
            close()
        }
    }.also { _AccountCircle = it }

private var _Add: ImageVector? = null
val Icons.Filled.Add: ImageVector
    get() = _Add ?: buildMaterialIcon(
        name = "Filled.Add",
    ) {
        iconPath() {
            moveTo(19f, 13f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-6f)
            horizontalLineTo(5f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(6f)
            verticalLineTo(5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Add = it }

private var _AddLink: ImageVector? = null
val Icons.Filled.AddLink: ImageVector
    get() = _AddLink ?: buildMaterialIcon(
        name = "Filled.AddLink",
    ) {
        iconPath() {
            moveTo(8f, 11f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            lineTo(8f, 13f)
            close()
            moveTo(20.1f, 12f)
            lineTo(22f, 12f)
            curveToRelative(0f, -2.76f, -2.24f, -5f, -5f, -5f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(1.9f)
            horizontalLineToRelative(4f)
            curveToRelative(1.71f, 0f, 3.1f, 1.39f, 3.1f, 3.1f)
            close()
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
            moveTo(19f, 12f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _AddLink = it }

private var _AdminPanelSettings: ImageVector? = null
val Icons.Filled.AdminPanelSettings: ImageVector
    get() = _AdminPanelSettings ?: buildMaterialIcon(
        name = "Filled.AdminPanelSettings",
    ) {
        iconPath() {
            moveTo(17f, 11f)
            curveToRelative(0.34f, 0f, 0.67f, 0.04f, 1f, 0.09f)
            verticalLineTo(6.27f)
            lineTo(10.5f, 3f)
            lineTo(3f, 6.27f)
            verticalLineToRelative(4.91f)
            curveToRelative(0f, 4.54f, 3.2f, 8.79f, 7.5f, 9.82f)
            curveToRelative(0.55f, -0.13f, 1.08f, -0.32f, 1.6f, -0.55f)
            curveTo(11.41f, 19.47f, 11f, 18.28f, 11f, 17f)
            curveTo(11f, 13.69f, 13.69f, 11f, 17f, 11f)
            close()
        }
        iconPath() {
            moveTo(17f, 13f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            curveToRelative(0f, 2.21f, 1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            curveTo(21f, 14.79f, 19.21f, 13f, 17f, 13f)
            close()
            moveTo(17f, 14.38f)
            curveToRelative(0.62f, 0f, 1.12f, 0.51f, 1.12f, 1.12f)
            reflectiveCurveToRelative(-0.51f, 1.12f, -1.12f, 1.12f)
            reflectiveCurveToRelative(-1.12f, -0.51f, -1.12f, -1.12f)
            reflectiveCurveTo(16.38f, 14.38f, 17f, 14.38f)
            close()
            moveTo(17f, 19.75f)
            curveToRelative(-0.93f, 0f, -1.74f, -0.46f, -2.24f, -1.17f)
            curveToRelative(0.05f, -0.72f, 1.51f, -1.08f, 2.24f, -1.08f)
            reflectiveCurveToRelative(2.19f, 0.36f, 2.24f, 1.08f)
            curveTo(18.74f, 19.29f, 17.93f, 19.75f, 17f, 19.75f)
            close()
        }
    }.also { _AdminPanelSettings = it }

private var _Analytics: ImageVector? = null
val Icons.Filled.Analytics: ImageVector
    get() = _Analytics ?: buildMaterialIcon(
        name = "Filled.Analytics",
    ) {
        iconPath() {
            moveTo(19f, 3f)
            lineTo(5f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(9f, 17f)
            lineTo(7f, 17f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(5f)
            close()
            moveTo(13f, 17f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            close()
            moveTo(13f, 12f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(17f, 17f)
            horizontalLineToRelative(-2f)
            lineTo(15f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(10f)
            close()
        }
    }.also { _Analytics = it }

private var _Apps: ImageVector? = null
val Icons.Filled.Apps: ImageVector
    get() = _Apps ?: buildMaterialIcon(
        name = "Filled.Apps",
    ) {
        iconPath() {
            moveTo(4f, 8f)
            horizontalLineToRelative(4f)
            lineTo(8f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(4f)
            close()
            moveTo(10f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            lineTo(4f, 16f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            lineTo(4f, 10f)
            verticalLineToRelative(4f)
            close()
            moveTo(10f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(4f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(10f, 8f)
            horizontalLineToRelative(4f)
            lineTo(14f, 4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 14f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
            moveTo(16f, 20f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _Apps = it }

private var _Archive: ImageVector? = null
val Icons.Filled.Archive: ImageVector
    get() = _Archive ?: buildMaterialIcon(
        name = "Filled.Archive",
    ) {
        iconPath() {
            moveTo(20.54f, 5.23f)
            lineToRelative(-1.39f, -1.68f)
            curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f)
            horizontalLineTo(6f)
            curveToRelative(-0.47f, 0f, -0.88f, 0.21f, -1.16f, 0.55f)
            lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.57f, 3f, 6.02f, 3f, 6.5f)
            verticalLineTo(19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(6.5f)
            curveToRelative(0f, -0.48f, -0.17f, -0.93f, -0.46f, -1.27f)
            close()
            moveTo(12f, 17.5f)
            lineTo(6.5f, 12f)
            horizontalLineTo(10f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3.5f)
            lineTo(12f, 17.5f)
            close()
            moveTo(5.12f, 5f)
            lineToRelative(0.81f, -1f)
            horizontalLineToRelative(12f)
            lineToRelative(0.94f, 1f)
            horizontalLineTo(5.12f)
            close()
        }
    }.also { _Archive = it }

private var _ArrowBack: ImageVector? = null
val Icons.Filled.ArrowBack: ImageVector
    get() = _ArrowBack ?: buildMaterialIcon(
        name = "Filled.ArrowBack",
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

private var _ArrowDownward: ImageVector? = null
val Icons.Filled.ArrowDownward: ImageVector
    get() = _ArrowDownward ?: buildMaterialIcon(
        name = "Filled.ArrowDownward",
    ) {
        iconPath() {
            moveTo(20f, 12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(13f, 16.17f)
            verticalLineTo(4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12.17f)
            lineToRelative(-5.58f, -5.59f)
            lineTo(4f, 12f)
            lineToRelative(8f, 8f)
            lineToRelative(8f, -8f)
            close()
        }
    }.also { _ArrowDownward = it }

private var _ArrowDropDown: ImageVector? = null
val Icons.Filled.ArrowDropDown: ImageVector
    get() = _ArrowDropDown ?: buildMaterialIcon(
        name = "Filled.ArrowDropDown",
    ) {
        iconPath() {
            moveTo(7f, 10f)
            lineToRelative(5f, 5f)
            lineToRelative(5f, -5f)
            close()
        }
    }.also { _ArrowDropDown = it }

private var _ArrowForward: ImageVector? = null
val Icons.Filled.ArrowForward: ImageVector
    get() = _ArrowForward ?: buildMaterialIcon(
        name = "Filled.ArrowForward",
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

private var _ArrowUpward: ImageVector? = null
val Icons.Filled.ArrowUpward: ImageVector
    get() = _ArrowUpward ?: buildMaterialIcon(
        name = "Filled.ArrowUpward",
    ) {
        iconPath() {
            moveTo(4f, 12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 7.83f)
            verticalLineTo(20f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(5.58f, 5.59f)
            lineTo(20f, 12f)
            lineToRelative(-8f, -8f)
            lineToRelative(-8f, 8f)
            close()
        }
    }.also { _ArrowUpward = it }

private var _AttachMoney: ImageVector? = null
val Icons.Filled.AttachMoney: ImageVector
    get() = _AttachMoney ?: buildMaterialIcon(
        name = "Filled.AttachMoney",
    ) {
        iconPath() {
            moveTo(11.8f, 10.9f)
            curveToRelative(-2.27f, -0.59f, -3f, -1.2f, -3f, -2.15f)
            curveToRelative(0f, -1.09f, 1.01f, -1.85f, 2.7f, -1.85f)
            curveToRelative(1.78f, 0f, 2.44f, 0.85f, 2.5f, 2.1f)
            horizontalLineToRelative(2.21f)
            curveToRelative(-0.07f, -1.72f, -1.12f, -3.3f, -3.21f, -3.81f)
            verticalLineTo(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2.16f)
            curveToRelative(-1.94f, 0.42f, -3.5f, 1.68f, -3.5f, 3.61f)
            curveToRelative(0f, 2.31f, 1.91f, 3.46f, 4.7f, 4.13f)
            curveToRelative(2.5f, 0.6f, 3f, 1.48f, 3f, 2.41f)
            curveToRelative(0f, 0.69f, -0.49f, 1.79f, -2.7f, 1.79f)
            curveToRelative(-2.06f, 0f, -2.87f, -0.92f, -2.98f, -2.1f)
            horizontalLineToRelative(-2.2f)
            curveToRelative(0.12f, 2.19f, 1.76f, 3.42f, 3.68f, 3.83f)
            verticalLineTo(21f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-2.15f)
            curveToRelative(1.95f, -0.37f, 3.5f, -1.5f, 3.5f, -3.55f)
            curveToRelative(0f, -2.84f, -2.43f, -3.81f, -4.7f, -4.4f)
            close()
        }
    }.also { _AttachMoney = it }

private var _AutoAwesome: ImageVector? = null
val Icons.Filled.AutoAwesome: ImageVector
    get() = _AutoAwesome ?: buildMaterialIcon(
        name = "Filled.AutoAwesome",
    ) {
        iconPath() {
            moveTo(19f, 9f)
            lineToRelative(1.25f, -2.75f)
            lineTo(23f, 5f)
            lineToRelative(-2.75f, -1.25f)
            lineTo(19f, 1f)
            lineToRelative(-1.25f, 2.75f)
            lineTo(15f, 5f)
            lineToRelative(2.75f, 1.25f)
            lineTo(19f, 9f)
            close()
            moveTo(11.5f, 9.5f)
            lineTo(9f, 4f)
            lineTo(6.5f, 9.5f)
            lineTo(1f, 12f)
            lineToRelative(5.5f, 2.5f)
            lineTo(9f, 20f)
            lineToRelative(2.5f, -5.5f)
            lineTo(17f, 12f)
            lineToRelative(-5.5f, -2.5f)
            close()
            moveTo(19f, 15f)
            lineToRelative(-1.25f, 2.75f)
            lineTo(15f, 19f)
            lineToRelative(2.75f, 1.25f)
            lineTo(19f, 23f)
            lineToRelative(1.25f, -2.75f)
            lineTo(23f, 19f)
            lineToRelative(-2.75f, -1.25f)
            lineTo(19f, 15f)
            close()
        }
    }.also { _AutoAwesome = it }

private var _AutoFixHigh: ImageVector? = null
val Icons.Filled.AutoFixHigh: ImageVector
    get() = _AutoFixHigh ?: buildMaterialIcon(
        name = "Filled.AutoFixHigh",
    ) {
        iconPath() {
            moveTo(7.5f, 5.6f)
            lineTo(10f, 7f)
            lineTo(8.6f, 4.5f)
            lineTo(10f, 2f)
            lineTo(7.5f, 3.4f)
            lineTo(5f, 2f)
            lineToRelative(1.4f, 2.5f)
            lineTo(5f, 7f)
            close()
            moveTo(19.5f, 15.4f)
            lineTo(17f, 14f)
            lineToRelative(1.4f, 2.5f)
            lineTo(17f, 19f)
            lineToRelative(2.5f, -1.4f)
            lineTo(22f, 19f)
            lineToRelative(-1.4f, -2.5f)
            lineTo(22f, 14f)
            close()
            moveTo(22f, 2f)
            lineToRelative(-2.5f, 1.4f)
            lineTo(17f, 2f)
            lineToRelative(1.4f, 2.5f)
            lineTo(17f, 7f)
            lineToRelative(2.5f, -1.4f)
            lineTo(22f, 7f)
            lineToRelative(-1.4f, -2.5f)
            close()
            moveTo(14.37f, 7.29f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineTo(1.29f, 18.96f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(2.34f, 2.34f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineTo(16.7f, 11.05f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-2.33f, -2.35f)
            close()
            moveTo(13.34f, 12.78f)
            lineToRelative(-2.12f, -2.12f)
            lineToRelative(2.44f, -2.44f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(-2.44f, 2.44f)
            close()
        }
    }.also { _AutoFixHigh = it }

private var _AutoStories: ImageVector? = null
val Icons.Filled.AutoStories: ImageVector
    get() = _AutoStories ?: buildMaterialIcon(
        name = "Filled.AutoStories",
    ) {
        iconPath() {
            moveTo(19f, 1f)
            lineToRelative(-5f, 5f)
            verticalLineToRelative(11f)
            lineToRelative(5f, -4.5f)
            lineTo(19f, 1f)
            close()
            moveTo(1f, 6f)
            verticalLineToRelative(14.65f)
            curveToRelative(0f, 0.25f, 0.25f, 0.5f, 0.5f, 0.5f)
            curveToRelative(0.1f, 0f, 0.15f, -0.05f, 0.25f, -0.05f)
            curveTo(3.1f, 20.45f, 5.05f, 20f, 6.5f, 20f)
            curveToRelative(1.95f, 0f, 4.05f, 0.4f, 5.5f, 1.5f)
            lineTo(12f, 6f)
            curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
            reflectiveCurveTo(2.45f, 4.9f, 1f, 6f)
            close()
            moveTo(23f, 19.5f)
            lineTo(23f, 6f)
            curveToRelative(-0.6f, -0.45f, -1.25f, -0.75f, -2f, -1f)
            verticalLineToRelative(13.5f)
            curveToRelative(-1.1f, -0.35f, -2.3f, -0.5f, -3.5f, -0.5f)
            curveToRelative(-1.7f, 0f, -4.15f, 0.65f, -5.5f, 1.5f)
            verticalLineToRelative(2f)
            curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
            curveToRelative(1.65f, 0f, 3.35f, 0.3f, 4.75f, 1.05f)
            curveToRelative(0.1f, 0.05f, 0.15f, 0.05f, 0.25f, 0.05f)
            curveToRelative(0.25f, 0f, 0.5f, -0.25f, 0.5f, -0.5f)
            verticalLineToRelative(-1.1f)
            close()
        }
    }.also { _AutoStories = it }

private var _Autorenew: ImageVector? = null
val Icons.Filled.Autorenew: ImageVector
    get() = _Autorenew ?: buildMaterialIcon(
        name = "Filled.Autorenew",
    ) {
        iconPath() {
            moveTo(12f, 6f)
            verticalLineToRelative(3f)
            lineToRelative(4f, -4f)
            lineToRelative(-4f, -4f)
            verticalLineToRelative(3f)
            curveToRelative(-4.42f, 0f, -8f, 3.58f, -8f, 8f)
            curveToRelative(0f, 1.57f, 0.46f, 3.03f, 1.24f, 4.26f)
            lineTo(6.7f, 14.8f)
            curveToRelative(-0.45f, -0.83f, -0.7f, -1.79f, -0.7f, -2.8f)
            curveToRelative(0f, -3.31f, 2.69f, -6f, 6f, -6f)
            close()
            moveTo(18.76f, 7.74f)
            lineTo(17.3f, 9.2f)
            curveToRelative(0.44f, 0.84f, 0.7f, 1.79f, 0.7f, 2.8f)
            curveToRelative(0f, 3.31f, -2.69f, 6f, -6f, 6f)
            verticalLineToRelative(-3f)
            lineToRelative(-4f, 4f)
            lineToRelative(4f, 4f)
            verticalLineToRelative(-3f)
            curveToRelative(4.42f, 0f, 8f, -3.58f, 8f, -8f)
            curveToRelative(0f, -1.57f, -0.46f, -3.03f, -1.24f, -4.26f)
            close()
        }
    }.also { _Autorenew = it }

private var _Backup: ImageVector? = null
val Icons.Filled.Backup: ImageVector
    get() = _Backup ?: buildMaterialIcon(
        name = "Filled.Backup",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(14f, 13f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineTo(7f)
            lineToRelative(5f, -5f)
            lineToRelative(5f, 5f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _Backup = it }

private var _Badge: ImageVector? = null
val Icons.Filled.Badge: ImageVector
    get() = _Badge ?: buildMaterialIcon(
        name = "Filled.Badge",
    ) {
        iconPath() {
            moveTo(20f, 7f)
            horizontalLineToRelative(-5f)
            verticalLineTo(4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-2f)
            curveTo(9.9f, 2f, 9f, 2.9f, 9f, 4f)
            verticalLineToRelative(3f)
            horizontalLineTo(4f)
            curveTo(2.9f, 7f, 2f, 7.9f, 2f, 9f)
            verticalLineToRelative(11f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(9f)
            curveTo(22f, 7.9f, 21.1f, 7f, 20f, 7f)
            close()
            moveTo(9f, 12f)
            curveToRelative(0.83f, 0f, 1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(9.83f, 15f, 9f, 15f)
            reflectiveCurveToRelative(-1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(8.17f, 12f, 9f, 12f)
            close()
            moveTo(12f, 18f)
            horizontalLineTo(6f)
            verticalLineToRelative(-0.75f)
            curveToRelative(0f, -1f, 2f, -1.5f, 3f, -1.5f)
            reflectiveCurveToRelative(3f, 0.5f, 3f, 1.5f)
            verticalLineTo(18f)
            close()
            moveTo(13f, 9f)
            horizontalLineToRelative(-2f)
            verticalLineTo(4f)
            horizontalLineToRelative(2f)
            verticalLineTo(9f)
            close()
            moveTo(18f, 16.5f)
            horizontalLineToRelative(-4f)
            verticalLineTo(15f)
            horizontalLineToRelative(4f)
            verticalLineTo(16.5f)
            close()
            moveTo(18f, 13.5f)
            horizontalLineToRelative(-4f)
            verticalLineTo(12f)
            horizontalLineToRelative(4f)
            verticalLineTo(13.5f)
            close()
        }
    }.also { _Badge = it }

private var _BarChart: ImageVector? = null
val Icons.Filled.BarChart: ImageVector
    get() = _BarChart ?: buildMaterialIcon(
        name = "Filled.BarChart",
    ) {
        iconPath() {
            moveTo(4f, 9f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-4f)
            close()
        }
        iconPath() {
            moveTo(16f, 13f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(-4f)
            close()
        }
        iconPath() {
            moveTo(10f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(16f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.also { _BarChart = it }

private var _Battery0Bar: ImageVector? = null
val Icons.Filled.Battery0Bar: ImageVector
    get() = _Battery0Bar ?: buildMaterialIcon(
        name = "Filled.Battery0Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery0Bar = it }

private var _Battery1Bar: ImageVector? = null
val Icons.Filled.Battery1Bar: ImageVector
    get() = _Battery1Bar ?: buildMaterialIcon(
        name = "Filled.Battery1Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery1Bar = it }

private var _Battery2Bar: ImageVector? = null
val Icons.Filled.Battery2Bar: ImageVector
    get() = _Battery2Bar ?: buildMaterialIcon(
        name = "Filled.Battery2Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(10f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery2Bar = it }

private var _Battery3Bar: ImageVector? = null
val Icons.Filled.Battery3Bar: ImageVector
    get() = _Battery3Bar ?: buildMaterialIcon(
        name = "Filled.Battery3Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery3Bar = it }

private var _Battery4Bar: ImageVector? = null
val Icons.Filled.Battery4Bar: ImageVector
    get() = _Battery4Bar ?: buildMaterialIcon(
        name = "Filled.Battery4Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery4Bar = it }

private var _Battery5Bar: ImageVector? = null
val Icons.Filled.Battery5Bar: ImageVector
    get() = _Battery5Bar ?: buildMaterialIcon(
        name = "Filled.Battery5Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery5Bar = it }

private var _Battery6Bar: ImageVector? = null
val Icons.Filled.Battery6Bar: ImageVector
    get() = _Battery6Bar ?: buildMaterialIcon(
        name = "Filled.Battery6Bar",
    ) {
        iconPath() {
            moveTo(17f, 5f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(2f)
            verticalLineTo(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(16.55f, 4f, 17f, 4.45f, 17f, 5f)
            close()
            moveTo(15f, 6f)
            horizontalLineTo(9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Battery6Bar = it }

private var _BatteryFull: ImageVector? = null
val Icons.Filled.BatteryFull: ImageVector
    get() = _BatteryFull ?: buildMaterialIcon(
        name = "Filled.BatteryFull",
    ) {
        iconPath() {
            moveTo(15.67f, 4f)
            horizontalLineTo(14f)
            verticalLineTo(2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineTo(8.33f)
            curveTo(7.6f, 4f, 7f, 4.6f, 7f, 5.33f)
            verticalLineToRelative(15.33f)
            curveTo(7f, 21.4f, 7.6f, 22f, 8.33f, 22f)
            horizontalLineToRelative(7.33f)
            curveToRelative(0.74f, 0f, 1.34f, -0.6f, 1.34f, -1.33f)
            verticalLineTo(5.33f)
            curveTo(17f, 4.6f, 16.4f, 4f, 15.67f, 4f)
            close()
        }
    }.also { _BatteryFull = it }

private var _Block: ImageVector? = null
val Icons.Filled.Block: ImageVector
    get() = _Block ?: buildMaterialIcon(
        name = "Filled.Block",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(4f, 12f)
            curveToRelative(0f, -4.42f, 3.58f, -8f, 8f, -8f)
            curveToRelative(1.85f, 0f, 3.55f, 0.63f, 4.9f, 1.69f)
            lineTo(5.69f, 16.9f)
            curveTo(4.63f, 15.55f, 4f, 13.85f, 4f, 12f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-1.85f, 0f, -3.55f, -0.63f, -4.9f, -1.69f)
            lineTo(18.31f, 7.1f)
            curveTo(19.37f, 8.45f, 20f, 10.15f, 20f, 12f)
            curveToRelative(0f, 4.42f, -3.58f, 8f, -8f, 8f)
            close()
        }
    }.also { _Block = it }

private var _BlurOn: ImageVector? = null
val Icons.Filled.BlurOn: ImageVector
    get() = _BlurOn ?: buildMaterialIcon(
        name = "Filled.BlurOn",
    ) {
        iconPath() {
            moveTo(6f, 13f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(6f, 17f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(6f, 9f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(3f, 9.5f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(6f, 5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(21f, 10.5f)
            curveToRelative(0.28f, 0f, 0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            close()
            moveTo(14f, 7f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
            moveTo(14f, 3.5f)
            curveToRelative(0.28f, 0f, 0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            close()
            moveTo(3f, 13.5f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(10f, 20.5f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(10f, 3.5f)
            curveToRelative(0.28f, 0f, 0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            reflectiveCurveToRelative(-0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            close()
            moveTo(10f, 7f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            close()
            moveTo(10f, 12.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(18f, 13f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(18f, 17f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(18f, 9f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(18f, 5f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(21f, 13.5f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(14f, 17f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(14f, 20.5f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            reflectiveCurveToRelative(0.22f, 0.5f, 0.5f, 0.5f)
            reflectiveCurveToRelative(0.5f, -0.22f, 0.5f, -0.5f)
            reflectiveCurveToRelative(-0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(10f, 8.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(10f, 17f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            reflectiveCurveToRelative(0.45f, 1f, 1f, 1f)
            reflectiveCurveToRelative(1f, -0.45f, 1f, -1f)
            reflectiveCurveToRelative(-0.45f, -1f, -1f, -1f)
            close()
            moveTo(14f, 12.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(14f, 8.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
        }
    }.also { _BlurOn = it }

private var _Bolt: ImageVector? = null
val Icons.Filled.Bolt: ImageVector
    get() = _Bolt ?: buildMaterialIcon(
        name = "Filled.Bolt",
    ) {
        iconPath() {
            moveTo(11f, 21f)
            horizontalLineToRelative(-1f)
            lineToRelative(1f, -7f)
            horizontalLineTo(7.5f)
            curveToRelative(-0.58f, 0f, -0.57f, -0.32f, -0.38f, -0.66f)
            curveToRelative(0.19f, -0.34f, 0.05f, -0.08f, 0.07f, -0.12f)
            curveTo(8.48f, 10.94f, 10.42f, 7.54f, 13f, 3f)
            horizontalLineToRelative(1f)
            lineToRelative(-1f, 7f)
            horizontalLineToRelative(3.5f)
            curveToRelative(0.49f, 0f, 0.56f, 0.33f, 0.47f, 0.51f)
            lineToRelative(-0.07f, 0.15f)
            curveTo(12.96f, 17.55f, 11f, 21f, 11f, 21f)
            close()
        }
    }.also { _Bolt = it }

private var _Book: ImageVector? = null
val Icons.Filled.Book: ImageVector
    get() = _Book ?: buildMaterialIcon(
        name = "Filled.Book",
    ) {
        iconPath() {
            moveTo(18f, 2f)
            horizontalLineTo(6f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(6f, 4f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(8f)
            lineToRelative(-2.5f, -1.5f)
            lineTo(6f, 12f)
            verticalLineTo(4f)
            close()
        }
    }.also { _Book = it }

private var _Bookmark: ImageVector? = null
val Icons.Filled.Bookmark: ImageVector
    get() = _Bookmark ?: buildMaterialIcon(
        name = "Filled.Bookmark",
    ) {
        iconPath() {
            moveTo(17f, 3f)
            horizontalLineTo(7f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(5f, 21f)
            lineToRelative(7f, -3f)
            lineToRelative(7f, 3f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _Bookmark = it }

private var _BookmarkBorder: ImageVector? = null
val Icons.Filled.BookmarkBorder: ImageVector
    get() = _BookmarkBorder ?: buildMaterialIcon(
        name = "Filled.BookmarkBorder",
    ) {
        iconPath() {
            moveTo(17f, 3f)
            lineTo(7f, 3f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(5f, 21f)
            lineToRelative(7f, -3f)
            lineToRelative(7f, 3f)
            lineTo(19f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(17f, 18f)
            lineToRelative(-5f, -2.18f)
            lineTo(7f, 18f)
            lineTo(7f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(13f)
            close()
        }
    }.also { _BookmarkBorder = it }

private var _Brightness7: ImageVector? = null
val Icons.Filled.Brightness7: ImageVector
    get() = _Brightness7 ?: buildMaterialIcon(
        name = "Filled.Brightness7",
    ) {
        iconPath() {
            moveTo(20f, 8.69f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-4.69f)
            lineTo(12f, 0.69f)
            lineTo(8.69f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(4.69f)
            lineTo(0.69f, 12f)
            lineTo(4f, 15.31f)
            lineTo(4f, 20f)
            horizontalLineToRelative(4.69f)
            lineTo(12f, 23.31f)
            lineTo(15.31f, 20f)
            lineTo(20f, 20f)
            verticalLineToRelative(-4.69f)
            lineTo(23.31f, 12f)
            lineTo(20f, 8.69f)
            close()
            moveTo(12f, 18f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            reflectiveCurveToRelative(6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            close()
            moveTo(12f, 8f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            close()
        }
    }.also { _Brightness7 = it }

private var _BrightnessHigh: ImageVector? = null
val Icons.Filled.BrightnessHigh: ImageVector
    get() = _BrightnessHigh ?: buildMaterialIcon(
        name = "Filled.BrightnessHigh",
    ) {
        iconPath() {
            moveTo(20f, 8.69f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-4.69f)
            lineTo(12f, 0.69f)
            lineTo(8.69f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(4.69f)
            lineTo(0.69f, 12f)
            lineTo(4f, 15.31f)
            lineTo(4f, 20f)
            horizontalLineToRelative(4.69f)
            lineTo(12f, 23.31f)
            lineTo(15.31f, 20f)
            lineTo(20f, 20f)
            verticalLineToRelative(-4.69f)
            lineTo(23.31f, 12f)
            lineTo(20f, 8.69f)
            close()
            moveTo(12f, 18f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            reflectiveCurveToRelative(6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            close()
            moveTo(12f, 8f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            close()
        }
    }.also { _BrightnessHigh = it }

private var _BrightnessLow: ImageVector? = null
val Icons.Filled.BrightnessLow: ImageVector
    get() = _BrightnessLow ?: buildMaterialIcon(
        name = "Filled.BrightnessLow",
    ) {
        iconPath() {
            moveTo(20f, 15.31f)
            lineTo(23.31f, 12f)
            lineTo(20f, 8.69f)
            verticalLineTo(4f)
            horizontalLineToRelative(-4.69f)
            lineTo(12f, 0.69f)
            lineTo(8.69f, 4f)
            horizontalLineTo(4f)
            verticalLineToRelative(4.69f)
            lineTo(0.69f, 12f)
            lineTo(4f, 15.31f)
            verticalLineTo(20f)
            horizontalLineToRelative(4.69f)
            lineTo(12f, 23.31f)
            lineTo(15.31f, 20f)
            horizontalLineTo(20f)
            verticalLineToRelative(-4.69f)
            close()
            moveTo(12f, 18f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            reflectiveCurveToRelative(6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            close()
        }
    }.also { _BrightnessLow = it }

private var _BrokenImage: ImageVector? = null
val Icons.Filled.BrokenImage: ImageVector
    get() = _BrokenImage ?: buildMaterialIcon(
        name = "Filled.BrokenImage",
    ) {
        iconPath() {
            moveTo(21f, 5f)
            verticalLineToRelative(6.59f)
            lineToRelative(-3f, -3.01f)
            lineToRelative(-4f, 4.01f)
            lineToRelative(-4f, -4f)
            lineToRelative(-4f, 4f)
            lineToRelative(-3f, -3.01f)
            lineTo(3f, 5f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
            close()
            moveTo(18f, 11.42f)
            lineToRelative(3f, 3.01f)
            lineTo(21f, 19f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            lineTo(5f, 21f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            verticalLineToRelative(-6.58f)
            lineToRelative(3f, 2.99f)
            lineToRelative(4f, -4f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -3.99f)
            close()
        }
    }.also { _BrokenImage = it }

private var _Brush: ImageVector? = null
val Icons.Filled.Brush: ImageVector
    get() = _Brush ?: buildMaterialIcon(
        name = "Filled.Brush",
    ) {
        iconPath() {
            moveTo(7f, 14f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            curveToRelative(0f, 1.31f, -1.16f, 2f, -2f, 2f)
            curveToRelative(0.92f, 1.22f, 2.49f, 2f, 4f, 2f)
            curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            close()
            moveTo(20.71f, 4.63f)
            lineToRelative(-1.34f, -1.34f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineTo(9f, 12.25f)
            lineTo(11.75f, 15f)
            lineToRelative(8.96f, -8.96f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            close()
        }
    }.also { _Brush = it }

private var _BugReport: ImageVector? = null
val Icons.Filled.BugReport: ImageVector
    get() = _BugReport ?: buildMaterialIcon(
        name = "Filled.BugReport",
    ) {
        iconPath() {
            moveTo(20f, 8f)
            horizontalLineToRelative(-2.81f)
            curveToRelative(-0.45f, -0.78f, -1.07f, -1.45f, -1.82f, -1.96f)
            lineTo(17f, 4.41f)
            lineTo(15.59f, 3f)
            lineToRelative(-2.17f, 2.17f)
            curveTo(12.96f, 5.06f, 12.49f, 5f, 12f, 5f)
            curveToRelative(-0.49f, 0f, -0.96f, 0.06f, -1.41f, 0.17f)
            lineTo(8.41f, 3f)
            lineTo(7f, 4.41f)
            lineToRelative(1.62f, 1.63f)
            curveTo(7.88f, 6.55f, 7.26f, 7.22f, 6.81f, 8f)
            lineTo(4f, 8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2.09f)
            curveToRelative(-0.05f, 0.33f, -0.09f, 0.66f, -0.09f, 1f)
            verticalLineToRelative(1f)
            lineTo(4f, 12f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 0.34f, 0.04f, 0.67f, 0.09f, 1f)
            lineTo(4f, 16f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2.81f)
            curveToRelative(1.04f, 1.79f, 2.97f, 3f, 5.19f, 3f)
            reflectiveCurveToRelative(4.15f, -1.21f, 5.19f, -3f)
            lineTo(20f, 18f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2.09f)
            curveToRelative(0.05f, -0.33f, 0.09f, -0.66f, 0.09f, -1f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -0.34f, -0.04f, -0.67f, -0.09f, -1f)
            lineTo(20f, 10f)
            lineTo(20f, 8f)
            close()
            moveTo(14f, 16f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            close()
            moveTo(14f, 12f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _BugReport = it }

private var _Build: ImageVector? = null
val Icons.Filled.Build: ImageVector
    get() = _Build ?: buildMaterialIcon(
        name = "Filled.Build",
    ) {
        iconPath() {
            moveTo(22.7f, 19f)
            lineToRelative(-9.1f, -9.1f)
            curveToRelative(0.9f, -2.3f, 0.4f, -5f, -1.5f, -6.9f)
            curveToRelative(-2f, -2f, -5f, -2.4f, -7.4f, -1.3f)
            lineTo(9f, 6f)
            lineTo(6f, 9f)
            lineTo(1.6f, 4.7f)
            curveTo(0.4f, 7.1f, 0.9f, 10.1f, 2.9f, 12.1f)
            curveToRelative(1.9f, 1.9f, 4.6f, 2.4f, 6.9f, 1.5f)
            lineToRelative(9.1f, 9.1f)
            curveToRelative(0.4f, 0.4f, 1f, 0.4f, 1.4f, 0f)
            lineToRelative(2.3f, -2.3f)
            curveToRelative(0.5f, -0.4f, 0.5f, -1.1f, 0.1f, -1.4f)
            close()
        }
    }.also { _Build = it }

private var _Cached: ImageVector? = null
val Icons.Filled.Cached: ImageVector
    get() = _Cached ?: buildMaterialIcon(
        name = "Filled.Cached",
    ) {
        iconPath() {
            moveTo(19f, 8f)
            lineToRelative(-4f, 4f)
            horizontalLineToRelative(3f)
            curveToRelative(0f, 3.31f, -2.69f, 6f, -6f, 6f)
            curveToRelative(-1.01f, 0f, -1.97f, -0.25f, -2.8f, -0.7f)
            lineToRelative(-1.46f, 1.46f)
            curveTo(8.97f, 19.54f, 10.43f, 20f, 12f, 20f)
            curveToRelative(4.42f, 0f, 8f, -3.58f, 8f, -8f)
            horizontalLineToRelative(3f)
            lineToRelative(-4f, -4f)
            close()
            moveTo(6f, 12f)
            curveToRelative(0f, -3.31f, 2.69f, -6f, 6f, -6f)
            curveToRelative(1.01f, 0f, 1.97f, 0.25f, 2.8f, 0.7f)
            lineToRelative(1.46f, -1.46f)
            curveTo(15.03f, 4.46f, 13.57f, 4f, 12f, 4f)
            curveToRelative(-4.42f, 0f, -8f, 3.58f, -8f, 8f)
            horizontalLineTo(1f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _Cached = it }

private var _CalendarToday: ImageVector? = null
val Icons.Filled.CalendarToday: ImageVector
    get() = _CalendarToday ?: buildMaterialIcon(
        name = "Filled.CalendarToday",
    ) {
        iconPath() {
            moveTo(20f, 3f)
            horizontalLineToRelative(-1f)
            lineTo(19f, 1f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            lineTo(7f, 3f)
            lineTo(7f, 1f)
            lineTo(5f, 1f)
            verticalLineToRelative(2f)
            lineTo(4f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 21f)
            lineTo(4f, 21f)
            lineTo(4f, 8f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(13f)
            close()
        }
    }.also { _CalendarToday = it }

private var _Cancel: ImageVector? = null
val Icons.Filled.Cancel: ImageVector
    get() = _Cancel ?: buildMaterialIcon(
        name = "Filled.Cancel",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.47f, 2f, 2f, 6.47f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.47f, 10f, -10f)
            reflectiveCurveTo(17.53f, 2f, 12f, 2f)
            close()
            moveTo(17f, 15.59f)
            lineTo(15.59f, 17f)
            lineTo(12f, 13.41f)
            lineTo(8.41f, 17f)
            lineTo(7f, 15.59f)
            lineTo(10.59f, 12f)
            lineTo(7f, 8.41f)
            lineTo(8.41f, 7f)
            lineTo(12f, 10.59f)
            lineTo(15.59f, 7f)
            lineTo(17f, 8.41f)
            lineTo(13.41f, 12f)
            lineTo(17f, 15.59f)
            close()
        }
    }.also { _Cancel = it }

private var _Category: ImageVector? = null
val Icons.Filled.Category: ImageVector
    get() = _Category ?: buildMaterialIcon(
        name = "Filled.Category",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            lineToRelative(-5.5f, 9f)
            horizontalLineToRelative(11f)
            close()
        }
        iconPath() {
            moveTo(17.5f, 17.5f)
            moveToRelative(-4.5f, 0f)
            arcToRelative(4.5f, 4.5f, 0f, true, true, 9f, 0f)
            arcToRelative(4.5f, 4.5f, 0f, true, true, -9f, 0f)
        }
        iconPath() {
            moveTo(3f, 13.5f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(8f)
            horizontalLineTo(3f)
            close()
        }
    }.also { _Category = it }

private var _Celebration: ImageVector? = null
val Icons.Filled.Celebration: ImageVector
    get() = _Celebration ?: buildMaterialIcon(
        name = "Filled.Celebration",
    ) {
        iconPath() {
            moveTo(2f, 22f)
            lineToRelative(14f, -5f)
            lineToRelative(-9f, -9f)
            close()
        }
        iconPath() {
            moveTo(14.53f, 12.53f)
            lineToRelative(5.59f, -5.59f)
            curveToRelative(0.49f, -0.49f, 1.28f, -0.49f, 1.77f, 0f)
            lineToRelative(0.59f, 0.59f)
            lineToRelative(1.06f, -1.06f)
            lineToRelative(-0.59f, -0.59f)
            curveToRelative(-1.07f, -1.07f, -2.82f, -1.07f, -3.89f, 0f)
            lineToRelative(-5.59f, 5.59f)
            lineTo(14.53f, 12.53f)
            close()
        }
        iconPath() {
            moveTo(10.06f, 6.88f)
            lineTo(9.47f, 7.47f)
            lineToRelative(1.06f, 1.06f)
            lineToRelative(0.59f, -0.59f)
            curveToRelative(1.07f, -1.07f, 1.07f, -2.82f, 0f, -3.89f)
            lineToRelative(-0.59f, -0.59f)
            lineTo(9.47f, 4.53f)
            lineToRelative(0.59f, 0.59f)
            curveTo(10.54f, 5.6f, 10.54f, 6.4f, 10.06f, 6.88f)
            close()
        }
        iconPath() {
            moveTo(17.06f, 11.88f)
            lineToRelative(-1.59f, 1.59f)
            lineToRelative(1.06f, 1.06f)
            lineToRelative(1.59f, -1.59f)
            curveToRelative(0.49f, -0.49f, 1.28f, -0.49f, 1.77f, 0f)
            lineToRelative(1.61f, 1.61f)
            lineToRelative(1.06f, -1.06f)
            lineToRelative(-1.61f, -1.61f)
            curveTo(19.87f, 10.81f, 18.13f, 10.81f, 17.06f, 11.88f)
            close()
        }
        iconPath() {
            moveTo(15.06f, 5.88f)
            lineToRelative(-3.59f, 3.59f)
            lineToRelative(1.06f, 1.06f)
            lineToRelative(3.59f, -3.59f)
            curveToRelative(1.07f, -1.07f, 1.07f, -2.82f, 0f, -3.89f)
            lineToRelative(-1.59f, -1.59f)
            lineToRelative(-1.06f, 1.06f)
            lineToRelative(1.59f, 1.59f)
            curveTo(15.54f, 4.6f, 15.54f, 5.4f, 15.06f, 5.88f)
            close()
        }
    }.also { _Celebration = it }

private var _Check: ImageVector? = null
val Icons.Filled.Check: ImageVector
    get() = _Check ?: buildMaterialIcon(
        name = "Filled.Check",
    ) {
        iconPath() {
            moveTo(9f, 16.17f)
            lineTo(4.83f, 12f)
            lineToRelative(-1.42f, 1.41f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineToRelative(-1.41f, -1.41f)
            close()
        }
    }.also { _Check = it }

private var _CheckCircle: ImageVector? = null
val Icons.Filled.CheckCircle: ImageVector
    get() = _CheckCircle ?: buildMaterialIcon(
        name = "Filled.CheckCircle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(10f, 17f)
            lineToRelative(-5f, -5f)
            lineToRelative(1.41f, -1.41f)
            lineTo(10f, 14.17f)
            lineToRelative(7.59f, -7.59f)
            lineTo(19f, 8f)
            lineToRelative(-9f, 9f)
            close()
        }
    }.also { _CheckCircle = it }

private var _ChevronLeft: ImageVector? = null
val Icons.Filled.ChevronLeft: ImageVector
    get() = _ChevronLeft ?: buildMaterialIcon(
        name = "Filled.ChevronLeft",
    ) {
        iconPath() {
            moveTo(15.41f, 7.41f)
            lineTo(14f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(6f, 6f)
            lineToRelative(1.41f, -1.41f)
            lineTo(10.83f, 12f)
            close()
        }
    }.also { _ChevronLeft = it }

private var _ChevronRight: ImageVector? = null
val Icons.Filled.ChevronRight: ImageVector
    get() = _ChevronRight ?: buildMaterialIcon(
        name = "Filled.ChevronRight",
    ) {
        iconPath() {
            moveTo(10f, 6f)
            lineTo(8.59f, 7.41f)
            lineTo(13.17f, 12f)
            lineToRelative(-4.58f, 4.59f)
            lineTo(10f, 18f)
            lineToRelative(6f, -6f)
            close()
        }
    }.also { _ChevronRight = it }

private var _ChromeReaderMode: ImageVector? = null
val Icons.Filled.ChromeReaderMode: ImageVector
    get() = _ChromeReaderMode ?: buildMaterialIcon(
        name = "Filled.ChromeReaderMode",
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

private var _Circle: ImageVector? = null
val Icons.Filled.Circle: ImageVector
    get() = _Circle ?: buildMaterialIcon(
        name = "Filled.Circle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.47f, 2f, 2f, 6.47f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.47f, 10f, -10f)
            reflectiveCurveTo(17.53f, 2f, 12f, 2f)
            close()
        }
    }.also { _Circle = it }

private var _CleaningServices: ImageVector? = null
val Icons.Filled.CleaningServices: ImageVector
    get() = _CleaningServices ?: buildMaterialIcon(
        name = "Filled.CleaningServices",
    ) {
        iconPath() {
            moveTo(16f, 11f)
            horizontalLineToRelative(-1f)
            verticalLineTo(3f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-2f)
            curveTo(9.9f, 1f, 9f, 1.9f, 9f, 3f)
            verticalLineToRelative(8f)
            horizontalLineTo(8f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-7f)
            curveTo(21f, 13.24f, 18.76f, 11f, 16f, 11f)
            close()
            moveTo(19f, 21f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            horizontalLineTo(9f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            reflectiveCurveToRelative(-1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            horizontalLineTo(5f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -1.65f, 1.35f, -3f, 3f, -3f)
            horizontalLineToRelative(8f)
            curveToRelative(1.65f, 0f, 3f, 1.35f, 3f, 3f)
            verticalLineTo(21f)
            close()
        }
    }.also { _CleaningServices = it }

private var _Clear: ImageVector? = null
val Icons.Filled.Clear: ImageVector
    get() = _Clear ?: buildMaterialIcon(
        name = "Filled.Clear",
    ) {
        iconPath() {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }.also { _Clear = it }

private var _ClearAll: ImageVector? = null
val Icons.Filled.ClearAll: ImageVector
    get() = _ClearAll ?: buildMaterialIcon(
        name = "Filled.ClearAll",
    ) {
        iconPath() {
            moveTo(5f, 13f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(5f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            lineTo(21f, 7f)
            lineTo(7f, 7f)
            close()
        }
    }.also { _ClearAll = it }

private var _Close: ImageVector? = null
val Icons.Filled.Close: ImageVector
    get() = _Close ?: buildMaterialIcon(
        name = "Filled.Close",
    ) {
        iconPath() {
            moveTo(19f, 6.41f)
            lineTo(17.59f, 5f)
            lineTo(12f, 10.59f)
            lineTo(6.41f, 5f)
            lineTo(5f, 6.41f)
            lineTo(10.59f, 12f)
            lineTo(5f, 17.59f)
            lineTo(6.41f, 19f)
            lineTo(12f, 13.41f)
            lineTo(17.59f, 19f)
            lineTo(19f, 17.59f)
            lineTo(13.41f, 12f)
            close()
        }
    }.also { _Close = it }

private var _Cloud: ImageVector? = null
val Icons.Filled.Cloud: ImageVector
    get() = _Cloud ?: buildMaterialIcon(
        name = "Filled.Cloud",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
        }
    }.also { _Cloud = it }

private var _CloudDownload: ImageVector? = null
val Icons.Filled.CloudDownload: ImageVector
    get() = _CloudDownload ?: buildMaterialIcon(
        name = "Filled.CloudDownload",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(17f, 13f)
            lineToRelative(-5f, 5f)
            lineToRelative(-5f, -5f)
            horizontalLineToRelative(3f)
            verticalLineTo(9f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(3f)
            close()
        }
    }.also { _CloudDownload = it }

private var _CloudOff: ImageVector? = null
val Icons.Filled.CloudOff: ImageVector
    get() = _CloudOff ?: buildMaterialIcon(
        name = "Filled.CloudOff",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveToRelative(-1.48f, 0f, -2.85f, 0.43f, -4.01f, 1.17f)
            lineToRelative(1.46f, 1.46f)
            curveTo(10.21f, 6.23f, 11.08f, 6f, 12f, 6f)
            curveToRelative(3.04f, 0f, 5.5f, 2.46f, 5.5f, 5.5f)
            verticalLineToRelative(0.5f)
            horizontalLineTo(19f)
            curveToRelative(1.66f, 0f, 3f, 1.34f, 3f, 3f)
            curveToRelative(0f, 1.13f, -0.64f, 2.11f, -1.56f, 2.62f)
            lineToRelative(1.45f, 1.45f)
            curveTo(23.16f, 18.16f, 24f, 16.68f, 24f, 15f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(3f, 5.27f)
            lineToRelative(2.75f, 2.74f)
            curveTo(2.56f, 8.15f, 0f, 10.77f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(11.73f)
            lineToRelative(2f, 2f)
            lineTo(21f, 20.73f)
            lineTo(4.27f, 4f)
            lineTo(3f, 5.27f)
            close()
            moveTo(7.73f, 10f)
            lineToRelative(8f, 8f)
            horizontalLineTo(6f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            reflectiveCurveToRelative(1.79f, -4f, 4f, -4f)
            horizontalLineToRelative(1.73f)
            close()
        }
    }.also { _CloudOff = it }

private var _CloudQueue: ImageVector? = null
val Icons.Filled.CloudQueue: ImageVector
    get() = _CloudQueue ?: buildMaterialIcon(
        name = "Filled.CloudQueue",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(19f, 18f)
            horizontalLineTo(6f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            reflectiveCurveToRelative(1.79f, -4f, 4f, -4f)
            horizontalLineToRelative(0.71f)
            curveTo(7.37f, 7.69f, 9.48f, 6f, 12f, 6f)
            curveToRelative(3.04f, 0f, 5.5f, 2.46f, 5.5f, 5.5f)
            verticalLineToRelative(0.5f)
            horizontalLineTo(19f)
            curveToRelative(1.66f, 0f, 3f, 1.34f, 3f, 3f)
            reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f)
            close()
        }
    }.also { _CloudQueue = it }

private var _CloudSync: ImageVector? = null
val Icons.Filled.CloudSync: ImageVector
    get() = _CloudSync ?: buildMaterialIcon(
        name = "Filled.CloudSync",
    ) {
        iconPath() {
            moveTo(21.5f, 14.98f)
            curveToRelative(-0.02f, 0f, -0.03f, 0f, -0.05f, 0.01f)
            curveTo(21.2f, 13.3f, 19.76f, 12f, 18f, 12f)
            curveToRelative(-1.4f, 0f, -2.6f, 0.83f, -3.16f, 2.02f)
            curveTo(13.26f, 14.1f, 12f, 15.4f, 12f, 17f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            lineToRelative(6.5f, -0.02f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            reflectiveCurveTo(22.88f, 14.98f, 21.5f, 14.98f)
            close()
            moveTo(10f, 4.26f)
            verticalLineToRelative(2.09f)
            curveTo(7.67f, 7.18f, 6f, 9.39f, 6f, 12f)
            curveToRelative(0f, 1.77f, 0.78f, 3.34f, 2f, 4.44f)
            verticalLineTo(14f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineTo(4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2.73f)
            curveTo(5.06f, 16.54f, 4f, 14.4f, 4f, 12f)
            curveTo(4f, 8.27f, 6.55f, 5.15f, 10f, 4.26f)
            close()
            moveTo(20f, 6f)
            horizontalLineToRelative(-2.73f)
            curveToRelative(1.43f, 1.26f, 2.41f, 3.01f, 2.66f, 5f)
            lineToRelative(-2.02f, 0f)
            curveTo(17.68f, 9.64f, 16.98f, 8.45f, 16f, 7.56f)
            verticalLineTo(10f)
            horizontalLineToRelative(-2f)
            verticalLineTo(4f)
            horizontalLineToRelative(6f)
            verticalLineTo(6f)
            close()
        }
    }.also { _CloudSync = it }

private var _CloudUpload: ImageVector? = null
val Icons.Filled.CloudUpload: ImageVector
    get() = _CloudUpload ?: buildMaterialIcon(
        name = "Filled.CloudUpload",
    ) {
        iconPath() {
            moveTo(19.35f, 10.04f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            close()
            moveTo(14f, 13f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineTo(7f)
            lineToRelative(5f, -5f)
            lineToRelative(5f, 5f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _CloudUpload = it }

private var _Code: ImageVector? = null
val Icons.Filled.Code: ImageVector
    get() = _Code ?: buildMaterialIcon(
        name = "Filled.Code",
    ) {
        iconPath() {
            moveTo(9.4f, 16.6f)
            lineTo(4.8f, 12f)
            lineToRelative(4.6f, -4.6f)
            lineTo(8f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(6f, 6f)
            lineToRelative(1.4f, -1.4f)
            close()
            moveTo(14.6f, 16.6f)
            lineToRelative(4.6f, -4.6f)
            lineToRelative(-4.6f, -4.6f)
            lineTo(16f, 6f)
            lineToRelative(6f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(-1.4f, -1.4f)
            close()
        }
    }.also { _Code = it }

private var _Coffee: ImageVector? = null
val Icons.Filled.Coffee: ImageVector
    get() = _Coffee ?: buildMaterialIcon(
        name = "Filled.Coffee",
    ) {
        iconPath() {
            moveTo(18.5f, 3f)
            horizontalLineTo(6f)
            curveTo(4.9f, 3f, 4f, 3.9f, 4f, 5f)
            verticalLineToRelative(5.71f)
            curveToRelative(0f, 3.83f, 2.95f, 7.18f, 6.78f, 7.29f)
            curveToRelative(3.96f, 0.12f, 7.22f, -3.06f, 7.22f, -7f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(0.5f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(20.43f, 3f, 18.5f, 3f)
            close()
            moveTo(16f, 5f)
            verticalLineToRelative(3f)
            horizontalLineTo(6f)
            verticalLineTo(5f)
            horizontalLineTo(16f)
            close()
            moveTo(18.5f, 8f)
            horizontalLineTo(18f)
            verticalLineTo(5f)
            horizontalLineToRelative(0.5f)
            curveTo(19.33f, 5f, 20f, 5.67f, 20f, 6.5f)
            reflectiveCurveTo(19.33f, 8f, 18.5f, 8f)
            close()
            moveTo(4f, 19f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(2f)
            horizontalLineTo(4f)
            verticalLineTo(19f)
            close()
        }
    }.also { _Coffee = it }

private var _ColorLens: ImageVector? = null
val Icons.Filled.ColorLens: ImageVector
    get() = _ColorLens ?: buildMaterialIcon(
        name = "Filled.ColorLens",
    ) {
        iconPath() {
            moveTo(12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.03f, 9f, 9f, 9f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
            curveToRelative(0f, -0.39f, -0.15f, -0.74f, -0.39f, -1.01f)
            curveToRelative(-0.23f, -0.26f, -0.38f, -0.61f, -0.38f, -0.99f)
            curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            lineTo(16f, 16f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -4.42f, -4.03f, -8f, -9f, -8f)
            close()
            moveTo(6.5f, 12f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(5.67f, 9f, 6.5f, 9f)
            reflectiveCurveTo(8f, 9.67f, 8f, 10.5f)
            reflectiveCurveTo(7.33f, 12f, 6.5f, 12f)
            close()
            moveTo(9.5f, 8f)
            curveTo(8.67f, 8f, 8f, 7.33f, 8f, 6.5f)
            reflectiveCurveTo(8.67f, 5f, 9.5f, 5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(10.33f, 8f, 9.5f, 8f)
            close()
            moveTo(14.5f, 8f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(13.67f, 5f, 14.5f, 5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(15.33f, 8f, 14.5f, 8f)
            close()
            moveTo(17.5f, 12f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(16.67f, 9f, 17.5f, 9f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveToRelative(-0.67f, 1.5f, -1.5f, 1.5f)
            close()
        }
    }.also { _ColorLens = it }

private var _Compress: ImageVector? = null
val Icons.Filled.Compress: ImageVector
    get() = _Compress ?: buildMaterialIcon(
        name = "Filled.Compress",
    ) {
        iconPath() {
            moveTo(8f, 19f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(3f)
            lineToRelative(-4f, -4f)
            lineToRelative(-4f, 4f)
            close()
            moveTo(16f, 4f)
            horizontalLineToRelative(-3f)
            lineTo(13f, 1f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            lineTo(8f, 4f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            close()
            moveTo(4f, 9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            lineTo(20f, 9f)
            lineTo(4f, 9f)
            close()
        }
        iconPath() {
            moveTo(4f, 12f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(2f)
            horizontalLineTo(4f)
            close()
        }
    }.also { _Compress = it }

private var _Computer: ImageVector? = null
val Icons.Filled.Computer: ImageVector
    get() = _Computer ?: buildMaterialIcon(
        name = "Filled.Computer",
    ) {
        iconPath() {
            moveTo(20f, 18f)
            curveToRelative(1.1f, 0f, 1.99f, -0.9f, 1.99f, -2f)
            lineTo(22f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineTo(0f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(24f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(4f, 6f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(10f)
            horizontalLineTo(4f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Computer = it }

private var _Construction: ImageVector? = null
val Icons.Filled.Construction: ImageVector
    get() = _Construction ?: buildMaterialIcon(
        name = "Filled.Construction",
    ) {
        iconPath() {
            moveTo(13.783f, 15.172f)
            lineToRelative(2.121f, -2.121f)
            lineToRelative(5.996f, 5.996f)
            lineToRelative(-2.121f, 2.121f)
            close()
        }
        iconPath() {
            moveTo(17.5f, 10f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            curveToRelative(0f, -0.58f, -0.16f, -1.12f, -0.41f, -1.6f)
            lineToRelative(-2.7f, 2.7f)
            lineTo(16.4f, 6.11f)
            lineToRelative(2.7f, -2.7f)
            curveTo(18.62f, 3.16f, 18.08f, 3f, 17.5f, 3f)
            curveTo(15.57f, 3f, 14f, 4.57f, 14f, 6.5f)
            curveToRelative(0f, 0.41f, 0.08f, 0.8f, 0.21f, 1.16f)
            lineToRelative(-1.85f, 1.85f)
            lineToRelative(-1.78f, -1.78f)
            lineToRelative(0.71f, -0.71f)
            lineTo(9.88f, 5.61f)
            lineTo(12f, 3.49f)
            curveToRelative(-1.17f, -1.17f, -3.07f, -1.17f, -4.24f, 0f)
            lineTo(4.22f, 7.03f)
            lineToRelative(1.41f, 1.41f)
            horizontalLineTo(2.81f)
            lineTo(2.1f, 9.15f)
            lineToRelative(3.54f, 3.54f)
            lineToRelative(0.71f, -0.71f)
            verticalLineTo(9.15f)
            lineToRelative(1.41f, 1.41f)
            lineToRelative(0.71f, -0.71f)
            lineToRelative(1.78f, 1.78f)
            lineToRelative(-7.41f, 7.41f)
            lineToRelative(2.12f, 2.12f)
            lineTo(16.34f, 9.79f)
            curveTo(16.7f, 9.92f, 17.09f, 10f, 17.5f, 10f)
            close()
        }
    }.also { _Construction = it }

private var _ContentCopy: ImageVector? = null
val Icons.Filled.ContentCopy: ImageVector
    get() = _ContentCopy ?: buildMaterialIcon(
        name = "Filled.ContentCopy",
    ) {
        iconPath() {
            moveTo(16f, 1f)
            lineTo(4f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(2f)
            lineTo(4f, 3f)
            horizontalLineToRelative(12f)
            lineTo(16f, 1f)
            close()
            moveTo(19f, 5f)
            lineTo(8f, 5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(11f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 21f)
            lineTo(8f, 21f)
            lineTo(8f, 7f)
            horizontalLineToRelative(11f)
            verticalLineToRelative(14f)
            close()
        }
    }.also { _ContentCopy = it }

private var _ContentPaste: ImageVector? = null
val Icons.Filled.ContentPaste: ImageVector
    get() = _ContentPaste ?: buildMaterialIcon(
        name = "Filled.ContentPaste",
    ) {
        iconPath() {
            moveTo(19f, 2f)
            horizontalLineToRelative(-4.18f)
            curveTo(14.4f, 0.84f, 13.3f, 0f, 12f, 0f)
            curveToRelative(-1.3f, 0f, -2.4f, 0.84f, -2.82f, 2f)
            lineTo(5f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(12f, 2f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(19f, 20f)
            lineTo(5f, 20f)
            lineTo(5f, 4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(10f)
            lineTo(17f, 4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(16f)
            close()
        }
    }.also { _ContentPaste = it }

private var _ContentPasteSearch: ImageVector? = null
val Icons.Filled.ContentPasteSearch: ImageVector
    get() = _ContentPasteSearch ?: buildMaterialIcon(
        name = "Filled.ContentPasteSearch",
    ) {
        iconPath() {
            moveTo(5f, 5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(10f)
            verticalLineTo(5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(2f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4.18f)
            curveTo(14.4f, 1.84f, 13.3f, 1f, 12f, 1f)
            reflectiveCurveTo(9.6f, 1.84f, 9.18f, 3f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            close()
            moveTo(12f, 3f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveTo(11.45f, 3f, 12f, 3f)
            close()
        }
        iconPath() {
            moveTo(20.3f, 18.9f)
            curveToRelative(0.4f, -0.7f, 0.7f, -1.5f, 0.7f, -2.4f)
            curveToRelative(0f, -2.5f, -2f, -4.5f, -4.5f, -4.5f)
            reflectiveCurveTo(12f, 14f, 12f, 16.5f)
            reflectiveCurveToRelative(2f, 4.5f, 4.5f, 4.5f)
            curveToRelative(0.9f, 0f, 1.7f, -0.3f, 2.4f, -0.7f)
            lineToRelative(2.7f, 2.7f)
            lineToRelative(1.4f, -1.4f)
            lineTo(20.3f, 18.9f)
            close()
            moveTo(16.5f, 19f)
            curveToRelative(-1.4f, 0f, -2.5f, -1.1f, -2.5f, -2.5f)
            curveToRelative(0f, -1.4f, 1.1f, -2.5f, 2.5f, -2.5f)
            reflectiveCurveToRelative(2.5f, 1.1f, 2.5f, 2.5f)
            curveTo(19f, 17.9f, 17.9f, 19f, 16.5f, 19f)
            close()
        }
    }.also { _ContentPasteSearch = it }

private var _Create: ImageVector? = null
val Icons.Filled.Create: ImageVector
    get() = _Create ?: buildMaterialIcon(
        name = "Filled.Create",
    ) {
        iconPath() {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineToRelative(3.75f)
            lineTo(17.81f, 9.94f)
            lineToRelative(-3.75f, -3.75f)
            lineTo(3f, 17.25f)
            close()
            moveTo(20.71f, 7.04f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-2.34f, -2.34f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.83f, 1.83f)
            lineToRelative(3.75f, 3.75f)
            lineToRelative(1.83f, -1.83f)
            close()
        }
    }.also { _Create = it }

private var _DarkMode: ImageVector? = null
val Icons.Filled.DarkMode: ImageVector
    get() = _DarkMode ?: buildMaterialIcon(
        name = "Filled.DarkMode",
    ) {
        iconPath() {
            moveTo(12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.03f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            curveToRelative(0f, -0.46f, -0.04f, -0.92f, -0.1f, -1.36f)
            curveToRelative(-0.98f, 1.37f, -2.58f, 2.26f, -4.4f, 2.26f)
            curveToRelative(-2.98f, 0f, -5.4f, -2.42f, -5.4f, -5.4f)
            curveToRelative(0f, -1.81f, 0.89f, -3.42f, 2.26f, -4.4f)
            curveTo(12.92f, 3.04f, 12.46f, 3f, 12f, 3f)
            lineTo(12f, 3f)
            close()
        }
    }.also { _DarkMode = it }

private var _Dashboard: ImageVector? = null
val Icons.Filled.Dashboard: ImageVector
    get() = _Dashboard ?: buildMaterialIcon(
        name = "Filled.Dashboard",
    ) {
        iconPath() {
            moveTo(3f, 13f)
            horizontalLineToRelative(8f)
            lineTo(11f, 3f)
            lineTo(3f, 3f)
            verticalLineToRelative(10f)
            close()
            moveTo(3f, 21f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-6f)
            lineTo(3f, 15f)
            verticalLineToRelative(6f)
            close()
            moveTo(13f, 21f)
            horizontalLineToRelative(8f)
            lineTo(21f, 11f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(10f)
            close()
            moveTo(13f, 3f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(8f)
            lineTo(21f, 3f)
            horizontalLineToRelative(-8f)
            close()
        }
    }.also { _Dashboard = it }

private var _DataObject: ImageVector? = null
val Icons.Filled.DataObject: ImageVector
    get() = _DataObject ?: buildMaterialIcon(
        name = "Filled.DataObject",
    ) {
        iconPath() {
            moveTo(4f, 7f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(1f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.65f, 1.35f, 3f, 3f, 3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-2f)
            horizontalLineTo(7f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -1.3f, -0.84f, -2.42f, -2f, -2.83f)
            verticalLineToRelative(-0.34f)
            curveTo(5.16f, 11.42f, 6f, 10.3f, 6f, 9f)
            verticalLineTo(7f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(3f)
            verticalLineTo(4f)
            horizontalLineTo(7f)
            curveTo(5.35f, 4f, 4f, 5.35f, 4f, 7f)
            close()
        }
        iconPath() {
            moveTo(21f, 10f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.65f, -1.35f, -3f, -3f, -3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.3f, 0.84f, 2.42f, 2f, 2.83f)
            verticalLineToRelative(0.34f)
            curveToRelative(-1.16f, 0.41f, -2f, 1.52f, -2f, 2.83f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            curveToRelative(1.65f, 0f, 3f, -1.35f, 3f, -3f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -0.55f, 0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(-4f)
            horizontalLineTo(21f)
            close()
        }
    }.also { _DataObject = it }

private var _DataUsage: ImageVector? = null
val Icons.Filled.DataUsage: ImageVector
    get() = _DataUsage ?: buildMaterialIcon(
        name = "Filled.DataUsage",
    ) {
        iconPath() {
            moveTo(13f, 2.05f)
            verticalLineToRelative(3.03f)
            curveToRelative(3.39f, 0.49f, 6f, 3.39f, 6f, 6.92f)
            curveToRelative(0f, 0.9f, -0.18f, 1.75f, -0.48f, 2.54f)
            lineToRelative(2.6f, 1.53f)
            curveToRelative(0.56f, -1.24f, 0.88f, -2.62f, 0.88f, -4.07f)
            curveToRelative(0f, -5.18f, -3.95f, -9.45f, -9f, -9.95f)
            close()
            moveTo(12f, 19f)
            curveToRelative(-3.87f, 0f, -7f, -3.13f, -7f, -7f)
            curveToRelative(0f, -3.53f, 2.61f, -6.43f, 6f, -6.92f)
            verticalLineTo(2.05f)
            curveToRelative(-5.06f, 0.5f, -9f, 4.76f, -9f, 9.95f)
            curveToRelative(0f, 5.52f, 4.47f, 10f, 9.99f, 10f)
            curveToRelative(3.31f, 0f, 6.24f, -1.61f, 8.06f, -4.09f)
            lineToRelative(-2.6f, -1.53f)
            curveTo(16.17f, 17.98f, 14.21f, 19f, 12f, 19f)
            close()
        }
    }.also { _DataUsage = it }

private var _DateRange: ImageVector? = null
val Icons.Filled.DateRange: ImageVector
    get() = _DateRange ?: buildMaterialIcon(
        name = "Filled.DateRange",
    ) {
        iconPath() {
            moveTo(9f, 11f)
            lineTo(7f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(13f, 11f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(17f, 11f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(19f, 4f)
            horizontalLineToRelative(-1f)
            lineTo(18f, 2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            lineTo(8f, 4f)
            lineTo(8f, 2f)
            lineTo(6f, 2f)
            verticalLineToRelative(2f)
            lineTo(5f, 4f)
            curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(3f, 20f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 20f)
            lineTo(5f, 20f)
            lineTo(5f, 9f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(11f)
            close()
        }
    }.also { _DateRange = it }

private var _Delete: ImageVector? = null
val Icons.Filled.Delete: ImageVector
    get() = _Delete ?: buildMaterialIcon(
        name = "Filled.Delete",
    ) {
        iconPath() {
            moveTo(6f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 4f)
            horizontalLineToRelative(-3.5f)
            lineToRelative(-1f, -1f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineTo(4f)
            close()
        }
    }.also { _Delete = it }

private var _DeleteForever: ImageVector? = null
val Icons.Filled.DeleteForever: ImageVector
    get() = _DeleteForever ?: buildMaterialIcon(
        name = "Filled.DeleteForever",
    ) {
        iconPath() {
            moveTo(6f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(18f, 7f)
            lineTo(6f, 7f)
            verticalLineToRelative(12f)
            close()
            moveTo(8.46f, 11.88f)
            lineToRelative(1.41f, -1.41f)
            lineTo(12f, 12.59f)
            lineToRelative(2.12f, -2.12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(13.41f, 14f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(12f, 15.41f)
            lineToRelative(-2.12f, 2.12f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(10.59f, 14f)
            lineToRelative(-2.13f, -2.12f)
            close()
            moveTo(15.5f, 4f)
            lineToRelative(-1f, -1f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            lineTo(5f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            lineTo(19f, 4f)
            close()
        }
    }.also { _DeleteForever = it }

private var _DeleteSweep: ImageVector? = null
val Icons.Filled.DeleteSweep: ImageVector
    get() = _DeleteSweep ?: buildMaterialIcon(
        name = "Filled.DeleteSweep",
    ) {
        iconPath() {
            moveTo(15f, 16f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(15f, 8f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-7f)
            close()
            moveTo(15f, 12f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-6f)
            close()
            moveTo(3f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(6f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(13f, 8f)
            lineTo(3f, 8f)
            verticalLineToRelative(10f)
            close()
            moveTo(14f, 5f)
            horizontalLineToRelative(-3f)
            lineToRelative(-1f, -1f)
            lineTo(6f, 4f)
            lineTo(5f, 5f)
            lineTo(2f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            close()
        }
    }.also { _DeleteSweep = it }

private var _Description: ImageVector? = null
val Icons.Filled.Description: ImageVector
    get() = _Description ?: buildMaterialIcon(
        name = "Filled.Description",
    ) {
        iconPath() {
            moveTo(14f, 2f)
            lineTo(6f, 2f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(4f, 20f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
            lineTo(18f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 8f)
            lineToRelative(-6f, -6f)
            close()
            moveTo(16f, 18f)
            lineTo(8f, 18f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            close()
            moveTo(16f, 14f)
            lineTo(8f, 14f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 9f)
            lineTo(13f, 3.5f)
            lineTo(18.5f, 9f)
            lineTo(13f, 9f)
            close()
        }
    }.also { _Description = it }

private var _Devices: ImageVector? = null
val Icons.Filled.Devices: ImageVector
    get() = _Devices ?: buildMaterialIcon(
        name = "Filled.Devices",
    ) {
        iconPath() {
            moveTo(4f, 6f)
            horizontalLineToRelative(18f)
            lineTo(22f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(11f)
            lineTo(0f, 17f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-3f)
            lineTo(4f, 17f)
            lineTo(4f, 6f)
            close()
            moveTo(23f, 8f)
            horizontalLineToRelative(-6f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(24f, 9f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
            moveTo(22f, 17f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(7f)
            close()
        }
    }.also { _Devices = it }

private var _Diamond: ImageVector? = null
val Icons.Filled.Diamond: ImageVector
    get() = _Diamond ?: buildMaterialIcon(
        name = "Filled.Diamond",
    ) {
        iconPath() {
            moveTo(12.16f, 3f)
            lineToRelative(-0.32f, 0f)
            lineToRelative(-2.63f, 5.25f)
            lineToRelative(5.58f, 0f)
            close()
        }
        iconPath() {
            moveTo(16.46f, 8.25f)
            lineToRelative(5.16f, 0f)
            lineToRelative(-2.62f, -5.25f)
            lineToRelative(-5.16f, 0f)
            close()
        }
        iconPath() {
            moveTo(21.38f, 9.75f)
            lineToRelative(-8.63f, 0f)
            lineToRelative(0f, 10.35f)
            close()
        }
        iconPath() {
            moveTo(11.25f, 20.1f)
            lineToRelative(0f, -10.35f)
            lineToRelative(-8.63f, 0f)
            close()
        }
        iconPath() {
            moveTo(7.54f, 8.25f)
            lineToRelative(2.62f, -5.25f)
            lineToRelative(-5.16f, 0f)
            lineToRelative(-2.62f, 5.25f)
            close()
        }
    }.also { _Diamond = it }

private var _DisplaySettings: ImageVector? = null
val Icons.Filled.DisplaySettings: ImageVector
    get() = _DisplaySettings ?: buildMaterialIcon(
        name = "Filled.DisplaySettings",
    ) {
        iconPath() {
            moveTo(20f, 3f)
            horizontalLineTo(4f)
            curveTo(2.89f, 3f, 2f, 3.89f, 2f, 5f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveTo(22f, 3.89f, 21.1f, 3f, 20f, 3f)
            close()
            moveTo(20f, 17f)
            horizontalLineTo(4f)
            verticalLineTo(5f)
            horizontalLineToRelative(16f)
            verticalLineTo(17f)
            close()
        }
        iconPath() {
            moveTo(6f, 8.25f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(-8f)
            close()
        }
        iconPath() {
            moveTo(16.5f, 9.75f)
            lineToRelative(1.5f, 0f)
            lineToRelative(0f, -1.5f)
            lineToRelative(-1.5f, 0f)
            lineToRelative(0f, -1.25f)
            lineToRelative(-1.5f, 0f)
            lineToRelative(0f, 4f)
            lineToRelative(1.5f, 0f)
            close()
        }
        iconPath() {
            moveTo(10f, 12.25f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(-8f)
            close()
        }
        iconPath() {
            moveTo(7.5f, 15f)
            lineToRelative(1.5f, 0f)
            lineToRelative(0f, -4f)
            lineToRelative(-1.5f, 0f)
            lineToRelative(0f, 1.25f)
            lineToRelative(-1.5f, 0f)
            lineToRelative(0f, 1.5f)
            lineToRelative(1.5f, 0f)
            close()
        }
    }.also { _DisplaySettings = it }

private var _Done: ImageVector? = null
val Icons.Filled.Done: ImageVector
    get() = _Done ?: buildMaterialIcon(
        name = "Filled.Done",
    ) {
        iconPath() {
            moveTo(9f, 16.2f)
            lineTo(4.8f, 12f)
            lineToRelative(-1.4f, 1.4f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineToRelative(-1.4f, -1.4f)
            lineTo(9f, 16.2f)
            close()
        }
    }.also { _Done = it }

private var _DoneAll: ImageVector? = null
val Icons.Filled.DoneAll: ImageVector
    get() = _DoneAll ?: buildMaterialIcon(
        name = "Filled.DoneAll",
    ) {
        iconPath() {
            moveTo(18f, 7f)
            lineToRelative(-1.41f, -1.41f)
            lineToRelative(-6.34f, 6.34f)
            lineToRelative(1.41f, 1.41f)
            lineTo(18f, 7f)
            close()
            moveTo(22.24f, 5.59f)
            lineTo(11.66f, 16.17f)
            lineTo(7.48f, 12f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(11.66f, 19f)
            lineToRelative(12f, -12f)
            lineToRelative(-1.42f, -1.41f)
            close()
            moveTo(0.41f, 13.41f)
            lineTo(6f, 19f)
            lineToRelative(1.41f, -1.41f)
            lineTo(1.83f, 12f)
            lineTo(0.41f, 13.41f)
            close()
        }
    }.also { _DoneAll = it }

private var _DoneOutline: ImageVector? = null
val Icons.Filled.DoneOutline: ImageVector
    get() = _DoneOutline ?: buildMaterialIcon(
        name = "Filled.DoneOutline",
    ) {
        iconPath() {
            moveTo(19.77f, 5.03f)
            lineToRelative(1.4f, 1.4f)
            lineTo(8.43f, 19.17f)
            lineToRelative(-5.6f, -5.6f)
            lineToRelative(1.4f, -1.4f)
            lineToRelative(4.2f, 4.2f)
            lineTo(19.77f, 5.03f)
            moveToRelative(0f, -2.83f)
            lineTo(8.43f, 13.54f)
            lineToRelative(-4.2f, -4.2f)
            lineTo(0f, 13.57f)
            lineTo(8.43f, 22f)
            lineTo(24f, 6.43f)
            lineTo(19.77f, 2.2f)
            close()
        }
    }.also { _DoneOutline = it }

private var _Download: ImageVector? = null
val Icons.Filled.Download: ImageVector
    get() = _Download ?: buildMaterialIcon(
        name = "Filled.Download",
    ) {
        iconPath() {
            moveTo(5f, 20f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineTo(20f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3f)
            horizontalLineTo(9f)
            verticalLineToRelative(6f)
            horizontalLineTo(5f)
            lineToRelative(7f, 7f)
            lineTo(19f, 9f)
            close()
        }
    }.also { _Download = it }

private var _DownloadDone: ImageVector? = null
val Icons.Filled.DownloadDone: ImageVector
    get() = _DownloadDone ?: buildMaterialIcon(
        name = "Filled.DownloadDone",
    ) {
        iconPath() {
            moveTo(20.13f, 5.41f)
            lineToRelative(-1.41f, -1.41f)
            lineToRelative(-9.19f, 9.19f)
            lineToRelative(-4.25f, -4.24f)
            lineToRelative(-1.41f, 1.41f)
            lineToRelative(5.66f, 5.66f)
            close()
        }
        iconPath() {
            moveTo(5f, 18f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-14f)
            close()
        }
    }.also { _DownloadDone = it }

private var _DragHandle: ImageVector? = null
val Icons.Filled.DragHandle: ImageVector
    get() = _DragHandle ?: buildMaterialIcon(
        name = "Filled.DragHandle",
    ) {
        iconPath() {
            moveTo(20f, 9f)
            horizontalLineTo(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineTo(9f)
            close()
            moveTo(4f, 15f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineTo(15f)
            close()
        }
    }.also { _DragHandle = it }

private var _Edit: ImageVector? = null
val Icons.Filled.Edit: ImageVector
    get() = _Edit ?: buildMaterialIcon(
        name = "Filled.Edit",
    ) {
        iconPath() {
            moveTo(3f, 17.25f)
            verticalLineTo(21f)
            horizontalLineToRelative(3.75f)
            lineTo(17.81f, 9.94f)
            lineToRelative(-3.75f, -3.75f)
            lineTo(3f, 17.25f)
            close()
            moveTo(20.71f, 7.04f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-2.34f, -2.34f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineToRelative(-1.83f, 1.83f)
            lineToRelative(3.75f, 3.75f)
            lineToRelative(1.83f, -1.83f)
            close()
        }
    }.also { _Edit = it }

private var _Email: ImageVector? = null
val Icons.Filled.Email: ImageVector
    get() = _Email ?: buildMaterialIcon(
        name = "Filled.Email",
    ) {
        iconPath() {
            moveTo(20f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 8f)
            lineToRelative(-8f, 5f)
            lineToRelative(-8f, -5f)
            lineTo(4f, 6f)
            lineToRelative(8f, 5f)
            lineToRelative(8f, -5f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Email = it }

private var _EmojiEvents: ImageVector? = null
val Icons.Filled.EmojiEvents: ImageVector
    get() = _EmojiEvents ?: buildMaterialIcon(
        name = "Filled.EmojiEvents",
    ) {
        iconPath() {
            moveTo(19f, 5f)
            horizontalLineToRelative(-2f)
            verticalLineTo(3f)
            horizontalLineTo(7f)
            verticalLineToRelative(2f)
            horizontalLineTo(5f)
            curveTo(3.9f, 5f, 3f, 5.9f, 3f, 7f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
            curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
            verticalLineTo(19f)
            horizontalLineTo(7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-3.1f)
            curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
            curveTo(19.08f, 12.63f, 21f, 10.55f, 21f, 8f)
            verticalLineTo(7f)
            curveTo(21f, 5.9f, 20.1f, 5f, 19f, 5f)
            close()
            moveTo(5f, 8f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3.82f)
            curveTo(5.84f, 10.4f, 5f, 9.3f, 5f, 8f)
            close()
            moveTo(19f, 8f)
            curveToRelative(0f, 1.3f, -0.84f, 2.4f, -2f, 2.82f)
            verticalLineTo(7f)
            horizontalLineToRelative(2f)
            verticalLineTo(8f)
            close()
        }
    }.also { _EmojiEvents = it }

private var _Error: ImageVector? = null
val Icons.Filled.Error: ImageVector
    get() = _Error ?: buildMaterialIcon(
        name = "Filled.Error",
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
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _Error = it }

private var _ErrorOutline: ImageVector? = null
val Icons.Filled.ErrorOutline: ImageVector
    get() = _ErrorOutline ?: buildMaterialIcon(
        name = "Filled.ErrorOutline",
    ) {
        iconPath() {
            moveTo(11f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
    }.also { _ErrorOutline = it }

private var _ExpandLess: ImageVector? = null
val Icons.Filled.ExpandLess: ImageVector
    get() = _ExpandLess ?: buildMaterialIcon(
        name = "Filled.ExpandLess",
    ) {
        iconPath() {
            moveTo(12f, 8f)
            lineToRelative(-6f, 6f)
            lineToRelative(1.41f, 1.41f)
            lineTo(12f, 10.83f)
            lineToRelative(4.59f, 4.58f)
            lineTo(18f, 14f)
            close()
        }
    }.also { _ExpandLess = it }

private var _ExpandMore: ImageVector? = null
val Icons.Filled.ExpandMore: ImageVector
    get() = _ExpandMore ?: buildMaterialIcon(
        name = "Filled.ExpandMore",
    ) {
        iconPath() {
            moveTo(16.59f, 8.59f)
            lineTo(12f, 13.17f)
            lineTo(7.41f, 8.59f)
            lineTo(6f, 10f)
            lineToRelative(6f, 6f)
            lineToRelative(6f, -6f)
            close()
        }
    }.also { _ExpandMore = it }

private var _Explore: ImageVector? = null
val Icons.Filled.Explore: ImageVector
    get() = _Explore ?: buildMaterialIcon(
        name = "Filled.Explore",
    ) {
        iconPath() {
            moveTo(12f, 10.9f)
            curveToRelative(-0.61f, 0f, -1.1f, 0.49f, -1.1f, 1.1f)
            reflectiveCurveToRelative(0.49f, 1.1f, 1.1f, 1.1f)
            curveToRelative(0.61f, 0f, 1.1f, -0.49f, 1.1f, -1.1f)
            reflectiveCurveToRelative(-0.49f, -1.1f, -1.1f, -1.1f)
            close()
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(14.19f, 14.19f)
            lineTo(6f, 18f)
            lineToRelative(3.81f, -8.19f)
            lineTo(18f, 6f)
            lineToRelative(-3.81f, 8.19f)
            close()
        }
    }.also { _Explore = it }

private var _Extension: ImageVector? = null
val Icons.Filled.Extension: ImageVector
    get() = _Extension ?: buildMaterialIcon(
        name = "Filled.Extension",
    ) {
        iconPath() {
            moveTo(20.5f, 11f)
            horizontalLineTo(19f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3.5f)
            curveTo(13f, 2.12f, 11.88f, 1f, 10.5f, 1f)
            reflectiveCurveTo(8f, 2.12f, 8f, 3.5f)
            verticalLineTo(5f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            verticalLineToRelative(3.8f)
            horizontalLineTo(3.5f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f)
            reflectiveCurveToRelative(-1.21f, 2.7f, -2.7f, 2.7f)
            horizontalLineTo(2f)
            verticalLineTo(20f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(3.8f)
            verticalLineToRelative(-1.5f)
            curveToRelative(0f, -1.49f, 1.21f, -2.7f, 2.7f, -2.7f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f)
            verticalLineTo(22f)
            horizontalLineTo(17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(1.5f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            reflectiveCurveTo(21.88f, 11f, 20.5f, 11f)
            close()
        }
    }.also { _Extension = it }

private var _FastForward: ImageVector? = null
val Icons.Filled.FastForward: ImageVector
    get() = _FastForward ?: buildMaterialIcon(
        name = "Filled.FastForward",
    ) {
        iconPath() {
            moveTo(4f, 18f)
            lineToRelative(8.5f, -6f)
            lineTo(4f, 6f)
            verticalLineToRelative(12f)
            close()
            moveTo(13f, 6f)
            verticalLineToRelative(12f)
            lineToRelative(8.5f, -6f)
            lineTo(13f, 6f)
            close()
        }
    }.also { _FastForward = it }

private var _FastRewind: ImageVector? = null
val Icons.Filled.FastRewind: ImageVector
    get() = _FastRewind ?: buildMaterialIcon(
        name = "Filled.FastRewind",
    ) {
        iconPath() {
            moveTo(11f, 18f)
            lineTo(11f, 6f)
            lineToRelative(-8.5f, 6f)
            lineToRelative(8.5f, 6f)
            close()
            moveTo(11.5f, 12f)
            lineToRelative(8.5f, 6f)
            lineTo(20f, 6f)
            lineToRelative(-8.5f, 6f)
            close()
        }
    }.also { _FastRewind = it }

private var _Favorite: ImageVector? = null
val Icons.Filled.Favorite: ImageVector
    get() = _Favorite ?: buildMaterialIcon(
        name = "Filled.Favorite",
    ) {
        iconPath() {
            moveTo(12f, 21.35f)
            lineToRelative(-1.45f, -1.32f)
            curveTo(5.4f, 15.36f, 2f, 12.28f, 2f, 8.5f)
            curveTo(2f, 5.42f, 4.42f, 3f, 7.5f, 3f)
            curveToRelative(1.74f, 0f, 3.41f, 0.81f, 4.5f, 2.09f)
            curveTo(13.09f, 3.81f, 14.76f, 3f, 16.5f, 3f)
            curveTo(19.58f, 3f, 22f, 5.42f, 22f, 8.5f)
            curveToRelative(0f, 3.78f, -3.4f, 6.86f, -8.55f, 11.54f)
            lineTo(12f, 21.35f)
            close()
        }
    }.also { _Favorite = it }

private var _FavoriteBorder: ImageVector? = null
val Icons.Filled.FavoriteBorder: ImageVector
    get() = _FavoriteBorder ?: buildMaterialIcon(
        name = "Filled.FavoriteBorder",
    ) {
        iconPath() {
            moveTo(16.5f, 3f)
            curveToRelative(-1.74f, 0f, -3.41f, 0.81f, -4.5f, 2.09f)
            curveTo(10.91f, 3.81f, 9.24f, 3f, 7.5f, 3f)
            curveTo(4.42f, 3f, 2f, 5.42f, 2f, 8.5f)
            curveToRelative(0f, 3.78f, 3.4f, 6.86f, 8.55f, 11.54f)
            lineTo(12f, 21.35f)
            lineToRelative(1.45f, -1.32f)
            curveTo(18.6f, 15.36f, 22f, 12.28f, 22f, 8.5f)
            curveTo(22f, 5.42f, 19.58f, 3f, 16.5f, 3f)
            close()
            moveTo(12.1f, 18.55f)
            lineToRelative(-0.1f, 0.1f)
            lineToRelative(-0.1f, -0.1f)
            curveTo(7.14f, 14.24f, 4f, 11.39f, 4f, 8.5f)
            curveTo(4f, 6.5f, 5.5f, 5f, 7.5f, 5f)
            curveToRelative(1.54f, 0f, 3.04f, 0.99f, 3.57f, 2.36f)
            horizontalLineToRelative(1.87f)
            curveTo(13.46f, 5.99f, 14.96f, 5f, 16.5f, 5f)
            curveToRelative(2f, 0f, 3.5f, 1.5f, 3.5f, 3.5f)
            curveToRelative(0f, 2.89f, -3.14f, 5.74f, -7.9f, 10.05f)
            close()
        }
    }.also { _FavoriteBorder = it }

private var _Female: ImageVector? = null
val Icons.Filled.Female: ImageVector
    get() = _Female ?: buildMaterialIcon(
        name = "Filled.Female",
    ) {
        iconPath() {
            moveTo(17.5f, 9.5f)
            curveTo(17.5f, 6.46f, 15.04f, 4f, 12f, 4f)
            reflectiveCurveTo(6.5f, 6.46f, 6.5f, 9.5f)
            curveToRelative(0f, 2.7f, 1.94f, 4.93f, 4.5f, 5.4f)
            verticalLineTo(17f)
            horizontalLineTo(9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2.1f)
            curveTo(15.56f, 14.43f, 17.5f, 12.2f, 17.5f, 9.5f)
            close()
            moveTo(8.5f, 9.5f)
            curveTo(8.5f, 7.57f, 10.07f, 6f, 12f, 6f)
            reflectiveCurveToRelative(3.5f, 1.57f, 3.5f, 3.5f)
            reflectiveCurveTo(13.93f, 13f, 12f, 13f)
            reflectiveCurveTo(8.5f, 11.43f, 8.5f, 9.5f)
            close()
        }
    }.also { _Female = it }

private var _FileDownload: ImageVector? = null
val Icons.Filled.FileDownload: ImageVector
    get() = _FileDownload ?: buildMaterialIcon(
        name = "Filled.FileDownload",
    ) {
        iconPath() {
            moveTo(19f, 9f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3f)
            horizontalLineTo(9f)
            verticalLineToRelative(6f)
            horizontalLineTo(5f)
            lineToRelative(7f, 7f)
            lineToRelative(7f, -7f)
            close()
            moveTo(5f, 18f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            close()
        }
    }.also { _FileDownload = it }

private var _FileUpload: ImageVector? = null
val Icons.Filled.FileUpload: ImageVector
    get() = _FileUpload ?: buildMaterialIcon(
        name = "Filled.FileUpload",
    ) {
        iconPath() {
            moveTo(9f, 16f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            lineToRelative(-7f, -7f)
            lineToRelative(-7f, 7f)
            horizontalLineToRelative(4f)
            close()
            moveTo(5f, 18f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(2f)
            lineTo(5f, 20f)
            close()
        }
    }.also { _FileUpload = it }

private var _FilterAlt: ImageVector? = null
val Icons.Filled.FilterAlt: ImageVector
    get() = _FilterAlt ?: buildMaterialIcon(
        name = "Filled.FilterAlt",
    ) {
        iconPath() {
            moveTo(4.25f, 5.61f)
            curveTo(6.27f, 8.2f, 10f, 13f, 10f, 13f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, 0f, 3.72f, -4.8f, 5.74f, -7.39f)
            curveTo(20.25f, 4.95f, 19.78f, 4f, 18.95f, 4f)
            horizontalLineTo(5.04f)
            curveTo(4.21f, 4f, 3.74f, 4.95f, 4.25f, 5.61f)
            close()
        }
    }.also { _FilterAlt = it }

private var _FilterList: ImageVector? = null
val Icons.Filled.FilterList: ImageVector
    get() = _FilterList ?: buildMaterialIcon(
        name = "Filled.FilterList",
    ) {
        iconPath() {
            moveTo(10f, 18f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 6f)
            lineTo(3f, 6f)
            close()
            moveTo(6f, 13f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(6f, 11f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _FilterList = it }

private var _FilterListOff: ImageVector? = null
val Icons.Filled.FilterListOff: ImageVector
    get() = _FilterListOff ?: buildMaterialIcon(
        name = "Filled.FilterListOff",
    ) {
        iconPath() {
            moveTo(10.83f, 8f)
            horizontalLineTo(21f)
            verticalLineTo(6f)
            horizontalLineTo(8.83f)
            lineTo(10.83f, 8f)
            close()
            moveTo(15.83f, 13f)
            horizontalLineTo(18f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-4.17f)
            lineTo(15.83f, 13f)
            close()
            moveTo(14f, 16.83f)
            verticalLineTo(18f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(3.17f)
            lineToRelative(-3f, -3f)
            horizontalLineTo(6f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2.17f)
            lineToRelative(-3f, -3f)
            horizontalLineTo(3f)
            verticalLineTo(6f)
            horizontalLineToRelative(0.17f)
            lineTo(1.39f, 4.22f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(18.38f, 18.38f)
            lineToRelative(-1.41f, 1.41f)
            lineTo(14f, 16.83f)
            close()
        }
    }.also { _FilterListOff = it }

private var _Fingerprint: ImageVector? = null
val Icons.Filled.Fingerprint: ImageVector
    get() = _Fingerprint ?: buildMaterialIcon(
        name = "Filled.Fingerprint",
    ) {
        iconPath() {
            moveTo(17.81f, 4.47f)
            curveToRelative(-0.08f, 0f, -0.16f, -0.02f, -0.23f, -0.06f)
            curveTo(15.66f, 3.42f, 14f, 3f, 12.01f, 3f)
            curveToRelative(-1.98f, 0f, -3.86f, 0.47f, -5.57f, 1.41f)
            curveToRelative(-0.24f, 0.13f, -0.54f, 0.04f, -0.68f, -0.2f)
            curveToRelative(-0.13f, -0.24f, -0.04f, -0.55f, 0.2f, -0.68f)
            curveTo(7.82f, 2.52f, 9.86f, 2f, 12.01f, 2f)
            curveToRelative(2.13f, 0f, 3.99f, 0.47f, 6.03f, 1.52f)
            curveToRelative(0.25f, 0.13f, 0.34f, 0.43f, 0.21f, 0.67f)
            curveToRelative(-0.09f, 0.18f, -0.26f, 0.28f, -0.44f, 0.28f)
            close()
            moveTo(3.5f, 9.72f)
            curveToRelative(-0.1f, 0f, -0.2f, -0.03f, -0.29f, -0.09f)
            curveToRelative(-0.23f, -0.16f, -0.28f, -0.47f, -0.12f, -0.7f)
            curveToRelative(0.99f, -1.4f, 2.25f, -2.5f, 3.75f, -3.27f)
            curveTo(9.98f, 4.04f, 14f, 4.03f, 17.15f, 5.65f)
            curveToRelative(1.5f, 0.77f, 2.76f, 1.86f, 3.75f, 3.25f)
            curveToRelative(0.16f, 0.22f, 0.11f, 0.54f, -0.12f, 0.7f)
            curveToRelative(-0.23f, 0.16f, -0.54f, 0.11f, -0.7f, -0.12f)
            curveToRelative(-0.9f, -1.26f, -2.04f, -2.25f, -3.39f, -2.94f)
            curveToRelative(-2.87f, -1.47f, -6.54f, -1.47f, -9.4f, 0.01f)
            curveToRelative(-1.36f, 0.7f, -2.5f, 1.7f, -3.4f, 2.96f)
            curveToRelative(-0.08f, 0.14f, -0.23f, 0.21f, -0.39f, 0.21f)
            close()
            moveTo(9.75f, 21.79f)
            curveToRelative(-0.13f, 0f, -0.26f, -0.05f, -0.35f, -0.15f)
            curveToRelative(-0.87f, -0.87f, -1.34f, -1.43f, -2.01f, -2.64f)
            curveToRelative(-0.69f, -1.23f, -1.05f, -2.73f, -1.05f, -4.34f)
            curveToRelative(0f, -2.97f, 2.54f, -5.39f, 5.66f, -5.39f)
            reflectiveCurveToRelative(5.66f, 2.42f, 5.66f, 5.39f)
            curveToRelative(0f, 0.28f, -0.22f, 0.5f, -0.5f, 0.5f)
            reflectiveCurveToRelative(-0.5f, -0.22f, -0.5f, -0.5f)
            curveToRelative(0f, -2.42f, -2.09f, -4.39f, -4.66f, -4.39f)
            curveToRelative(-2.57f, 0f, -4.66f, 1.97f, -4.66f, 4.39f)
            curveToRelative(0f, 1.44f, 0.32f, 2.77f, 0.93f, 3.85f)
            curveToRelative(0.64f, 1.15f, 1.08f, 1.64f, 1.85f, 2.42f)
            curveToRelative(0.19f, 0.2f, 0.19f, 0.51f, 0f, 0.71f)
            curveToRelative(-0.11f, 0.1f, -0.24f, 0.15f, -0.37f, 0.15f)
            close()
            moveTo(16.92f, 19.94f)
            curveToRelative(-1.19f, 0f, -2.24f, -0.3f, -3.1f, -0.89f)
            curveToRelative(-1.49f, -1.01f, -2.38f, -2.65f, -2.38f, -4.39f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            reflectiveCurveToRelative(0.5f, 0.22f, 0.5f, 0.5f)
            curveToRelative(0f, 1.41f, 0.72f, 2.74f, 1.94f, 3.56f)
            curveToRelative(0.71f, 0.48f, 1.54f, 0.71f, 2.54f, 0.71f)
            curveToRelative(0.24f, 0f, 0.64f, -0.03f, 1.04f, -0.1f)
            curveToRelative(0.27f, -0.05f, 0.53f, 0.13f, 0.58f, 0.41f)
            curveToRelative(0.05f, 0.27f, -0.13f, 0.53f, -0.41f, 0.58f)
            curveToRelative(-0.57f, 0.11f, -1.07f, 0.12f, -1.21f, 0.12f)
            close()
            moveTo(14.91f, 22f)
            curveToRelative(-0.04f, 0f, -0.09f, -0.01f, -0.13f, -0.02f)
            curveToRelative(-1.59f, -0.44f, -2.63f, -1.03f, -3.72f, -2.1f)
            curveToRelative(-1.4f, -1.39f, -2.17f, -3.24f, -2.17f, -5.22f)
            curveToRelative(0f, -1.62f, 1.38f, -2.94f, 3.08f, -2.94f)
            curveToRelative(1.7f, 0f, 3.08f, 1.32f, 3.08f, 2.94f)
            curveToRelative(0f, 1.07f, 0.93f, 1.94f, 2.08f, 1.94f)
            reflectiveCurveToRelative(2.08f, -0.87f, 2.08f, -1.94f)
            curveToRelative(0f, -3.77f, -3.25f, -6.83f, -7.25f, -6.83f)
            curveToRelative(-2.84f, 0f, -5.44f, 1.58f, -6.61f, 4.03f)
            curveToRelative(-0.39f, 0.81f, -0.59f, 1.76f, -0.59f, 2.8f)
            curveToRelative(0f, 0.78f, 0.07f, 2.01f, 0.67f, 3.61f)
            curveToRelative(0.1f, 0.26f, -0.03f, 0.55f, -0.29f, 0.64f)
            curveToRelative(-0.26f, 0.1f, -0.55f, -0.04f, -0.64f, -0.29f)
            curveToRelative(-0.49f, -1.31f, -0.73f, -2.61f, -0.73f, -3.96f)
            curveToRelative(0f, -1.2f, 0.23f, -2.29f, 0.68f, -3.24f)
            curveToRelative(1.33f, -2.79f, 4.28f, -4.6f, 7.51f, -4.6f)
            curveToRelative(4.55f, 0f, 8.25f, 3.51f, 8.25f, 7.83f)
            curveToRelative(0f, 1.62f, -1.38f, 2.94f, -3.08f, 2.94f)
            reflectiveCurveToRelative(-3.08f, -1.32f, -3.08f, -2.94f)
            curveToRelative(0f, -1.07f, -0.93f, -1.94f, -2.08f, -1.94f)
            reflectiveCurveToRelative(-2.08f, 0.87f, -2.08f, 1.94f)
            curveToRelative(0f, 1.71f, 0.66f, 3.31f, 1.87f, 4.51f)
            curveToRelative(0.95f, 0.94f, 1.86f, 1.46f, 3.27f, 1.85f)
            curveToRelative(0.27f, 0.07f, 0.42f, 0.35f, 0.35f, 0.61f)
            curveToRelative(-0.05f, 0.23f, -0.26f, 0.38f, -0.47f, 0.38f)
            close()
        }
    }.also { _Fingerprint = it }

private var _FirstPage: ImageVector? = null
val Icons.Filled.FirstPage: ImageVector
    get() = _FirstPage ?: buildMaterialIcon(
        name = "Filled.FirstPage",
    ) {
        iconPath() {
            moveTo(18.41f, 16.59f)
            lineTo(13.82f, 12f)
            lineToRelative(4.59f, -4.59f)
            lineTo(17f, 6f)
            lineToRelative(-6f, 6f)
            lineToRelative(6f, 6f)
            close()
            moveTo(6f, 6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(12f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _FirstPage = it }

private var _Flag: ImageVector? = null
val Icons.Filled.Flag: ImageVector
    get() = _Flag ?: buildMaterialIcon(
        name = "Filled.Flag",
    ) {
        iconPath() {
            moveTo(14.4f, 6f)
            lineTo(14f, 4f)
            horizontalLineTo(5f)
            verticalLineToRelative(17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(5.6f)
            lineToRelative(0.4f, 2f)
            horizontalLineToRelative(7f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Flag = it }

private var _FlipToBack: ImageVector? = null
val Icons.Filled.FlipToBack: ImageVector
    get() = _FlipToBack ?: buildMaterialIcon(
        name = "Filled.FlipToBack",
    ) {
        iconPath() {
            moveTo(9f, 7f)
            lineTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(9f, 7f)
            close()
            moveTo(9f, 11f)
            lineTo(7f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(9f, 3f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            horizontalLineToRelative(2f)
            lineTo(9f, 3f)
            close()
            moveTo(13f, 15f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(19f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(13f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(13f, 3f)
            close()
            moveTo(9f, 17f)
            verticalLineToRelative(-2f)
            lineTo(7f, 15f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            close()
            moveTo(19f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(2f)
            lineTo(21f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(5f, 19f)
            lineTo(5f, 7f)
            close()
            moveTo(15f, 5f)
            horizontalLineToRelative(2f)
            lineTo(17f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _FlipToBack = it }

private var _Folder: ImageVector? = null
val Icons.Filled.Folder: ImageVector
    get() = _Folder ?: buildMaterialIcon(
        name = "Filled.Folder",
    ) {
        iconPath() {
            moveTo(10f, 4f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            close()
        }
    }.also { _Folder = it }

private var _FolderDelete: ImageVector? = null
val Icons.Filled.FolderDelete: ImageVector
    get() = _FolderDelete ?: buildMaterialIcon(
        name = "Filled.FolderDelete",
    ) {
        iconPath() {
            moveTo(22f, 8f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            lineTo(2.01f, 6f)
            curveTo(2.01f, 4.9f, 2.9f, 4f, 4f, 4f)
            horizontalLineToRelative(6f)
            lineToRelative(2f, 2f)
            horizontalLineToRelative(8f)
            curveTo(21.1f, 6f, 22f, 6.9f, 22f, 8f)
            close()
            moveTo(16.5f, 10f)
            verticalLineTo(9f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(1f)
            horizontalLineTo(12f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 0.83f, 0.67f, 1.5f, 1.5f, 1.5f)
            horizontalLineToRelative(2f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(1f)
            verticalLineTo(10f)
            horizontalLineTo(16.5f)
            close()
            moveTo(16.5f, 15.5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(2f)
            verticalLineTo(15.5f)
            close()
        }
    }.also { _FolderDelete = it }

private var _FolderOpen: ImageVector? = null
val Icons.Filled.FolderOpen: ImageVector
    get() = _FolderOpen ?: buildMaterialIcon(
        name = "Filled.FolderOpen",
    ) {
        iconPath() {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 8f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(20f, 18f)
            lineTo(4f, 18f)
            lineTo(4f, 8f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(10f)
            close()
        }
    }.also { _FolderOpen = it }

private var _FontDownload: ImageVector? = null
val Icons.Filled.FontDownload: ImageVector
    get() = _FontDownload ?: buildMaterialIcon(
        name = "Filled.FontDownload",
    ) {
        iconPath() {
            moveTo(9.93f, 13.5f)
            horizontalLineToRelative(4.14f)
            lineTo(12f, 7.98f)
            close()
            moveTo(20f, 2f)
            lineTo(4f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(22f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(15.95f, 18.5f)
            lineToRelative(-1.14f, -3f)
            lineTo(9.17f, 15.5f)
            lineToRelative(-1.12f, 3f)
            lineTo(5.96f, 18.5f)
            lineToRelative(5.11f, -13f)
            horizontalLineToRelative(1.86f)
            lineToRelative(5.11f, 13f)
            horizontalLineToRelative(-2.09f)
            close()
        }
    }.also { _FontDownload = it }

private var _FormatAlignCenter: ImageVector? = null
val Icons.Filled.FormatAlignCenter: ImageVector
    get() = _FormatAlignCenter ?: buildMaterialIcon(
        name = "Filled.FormatAlignCenter",
    ) {
        iconPath() {
            moveTo(7f, 15f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-2f)
            lineTo(7f, 15f)
            close()
            moveTo(3f, 21f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 7f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            lineTo(17f, 7f)
            lineTo(7f, 7f)
            close()
            moveTo(3f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 3f)
            lineTo(3f, 3f)
            close()
        }
    }.also { _FormatAlignCenter = it }

private var _FormatAlignJustify: ImageVector? = null
val Icons.Filled.FormatAlignJustify: ImageVector
    get() = _FormatAlignJustify ?: buildMaterialIcon(
        name = "Filled.FormatAlignJustify",
    ) {
        iconPath() {
            moveTo(3f, 21f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 9f)
            horizontalLineToRelative(18f)
            lineTo(21f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(18f)
            lineTo(21f, 3f)
            lineTo(3f, 3f)
            close()
        }
    }.also { _FormatAlignJustify = it }

private var _FormatAlignLeft: ImageVector? = null
val Icons.Filled.FormatAlignLeft: ImageVector
    get() = _FormatAlignLeft ?: buildMaterialIcon(
        name = "Filled.FormatAlignLeft",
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
val Icons.Filled.FormatAlignRight: ImageVector
    get() = _FormatAlignRight ?: buildMaterialIcon(
        name = "Filled.FormatAlignRight",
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

private var _FormatListBulleted: ImageVector? = null
val Icons.Filled.FormatListBulleted: ImageVector
    get() = _FormatListBulleted ?: buildMaterialIcon(
        name = "Filled.FormatListBulleted",
    ) {
        iconPath() {
            moveTo(4f, 10.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.67f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.67f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(4f, 4.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.67f, -1.5f, 1.5f)
            reflectiveCurveTo(3.17f, 7.5f, 4f, 7.5f)
            reflectiveCurveTo(5.5f, 6.83f, 5.5f, 6f)
            reflectiveCurveTo(4.83f, 4.5f, 4f, 4.5f)
            close()
            moveTo(4f, 16.5f)
            curveToRelative(-0.83f, 0f, -1.5f, 0.68f, -1.5f, 1.5f)
            reflectiveCurveToRelative(0.68f, 1.5f, 1.5f, 1.5f)
            reflectiveCurveToRelative(1.5f, -0.68f, 1.5f, -1.5f)
            reflectiveCurveToRelative(-0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(7f, 19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 17f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 13f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(7f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            lineTo(21f, 5f)
            lineTo(7f, 5f)
            close()
        }
    }.also { _FormatListBulleted = it }

private var _FormatQuote: ImageVector? = null
val Icons.Filled.FormatQuote: ImageVector
    get() = _FormatQuote ?: buildMaterialIcon(
        name = "Filled.FormatQuote",
    ) {
        iconPath() {
            moveTo(6f, 17f)
            horizontalLineToRelative(3f)
            lineToRelative(2f, -4f)
            lineTo(11f, 7f)
            lineTo(5f, 7f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(3f)
            close()
            moveTo(14f, 17f)
            horizontalLineToRelative(3f)
            lineToRelative(2f, -4f)
            lineTo(19f, 7f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(3f)
            close()
        }
    }.also { _FormatQuote = it }

private var _FormatSize: ImageVector? = null
val Icons.Filled.FormatSize: ImageVector
    get() = _FormatSize ?: buildMaterialIcon(
        name = "Filled.FormatSize",
    ) {
        iconPath() {
            moveTo(9f, 4f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(3f)
            lineTo(17f, 7f)
            horizontalLineToRelative(5f)
            lineTo(22f, 4f)
            lineTo(9f, 4f)
            close()
            moveTo(3f, 12f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(3f)
            lineTo(12f, 9f)
            lineTo(3f, 9f)
            verticalLineToRelative(3f)
            close()
        }
    }.also { _FormatSize = it }

private var _Forum: ImageVector? = null
val Icons.Filled.Forum: ImageVector
    get() = _Forum ?: buildMaterialIcon(
        name = "Filled.Forum",
    ) {
        iconPath() {
            moveTo(21f, 6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(9f)
            lineTo(6f, 15f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(11f)
            lineToRelative(4f, 4f)
            lineTo(22f, 7f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
            moveTo(17f, 12f)
            lineTo(17f, 3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(3f, 2f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(14f)
            lineToRelative(4f, -4f)
            horizontalLineToRelative(10f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            close()
        }
    }.also { _Forum = it }

private var _Fullscreen: ImageVector? = null
val Icons.Filled.Fullscreen: ImageVector
    get() = _Fullscreen ?: buildMaterialIcon(
        name = "Filled.Fullscreen",
    ) {
        iconPath() {
            moveTo(7f, 14f)
            lineTo(5f, 14f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-2f)
            lineTo(7f, 17f)
            verticalLineToRelative(-3f)
            close()
            moveTo(5f, 10f)
            horizontalLineToRelative(2f)
            lineTo(7f, 7f)
            horizontalLineToRelative(3f)
            lineTo(10f, 5f)
            lineTo(5f, 5f)
            verticalLineToRelative(5f)
            close()
            moveTo(17f, 17f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            close()
            moveTo(14f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            lineTo(19f, 5f)
            horizontalLineToRelative(-5f)
            close()
        }
    }.also { _Fullscreen = it }

private var _FullscreenExit: ImageVector? = null
val Icons.Filled.FullscreenExit: ImageVector
    get() = _FullscreenExit ?: buildMaterialIcon(
        name = "Filled.FullscreenExit",
    ) {
        iconPath() {
            moveTo(5f, 16f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-5f)
            lineTo(5f, 14f)
            verticalLineToRelative(2f)
            close()
            moveTo(8f, 8f)
            lineTo(5f, 8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(5f)
            lineTo(10f, 5f)
            lineTo(8f, 5f)
            verticalLineToRelative(3f)
            close()
            moveTo(14f, 19f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-5f)
            verticalLineToRelative(5f)
            close()
            moveTo(16f, 8f)
            lineTo(16f, 5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(5f)
            lineTo(19f, 8f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _FullscreenExit = it }

private var _GetApp: ImageVector? = null
val Icons.Filled.GetApp: ImageVector
    get() = _GetApp ?: buildMaterialIcon(
        name = "Filled.GetApp",
    ) {
        iconPath() {
            moveTo(19f, 9f)
            horizontalLineToRelative(-4f)
            verticalLineTo(3f)
            horizontalLineTo(9f)
            verticalLineToRelative(6f)
            horizontalLineTo(5f)
            lineToRelative(7f, 7f)
            lineToRelative(7f, -7f)
            close()
            moveTo(5f, 18f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            close()
        }
    }.also { _GetApp = it }

private var _GraphicEq: ImageVector? = null
val Icons.Filled.GraphicEq: ImageVector
    get() = _GraphicEq ?: buildMaterialIcon(
        name = "Filled.GraphicEq",
    ) {
        iconPath() {
            moveTo(7f, 18f)
            horizontalLineToRelative(2f)
            lineTo(9f, 6f)
            lineTo(7f, 6f)
            verticalLineToRelative(12f)
            close()
            moveTo(11f, 22f)
            horizontalLineToRelative(2f)
            lineTo(13f, 2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(20f)
            close()
            moveTo(3f, 14f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            lineTo(3f, 10f)
            verticalLineToRelative(4f)
            close()
            moveTo(15f, 18f)
            horizontalLineToRelative(2f)
            lineTo(17f, 6f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(12f)
            close()
            moveTo(19f, 10f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _GraphicEq = it }

private var _GridView: ImageVector? = null
val Icons.Filled.GridView: ImageVector
    get() = _GridView ?: buildMaterialIcon(
        name = "Filled.GridView",
    ) {
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(3f, 3f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            lineTo(11f, 3f)
            lineTo(3f, 3f)
            close()
            moveTo(9f, 9f)
            lineTo(5f, 9f)
            lineTo(5f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(3f, 13f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-8f)
            lineTo(3f, 13f)
            close()
            moveTo(9f, 19f)
            lineTo(5f, 19f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(13f, 3f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            lineTo(21f, 3f)
            horizontalLineToRelative(-8f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(-4f)
            lineTo(15f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(13f, 13f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(-8f)
            close()
            moveTo(19f, 19f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _GridView = it }

private var _Group: ImageVector? = null
val Icons.Filled.Group: ImageVector
    get() = _Group ?: buildMaterialIcon(
        name = "Filled.Group",
    ) {
        iconPath() {
            moveTo(16f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(17.66f, 5f, 16f, 5f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(9.66f, 5f, 8f, 5f)
            curveTo(6.34f, 5f, 5f, 6.34f, 5f, 8f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 13f)
            curveToRelative(-2.33f, 0f, -7f, 1.17f, -7f, 3.5f)
            lineTo(1f, 19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
            moveTo(16f, 13f)
            curveToRelative(-0.29f, 0f, -0.62f, 0.02f, -0.97f, 0.05f)
            curveToRelative(1.16f, 0.84f, 1.97f, 1.97f, 1.97f, 3.45f)
            lineTo(17f, 19f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
        }
    }.also { _Group = it }

private var _Headphones: ImageVector? = null
val Icons.Filled.Headphones: ImageVector
    get() = _Headphones ?: buildMaterialIcon(
        name = "Filled.Headphones",
    ) {
        iconPath() {
            moveTo(12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            verticalLineToRelative(7f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-8f)
            horizontalLineTo(5f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-7f)
            curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
            close()
        }
    }.also { _Headphones = it }

private var _Healing: ImageVector? = null
val Icons.Filled.Healing: ImageVector
    get() = _Healing ?: buildMaterialIcon(
        name = "Filled.Healing",
    ) {
        iconPath() {
            moveTo(17.73f, 12.02f)
            lineToRelative(3.98f, -3.98f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-4.34f, -4.34f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineToRelative(-3.98f, 3.98f)
            lineTo(8f, 2.29f)
            curveTo(7.8f, 2.1f, 7.55f, 2f, 7.29f, 2f)
            curveToRelative(-0.25f, 0f, -0.51f, 0.1f, -0.7f, 0.29f)
            lineTo(2.25f, 6.63f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(3.98f, 3.98f)
            lineTo(2.25f, 16f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(4.34f, 4.34f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(3.98f, -3.98f)
            lineToRelative(3.98f, 3.98f)
            curveToRelative(0.2f, 0.2f, 0.45f, 0.29f, 0.71f, 0.29f)
            curveToRelative(0.26f, 0f, 0.51f, -0.1f, 0.71f, -0.29f)
            lineToRelative(4.34f, -4.34f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineToRelative(-3.99f, -3.98f)
            close()
            moveTo(12f, 9f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(7.29f, 10.96f)
            lineTo(3.66f, 7.34f)
            lineToRelative(3.63f, -3.63f)
            lineToRelative(3.62f, 3.62f)
            lineToRelative(-3.62f, 3.63f)
            close()
            moveTo(10f, 13f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(12f, 15f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(14f, 11f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(16.66f, 20.34f)
            lineToRelative(-3.63f, -3.62f)
            lineToRelative(3.63f, -3.63f)
            lineToRelative(3.62f, 3.62f)
            lineToRelative(-3.62f, 3.63f)
            close()
        }
    }.also { _Healing = it }

private var _HelpOutline: ImageVector? = null
val Icons.Filled.HelpOutline: ImageVector
    get() = _HelpOutline ?: buildMaterialIcon(
        name = "Filled.HelpOutline",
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

private var _Highlight: ImageVector? = null
val Icons.Filled.Highlight: ImageVector
    get() = _Highlight ?: buildMaterialIcon(
        name = "Filled.Highlight",
    ) {
        iconPath() {
            moveTo(6f, 14f)
            lineToRelative(3f, 3f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-5f)
            lineToRelative(3f, -3f)
            verticalLineTo(9f)
            horizontalLineTo(6f)
            verticalLineTo(14f)
            close()
            moveTo(11f, 2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            verticalLineTo(2f)
            close()
            moveTo(3.5f, 5.88f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.12f, 2.12f)
            lineTo(5.62f, 8f)
            lineTo(3.5f, 5.88f)
            close()
            moveTo(16.96f, 6.59f)
            lineToRelative(2.12f, -2.12f)
            lineToRelative(1.41f, 1.41f)
            lineTo(18.38f, 8f)
            lineTo(16.96f, 6.59f)
            close()
        }
    }.also { _Highlight = it }

private var _History: ImageVector? = null
val Icons.Filled.History: ImageVector
    get() = _History ?: buildMaterialIcon(
        name = "Filled.History",
    ) {
        iconPath() {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            lineTo(1f, 12f)
            lineToRelative(3.89f, 3.89f)
            lineToRelative(0.07f, 0.14f)
            lineTo(9f, 12f)
            lineTo(6f, 12f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveTo(12f, 8f)
            verticalLineToRelative(5f)
            lineToRelative(4.28f, 2.54f)
            lineToRelative(0.72f, -1.21f)
            lineToRelative(-3.5f, -2.08f)
            lineTo(13.5f, 8f)
            lineTo(12f, 8f)
            close()
        }
    }.also { _History = it }

private var _Home: ImageVector? = null
val Icons.Filled.Home: ImageVector
    get() = _Home ?: buildMaterialIcon(
        name = "Filled.Home",
    ) {
        iconPath() {
            moveTo(10f, 20f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-8f)
            horizontalLineToRelative(3f)
            lineTo(12f, 3f)
            lineTo(2f, 12f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(8f)
            close()
        }
    }.also { _Home = it }

private var _HorizontalRule: ImageVector? = null
val Icons.Filled.HorizontalRule: ImageVector
    get() = _HorizontalRule ?: buildMaterialIcon(
        name = "Filled.HorizontalRule",
    ) {
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(4f, 11f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-16f)
            close()
        }
    }.also { _HorizontalRule = it }

private var _HourglassEmpty: ImageVector? = null
val Icons.Filled.HourglassEmpty: ImageVector
    get() = _HourglassEmpty ?: buildMaterialIcon(
        name = "Filled.HourglassEmpty",
    ) {
        iconPath() {
            moveTo(6f, 2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(0.01f)
            lineTo(6f, 8.01f)
            lineTo(10f, 12f)
            lineToRelative(-4f, 4f)
            lineToRelative(0.01f, 0.01f)
            lineTo(6f, 16.01f)
            lineTo(6f, 22f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-5.99f)
            horizontalLineToRelative(-0.01f)
            lineTo(18f, 16f)
            lineToRelative(-4f, -4f)
            lineToRelative(4f, -3.99f)
            lineToRelative(-0.01f, -0.01f)
            lineTo(18f, 8f)
            lineTo(18f, 2f)
            lineTo(6f, 2f)
            close()
            moveTo(16f, 16.5f)
            lineTo(16f, 20f)
            lineTo(8f, 20f)
            verticalLineToRelative(-3.5f)
            lineToRelative(4f, -4f)
            lineToRelative(4f, 4f)
            close()
            moveTo(12f, 11.5f)
            lineToRelative(-4f, -4f)
            lineTo(8f, 4f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(3.5f)
            lineToRelative(-4f, 4f)
            close()
        }
    }.also { _HourglassEmpty = it }

private var _HowToVote: ImageVector? = null
val Icons.Filled.HowToVote: ImageVector
    get() = _HowToVote ?: buildMaterialIcon(
        name = "Filled.HowToVote",
    ) {
        iconPath() {
            moveTo(18f, 13f)
            horizontalLineToRelative(-0.68f)
            lineToRelative(-2f, 2f)
            horizontalLineToRelative(1.91f)
            lineTo(19f, 17f)
            lineTo(5f, 17f)
            lineToRelative(1.78f, -2f)
            horizontalLineToRelative(2.05f)
            lineToRelative(-2f, -2f)
            lineTo(6f, 13f)
            lineToRelative(-3f, 3f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
            lineTo(19f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.89f, 2f, -2f)
            verticalLineToRelative(-4f)
            lineToRelative(-3f, -3f)
            close()
            moveTo(17f, 7.95f)
            lineToRelative(-4.95f, 4.95f)
            lineToRelative(-3.54f, -3.54f)
            lineToRelative(4.95f, -4.95f)
            lineTo(17f, 7.95f)
            close()
            moveTo(12.76f, 2.29f)
            lineTo(6.39f, 8.66f)
            curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0f, 1.41f)
            lineToRelative(4.95f, 4.95f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(6.36f, -6.36f)
            curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
            lineTo(14.16f, 2.3f)
            curveToRelative(-0.38f, -0.4f, -1.01f, -0.4f, -1.4f, -0.01f)
            close()
        }
    }.also { _HowToVote = it }

private var _Hub: ImageVector? = null
val Icons.Filled.Hub: ImageVector
    get() = _Hub ?: buildMaterialIcon(
        name = "Filled.Hub",
    ) {
        iconPath() {
            moveTo(8.4f, 18.2f)
            curveTo(8.78f, 18.7f, 9f, 19.32f, 9f, 20f)
            curveToRelative(0f, 1.66f, -1.34f, 3f, -3f, 3f)
            reflectiveCurveToRelative(-3f, -1.34f, -3f, -3f)
            reflectiveCurveToRelative(1.34f, -3f, 3f, -3f)
            curveToRelative(0.44f, 0f, 0.85f, 0.09f, 1.23f, 0.26f)
            lineToRelative(1.41f, -1.77f)
            curveToRelative(-0.92f, -1.03f, -1.29f, -2.39f, -1.09f, -3.69f)
            lineToRelative(-2.03f, -0.68f)
            curveTo(4.98f, 11.95f, 4.06f, 12.5f, 3f, 12.5f)
            curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f)
            reflectiveCurveToRelative(1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            curveToRelative(0f, 0.07f, 0f, 0.14f, -0.01f, 0.21f)
            lineToRelative(2.03f, 0.68f)
            curveToRelative(0.64f, -1.21f, 1.82f, -2.09f, 3.22f, -2.32f)
            lineToRelative(0f, -2.16f)
            curveTo(9.96f, 5.57f, 9f, 4.4f, 9f, 3f)
            curveToRelative(0f, -1.66f, 1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            curveToRelative(0f, 1.4f, -0.96f, 2.57f, -2.25f, 2.91f)
            verticalLineToRelative(2.16f)
            curveToRelative(1.4f, 0.23f, 2.58f, 1.11f, 3.22f, 2.32f)
            lineToRelative(2.03f, -0.68f)
            curveTo(18f, 9.64f, 18f, 9.57f, 18f, 9.5f)
            curveToRelative(0f, -1.66f, 1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f)
            curveToRelative(-1.06f, 0f, -1.98f, -0.55f, -2.52f, -1.37f)
            lineToRelative(-2.03f, 0.68f)
            curveToRelative(0.2f, 1.29f, -0.16f, 2.65f, -1.09f, 3.69f)
            lineToRelative(1.41f, 1.77f)
            curveTo(17.15f, 17.09f, 17.56f, 17f, 18f, 17f)
            curveToRelative(1.66f, 0f, 3f, 1.34f, 3f, 3f)
            reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f)
            reflectiveCurveToRelative(-3f, -1.34f, -3f, -3f)
            curveToRelative(0f, -0.68f, 0.22f, -1.3f, 0.6f, -1.8f)
            lineToRelative(-1.41f, -1.77f)
            curveToRelative(-1.35f, 0.75f, -3.01f, 0.76f, -4.37f, 0f)
            lineTo(8.4f, 18.2f)
            close()
        }
    }.also { _Hub = it }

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

private var _NetworkCheck: ImageVector? = null
val Icons.Filled.NetworkCheck: ImageVector
    get() = _NetworkCheck ?: buildMaterialIcon(
        name = "Filled.NetworkCheck",
    ) {
        iconPath() {
            moveTo(15.9f, 5f)
            curveToRelative(-0.17f, 0f, -0.32f, 0.09f, -0.41f, 0.23f)
            lineToRelative(-0.07f, 0.15f)
            lineToRelative(-5.18f, 11.65f)
            curveToRelative(-0.16f, 0.29f, -0.26f, 0.61f, -0.26f, 0.96f)
            curveToRelative(0f, 1.11f, 0.9f, 2.01f, 2.01f, 2.01f)
            curveToRelative(0.96f, 0f, 1.77f, -0.68f, 1.96f, -1.59f)
            lineToRelative(0.01f, -0.03f)
            lineTo(16.4f, 5.5f)
            curveToRelative(0f, -0.28f, -0.22f, -0.5f, -0.5f, -0.5f)
            close()
            moveTo(1f, 9f)
            lineToRelative(2f, 2f)
            curveToRelative(2.88f, -2.88f, 6.79f, -4.08f, 10.53f, -3.62f)
            lineToRelative(1.19f, -2.68f)
            curveTo(9.89f, 3.84f, 4.74f, 5.27f, 1f, 9f)
            close()
            moveTo(21f, 11f)
            lineToRelative(2f, -2f)
            curveToRelative(-1.64f, -1.64f, -3.55f, -2.82f, -5.59f, -3.57f)
            lineToRelative(-0.53f, 2.82f)
            curveToRelative(1.5f, 0.62f, 2.9f, 1.53f, 4.12f, 2.75f)
            close()
            moveTo(17f, 15f)
            lineToRelative(2f, -2f)
            curveToRelative(-0.8f, -0.8f, -1.7f, -1.42f, -2.66f, -1.89f)
            lineToRelative(-0.55f, 2.92f)
            curveToRelative(0.42f, 0.27f, 0.83f, 0.59f, 1.21f, 0.97f)
            close()
            moveTo(5f, 13f)
            lineToRelative(2f, 2f)
            curveToRelative(1.13f, -1.13f, 2.56f, -1.79f, 4.03f, -2f)
            lineToRelative(1.28f, -2.88f)
            curveToRelative(-2.63f, -0.08f, -5.3f, 0.87f, -7.31f, 2.88f)
            close()
        }
    }.also { _NetworkCheck = it }

private var _NewReleases: ImageVector? = null
val Icons.Filled.NewReleases: ImageVector
    get() = _NewReleases ?: buildMaterialIcon(
        name = "Filled.NewReleases",
    ) {
        iconPath() {
            moveTo(23f, 12f)
            lineToRelative(-2.44f, -2.78f)
            lineToRelative(0.34f, -3.68f)
            lineToRelative(-3.61f, -0.82f)
            lineToRelative(-1.89f, -3.18f)
            lineTo(12f, 3f)
            lineTo(8.6f, 1.54f)
            lineTo(6.71f, 4.72f)
            lineToRelative(-3.61f, 0.81f)
            lineToRelative(0.34f, 3.68f)
            lineTo(1f, 12f)
            lineToRelative(2.44f, 2.78f)
            lineToRelative(-0.34f, 3.69f)
            lineToRelative(3.61f, 0.82f)
            lineToRelative(1.89f, 3.18f)
            lineTo(12f, 21f)
            lineToRelative(3.4f, 1.46f)
            lineToRelative(1.89f, -3.18f)
            lineToRelative(3.61f, -0.82f)
            lineToRelative(-0.34f, -3.68f)
            lineTo(23f, 12f)
            close()
            moveTo(13f, 17f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _NewReleases = it }

private var _Notes: ImageVector? = null
val Icons.Filled.Notes: ImageVector
    get() = _Notes ?: buildMaterialIcon(
        name = "Filled.Notes",
    ) {
        iconPath() {
            moveTo(3f, 18f)
            horizontalLineToRelative(12f)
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
            horizontalLineToRelative(18f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Notes = it }

private var _Notifications: ImageVector? = null
val Icons.Filled.Notifications: ImageVector
    get() = _Notifications ?: buildMaterialIcon(
        name = "Filled.Notifications",
    ) {
        iconPath() {
            moveTo(12f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            close()
            moveTo(18f, 16f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -3.07f, -1.64f, -5.64f, -4.5f, -6.32f)
            lineTo(13.5f, 4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-1f)
            lineToRelative(-2f, -2f)
            close()
        }
    }.also { _Notifications = it }

private var _Numbers: ImageVector? = null
val Icons.Filled.Numbers: ImageVector
    get() = _Numbers ?: buildMaterialIcon(
        name = "Filled.Numbers",
    ) {
        iconPath() {
            moveTo(20.5f, 10f)
            lineTo(21f, 8f)
            horizontalLineToRelative(-4f)
            lineToRelative(1f, -4f)
            horizontalLineToRelative(-2f)
            lineToRelative(-1f, 4f)
            horizontalLineToRelative(-4f)
            lineToRelative(1f, -4f)
            horizontalLineToRelative(-2f)
            lineTo(9f, 8f)
            horizontalLineTo(5f)
            lineToRelative(-0.5f, 2f)
            horizontalLineToRelative(4f)
            lineToRelative(-1f, 4f)
            horizontalLineToRelative(-4f)
            lineTo(3f, 16f)
            horizontalLineToRelative(4f)
            lineToRelative(-1f, 4f)
            horizontalLineToRelative(2f)
            lineToRelative(1f, -4f)
            horizontalLineToRelative(4f)
            lineToRelative(-1f, 4f)
            horizontalLineToRelative(2f)
            lineToRelative(1f, -4f)
            horizontalLineToRelative(4f)
            lineToRelative(0.5f, -2f)
            horizontalLineToRelative(-4f)
            lineToRelative(1f, -4f)
            horizontalLineTo(20.5f)
            close()
            moveTo(13.5f, 14f)
            horizontalLineToRelative(-4f)
            lineToRelative(1f, -4f)
            horizontalLineToRelative(4f)
            lineTo(13.5f, 14f)
            close()
        }
    }.also { _Numbers = it }

private var _Palette: ImageVector? = null
val Icons.Filled.Palette: ImageVector
    get() = _Palette ?: buildMaterialIcon(
        name = "Filled.Palette",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.49f, 2f, 2f, 6.49f, 2f, 12f)
            reflectiveCurveToRelative(4.49f, 10f, 10f, 10f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            curveToRelative(0f, -0.61f, -0.23f, -1.2f, -0.64f, -1.67f)
            curveToRelative(-0.08f, -0.1f, -0.13f, -0.21f, -0.13f, -0.33f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            horizontalLineTo(16f)
            curveToRelative(3.31f, 0f, 6f, -2.69f, 6f, -6f)
            curveTo(22f, 6.04f, 17.51f, 2f, 12f, 2f)
            close()
            moveTo(17.5f, 13f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            curveTo(19f, 12.33f, 18.33f, 13f, 17.5f, 13f)
            close()
            moveTo(14.5f, 9f)
            curveTo(13.67f, 9f, 13f, 8.33f, 13f, 7.5f)
            curveTo(13f, 6.67f, 13.67f, 6f, 14.5f, 6f)
            reflectiveCurveTo(16f, 6.67f, 16f, 7.5f)
            curveTo(16f, 8.33f, 15.33f, 9f, 14.5f, 9f)
            close()
            moveTo(5f, 11.5f)
            curveTo(5f, 10.67f, 5.67f, 10f, 6.5f, 10f)
            reflectiveCurveTo(8f, 10.67f, 8f, 11.5f)
            curveTo(8f, 12.33f, 7.33f, 13f, 6.5f, 13f)
            reflectiveCurveTo(5f, 12.33f, 5f, 11.5f)
            close()
            moveTo(11f, 7.5f)
            curveTo(11f, 8.33f, 10.33f, 9f, 9.5f, 9f)
            reflectiveCurveTo(8f, 8.33f, 8f, 7.5f)
            curveTo(8f, 6.67f, 8.67f, 6f, 9.5f, 6f)
            reflectiveCurveTo(11f, 6.67f, 11f, 7.5f)
            close()
        }
    }.also { _Palette = it }

private var _Password: ImageVector? = null
val Icons.Filled.Password: ImageVector
    get() = _Password ?: buildMaterialIcon(
        name = "Filled.Password",
    ) {
        iconPath() {
            moveTo(2f, 17f)
            horizontalLineToRelative(20f)
            verticalLineToRelative(2f)
            horizontalLineTo(2f)
            verticalLineTo(17f)
            close()
            moveTo(3.15f, 12.95f)
            lineTo(4f, 11.47f)
            lineToRelative(0.85f, 1.48f)
            lineToRelative(1.3f, -0.75f)
            lineTo(5.3f, 10.72f)
            horizontalLineTo(7f)
            verticalLineToRelative(-1.5f)
            horizontalLineTo(5.3f)
            lineToRelative(0.85f, -1.47f)
            lineTo(4.85f, 7f)
            lineTo(4f, 8.47f)
            lineTo(3.15f, 7f)
            lineToRelative(-1.3f, 0.75f)
            lineTo(2.7f, 9.22f)
            horizontalLineTo(1f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.7f)
            lineTo(1.85f, 12.2f)
            lineTo(3.15f, 12.95f)
            close()
            moveTo(9.85f, 12.2f)
            lineToRelative(1.3f, 0.75f)
            lineTo(12f, 11.47f)
            lineToRelative(0.85f, 1.48f)
            lineToRelative(1.3f, -0.75f)
            lineToRelative(-0.85f, -1.48f)
            horizontalLineTo(15f)
            verticalLineToRelative(-1.5f)
            horizontalLineToRelative(-1.7f)
            lineToRelative(0.85f, -1.47f)
            lineTo(12.85f, 7f)
            lineTo(12f, 8.47f)
            lineTo(11.15f, 7f)
            lineToRelative(-1.3f, 0.75f)
            lineToRelative(0.85f, 1.47f)
            horizontalLineTo(9f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.7f)
            lineTo(9.85f, 12.2f)
            close()
            moveTo(23f, 9.22f)
            horizontalLineToRelative(-1.7f)
            lineToRelative(0.85f, -1.47f)
            lineTo(20.85f, 7f)
            lineTo(20f, 8.47f)
            lineTo(19.15f, 7f)
            lineToRelative(-1.3f, 0.75f)
            lineToRelative(0.85f, 1.47f)
            horizontalLineTo(17f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.7f)
            lineToRelative(-0.85f, 1.48f)
            lineToRelative(1.3f, 0.75f)
            lineTo(20f, 11.47f)
            lineToRelative(0.85f, 1.48f)
            lineToRelative(1.3f, -0.75f)
            lineToRelative(-0.85f, -1.48f)
            horizontalLineTo(23f)
            verticalLineTo(9.22f)
            close()
        }
    }.also { _Password = it }

private var _Pause: ImageVector? = null
val Icons.Filled.Pause: ImageVector
    get() = _Pause ?: buildMaterialIcon(
        name = "Filled.Pause",
    ) {
        iconPath() {
            moveTo(6f, 19f)
            horizontalLineToRelative(4f)
            lineTo(10f, 5f)
            lineTo(6f, 5f)
            verticalLineToRelative(14f)
            close()
            moveTo(14f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(4f)
            lineTo(18f, 5f)
            horizontalLineToRelative(-4f)
            close()
        }
    }.also { _Pause = it }

private var _PauseCircle: ImageVector? = null
val Icons.Filled.PauseCircle: ImageVector
    get() = _PauseCircle ?: buildMaterialIcon(
        name = "Filled.PauseCircle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(11f, 16f)
            horizontalLineTo(9f)
            verticalLineTo(8f)
            horizontalLineToRelative(2f)
            verticalLineTo(16f)
            close()
            moveTo(15f, 16f)
            horizontalLineToRelative(-2f)
            verticalLineTo(8f)
            horizontalLineToRelative(2f)
            verticalLineTo(16f)
            close()
        }
    }.also { _PauseCircle = it }

private var _People: ImageVector? = null
val Icons.Filled.People: ImageVector
    get() = _People ?: buildMaterialIcon(
        name = "Filled.People",
    ) {
        iconPath() {
            moveTo(16f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(17.66f, 5f, 16f, 5f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 11f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            reflectiveCurveTo(9.66f, 5f, 8f, 5f)
            curveTo(6.34f, 5f, 5f, 6.34f, 5f, 8f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            close()
            moveTo(8f, 13f)
            curveToRelative(-2.33f, 0f, -7f, 1.17f, -7f, 3.5f)
            lineTo(1f, 19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
            moveTo(16f, 13f)
            curveToRelative(-0.29f, 0f, -0.62f, 0.02f, -0.97f, 0.05f)
            curveToRelative(1.16f, 0.84f, 1.97f, 1.97f, 1.97f, 3.45f)
            lineTo(17f, 19f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2.5f)
            curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7f, -3.5f)
            close()
        }
    }.also { _People = it }

private var _Person: ImageVector? = null
val Icons.Filled.Person: ImageVector
    get() = _Person ?: buildMaterialIcon(
        name = "Filled.Person",
    ) {
        iconPath() {
            moveTo(12f, 12f)
            curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            close()
            moveTo(12f, 14f)
            curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
            close()
        }
    }.also { _Person = it }

private var _PersonAdd: ImageVector? = null
val Icons.Filled.PersonAdd: ImageVector
    get() = _PersonAdd ?: buildMaterialIcon(
        name = "Filled.PersonAdd",
    ) {
        iconPath() {
            moveTo(15f, 12f)
            curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            close()
            moveTo(6f, 10f)
            lineTo(6f, 7f)
            lineTo(4f, 7f)
            verticalLineToRelative(3f)
            lineTo(1f, 10f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-2f)
            lineTo(6f, 10f)
            close()
            moveTo(15f, 14f)
            curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
            close()
        }
    }.also { _PersonAdd = it }

private var _Pets: ImageVector? = null
val Icons.Filled.Pets: ImageVector
    get() = _Pets ?: buildMaterialIcon(
        name = "Filled.Pets",
    ) {
        iconPath() {
            moveTo(4.5f, 9.5f)
            moveToRelative(-2.5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        }
        iconPath() {
            moveTo(9f, 5.5f)
            moveToRelative(-2.5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        }
        iconPath() {
            moveTo(15f, 5.5f)
            moveToRelative(-2.5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        }
        iconPath() {
            moveTo(19.5f, 9.5f)
            moveToRelative(-2.5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, 5f, 0f)
            arcToRelative(2.5f, 2.5f, 0f, true, true, -5f, 0f)
        }
        iconPath() {
            moveTo(17.34f, 14.86f)
            curveToRelative(-0.87f, -1.02f, -1.6f, -1.89f, -2.48f, -2.91f)
            curveToRelative(-0.46f, -0.54f, -1.05f, -1.08f, -1.75f, -1.32f)
            curveToRelative(-0.11f, -0.04f, -0.22f, -0.07f, -0.33f, -0.09f)
            curveToRelative(-0.25f, -0.04f, -0.52f, -0.04f, -0.78f, -0.04f)
            reflectiveCurveToRelative(-0.53f, 0f, -0.79f, 0.05f)
            curveToRelative(-0.11f, 0.02f, -0.22f, 0.05f, -0.33f, 0.09f)
            curveToRelative(-0.7f, 0.24f, -1.28f, 0.78f, -1.75f, 1.32f)
            curveToRelative(-0.87f, 1.02f, -1.6f, 1.89f, -2.48f, 2.91f)
            curveToRelative(-1.31f, 1.31f, -2.92f, 2.76f, -2.62f, 4.79f)
            curveToRelative(0.29f, 1.02f, 1.02f, 2.03f, 2.33f, 2.32f)
            curveToRelative(0.73f, 0.15f, 3.06f, -0.44f, 5.54f, -0.44f)
            horizontalLineToRelative(0.18f)
            curveToRelative(2.48f, 0f, 4.81f, 0.58f, 5.54f, 0.44f)
            curveToRelative(1.31f, -0.29f, 2.04f, -1.31f, 2.33f, -2.32f)
            curveToRelative(0.31f, -2.04f, -1.3f, -3.49f, -2.61f, -4.8f)
            close()
        }
    }.also { _Pets = it }

private var _PhoneAndroid: ImageVector? = null
val Icons.Filled.PhoneAndroid: ImageVector
    get() = _PhoneAndroid ?: buildMaterialIcon(
        name = "Filled.PhoneAndroid",
    ) {
        iconPath() {
            moveTo(16f, 1f)
            lineTo(8f, 1f)
            curveTo(6.34f, 1f, 5f, 2.34f, 5f, 4f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            horizontalLineToRelative(8f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            lineTo(19f, 4f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            close()
            moveTo(14f, 21f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(1f)
            close()
            moveTo(17.25f, 18f)
            lineTo(6.75f, 18f)
            lineTo(6.75f, 4f)
            horizontalLineToRelative(10.5f)
            verticalLineToRelative(14f)
            close()
        }
    }.also { _PhoneAndroid = it }

private var _Pin: ImageVector? = null
val Icons.Filled.Pin: ImageVector
    get() = _Pin ?: buildMaterialIcon(
        name = "Filled.Pin",
    ) {
        iconPath() {
            moveTo(20f, 4f)
            horizontalLineTo(4f)
            curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(6f)
            curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f)
            close()
            moveTo(7.64f, 15f)
            horizontalLineTo(6.49f)
            verticalLineToRelative(-4.5f)
            lineToRelative(-0.9f, 0.66f)
            lineToRelative(-0.58f, -0.89f)
            lineTo(6.77f, 9f)
            horizontalLineToRelative(0.87f)
            verticalLineTo(15f)
            close()
            moveTo(13.5f, 15f)
            horizontalLineTo(9.61f)
            verticalLineToRelative(-1.02f)
            curveToRelative(1.07f, -1.07f, 1.77f, -1.77f, 2.13f, -2.15f)
            curveToRelative(0.4f, -0.42f, 0.54f, -0.69f, 0.54f, -1.06f)
            curveToRelative(0f, -0.4f, -0.31f, -0.72f, -0.81f, -0.72f)
            curveToRelative(-0.52f, 0f, -0.8f, 0.39f, -0.9f, 0.72f)
            lineToRelative(-1.01f, -0.42f)
            curveToRelative(0.01f, -0.02f, 0.18f, -0.76f, 1f, -1.15f)
            curveToRelative(0.69f, -0.33f, 1.48f, -0.2f, 1.95f, 0.03f)
            curveToRelative(0.86f, 0.44f, 0.91f, 1.24f, 0.91f, 1.48f)
            curveToRelative(0f, 0.64f, -0.31f, 1.26f, -0.92f, 1.86f)
            curveToRelative(-0.25f, 0.25f, -0.72f, 0.71f, -1.4f, 1.39f)
            lineToRelative(0.03f, 0.05f)
            horizontalLineToRelative(2.37f)
            verticalLineTo(15f)
            close()
            moveTo(18.75f, 14.15f)
            curveTo(18.67f, 14.28f, 18.19f, 15f, 16.99f, 15f)
            curveToRelative(-0.04f, 0f, -1.6f, 0.08f, -2.05f, -1.51f)
            lineToRelative(1.03f, -0.41f)
            curveToRelative(0.03f, 0.1f, 0.19f, 0.86f, 1.02f, 0.86f)
            curveToRelative(0.41f, 0f, 0.89f, -0.28f, 0.89f, -0.77f)
            curveToRelative(0f, -0.55f, -0.48f, -0.79f, -1.04f, -0.79f)
            horizontalLineToRelative(-0.5f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(0.46f)
            curveToRelative(0.33f, 0f, 0.88f, -0.14f, 0.88f, -0.72f)
            curveToRelative(0f, -0.39f, -0.31f, -0.65f, -0.75f, -0.65f)
            curveToRelative(-0.5f, 0f, -0.74f, 0.32f, -0.85f, 0.64f)
            lineToRelative(-0.99f, -0.41f)
            curveTo(15.2f, 9.9f, 15.68f, 9f, 16.94f, 9f)
            curveToRelative(1.09f, 0f, 1.54f, 0.64f, 1.62f, 0.75f)
            curveToRelative(0.33f, 0.5f, 0.28f, 1.16f, 0.02f, 1.57f)
            curveToRelative(-0.15f, 0.22f, -0.32f, 0.38f, -0.52f, 0.48f)
            verticalLineToRelative(0.07f)
            curveToRelative(0.28f, 0.11f, 0.51f, 0.28f, 0.68f, 0.52f)
            curveTo(19.11f, 12.91f, 19.07f, 13.66f, 18.75f, 14.15f)
            close()
        }
    }.also { _Pin = it }

private var _Place: ImageVector? = null
val Icons.Filled.Place: ImageVector
    get() = _Place ?: buildMaterialIcon(
        name = "Filled.Place",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(8.13f, 2f, 5f, 5.13f, 5f, 9f)
            curveToRelative(0f, 5.25f, 7f, 13f, 7f, 13f)
            reflectiveCurveToRelative(7f, -7.75f, 7f, -13f)
            curveToRelative(0f, -3.87f, -3.13f, -7f, -7f, -7f)
            close()
            moveTo(12f, 11.5f)
            curveToRelative(-1.38f, 0f, -2.5f, -1.12f, -2.5f, -2.5f)
            reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
            reflectiveCurveToRelative(2.5f, 1.12f, 2.5f, 2.5f)
            reflectiveCurveToRelative(-1.12f, 2.5f, -2.5f, 2.5f)
            close()
        }
    }.also { _Place = it }

private var _PlayArrow: ImageVector? = null
val Icons.Filled.PlayArrow: ImageVector
    get() = _PlayArrow ?: buildMaterialIcon(
        name = "Filled.PlayArrow",
    ) {
        iconPath() {
            moveTo(8f, 5f)
            verticalLineToRelative(14f)
            lineToRelative(11f, -7f)
            close()
        }
    }.also { _PlayArrow = it }

private var _PlayCircle: ImageVector? = null
val Icons.Filled.PlayCircle: ImageVector
    get() = _PlayCircle ?: buildMaterialIcon(
        name = "Filled.PlayCircle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(9.5f, 16.5f)
            verticalLineToRelative(-9f)
            lineToRelative(7f, 4.5f)
            lineTo(9.5f, 16.5f)
            close()
        }
    }.also { _PlayCircle = it }

private var _PlaylistAddCheck: ImageVector? = null
val Icons.Filled.PlaylistAddCheck: ImageVector
    get() = _PlaylistAddCheck ?: buildMaterialIcon(
        name = "Filled.PlaylistAddCheck",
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

private var _Preview: ImageVector? = null
val Icons.Filled.Preview: ImageVector
    get() = _Preview ?: buildMaterialIcon(
        name = "Filled.Preview",
    ) {
        iconPath() {
            moveTo(19f, 3f)
            horizontalLineTo(5f)
            curveTo(3.89f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.11f, 3f, 19f, 3f)
            close()
            moveTo(19f, 19f)
            horizontalLineTo(5f)
            verticalLineTo(7f)
            horizontalLineToRelative(14f)
            verticalLineTo(19f)
            close()
            moveTo(13.5f, 13f)
            curveToRelative(0f, 0.83f, -0.67f, 1.5f, -1.5f, 1.5f)
            reflectiveCurveToRelative(-1.5f, -0.67f, -1.5f, -1.5f)
            curveToRelative(0f, -0.83f, 0.67f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveTo(13.5f, 12.17f, 13.5f, 13f)
            close()
            moveTo(12f, 9f)
            curveToRelative(-2.73f, 0f, -5.06f, 1.66f, -6f, 4f)
            curveToRelative(0.94f, 2.34f, 3.27f, 4f, 6f, 4f)
            reflectiveCurveToRelative(5.06f, -1.66f, 6f, -4f)
            curveTo(17.06f, 10.66f, 14.73f, 9f, 12f, 9f)
            close()
            moveTo(12f, 15.5f)
            curveToRelative(-1.38f, 0f, -2.5f, -1.12f, -2.5f, -2.5f)
            curveToRelative(0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
            curveToRelative(1.38f, 0f, 2.5f, 1.12f, 2.5f, 2.5f)
            curveTo(14.5f, 14.38f, 13.38f, 15.5f, 12f, 15.5f)
            close()
        }
    }.also { _Preview = it }

private var _Psychology: ImageVector? = null
val Icons.Filled.Psychology: ImageVector
    get() = _Psychology ?: buildMaterialIcon(
        name = "Filled.Psychology",
    ) {
        iconPath() {
            moveTo(13f, 8.57f)
            curveToRelative(-0.79f, 0f, -1.43f, 0.64f, -1.43f, 1.43f)
            reflectiveCurveToRelative(0.64f, 1.43f, 1.43f, 1.43f)
            reflectiveCurveToRelative(1.43f, -0.64f, 1.43f, -1.43f)
            reflectiveCurveTo(13.79f, 8.57f, 13f, 8.57f)
            close()
        }
        iconPath() {
            moveTo(13f, 3f)
            curveTo(9.25f, 3f, 6.2f, 5.94f, 6.02f, 9.64f)
            lineTo(4.1f, 12.2f)
            curveTo(3.85f, 12.53f, 4.09f, 13f, 4.5f, 13f)
            horizontalLineTo(6f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(-4.68f)
            curveToRelative(2.36f, -1.12f, 4f, -3.53f, 4f, -6.32f)
            curveTo(20f, 6.13f, 16.87f, 3f, 13f, 3f)
            close()
            moveTo(16f, 10f)
            curveToRelative(0f, 0.13f, -0.01f, 0.26f, -0.02f, 0.39f)
            lineToRelative(0.83f, 0.66f)
            curveToRelative(0.08f, 0.06f, 0.1f, 0.16f, 0.05f, 0.25f)
            lineToRelative(-0.8f, 1.39f)
            curveToRelative(-0.05f, 0.09f, -0.16f, 0.12f, -0.24f, 0.09f)
            lineToRelative(-0.99f, -0.4f)
            curveToRelative(-0.21f, 0.16f, -0.43f, 0.29f, -0.67f, 0.39f)
            lineTo(14f, 13.83f)
            curveToRelative(-0.01f, 0.1f, -0.1f, 0.17f, -0.2f, 0.17f)
            horizontalLineToRelative(-1.6f)
            curveToRelative(-0.1f, 0f, -0.18f, -0.07f, -0.2f, -0.17f)
            lineToRelative(-0.15f, -1.06f)
            curveToRelative(-0.25f, -0.1f, -0.47f, -0.23f, -0.68f, -0.39f)
            lineToRelative(-0.99f, 0.4f)
            curveToRelative(-0.09f, 0.03f, -0.2f, 0f, -0.25f, -0.09f)
            lineToRelative(-0.8f, -1.39f)
            curveToRelative(-0.05f, -0.08f, -0.03f, -0.19f, 0.05f, -0.25f)
            lineToRelative(0.84f, -0.66f)
            curveTo(10.01f, 10.26f, 10f, 10.13f, 10f, 10f)
            curveToRelative(0f, -0.13f, 0.02f, -0.27f, 0.04f, -0.39f)
            lineTo(9.19f, 8.95f)
            curveToRelative(-0.08f, -0.06f, -0.1f, -0.16f, -0.05f, -0.26f)
            lineToRelative(0.8f, -1.38f)
            curveToRelative(0.05f, -0.09f, 0.15f, -0.12f, 0.24f, -0.09f)
            lineToRelative(1f, 0.4f)
            curveToRelative(0.2f, -0.15f, 0.43f, -0.29f, 0.67f, -0.39f)
            lineToRelative(0.15f, -1.06f)
            curveTo(12.02f, 6.07f, 12.1f, 6f, 12.2f, 6f)
            horizontalLineToRelative(1.6f)
            curveToRelative(0.1f, 0f, 0.18f, 0.07f, 0.2f, 0.17f)
            lineToRelative(0.15f, 1.06f)
            curveToRelative(0.24f, 0.1f, 0.46f, 0.23f, 0.67f, 0.39f)
            lineToRelative(1f, -0.4f)
            curveToRelative(0.09f, -0.03f, 0.2f, 0f, 0.24f, 0.09f)
            lineToRelative(0.8f, 1.38f)
            curveToRelative(0.05f, 0.09f, 0.03f, 0.2f, -0.05f, 0.26f)
            lineToRelative(-0.85f, 0.66f)
            curveTo(15.99f, 9.73f, 16f, 9.86f, 16f, 10f)
            close()
        }
    }.also { _Psychology = it }

private var _Public: ImageVector? = null
val Icons.Filled.Public: ImageVector
    get() = _Public ?: buildMaterialIcon(
        name = "Filled.Public",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(11f, 19.93f)
            curveToRelative(-3.95f, -0.49f, -7f, -3.85f, -7f, -7.93f)
            curveToRelative(0f, -0.62f, 0.08f, -1.21f, 0.21f, -1.79f)
            lineTo(9f, 15f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            verticalLineToRelative(1.93f)
            close()
            moveTo(17.9f, 17.39f)
            curveToRelative(-0.26f, -0.81f, -1f, -1.39f, -1.9f, -1.39f)
            horizontalLineToRelative(-1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(8f, 12f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-0.41f)
            curveToRelative(2.93f, 1.19f, 5f, 4.06f, 5f, 7.41f)
            curveToRelative(0f, 2.08f, -0.8f, 3.97f, -2.1f, 5.39f)
            close()
        }
    }.also { _Public = it }

private var _PushPin: ImageVector? = null
val Icons.Filled.PushPin: ImageVector
    get() = _PushPin ?: buildMaterialIcon(
        name = "Filled.PushPin",
    ) {
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(16f, 9f)
            verticalLineTo(4f)
            lineToRelative(1f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(0f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineTo(7f)
            curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
            verticalLineToRelative(0f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            lineToRelative(1f, 0f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 1.66f, -1.34f, 3f, -3f, 3f)
            horizontalLineToRelative(0f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(5.97f)
            verticalLineToRelative(7f)
            lineToRelative(1f, 1f)
            lineToRelative(1f, -1f)
            verticalLineToRelative(-7f)
            horizontalLineTo(19f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(0f)
            curveTo(17.34f, 12f, 16f, 10.66f, 16f, 9f)
            close()
        }
    }.also { _PushPin = it }

private var _RadioButtonUnchecked: ImageVector? = null
val Icons.Filled.RadioButtonUnchecked: ImageVector
    get() = _RadioButtonUnchecked ?: buildMaterialIcon(
        name = "Filled.RadioButtonUnchecked",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
    }.also { _RadioButtonUnchecked = it }

private var _RateReview: ImageVector? = null
val Icons.Filled.RateReview: ImageVector
    get() = _RateReview ?: buildMaterialIcon(
        name = "Filled.RateReview",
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
            moveTo(6f, 14f)
            verticalLineToRelative(-2.47f)
            lineToRelative(6.88f, -6.88f)
            curveToRelative(0.2f, -0.2f, 0.51f, -0.2f, 0.71f, 0f)
            lineToRelative(1.77f, 1.77f)
            curveToRelative(0.2f, 0.2f, 0.2f, 0.51f, 0f, 0.71f)
            lineTo(8.47f, 14f)
            lineTo(6f, 14f)
            close()
            moveTo(18f, 14f)
            horizontalLineToRelative(-7.5f)
            lineToRelative(2f, -2f)
            lineTo(18f, 12f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _RateReview = it }

private var _RecordVoiceOver: ImageVector? = null
val Icons.Filled.RecordVoiceOver: ImageVector
    get() = _RecordVoiceOver ?: buildMaterialIcon(
        name = "Filled.RecordVoiceOver",
    ) {
        iconPath() {
            moveTo(9f, 9f)
            moveToRelative(-4f, 0f)
            arcToRelative(4f, 4f, 0f, true, true, 8f, 0f)
            arcToRelative(4f, 4f, 0f, true, true, -8f, 0f)
        }
        iconPath() {
            moveTo(9f, 15f)
            curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
            close()
            moveTo(16.76f, 5.36f)
            lineToRelative(-1.68f, 1.69f)
            curveToRelative(0.84f, 1.18f, 0.84f, 2.71f, 0f, 3.89f)
            lineToRelative(1.68f, 1.69f)
            curveToRelative(2.02f, -2.02f, 2.02f, -5.07f, 0f, -7.27f)
            close()
            moveTo(20.07f, 2f)
            lineToRelative(-1.63f, 1.63f)
            curveToRelative(2.77f, 3.02f, 2.77f, 7.56f, 0f, 10.74f)
            lineTo(20.07f, 16f)
            curveToRelative(3.9f, -3.89f, 3.91f, -9.95f, 0f, -14f)
            close()
        }
    }.also { _RecordVoiceOver = it }

private var _Refresh: ImageVector? = null
val Icons.Filled.Refresh: ImageVector
    get() = _Refresh ?: buildMaterialIcon(
        name = "Filled.Refresh",
    ) {
        iconPath() {
            moveTo(17.65f, 6.35f)
            curveTo(16.2f, 4.9f, 14.21f, 4f, 12f, 4f)
            curveToRelative(-4.42f, 0f, -7.99f, 3.58f, -7.99f, 8f)
            reflectiveCurveToRelative(3.57f, 8f, 7.99f, 8f)
            curveToRelative(3.73f, 0f, 6.84f, -2.55f, 7.73f, -6f)
            horizontalLineToRelative(-2.08f)
            curveToRelative(-0.82f, 2.33f, -3.04f, 4f, -5.65f, 4f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            reflectiveCurveToRelative(2.69f, -6f, 6f, -6f)
            curveToRelative(1.66f, 0f, 3.14f, 0.69f, 4.22f, 1.78f)
            lineTo(13f, 11f)
            horizontalLineToRelative(7f)
            verticalLineTo(4f)
            lineToRelative(-2.35f, 2.35f)
            close()
        }
    }.also { _Refresh = it }

private var _Remove: ImageVector? = null
val Icons.Filled.Remove: ImageVector
    get() = _Remove ?: buildMaterialIcon(
        name = "Filled.Remove",
    ) {
        iconPath() {
            moveTo(19f, 13f)
            horizontalLineTo(5f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _Remove = it }

private var _Replay: ImageVector? = null
val Icons.Filled.Replay: ImageVector
    get() = _Replay ?: buildMaterialIcon(
        name = "Filled.Replay",
    ) {
        iconPath() {
            moveTo(12f, 5f)
            verticalLineTo(1f)
            lineTo(7f, 6f)
            lineToRelative(5f, 5f)
            verticalLineTo(7f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
            horizontalLineTo(4f)
            curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            reflectiveCurveToRelative(8f, -3.58f, 8f, -8f)
            reflectiveCurveToRelative(-3.58f, -8f, -8f, -8f)
            close()
        }
    }.also { _Replay = it }

private var _Report: ImageVector? = null
val Icons.Filled.Report: ImageVector
    get() = _Report ?: buildMaterialIcon(
        name = "Filled.Report",
    ) {
        iconPath() {
            moveTo(15.73f, 3f)
            lineTo(8.27f, 3f)
            lineTo(3f, 8.27f)
            verticalLineToRelative(7.46f)
            lineTo(8.27f, 21f)
            horizontalLineToRelative(7.46f)
            lineTo(21f, 15.73f)
            lineTo(21f, 8.27f)
            lineTo(15.73f, 3f)
            close()
            moveTo(12f, 17.3f)
            curveToRelative(-0.72f, 0f, -1.3f, -0.58f, -1.3f, -1.3f)
            curveToRelative(0f, -0.72f, 0.58f, -1.3f, 1.3f, -1.3f)
            curveToRelative(0.72f, 0f, 1.3f, 0.58f, 1.3f, 1.3f)
            curveToRelative(0f, 0.72f, -0.58f, 1.3f, -1.3f, 1.3f)
            close()
            moveTo(13f, 13f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _Report = it }

private var _Restore: ImageVector? = null
val Icons.Filled.Restore: ImageVector
    get() = _Restore ?: buildMaterialIcon(
        name = "Filled.Restore",
    ) {
        iconPath() {
            moveTo(13f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            lineTo(1f, 12f)
            lineToRelative(3.89f, 3.89f)
            lineToRelative(0.07f, 0.14f)
            lineTo(9f, 12f)
            lineTo(6f, 12f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.93f, 0f, -3.68f, -0.79f, -4.94f, -2.06f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(8.27f, 19.99f, 10.51f, 21f, 13f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
            moveTo(12f, 8f)
            verticalLineToRelative(5f)
            lineToRelative(4.28f, 2.54f)
            lineToRelative(0.72f, -1.21f)
            lineToRelative(-3.5f, -2.08f)
            lineTo(13.5f, 8f)
            lineTo(12f, 8f)
            close()
        }
    }.also { _Restore = it }

private var _Save: ImageVector? = null
val Icons.Filled.Save: ImageVector
    get() = _Save ?: buildMaterialIcon(
        name = "Filled.Save",
    ) {
        iconPath() {
            moveTo(17f, 3f)
            lineTo(5f, 3f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 7f)
            lineToRelative(-4f, -4f)
            close()
            moveTo(12f, 19f)
            curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f)
            reflectiveCurveToRelative(1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            reflectiveCurveToRelative(-1.34f, 3f, -3f, 3f)
            close()
            moveTo(15f, 9f)
            lineTo(5f, 9f)
            lineTo(5f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _Save = it }

private var _Schedule: ImageVector? = null
val Icons.Filled.Schedule: ImageVector
    get() = _Schedule ?: buildMaterialIcon(
        name = "Filled.Schedule",
    ) {
        iconPath() {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            reflectiveCurveToRelative(3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            reflectiveCurveToRelative(-3.58f, 8f, -8f, 8f)
            close()
        }
        iconPath() {
            moveTo(12.5f, 7f)
            horizontalLineTo(11f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }.also { _Schedule = it }

private var _School: ImageVector? = null
val Icons.Filled.School: ImageVector
    get() = _School ?: buildMaterialIcon(
        name = "Filled.School",
    ) {
        iconPath() {
            moveTo(5f, 13.18f)
            verticalLineToRelative(4f)
            lineTo(12f, 21f)
            lineToRelative(7f, -3.82f)
            verticalLineToRelative(-4f)
            lineTo(12f, 17f)
            lineToRelative(-7f, -3.82f)
            close()
            moveTo(12f, 3f)
            lineTo(1f, 9f)
            lineToRelative(11f, 6f)
            lineToRelative(9f, -4.91f)
            verticalLineTo(17f)
            horizontalLineToRelative(2f)
            verticalLineTo(9f)
            lineTo(12f, 3f)
            close()
        }
    }.also { _School = it }

private var _Search: ImageVector? = null
val Icons.Filled.Search: ImageVector
    get() = _Search ?: buildMaterialIcon(
        name = "Filled.Search",
    ) {
        iconPath() {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineToRelative(0.27f, 0.28f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineToRelative(-4.99f, -5f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
    }.also { _Search = it }

private var _SearchOff: ImageVector? = null
val Icons.Filled.SearchOff: ImageVector
    get() = _SearchOff ?: buildMaterialIcon(
        name = "Filled.SearchOff",
    ) {
        iconPath() {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            curveTo(6.08f, 3f, 3.28f, 5.64f, 3.03f, 9f)
            horizontalLineToRelative(2.02f)
            curveTo(5.3f, 6.75f, 7.18f, 5f, 9.5f, 5f)
            curveTo(11.99f, 5f, 14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            curveToRelative(-0.17f, 0f, -0.33f, -0.03f, -0.5f, -0.05f)
            verticalLineToRelative(2.02f)
            curveTo(9.17f, 15.99f, 9.33f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineTo(14f, 14.71f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineTo(15.5f, 14f)
            close()
        }
        iconPath() {
            moveTo(6.47f, 10.82f)
            lineToRelative(-2.47f, 2.47f)
            lineToRelative(-2.47f, -2.47f)
            lineToRelative(-0.71f, 0.71f)
            lineToRelative(2.47f, 2.47f)
            lineToRelative(-2.47f, 2.47f)
            lineToRelative(0.71f, 0.71f)
            lineToRelative(2.47f, -2.47f)
            lineToRelative(2.47f, 2.47f)
            lineToRelative(0.71f, -0.71f)
            lineToRelative(-2.47f, -2.47f)
            lineToRelative(2.47f, -2.47f)
            close()
        }
    }.also { _SearchOff = it }

private var _Security: ImageVector? = null
val Icons.Filled.Security: ImageVector
    get() = _Security ?: buildMaterialIcon(
        name = "Filled.Security",
    ) {
        iconPath() {
            moveTo(12f, 1f)
            lineTo(3f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9f, 12f)
            curveToRelative(5.16f, -1.26f, 9f, -6.45f, 9f, -12f)
            lineTo(21f, 5f)
            lineToRelative(-9f, -4f)
            close()
            moveTo(12f, 11.99f)
            horizontalLineToRelative(7f)
            curveToRelative(-0.53f, 4.12f, -3.28f, 7.79f, -7f, 8.94f)
            lineTo(12f, 12f)
            lineTo(5f, 12f)
            lineTo(5f, 6.3f)
            lineToRelative(7f, -3.11f)
            verticalLineToRelative(8.8f)
            close()
        }
    }.also { _Security = it }

private var _SelectAll: ImageVector? = null
val Icons.Filled.SelectAll: ImageVector
    get() = _SelectAll ?: buildMaterialIcon(
        name = "Filled.SelectAll",
    ) {
        iconPath() {
            moveTo(3f, 5f)
            horizontalLineToRelative(2f)
            lineTo(5f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            close()
            moveTo(3f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(7f, 19f)
            verticalLineToRelative(2f)
            close()
            moveTo(3f, 9f)
            horizontalLineToRelative(2f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(13f, 3f)
            close()
            moveTo(19f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(5f, 21f)
            verticalLineToRelative(-2f)
            lineTo(3f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(3f, 15f)
            verticalLineToRelative(2f)
            close()
            moveTo(9f, 3f)
            lineTo(7f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(9f, 3f)
            close()
            moveTo(11f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 21f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(2f)
            lineTo(21f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 5f)
            horizontalLineToRelative(2f)
            lineTo(17f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(7f, 17f)
            horizontalLineToRelative(10f)
            lineTo(17f, 7f)
            lineTo(7f, 7f)
            verticalLineToRelative(10f)
            close()
            moveTo(9f, 9f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(6f)
            lineTo(9f, 15f)
            lineTo(9f, 9f)
            close()
        }
    }.also { _SelectAll = it }

private var _Settings: ImageVector? = null
val Icons.Filled.Settings: ImageVector
    get() = _Settings ?: buildMaterialIcon(
        name = "Filled.Settings",
    ) {
        iconPath() {
            moveTo(19.14f, 12.94f)
            curveToRelative(0.04f, -0.3f, 0.06f, -0.61f, 0.06f, -0.94f)
            curveToRelative(0f, -0.32f, -0.02f, -0.64f, -0.07f, -0.94f)
            lineToRelative(2.03f, -1.58f)
            curveToRelative(0.18f, -0.14f, 0.23f, -0.41f, 0.12f, -0.61f)
            lineToRelative(-1.92f, -3.32f)
            curveToRelative(-0.12f, -0.22f, -0.37f, -0.29f, -0.59f, -0.22f)
            lineToRelative(-2.39f, 0.96f)
            curveToRelative(-0.5f, -0.38f, -1.03f, -0.7f, -1.62f, -0.94f)
            lineTo(14.4f, 2.81f)
            curveToRelative(-0.04f, -0.24f, -0.24f, -0.41f, -0.48f, -0.41f)
            horizontalLineToRelative(-3.84f)
            curveToRelative(-0.24f, 0f, -0.43f, 0.17f, -0.47f, 0.41f)
            lineTo(9.25f, 5.35f)
            curveTo(8.66f, 5.59f, 8.12f, 5.92f, 7.63f, 6.29f)
            lineTo(5.24f, 5.33f)
            curveToRelative(-0.22f, -0.08f, -0.47f, 0f, -0.59f, 0.22f)
            lineTo(2.74f, 8.87f)
            curveTo(2.62f, 9.08f, 2.66f, 9.34f, 2.86f, 9.48f)
            lineToRelative(2.03f, 1.58f)
            curveTo(4.84f, 11.36f, 4.8f, 11.69f, 4.8f, 12f)
            reflectiveCurveToRelative(0.02f, 0.64f, 0.07f, 0.94f)
            lineToRelative(-2.03f, 1.58f)
            curveToRelative(-0.18f, 0.14f, -0.23f, 0.41f, -0.12f, 0.61f)
            lineToRelative(1.92f, 3.32f)
            curveToRelative(0.12f, 0.22f, 0.37f, 0.29f, 0.59f, 0.22f)
            lineToRelative(2.39f, -0.96f)
            curveToRelative(0.5f, 0.38f, 1.03f, 0.7f, 1.62f, 0.94f)
            lineToRelative(0.36f, 2.54f)
            curveToRelative(0.05f, 0.24f, 0.24f, 0.41f, 0.48f, 0.41f)
            horizontalLineToRelative(3.84f)
            curveToRelative(0.24f, 0f, 0.44f, -0.17f, 0.47f, -0.41f)
            lineToRelative(0.36f, -2.54f)
            curveToRelative(0.59f, -0.24f, 1.13f, -0.56f, 1.62f, -0.94f)
            lineToRelative(2.39f, 0.96f)
            curveToRelative(0.22f, 0.08f, 0.47f, 0f, 0.59f, -0.22f)
            lineToRelative(1.92f, -3.32f)
            curveToRelative(0.12f, -0.22f, 0.07f, -0.47f, -0.12f, -0.61f)
            lineTo(19.14f, 12.94f)
            close()
            moveTo(12f, 15.6f)
            curveToRelative(-1.98f, 0f, -3.6f, -1.62f, -3.6f, -3.6f)
            reflectiveCurveToRelative(1.62f, -3.6f, 3.6f, -3.6f)
            reflectiveCurveToRelative(3.6f, 1.62f, 3.6f, 3.6f)
            reflectiveCurveTo(13.98f, 15.6f, 12f, 15.6f)
            close()
        }
    }.also { _Settings = it }

private var _SettingsVoice: ImageVector? = null
val Icons.Filled.SettingsVoice: ImageVector
    get() = _SettingsVoice ?: buildMaterialIcon(
        name = "Filled.SettingsVoice",
    ) {
        iconPath() {
            moveTo(7f, 24f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            lineTo(7f, 22f)
            verticalLineToRelative(2f)
            close()
            moveTo(12f, 13f)
            curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3f)
            lineTo(15f, 4f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 2.34f, 9f, 4f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            close()
            moveTo(11f, 24f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(15f, 24f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(19f, 10f)
            horizontalLineToRelative(-1.7f)
            curveToRelative(0f, 3f, -2.54f, 5.1f, -5.3f, 5.1f)
            reflectiveCurveTo(6.7f, 13f, 6.7f, 10f)
            lineTo(5f, 10f)
            curveToRelative(0f, 3.41f, 2.72f, 6.23f, 6f, 6.72f)
            lineTo(11f, 20f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.28f)
            curveToRelative(3.28f, -0.49f, 6f, -3.31f, 6f, -6.72f)
            close()
        }
    }.also { _SettingsVoice = it }

private var _Share: ImageVector? = null
val Icons.Filled.Share: ImageVector
    get() = _Share ?: buildMaterialIcon(
        name = "Filled.Share",
    ) {
        iconPath() {
            moveTo(18f, 16.08f)
            curveToRelative(-0.76f, 0f, -1.44f, 0.3f, -1.96f, 0.77f)
            lineTo(8.91f, 12.7f)
            curveToRelative(0.05f, -0.23f, 0.09f, -0.46f, 0.09f, -0.7f)
            reflectiveCurveToRelative(-0.04f, -0.47f, -0.09f, -0.7f)
            lineToRelative(7.05f, -4.11f)
            curveToRelative(0.54f, 0.5f, 1.25f, 0.81f, 2.04f, 0.81f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            reflectiveCurveToRelative(-1.34f, -3f, -3f, -3f)
            reflectiveCurveToRelative(-3f, 1.34f, -3f, 3f)
            curveToRelative(0f, 0.24f, 0.04f, 0.47f, 0.09f, 0.7f)
            lineTo(8.04f, 9.81f)
            curveTo(7.5f, 9.31f, 6.79f, 9f, 6f, 9f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            curveToRelative(0.79f, 0f, 1.5f, -0.31f, 2.04f, -0.81f)
            lineToRelative(7.12f, 4.16f)
            curveToRelative(-0.05f, 0.21f, -0.08f, 0.43f, -0.08f, 0.65f)
            curveToRelative(0f, 1.61f, 1.31f, 2.92f, 2.92f, 2.92f)
            curveToRelative(1.61f, 0f, 2.92f, -1.31f, 2.92f, -2.92f)
            reflectiveCurveToRelative(-1.31f, -2.92f, -2.92f, -2.92f)
            close()
        }
    }.also { _Share = it }

private var _Shield: ImageVector? = null
val Icons.Filled.Shield: ImageVector
    get() = _Shield ?: buildMaterialIcon(
        name = "Filled.Shield",
    ) {
        iconPath() {
            moveTo(12f, 1f)
            lineTo(3f, 5f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 5.55f, 3.84f, 10.74f, 9f, 12f)
            curveToRelative(5.16f, -1.26f, 9f, -6.45f, 9f, -12f)
            verticalLineTo(5f)
            lineToRelative(-9f, -4f)
            close()
        }
    }.also { _Shield = it }

private var _ShoppingCart: ImageVector? = null
val Icons.Filled.ShoppingCart: ImageVector
    get() = _ShoppingCart ?: buildMaterialIcon(
        name = "Filled.ShoppingCart",
    ) {
        iconPath() {
            moveTo(7f, 18f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            reflectiveCurveTo(5.9f, 22f, 7f, 22f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
            moveTo(1f, 2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineToRelative(3.6f, 7.59f)
            lineToRelative(-1.35f, 2.45f)
            curveToRelative(-0.16f, 0.28f, -0.25f, 0.61f, -0.25f, 0.96f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(-2f)
            lineTo(7.42f, 15f)
            curveToRelative(-0.14f, 0f, -0.25f, -0.11f, -0.25f, -0.25f)
            lineToRelative(0.03f, -0.12f)
            lineToRelative(0.9f, -1.63f)
            horizontalLineToRelative(7.45f)
            curveToRelative(0.75f, 0f, 1.41f, -0.41f, 1.75f, -1.03f)
            lineToRelative(3.58f, -6.49f)
            curveToRelative(0.08f, -0.14f, 0.12f, -0.31f, 0.12f, -0.48f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(5.21f, 4f)
            lineToRelative(-0.94f, -2f)
            lineTo(1f, 2f)
            close()
            moveTo(17f, 18f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            reflectiveCurveToRelative(0.89f, 2f, 1.99f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _ShoppingCart = it }

private var _SignalCellularAlt: ImageVector? = null
val Icons.Filled.SignalCellularAlt: ImageVector
    get() = _SignalCellularAlt ?: buildMaterialIcon(
        name = "Filled.SignalCellularAlt",
    ) {
        iconPath() {
            moveTo(17f, 4f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(16f)
            horizontalLineToRelative(-3f)
            close()
            moveTo(5f, 14f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(6f)
            lineTo(5f, 20f)
            close()
            moveTo(11f, 9f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _SignalCellularAlt = it }

private var _SignalCellularAlt1Bar: ImageVector? = null
val Icons.Filled.SignalCellularAlt1Bar: ImageVector
    get() = _SignalCellularAlt1Bar ?: buildMaterialIcon(
        name = "Filled.SignalCellularAlt1Bar",
    ) {
        iconPath() {
            moveTo(5f, 14f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(6f)
            horizontalLineTo(5f)
            verticalLineTo(14f)
            close()
        }
    }.also { _SignalCellularAlt1Bar = it }

private var _SignalCellularAlt2Bar: ImageVector? = null
val Icons.Filled.SignalCellularAlt2Bar: ImageVector
    get() = _SignalCellularAlt2Bar ?: buildMaterialIcon(
        name = "Filled.SignalCellularAlt2Bar",
    ) {
        iconPath() {
            moveTo(5f, 14f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(6f)
            horizontalLineTo(5f)
            verticalLineTo(14f)
            close()
            moveTo(11f, 9f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-3f)
            verticalLineTo(9f)
            close()
        }
    }.also { _SignalCellularAlt2Bar = it }

private var _SignalWifiOff: ImageVector? = null
val Icons.Filled.SignalWifiOff: ImageVector
    get() = _SignalWifiOff ?: buildMaterialIcon(
        name = "Filled.SignalWifiOff",
    ) {
        iconPath() {
            moveTo(23.64f, 7f)
            curveToRelative(-0.45f, -0.34f, -4.93f, -4f, -11.64f, -4f)
            curveToRelative(-1.5f, 0f, -2.89f, 0.19f, -4.15f, 0.48f)
            lineTo(18.18f, 13.8f)
            lineTo(23.64f, 7f)
            close()
            moveTo(17.04f, 15.22f)
            lineTo(3.27f, 1.44f)
            lineTo(2f, 2.72f)
            lineToRelative(2.05f, 2.06f)
            curveTo(1.91f, 5.76f, 0.59f, 6.82f, 0.36f, 7f)
            lineToRelative(11.63f, 14.49f)
            lineToRelative(0.01f, 0.01f)
            lineToRelative(0.01f, -0.01f)
            lineToRelative(3.9f, -4.86f)
            lineToRelative(3.32f, 3.32f)
            lineToRelative(1.27f, -1.27f)
            lineToRelative(-3.46f, -3.46f)
            close()
        }
    }.also { _SignalWifiOff = it }

private var _SkipNext: ImageVector? = null
val Icons.Filled.SkipNext: ImageVector
    get() = _SkipNext ?: buildMaterialIcon(
        name = "Filled.SkipNext",
    ) {
        iconPath() {
            moveTo(6f, 18f)
            lineToRelative(8.5f, -6f)
            lineTo(6f, 6f)
            verticalLineToRelative(12f)
            close()
            moveTo(16f, 6f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(2f)
            verticalLineTo(6f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _SkipNext = it }

private var _SkipPrevious: ImageVector? = null
val Icons.Filled.SkipPrevious: ImageVector
    get() = _SkipPrevious ?: buildMaterialIcon(
        name = "Filled.SkipPrevious",
    ) {
        iconPath() {
            moveTo(6f, 6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(12f)
            lineTo(6f, 18f)
            close()
            moveTo(9.5f, 12f)
            lineToRelative(8.5f, 6f)
            lineTo(18f, 6f)
            close()
        }
    }.also { _SkipPrevious = it }

private var _SmartToy: ImageVector? = null
val Icons.Filled.SmartToy: ImageVector
    get() = _SmartToy ?: buildMaterialIcon(
        name = "Filled.SmartToy",
    ) {
        iconPath() {
            moveTo(20f, 9f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-3f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            horizontalLineTo(6f)
            curveTo(4.9f, 5f, 4f, 5.9f, 4f, 7f)
            verticalLineToRelative(2f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            curveTo(23f, 10.34f, 21.66f, 9f, 20f, 9f)
            close()
            moveTo(7.5f, 11.5f)
            curveTo(7.5f, 10.67f, 8.17f, 10f, 9f, 10f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(9.83f, 13f, 9f, 13f)
            reflectiveCurveTo(7.5f, 12.33f, 7.5f, 11.5f)
            close()
            moveTo(16f, 17f)
            horizontalLineTo(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineTo(17f)
            close()
            moveTo(15f, 13f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(14.17f, 10f, 15f, 10f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(15.83f, 13f, 15f, 13f)
            close()
        }
    }.also { _SmartToy = it }

private var _Sort: ImageVector? = null
val Icons.Filled.Sort: ImageVector
    get() = _Sort ?: buildMaterialIcon(
        name = "Filled.Sort",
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

private var _Source: ImageVector? = null
val Icons.Filled.Source: ImageVector
    get() = _Source ?: buildMaterialIcon(
        name = "Filled.Source",
    ) {
        iconPath() {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            horizontalLineTo(4f)
            curveTo(2.9f, 4f, 2.01f, 4.9f, 2.01f, 6f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(16f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(8f)
            curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
            close()
            moveTo(14f, 16f)
            horizontalLineTo(6f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineTo(16f)
            close()
            moveTo(18f, 12f)
            horizontalLineTo(6f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(12f)
            verticalLineTo(12f)
            close()
        }
    }.also { _Source = it }

private var _Speed: ImageVector? = null
val Icons.Filled.Speed: ImageVector
    get() = _Speed ?: buildMaterialIcon(
        name = "Filled.Speed",
    ) {
        iconPath() {
            moveTo(20.38f, 8.57f)
            lineToRelative(-1.23f, 1.85f)
            arcToRelative(8f, 8f, 0f, false, true, -0.22f, 7.58f)
            lineTo(5.07f, 18f)
            arcTo(8f, 8f, 0f, false, true, 15.58f, 6.85f)
            lineToRelative(1.85f, -1.23f)
            arcTo(10f, 10f, 0f, false, false, 3.35f, 19f)
            arcToRelative(2f, 2f, 0f, false, false, 1.72f, 1f)
            horizontalLineToRelative(13.85f)
            arcToRelative(2f, 2f, 0f, false, false, 1.74f, -1f)
            arcToRelative(10f, 10f, 0f, false, false, -0.27f, -10.44f)
            close()
            moveTo(10.59f, 15.41f)
            arcToRelative(2f, 2f, 0f, false, false, 2.83f, 0f)
            lineToRelative(5.66f, -8.49f)
            lineToRelative(-8.49f, 5.66f)
            arcToRelative(2f, 2f, 0f, false, false, 0f, 2.83f)
            close()
        }
    }.also { _Speed = it }

private var _Star: ImageVector? = null
val Icons.Filled.Star: ImageVector
    get() = _Star ?: buildMaterialIcon(
        name = "Filled.Star",
    ) {
        iconPath() {
            moveTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineToRelative(-1.64f, -7.03f)
            lineTo(22f, 9.24f)
            lineToRelative(-7.19f, -0.61f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineToRelative(5.46f, 4.73f)
            lineTo(5.82f, 21f)
            close()
        }
    }.also { _Star = it }

private var _Stars: ImageVector? = null
val Icons.Filled.Stars: ImageVector
    get() = _Stars ?: buildMaterialIcon(
        name = "Filled.Stars",
    ) {
        iconPath() {
            moveTo(11.99f, 2f)
            curveTo(6.47f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.47f, 10f, 9.99f, 10f)
            curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
            reflectiveCurveTo(17.52f, 2f, 11.99f, 2f)
            close()
            moveTo(16.23f, 18f)
            lineTo(12f, 15.45f)
            lineTo(7.77f, 18f)
            lineToRelative(1.12f, -4.81f)
            lineToRelative(-3.73f, -3.23f)
            lineToRelative(4.92f, -0.42f)
            lineTo(12f, 5f)
            lineToRelative(1.92f, 4.53f)
            lineToRelative(4.92f, 0.42f)
            lineToRelative(-3.73f, 3.23f)
            lineTo(16.23f, 18f)
            close()
        }
    }.also { _Stars = it }

private var _Stop: ImageVector? = null
val Icons.Filled.Stop: ImageVector
    get() = _Stop ?: buildMaterialIcon(
        name = "Filled.Stop",
    ) {
        iconPath() {
            moveTo(6f, 6f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(12f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _Stop = it }

private var _Storage: ImageVector? = null
val Icons.Filled.Storage: ImageVector
    get() = _Storage ?: buildMaterialIcon(
        name = "Filled.Storage",
    ) {
        iconPath() {
            moveTo(2f, 20f)
            horizontalLineToRelative(20f)
            verticalLineToRelative(-4f)
            lineTo(2f, 16f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(4f, 19f)
            verticalLineToRelative(-2f)
            close()
            moveTo(2f, 4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(20f)
            lineTo(22f, 4f)
            lineTo(2f, 4f)
            close()
            moveTo(6f, 7f)
            lineTo(4f, 7f)
            lineTo(4f, 5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(2f, 14f)
            horizontalLineToRelative(20f)
            verticalLineToRelative(-4f)
            lineTo(2f, 10f)
            verticalLineToRelative(4f)
            close()
            moveTo(4f, 11f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(4f, 13f)
            verticalLineToRelative(-2f)
            close()
        }
    }.also { _Storage = it }

private var _Store: ImageVector? = null
val Icons.Filled.Store: ImageVector
    get() = _Store ?: buildMaterialIcon(
        name = "Filled.Store",
    ) {
        iconPath() {
            moveTo(20f, 4f)
            lineTo(4f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            lineTo(20f, 4f)
            close()
            moveTo(21f, 14f)
            verticalLineToRelative(-2f)
            lineToRelative(-1f, -5f)
            lineTo(4f, 7f)
            lineToRelative(-1f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(1f)
            close()
            moveTo(12f, 18f)
            lineTo(6f, 18f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _Store = it }

private var _SwapHoriz: ImageVector? = null
val Icons.Filled.SwapHoriz: ImageVector
    get() = _SwapHoriz ?: buildMaterialIcon(
        name = "Filled.SwapHoriz",
    ) {
        iconPath() {
            moveTo(6.99f, 11f)
            lineTo(3f, 15f)
            lineToRelative(3.99f, 4f)
            verticalLineToRelative(-3f)
            horizontalLineTo(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(6.99f)
            verticalLineToRelative(-3f)
            close()
            moveTo(21f, 9f)
            lineToRelative(-3.99f, -4f)
            verticalLineToRelative(3f)
            horizontalLineTo(10f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(7.01f)
            verticalLineToRelative(3f)
            lineTo(21f, 9f)
            close()
        }
    }.also { _SwapHoriz = it }

private var _Sync: ImageVector? = null
val Icons.Filled.Sync: ImageVector
    get() = _Sync ?: buildMaterialIcon(
        name = "Filled.Sync",
    ) {
        iconPath() {
            moveTo(12f, 4f)
            lineTo(12f, 1f)
            lineTo(8f, 5f)
            lineToRelative(4f, 4f)
            lineTo(12f, 6f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            curveToRelative(0f, 1.01f, -0.25f, 1.97f, -0.7f, 2.8f)
            lineToRelative(1.46f, 1.46f)
            curveTo(19.54f, 15.03f, 20f, 13.57f, 20f, 12f)
            curveToRelative(0f, -4.42f, -3.58f, -8f, -8f, -8f)
            close()
            moveTo(12f, 18f)
            curveToRelative(-3.31f, 0f, -6f, -2.69f, -6f, -6f)
            curveToRelative(0f, -1.01f, 0.25f, -1.97f, 0.7f, -2.8f)
            lineTo(5.24f, 7.74f)
            curveTo(4.46f, 8.97f, 4f, 10.43f, 4f, 12f)
            curveToRelative(0f, 4.42f, 3.58f, 8f, 8f, 8f)
            verticalLineToRelative(3f)
            lineToRelative(4f, -4f)
            lineToRelative(-4f, -4f)
            verticalLineToRelative(3f)
            close()
        }
    }.also { _Sync = it }

private var _SyncAlt: ImageVector? = null
val Icons.Filled.SyncAlt: ImageVector
    get() = _SyncAlt ?: buildMaterialIcon(
        name = "Filled.SyncAlt",
    ) {
        iconPath() {
            moveTo(18f, 12f)
            lineToRelative(4f, -4f)
            lineToRelative(-4f, -4f)
            lineToRelative(0f, 3f)
            lineToRelative(-15f, 0f)
            lineToRelative(0f, 2f)
            lineToRelative(15f, 0f)
            close()
        }
        iconPath() {
            moveTo(6f, 12f)
            lineToRelative(-4f, 4f)
            lineToRelative(4f, 4f)
            lineToRelative(0f, -3f)
            lineToRelative(15f, 0f)
            lineToRelative(0f, -2f)
            lineToRelative(-15f, 0f)
            close()
        }
    }.also { _SyncAlt = it }

private var _SyncProblem: ImageVector? = null
val Icons.Filled.SyncProblem: ImageVector
    get() = _SyncProblem ?: buildMaterialIcon(
        name = "Filled.SyncProblem",
    ) {
        iconPath() {
            moveTo(3f, 12f)
            curveToRelative(0f, 2.21f, 0.91f, 4.2f, 2.36f, 5.64f)
            lineTo(3f, 20f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            lineToRelative(-2.24f, 2.24f)
            curveTo(5.68f, 15.15f, 5f, 13.66f, 5f, 12f)
            curveToRelative(0f, -2.61f, 1.67f, -4.83f, 4f, -5.65f)
            lineTo(9f, 4.26f)
            curveTo(5.55f, 5.15f, 3f, 8.27f, 3f, 12f)
            close()
            moveTo(11f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
            moveTo(21f, 4f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(6f)
            lineToRelative(2.24f, -2.24f)
            curveTo(18.32f, 8.85f, 19f, 10.34f, 19f, 12f)
            curveToRelative(0f, 2.61f, -1.67f, 4.83f, -4f, 5.65f)
            verticalLineToRelative(2.09f)
            curveToRelative(3.45f, -0.89f, 6f, -4.01f, 6f, -7.74f)
            curveToRelative(0f, -2.21f, -0.91f, -4.2f, -2.36f, -5.64f)
            lineTo(21f, 4f)
            close()
            moveTo(11f, 13f)
            horizontalLineToRelative(2f)
            lineTo(13f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _SyncProblem = it }

private var _SystemUpdate: ImageVector? = null
val Icons.Filled.SystemUpdate: ImageVector
    get() = _SystemUpdate ?: buildMaterialIcon(
        name = "Filled.SystemUpdate",
    ) {
        iconPath() {
            moveTo(17f, 1.01f)
            lineTo(7f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(19f, 3f)
            curveToRelative(0f, -1.1f, -0.9f, -1.99f, -2f, -1.99f)
            close()
            moveTo(17f, 19f)
            lineTo(7f, 19f)
            lineTo(7f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(14f)
            close()
            moveTo(16f, 13f)
            horizontalLineToRelative(-3f)
            lineTo(13f, 8f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            lineTo(8f, 13f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            close()
        }
    }.also { _SystemUpdate = it }

private var _Tab: ImageVector? = null
val Icons.Filled.Tab: ImageVector
    get() = _Tab ?: buildMaterialIcon(
        name = "Filled.Tab",
    ) {
        iconPath() {
            moveTo(21f, 3f)
            lineTo(3f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(18f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(23f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(21f, 19f)
            lineTo(3f, 19f)
            lineTo(3f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(10f)
            close()
        }
    }.also { _Tab = it }

private var _TabletAndroid: ImageVector? = null
val Icons.Filled.TabletAndroid: ImageVector
    get() = _TabletAndroid ?: buildMaterialIcon(
        name = "Filled.TabletAndroid",
    ) {
        iconPath() {
            moveTo(18f, 0f)
            horizontalLineTo(6f)
            curveTo(4.34f, 0f, 3f, 1.34f, 3f, 3f)
            verticalLineToRelative(18f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            horizontalLineToRelative(12f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            verticalLineTo(3f)
            curveTo(21f, 1.34f, 19.66f, 0f, 18f, 0f)
            close()
            moveTo(14f, 22f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(4f)
            verticalLineTo(22f)
            close()
            moveTo(19.25f, 19f)
            horizontalLineTo(4.75f)
            verticalLineTo(3f)
            horizontalLineToRelative(14.5f)
            verticalLineTo(19f)
            close()
        }
    }.also { _TabletAndroid = it }

private var _TextDecrease: ImageVector? = null
val Icons.Filled.TextDecrease: ImageVector
    get() = _TextDecrease ?: buildMaterialIcon(
        name = "Filled.TextDecrease",
    ) {
        iconPath() {
            moveTo(0.99f, 19f)
            horizontalLineToRelative(2.42f)
            lineToRelative(1.27f, -3.58f)
            horizontalLineToRelative(5.65f)
            lineTo(11.59f, 19f)
            horizontalLineToRelative(2.42f)
            lineTo(8.75f, 5f)
            horizontalLineToRelative(-2.5f)
            lineTo(0.99f, 19f)
            close()
            moveTo(5.41f, 13.39f)
            lineTo(7.44f, 7.6f)
            horizontalLineToRelative(0.12f)
            lineToRelative(2.03f, 5.79f)
            horizontalLineTo(5.41f)
            close()
            moveTo(23f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(-2f)
            horizontalLineTo(23f)
            close()
        }
    }.also { _TextDecrease = it }

private var _TextFields: ImageVector? = null
val Icons.Filled.TextFields: ImageVector
    get() = _TextFields ?: buildMaterialIcon(
        name = "Filled.TextFields",
    ) {
        iconPath() {
            moveTo(2.5f, 4f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(3f)
            verticalLineTo(7f)
            horizontalLineToRelative(5f)
            verticalLineTo(4f)
            horizontalLineTo(2.5f)
            close()
            moveTo(21.5f, 9f)
            horizontalLineToRelative(-9f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(7f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(3f)
            verticalLineTo(9f)
            close()
        }
    }.also { _TextFields = it }

private var _TextFormat: ImageVector? = null
val Icons.Filled.TextFormat: ImageVector
    get() = _TextFormat ?: buildMaterialIcon(
        name = "Filled.TextFormat",
    ) {
        iconPath() {
            moveTo(5f, 17f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(5f, 17f)
            close()
            moveTo(9.5f, 12.8f)
            horizontalLineToRelative(5f)
            lineToRelative(0.9f, 2.2f)
            horizontalLineToRelative(2.1f)
            lineTo(12.75f, 4f)
            horizontalLineToRelative(-1.5f)
            lineTo(6.5f, 15f)
            horizontalLineToRelative(2.1f)
            lineToRelative(0.9f, -2.2f)
            close()
            moveTo(12f, 5.98f)
            lineTo(13.87f, 11f)
            horizontalLineToRelative(-3.74f)
            lineTo(12f, 5.98f)
            close()
        }
    }.also { _TextFormat = it }

private var _TextIncrease: ImageVector? = null
val Icons.Filled.TextIncrease: ImageVector
    get() = _TextIncrease ?: buildMaterialIcon(
        name = "Filled.TextIncrease",
    ) {
        iconPath() {
            moveTo(0.99f, 19f)
            horizontalLineToRelative(2.42f)
            lineToRelative(1.27f, -3.58f)
            horizontalLineToRelative(5.65f)
            lineTo(11.59f, 19f)
            horizontalLineToRelative(2.42f)
            lineTo(8.75f, 5f)
            horizontalLineToRelative(-2.5f)
            lineTo(0.99f, 19f)
            close()
            moveTo(5.41f, 13.39f)
            lineTo(7.44f, 7.6f)
            horizontalLineToRelative(0.12f)
            lineToRelative(2.03f, 5.79f)
            horizontalLineTo(5.41f)
            close()
            moveTo(20f, 11f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(3f)
            verticalLineTo(8f)
            horizontalLineToRelative(2f)
            verticalLineTo(11f)
            close()
        }
    }.also { _TextIncrease = it }

private var _ThumbUp: ImageVector? = null
val Icons.Filled.ThumbUp: ImageVector
    get() = _ThumbUp ?: buildMaterialIcon(
        name = "Filled.ThumbUp",
    ) {
        iconPath() {
            moveTo(1f, 21f)
            horizontalLineToRelative(4f)
            lineTo(5f, 9f)
            lineTo(1f, 9f)
            verticalLineToRelative(12f)
            close()
            moveTo(23f, 10f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-6.31f)
            lineToRelative(0.95f, -4.57f)
            lineToRelative(0.03f, -0.32f)
            curveToRelative(0f, -0.41f, -0.17f, -0.79f, -0.44f, -1.06f)
            lineTo(14.17f, 1f)
            lineTo(7.59f, 7.59f)
            curveTo(7.22f, 7.95f, 7f, 8.45f, 7f, 9f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(9f)
            curveToRelative(0.83f, 0f, 1.54f, -0.5f, 1.84f, -1.22f)
            lineToRelative(3.02f, -7.05f)
            curveToRelative(0.09f, -0.23f, 0.14f, -0.47f, 0.14f, -0.73f)
            verticalLineToRelative(-2f)
            close()
        }
    }.also { _ThumbUp = it }

private var _Timeline: ImageVector? = null
val Icons.Filled.Timeline: ImageVector
    get() = _Timeline ?: buildMaterialIcon(
        name = "Filled.Timeline",
    ) {
        iconPath() {
            moveTo(23f, 8f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            curveToRelative(-0.18f, 0f, -0.35f, -0.02f, -0.51f, -0.07f)
            lineToRelative(-3.56f, 3.55f)
            curveTo(16.98f, 13.64f, 17f, 13.82f, 17f, 14f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
            curveToRelative(0f, -0.18f, 0.02f, -0.36f, 0.07f, -0.52f)
            lineToRelative(-2.55f, -2.55f)
            curveTo(10.36f, 10.98f, 10.18f, 11f, 10f, 11f)
            reflectiveCurveToRelative(-0.36f, -0.02f, -0.52f, -0.07f)
            lineToRelative(-4.55f, 4.56f)
            curveTo(4.98f, 15.65f, 5f, 15.82f, 5f, 16f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            curveToRelative(0.18f, 0f, 0.35f, 0.02f, 0.51f, 0.07f)
            lineToRelative(4.56f, -4.55f)
            curveTo(8.02f, 9.36f, 8f, 9.18f, 8f, 9f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            curveToRelative(0f, 0.18f, -0.02f, 0.36f, -0.07f, 0.52f)
            lineToRelative(2.55f, 2.55f)
            curveTo(14.64f, 12.02f, 14.82f, 12f, 15f, 12f)
            reflectiveCurveToRelative(0.36f, 0.02f, 0.52f, 0.07f)
            lineToRelative(3.55f, -3.56f)
            curveTo(19.02f, 8.35f, 19f, 8.18f, 19f, 8f)
            curveToRelative(0f, -1.1f, 0.9f, -2f, 2f, -2f)
            reflectiveCurveTo(23f, 6.9f, 23f, 8f)
            close()
        }
    }.also { _Timeline = it }

private var _Timer: ImageVector? = null
val Icons.Filled.Timer: ImageVector
    get() = _Timer ?: buildMaterialIcon(
        name = "Filled.Timer",
    ) {
        iconPath() {
            moveTo(9f, 1f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-6f)
            close()
        }
        iconPath() {
            moveTo(19.03f, 7.39f)
            lineToRelative(1.42f, -1.42f)
            curveToRelative(-0.43f, -0.51f, -0.9f, -0.99f, -1.41f, -1.41f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(16.07f, 4.74f, 14.12f, 4f, 12f, 4f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            curveToRelative(0f, 4.97f, 4.02f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            curveTo(21f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
            close()
            moveTo(13f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineTo(8f)
            horizontalLineToRelative(2f)
            verticalLineTo(14f)
            close()
        }
    }.also { _Timer = it }

private var _TouchApp: ImageVector? = null
val Icons.Filled.TouchApp: ImageVector
    get() = _TouchApp ?: buildMaterialIcon(
        name = "Filled.TouchApp",
    ) {
        iconPath() {
            moveTo(9f, 11.24f)
            verticalLineTo(7.5f)
            curveTo(9f, 6.12f, 10.12f, 5f, 11.5f, 5f)
            reflectiveCurveTo(14f, 6.12f, 14f, 7.5f)
            verticalLineToRelative(3.74f)
            curveToRelative(1.21f, -0.81f, 2f, -2.18f, 2f, -3.74f)
            curveTo(16f, 5.01f, 13.99f, 3f, 11.5f, 3f)
            reflectiveCurveTo(7f, 5.01f, 7f, 7.5f)
            curveTo(7f, 9.06f, 7.79f, 10.43f, 9f, 11.24f)
            close()
            moveTo(18.84f, 15.87f)
            lineToRelative(-4.54f, -2.26f)
            curveToRelative(-0.17f, -0.07f, -0.35f, -0.11f, -0.54f, -0.11f)
            horizontalLineTo(13f)
            verticalLineToRelative(-6f)
            curveTo(13f, 6.67f, 12.33f, 6f, 11.5f, 6f)
            reflectiveCurveTo(10f, 6.67f, 10f, 7.5f)
            verticalLineToRelative(10.74f)
            curveToRelative(-3.6f, -0.76f, -3.54f, -0.75f, -3.67f, -0.75f)
            curveToRelative(-0.31f, 0f, -0.59f, 0.13f, -0.79f, 0.33f)
            lineToRelative(-0.79f, 0.8f)
            lineToRelative(4.94f, 4.94f)
            curveTo(9.96f, 23.83f, 10.34f, 24f, 10.75f, 24f)
            horizontalLineToRelative(6.79f)
            curveToRelative(0.75f, 0f, 1.33f, -0.55f, 1.44f, -1.28f)
            lineToRelative(0.75f, -5.27f)
            curveToRelative(0.01f, -0.07f, 0.02f, -0.14f, 0.02f, -0.2f)
            curveTo(19.75f, 16.63f, 19.37f, 16.09f, 18.84f, 15.87f)
            close()
        }
    }.also { _TouchApp = it }

private var _Translate: ImageVector? = null
val Icons.Filled.Translate: ImageVector
    get() = _Translate ?: buildMaterialIcon(
        name = "Filled.Translate",
    ) {
        iconPath() {
            moveTo(12.87f, 15.07f)
            lineToRelative(-2.54f, -2.51f)
            lineToRelative(0.03f, -0.03f)
            curveToRelative(1.74f, -1.94f, 2.98f, -4.17f, 3.71f, -6.53f)
            lineTo(17f, 6f)
            lineTo(17f, 4f)
            horizontalLineToRelative(-7f)
            lineTo(10f, 2f)
            lineTo(8f, 2f)
            verticalLineToRelative(2f)
            lineTo(1f, 4f)
            verticalLineToRelative(1.99f)
            horizontalLineToRelative(11.17f)
            curveTo(11.5f, 7.92f, 10.44f, 9.75f, 9f, 11.35f)
            curveTo(8.07f, 10.32f, 7.3f, 9.19f, 6.69f, 8f)
            horizontalLineToRelative(-2f)
            curveToRelative(0.73f, 1.63f, 1.73f, 3.17f, 2.98f, 4.56f)
            lineToRelative(-5.09f, 5.02f)
            lineTo(4f, 19f)
            lineToRelative(5f, -5f)
            lineToRelative(3.11f, 3.11f)
            lineToRelative(0.76f, -2.04f)
            close()
            moveTo(18.5f, 10f)
            horizontalLineToRelative(-2f)
            lineTo(12f, 22f)
            horizontalLineToRelative(2f)
            lineToRelative(1.12f, -3f)
            horizontalLineToRelative(4.75f)
            lineTo(21f, 22f)
            horizontalLineToRelative(2f)
            lineToRelative(-4.5f, -12f)
            close()
            moveTo(15.88f, 17f)
            lineToRelative(1.62f, -4.33f)
            lineTo(19.12f, 17f)
            horizontalLineToRelative(-3.24f)
            close()
        }
    }.also { _Translate = it }

private var _TravelExplore: ImageVector? = null
val Icons.Filled.TravelExplore: ImageVector
    get() = _TravelExplore ?: buildMaterialIcon(
        name = "Filled.TravelExplore",
    ) {
        iconPath() {
            moveTo(19.3f, 16.9f)
            curveToRelative(0.4f, -0.7f, 0.7f, -1.5f, 0.7f, -2.4f)
            curveToRelative(0f, -2.5f, -2f, -4.5f, -4.5f, -4.5f)
            reflectiveCurveTo(11f, 12f, 11f, 14.5f)
            reflectiveCurveToRelative(2f, 4.5f, 4.5f, 4.5f)
            curveToRelative(0.9f, 0f, 1.7f, -0.3f, 2.4f, -0.7f)
            lineToRelative(3.2f, 3.2f)
            lineToRelative(1.4f, -1.4f)
            lineTo(19.3f, 16.9f)
            close()
            moveTo(15.5f, 17f)
            curveToRelative(-1.4f, 0f, -2.5f, -1.1f, -2.5f, -2.5f)
            reflectiveCurveToRelative(1.1f, -2.5f, 2.5f, -2.5f)
            reflectiveCurveToRelative(2.5f, 1.1f, 2.5f, 2.5f)
            reflectiveCurveTo(16.9f, 17f, 15.5f, 17f)
            close()
            moveTo(12f, 20f)
            verticalLineToRelative(2f)
            curveTo(6.48f, 22f, 2f, 17.52f, 2f, 12f)
            curveTo(2f, 6.48f, 6.48f, 2f, 12f, 2f)
            curveToRelative(4.84f, 0f, 8.87f, 3.44f, 9.8f, 8f)
            horizontalLineToRelative(-2.07f)
            curveToRelative(-0.64f, -2.46f, -2.4f, -4.47f, -4.73f, -5.41f)
            verticalLineTo(5f)
            curveToRelative(0f, 1.1f, -0.9f, 2f, -2f, 2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 0.55f, -0.45f, 1f, -1f, 1f)
            horizontalLineTo(8f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineTo(9f)
            lineToRelative(-4.79f, -4.79f)
            curveTo(4.08f, 10.79f, 4f, 11.38f, 4f, 12f)
            curveTo(4f, 16.41f, 7.59f, 20f, 12f, 20f)
            close()
        }
    }.also { _TravelExplore = it }

private var _TrendingUp: ImageVector? = null
val Icons.Filled.TrendingUp: ImageVector
    get() = _TrendingUp ?: buildMaterialIcon(
        name = "Filled.TrendingUp",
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

private var _Tune: ImageVector? = null
val Icons.Filled.Tune: ImageVector
    get() = _Tune ?: buildMaterialIcon(
        name = "Filled.Tune",
    ) {
        iconPath() {
            moveTo(3f, 17f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-2f)
            lineTo(3f, 17f)
            close()
            moveTo(3f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            lineTo(13f, 5f)
            lineTo(3f, 5f)
            close()
            moveTo(13f, 21f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            close()
            moveTo(7f, 9f)
            verticalLineToRelative(2f)
            lineTo(3f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(9f, 9f)
            lineTo(7f, 9f)
            close()
            moveTo(21f, 13f)
            verticalLineToRelative(-2f)
            lineTo(11f, 11f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(10f)
            close()
            moveTo(15f, 9f)
            horizontalLineToRelative(2f)
            lineTo(17f, 7f)
            horizontalLineToRelative(4f)
            lineTo(21f, 5f)
            horizontalLineToRelative(-4f)
            lineTo(17f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _Tune = it }

private var _Tv: ImageVector? = null
val Icons.Filled.Tv: ImageVector
    get() = _Tv ?: buildMaterialIcon(
        name = "Filled.Tv",
    ) {
        iconPath() {
            moveTo(21f, 3f)
            lineTo(3f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(5f)
            curveToRelative(1.1f, 0f, 1.99f, -0.9f, 1.99f, -2f)
            lineTo(23f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(21f, 17f)
            lineTo(3f, 17f)
            lineTo(3f, 5f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(12f)
            close()
        }
    }.also { _Tv = it }

private var _Update: ImageVector? = null
val Icons.Filled.Update: ImageVector
    get() = _Update ?: buildMaterialIcon(
        name = "Filled.Update",
    ) {
        iconPath() {
            moveTo(21f, 10.12f)
            horizontalLineToRelative(-6.78f)
            lineToRelative(2.74f, -2.82f)
            curveToRelative(-2.73f, -2.7f, -7.15f, -2.8f, -9.88f, -0.1f)
            curveToRelative(-2.73f, 2.71f, -2.73f, 7.08f, 0f, 9.79f)
            reflectiveCurveToRelative(7.15f, 2.71f, 9.88f, 0f)
            curveTo(18.32f, 15.65f, 19f, 14.08f, 19f, 12.1f)
            horizontalLineToRelative(2f)
            curveToRelative(0f, 1.98f, -0.88f, 4.55f, -2.64f, 6.29f)
            curveToRelative(-3.51f, 3.48f, -9.21f, 3.48f, -12.72f, 0f)
            curveToRelative(-3.5f, -3.47f, -3.53f, -9.11f, -0.02f, -12.58f)
            reflectiveCurveToRelative(9.14f, -3.47f, 12.65f, 0f)
            lineTo(21f, 3f)
            verticalLineTo(10.12f)
            close()
            moveTo(12.5f, 8f)
            verticalLineToRelative(4.25f)
            lineToRelative(3.5f, 2.08f)
            lineToRelative(-0.72f, 1.21f)
            lineTo(11f, 13f)
            verticalLineTo(8f)
            horizontalLineTo(12.5f)
            close()
        }
    }.also { _Update = it }

private var _Upload: ImageVector? = null
val Icons.Filled.Upload: ImageVector
    get() = _Upload ?: buildMaterialIcon(
        name = "Filled.Upload",
    ) {
        iconPath() {
            moveTo(5f, 20f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            horizontalLineTo(5f)
            verticalLineTo(20f)
            close()
            moveTo(5f, 10f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(4f)
            lineToRelative(-7f, -7f)
            lineTo(5f, 10f)
            close()
        }
    }.also { _Upload = it }

private var _Verified: ImageVector? = null
val Icons.Filled.Verified: ImageVector
    get() = _Verified ?: buildMaterialIcon(
        name = "Filled.Verified",
    ) {
        iconPath() {
            moveTo(23f, 12f)
            lineToRelative(-2.44f, -2.79f)
            lineToRelative(0.34f, -3.69f)
            lineToRelative(-3.61f, -0.82f)
            lineTo(15.4f, 1.5f)
            lineTo(12f, 2.96f)
            lineTo(8.6f, 1.5f)
            lineTo(6.71f, 4.69f)
            lineTo(3.1f, 5.5f)
            lineTo(3.44f, 9.2f)
            lineTo(1f, 12f)
            lineToRelative(2.44f, 2.79f)
            lineToRelative(-0.34f, 3.7f)
            lineToRelative(3.61f, 0.82f)
            lineTo(8.6f, 22.5f)
            lineToRelative(3.4f, -1.47f)
            lineToRelative(3.4f, 1.46f)
            lineToRelative(1.89f, -3.19f)
            lineToRelative(3.61f, -0.82f)
            lineToRelative(-0.34f, -3.69f)
            lineTo(23f, 12f)
            close()
            moveTo(10.09f, 16.72f)
            lineToRelative(-3.8f, -3.81f)
            lineToRelative(1.48f, -1.48f)
            lineToRelative(2.32f, 2.33f)
            lineToRelative(5.85f, -5.87f)
            lineToRelative(1.48f, 1.48f)
            lineTo(10.09f, 16.72f)
            close()
        }
    }.also { _Verified = it }

private var _ViewAgenda: ImageVector? = null
val Icons.Filled.ViewAgenda: ImageVector
    get() = _ViewAgenda ?: buildMaterialIcon(
        name = "Filled.ViewAgenda",
    ) {
        iconPath() {
            moveTo(19f, 13f)
            horizontalLineTo(5f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveTo(21f, 13.9f, 20.1f, 13f, 19f, 13f)
            close()
        }
        iconPath() {
            moveTo(19f, 3f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            close()
        }
    }.also { _ViewAgenda = it }

private var _Visibility: ImageVector? = null
val Icons.Filled.Visibility: ImageVector
    get() = _Visibility ?: buildMaterialIcon(
        name = "Filled.Visibility",
    ) {
        iconPath() {
            moveTo(12f, 4.5f)
            curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
            curveToRelative(1.73f, 4.39f, 6f, 7.5f, 11f, 7.5f)
            reflectiveCurveToRelative(9.27f, -3.11f, 11f, -7.5f)
            curveToRelative(-1.73f, -4.39f, -6f, -7.5f, -11f, -7.5f)
            close()
            moveTo(12f, 17f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
            reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
            reflectiveCurveToRelative(-2.24f, 5f, -5f, 5f)
            close()
            moveTo(12f, 9f)
            curveToRelative(-1.66f, 0f, -3f, 1.34f, -3f, 3f)
            reflectiveCurveToRelative(1.34f, 3f, 3f, 3f)
            reflectiveCurveToRelative(3f, -1.34f, 3f, -3f)
            reflectiveCurveToRelative(-1.34f, -3f, -3f, -3f)
            close()
        }
    }.also { _Visibility = it }

private var _VisibilityOff: ImageVector? = null
val Icons.Filled.VisibilityOff: ImageVector
    get() = _VisibilityOff ?: buildMaterialIcon(
        name = "Filled.VisibilityOff",
    ) {
        iconPath() {
            moveTo(12f, 7f)
            curveToRelative(2.76f, 0f, 5f, 2.24f, 5f, 5f)
            curveToRelative(0f, 0.65f, -0.13f, 1.26f, -0.36f, 1.83f)
            lineToRelative(2.92f, 2.92f)
            curveToRelative(1.51f, -1.26f, 2.7f, -2.89f, 3.43f, -4.75f)
            curveToRelative(-1.73f, -4.39f, -6f, -7.5f, -11f, -7.5f)
            curveToRelative(-1.4f, 0f, -2.74f, 0.25f, -3.98f, 0.7f)
            lineToRelative(2.16f, 2.16f)
            curveTo(10.74f, 7.13f, 11.35f, 7f, 12f, 7f)
            close()
            moveTo(2f, 4.27f)
            lineToRelative(2.28f, 2.28f)
            lineToRelative(0.46f, 0.46f)
            curveTo(3.08f, 8.3f, 1.78f, 10.02f, 1f, 12f)
            curveToRelative(1.73f, 4.39f, 6f, 7.5f, 11f, 7.5f)
            curveToRelative(1.55f, 0f, 3.03f, -0.3f, 4.38f, -0.84f)
            lineToRelative(0.42f, 0.42f)
            lineTo(19.73f, 22f)
            lineTo(21f, 20.73f)
            lineTo(3.27f, 3f)
            lineTo(2f, 4.27f)
            close()
            moveTo(7.53f, 9.8f)
            lineToRelative(1.55f, 1.55f)
            curveToRelative(-0.05f, 0.21f, -0.08f, 0.43f, -0.08f, 0.65f)
            curveToRelative(0f, 1.66f, 1.34f, 3f, 3f, 3f)
            curveToRelative(0.22f, 0f, 0.44f, -0.03f, 0.65f, -0.08f)
            lineToRelative(1.55f, 1.55f)
            curveToRelative(-0.67f, 0.33f, -1.41f, 0.53f, -2.2f, 0.53f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            curveToRelative(0f, -0.79f, 0.2f, -1.53f, 0.53f, -2.2f)
            close()
            moveTo(11.84f, 9.02f)
            lineToRelative(3.15f, 3.15f)
            lineToRelative(0.02f, -0.16f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            lineToRelative(-0.17f, 0.01f)
            close()
        }
    }.also { _VisibilityOff = it }

private var _VolumeUp: ImageVector? = null
val Icons.Filled.VolumeUp: ImageVector
    get() = _VolumeUp ?: buildMaterialIcon(
        name = "Filled.VolumeUp",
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

private var _VolunteerActivism: ImageVector? = null
val Icons.Filled.VolunteerActivism: ImageVector
    get() = _VolunteerActivism ?: buildMaterialIcon(
        name = "Filled.VolunteerActivism",
    ) {
        iconPath() {
            moveTo(1f, 11f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(-4f)
            close()
        }
        iconPath() {
            moveTo(16f, 3.25f)
            curveTo(16.65f, 2.49f, 17.66f, 2f, 18.7f, 2f)
            curveTo(20.55f, 2f, 22f, 3.45f, 22f, 5.3f)
            curveToRelative(0f, 2.27f, -2.91f, 4.9f, -6f, 7.7f)
            curveToRelative(-3.09f, -2.81f, -6f, -5.44f, -6f, -7.7f)
            curveTo(10f, 3.45f, 11.45f, 2f, 13.3f, 2f)
            curveTo(14.34f, 2f, 15.35f, 2.49f, 16f, 3.25f)
            close()
        }
        iconPath() {
            moveTo(20f, 17f)
            horizontalLineToRelative(-7f)
            lineToRelative(-2.09f, -0.73f)
            lineToRelative(0.33f, -0.94f)
            lineTo(13f, 16f)
            horizontalLineToRelative(2.82f)
            curveToRelative(0.65f, 0f, 1.18f, -0.53f, 1.18f, -1.18f)
            verticalLineToRelative(0f)
            curveToRelative(0f, -0.49f, -0.31f, -0.93f, -0.77f, -1.11f)
            lineTo(8.97f, 11f)
            horizontalLineTo(7f)
            verticalLineToRelative(9.02f)
            lineTo(14f, 22f)
            lineToRelative(8.01f, -3f)
            verticalLineToRelative(0f)
            curveTo(22f, 17.9f, 21.11f, 17f, 20f, 17f)
            close()
        }
    }.also { _VolunteerActivism = it }

private var _Warning: ImageVector? = null
val Icons.Filled.Warning: ImageVector
    get() = _Warning ?: buildMaterialIcon(
        name = "Filled.Warning",
    ) {
        iconPath() {
            moveTo(1f, 21f)
            horizontalLineToRelative(22f)
            lineTo(12f, 2f)
            lineTo(1f, 21f)
            close()
            moveTo(13f, 18f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            close()
            moveTo(13f, 14f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _Warning = it }

private var _Wifi: ImageVector? = null
val Icons.Filled.Wifi: ImageVector
    get() = _Wifi ?: buildMaterialIcon(
        name = "Filled.Wifi",
    ) {
        iconPath() {
            moveTo(1f, 9f)
            lineToRelative(2f, 2f)
            curveToRelative(4.97f, -4.97f, 13.03f, -4.97f, 18f, 0f)
            lineToRelative(2f, -2f)
            curveTo(16.93f, 2.93f, 7.08f, 2.93f, 1f, 9f)
            close()
            moveTo(9f, 17f)
            lineToRelative(3f, 3f)
            lineToRelative(3f, -3f)
            curveToRelative(-1.65f, -1.66f, -4.34f, -1.66f, -6f, 0f)
            close()
            moveTo(5f, 13f)
            lineToRelative(2f, 2f)
            curveToRelative(2.76f, -2.76f, 7.24f, -2.76f, 10f, 0f)
            lineToRelative(2f, -2f)
            curveTo(15.14f, 9.14f, 8.87f, 9.14f, 5f, 13f)
            close()
        }
    }.also { _Wifi = it }

private var _WifiOff: ImageVector? = null
val Icons.Filled.WifiOff: ImageVector
    get() = _WifiOff ?: buildMaterialIcon(
        name = "Filled.WifiOff",
    ) {
        iconPath() {
            moveTo(22.99f, 9f)
            curveTo(19.15f, 5.16f, 13.8f, 3.76f, 8.84f, 4.78f)
            lineToRelative(2.52f, 2.52f)
            curveToRelative(3.47f, -0.17f, 6.99f, 1.05f, 9.63f, 3.7f)
            lineToRelative(2f, -2f)
            close()
            moveTo(18.99f, 13f)
            curveToRelative(-1.29f, -1.29f, -2.84f, -2.13f, -4.49f, -2.56f)
            lineToRelative(3.53f, 3.53f)
            lineToRelative(0.96f, -0.97f)
            close()
            moveTo(2f, 3.05f)
            lineTo(5.07f, 6.1f)
            curveTo(3.6f, 6.82f, 2.22f, 7.78f, 1f, 9f)
            lineToRelative(1.99f, 2f)
            curveToRelative(1.24f, -1.24f, 2.67f, -2.16f, 4.2f, -2.77f)
            lineToRelative(2.24f, 2.24f)
            curveTo(7.81f, 10.89f, 6.27f, 11.73f, 5f, 13f)
            verticalLineToRelative(0.01f)
            lineTo(6.99f, 15f)
            curveToRelative(1.36f, -1.36f, 3.14f, -2.04f, 4.92f, -2.06f)
            lineTo(18.98f, 20f)
            lineToRelative(1.27f, -1.26f)
            lineTo(3.29f, 1.79f)
            lineTo(2f, 3.05f)
            close()
            moveTo(9f, 17f)
            lineToRelative(3f, 3f)
            lineToRelative(3f, -3f)
            curveToRelative(-1.65f, -1.66f, -4.34f, -1.66f, -6f, 0f)
            close()
        }
    }.also { _WifiOff = it }

private var _WorkspacePremium: ImageVector? = null
val Icons.Filled.WorkspacePremium: ImageVector
    get() = _WorkspacePremium ?: buildMaterialIcon(
        name = "Filled.WorkspacePremium",
    ) {
        iconPath() {
            moveTo(9.68f, 13.69f)
            lineTo(12f, 11.93f)
            lineToRelative(2.31f, 1.76f)
            lineToRelative(-0.88f, -2.85f)
            lineTo(15.75f, 9f)
            horizontalLineToRelative(-2.84f)
            lineTo(12f, 6.19f)
            lineTo(11.09f, 9f)
            horizontalLineTo(8.25f)
            lineToRelative(2.31f, 1.84f)
            lineTo(9.68f, 13.69f)
            close()
            moveTo(20f, 10f)
            curveToRelative(0f, -4.42f, -3.58f, -8f, -8f, -8f)
            reflectiveCurveToRelative(-8f, 3.58f, -8f, 8f)
            curveToRelative(0f, 2.03f, 0.76f, 3.87f, 2f, 5.28f)
            verticalLineTo(23f)
            lineToRelative(6f, -2f)
            lineToRelative(6f, 2f)
            verticalLineToRelative(-7.72f)
            curveTo(19.24f, 13.87f, 20f, 12.03f, 20f, 10f)
            close()
            moveTo(12f, 4f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            reflectiveCurveToRelative(-2.69f, 6f, -6f, 6f)
            reflectiveCurveToRelative(-6f, -2.69f, -6f, -6f)
            reflectiveCurveTo(8.69f, 4f, 12f, 4f)
            close()
        }
    }.also { _WorkspacePremium = it }

private var _ZoomIn: ImageVector? = null
val Icons.Filled.ZoomIn: ImageVector
    get() = _ZoomIn ?: buildMaterialIcon(
        name = "Filled.ZoomIn",
    ) {
        iconPath() {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineToRelative(0.27f, 0.28f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineToRelative(-4.99f, -5f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
        }
        iconPath() {
            moveTo(12f, 10f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineTo(9f)
            verticalLineToRelative(-2f)
            horizontalLineTo(7f)
            verticalLineTo(9f)
            horizontalLineToRelative(2f)
            verticalLineTo(7f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(1f)
            close()
        }
    }.also { _ZoomIn = it }

private var _ZoomOut: ImageVector? = null
val Icons.Filled.ZoomOut: ImageVector
    get() = _ZoomOut ?: buildMaterialIcon(
        name = "Filled.ZoomOut",
    ) {
        iconPath() {
            moveTo(15.5f, 14f)
            horizontalLineToRelative(-0.79f)
            lineToRelative(-0.28f, -0.27f)
            curveTo(15.41f, 12.59f, 16f, 11.11f, 16f, 9.5f)
            curveTo(16f, 5.91f, 13.09f, 3f, 9.5f, 3f)
            reflectiveCurveTo(3f, 5.91f, 3f, 9.5f)
            reflectiveCurveTo(5.91f, 16f, 9.5f, 16f)
            curveToRelative(1.61f, 0f, 3.09f, -0.59f, 4.23f, -1.57f)
            lineToRelative(0.27f, 0.28f)
            verticalLineToRelative(0.79f)
            lineToRelative(5f, 4.99f)
            lineTo(20.49f, 19f)
            lineToRelative(-4.99f, -5f)
            close()
            moveTo(9.5f, 14f)
            curveTo(7.01f, 14f, 5f, 11.99f, 5f, 9.5f)
            reflectiveCurveTo(7.01f, 5f, 9.5f, 5f)
            reflectiveCurveTo(14f, 7.01f, 14f, 9.5f)
            reflectiveCurveTo(11.99f, 14f, 9.5f, 14f)
            close()
            moveTo(7f, 9f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(1f)
            lineTo(7f, 10f)
            close()
        }
    }.also { _ZoomOut = it }

