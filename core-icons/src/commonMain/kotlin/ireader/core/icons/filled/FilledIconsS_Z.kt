@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.filled

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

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

