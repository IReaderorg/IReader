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

