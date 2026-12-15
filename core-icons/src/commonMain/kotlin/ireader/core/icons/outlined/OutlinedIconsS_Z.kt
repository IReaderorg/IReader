@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.outlined

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _Schedule: ImageVector? = null
val Icons.Outlined.Schedule: ImageVector
    get() = _Schedule ?: buildMaterialIcon(
        name = "Outlined.Schedule",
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
            moveTo(12.5f, 7f)
            lineTo(11f, 7f)
            verticalLineToRelative(6f)
            lineToRelative(5.25f, 3.15f)
            lineToRelative(0.75f, -1.23f)
            lineToRelative(-4.5f, -2.67f)
            close()
        }
    }.also { _Schedule = it }

private var _ScreenLockPortrait: ImageVector? = null
val Icons.Outlined.ScreenLockPortrait: ImageVector
    get() = _ScreenLockPortrait ?: buildMaterialIcon(
        name = "Outlined.ScreenLockPortrait",
    ) {
        iconPath() {
            moveTo(10f, 16f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            verticalLineToRelative(-1f)
            curveToRelative(0f, -1.11f, -0.9f, -2f, -2f, -2f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(1f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            close()
            moveTo(10.8f, 10f)
            curveToRelative(0f, -0.66f, 0.54f, -1.2f, 1.2f, -1.2f)
            reflectiveCurveToRelative(1.2f, 0.54f, 1.2f, 1.2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(-2.4f)
            verticalLineToRelative(-1f)
            close()
            moveTo(17f, 1f)
            lineTo(7f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(19f, 3f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(17f, 19f)
            lineTo(7f, 19f)
            lineTo(7f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(14f)
            close()
        }
    }.also { _ScreenLockPortrait = it }

private var _ScreenRotation: ImageVector? = null
val Icons.Outlined.ScreenRotation: ImageVector
    get() = _ScreenRotation ?: buildMaterialIcon(
        name = "Outlined.ScreenRotation",
    ) {
        iconPath() {
            moveTo(16.48f, 2.52f)
            curveToRelative(3.27f, 1.55f, 5.61f, 4.72f, 5.97f, 8.48f)
            horizontalLineToRelative(1.5f)
            curveTo(23.44f, 4.84f, 18.29f, 0f, 12f, 0f)
            lineToRelative(-0.66f, 0.03f)
            lineToRelative(3.81f, 3.81f)
            lineToRelative(1.33f, -1.32f)
            close()
            moveTo(10.23f, 1.75f)
            curveToRelative(-0.59f, -0.59f, -1.54f, -0.59f, -2.12f, 0f)
            lineTo(1.75f, 8.11f)
            curveToRelative(-0.59f, 0.59f, -0.59f, 1.54f, 0f, 2.12f)
            lineToRelative(12.02f, 12.02f)
            curveToRelative(0.59f, 0.59f, 1.54f, 0.59f, 2.12f, 0f)
            lineToRelative(6.36f, -6.36f)
            curveToRelative(0.59f, -0.59f, 0.59f, -1.54f, 0f, -2.12f)
            lineTo(10.23f, 1.75f)
            close()
            moveTo(14.83f, 21.19f)
            lineTo(2.81f, 9.17f)
            lineToRelative(6.36f, -6.36f)
            lineToRelative(12.02f, 12.02f)
            lineToRelative(-6.36f, 6.36f)
            close()
            moveTo(7.52f, 21.48f)
            curveTo(4.25f, 19.94f, 1.91f, 16.76f, 1.55f, 13f)
            lineTo(0.05f, 13f)
            curveTo(0.56f, 19.16f, 5.71f, 24f, 12f, 24f)
            lineToRelative(0.66f, -0.03f)
            lineToRelative(-3.81f, -3.81f)
            lineToRelative(-1.33f, 1.32f)
            close()
        }
    }.also { _ScreenRotation = it }

private var _Search: ImageVector? = null
val Icons.Outlined.Search: ImageVector
    get() = _Search ?: buildMaterialIcon(
        name = "Outlined.Search",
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
val Icons.Outlined.SearchOff: ImageVector
    get() = _SearchOff ?: buildMaterialIcon(
        name = "Outlined.SearchOff",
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
val Icons.Outlined.Security: ImageVector
    get() = _Security ?: buildMaterialIcon(
        name = "Outlined.Security",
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

private var _Settings: ImageVector? = null
val Icons.Outlined.Settings: ImageVector
    get() = _Settings ?: buildMaterialIcon(
        name = "Outlined.Settings",
    ) {
        iconPath() {
            moveTo(19.43f, 12.98f)
            curveToRelative(0.04f, -0.32f, 0.07f, -0.64f, 0.07f, -0.98f)
            curveToRelative(0f, -0.34f, -0.03f, -0.66f, -0.07f, -0.98f)
            lineToRelative(2.11f, -1.65f)
            curveToRelative(0.19f, -0.15f, 0.24f, -0.42f, 0.12f, -0.64f)
            lineToRelative(-2f, -3.46f)
            curveToRelative(-0.09f, -0.16f, -0.26f, -0.25f, -0.44f, -0.25f)
            curveToRelative(-0.06f, 0f, -0.12f, 0.01f, -0.17f, 0.03f)
            lineToRelative(-2.49f, 1f)
            curveToRelative(-0.52f, -0.4f, -1.08f, -0.73f, -1.69f, -0.98f)
            lineToRelative(-0.38f, -2.65f)
            curveTo(14.46f, 2.18f, 14.25f, 2f, 14f, 2f)
            horizontalLineToRelative(-4f)
            curveToRelative(-0.25f, 0f, -0.46f, 0.18f, -0.49f, 0.42f)
            lineToRelative(-0.38f, 2.65f)
            curveToRelative(-0.61f, 0.25f, -1.17f, 0.59f, -1.69f, 0.98f)
            lineToRelative(-2.49f, -1f)
            curveToRelative(-0.06f, -0.02f, -0.12f, -0.03f, -0.18f, -0.03f)
            curveToRelative(-0.17f, 0f, -0.34f, 0.09f, -0.43f, 0.25f)
            lineToRelative(-2f, 3.46f)
            curveToRelative(-0.13f, 0.22f, -0.07f, 0.49f, 0.12f, 0.64f)
            lineToRelative(2.11f, 1.65f)
            curveToRelative(-0.04f, 0.32f, -0.07f, 0.65f, -0.07f, 0.98f)
            curveToRelative(0f, 0.33f, 0.03f, 0.66f, 0.07f, 0.98f)
            lineToRelative(-2.11f, 1.65f)
            curveToRelative(-0.19f, 0.15f, -0.24f, 0.42f, -0.12f, 0.64f)
            lineToRelative(2f, 3.46f)
            curveToRelative(0.09f, 0.16f, 0.26f, 0.25f, 0.44f, 0.25f)
            curveToRelative(0.06f, 0f, 0.12f, -0.01f, 0.17f, -0.03f)
            lineToRelative(2.49f, -1f)
            curveToRelative(0.52f, 0.4f, 1.08f, 0.73f, 1.69f, 0.98f)
            lineToRelative(0.38f, 2.65f)
            curveToRelative(0.03f, 0.24f, 0.24f, 0.42f, 0.49f, 0.42f)
            horizontalLineToRelative(4f)
            curveToRelative(0.25f, 0f, 0.46f, -0.18f, 0.49f, -0.42f)
            lineToRelative(0.38f, -2.65f)
            curveToRelative(0.61f, -0.25f, 1.17f, -0.59f, 1.69f, -0.98f)
            lineToRelative(2.49f, 1f)
            curveToRelative(0.06f, 0.02f, 0.12f, 0.03f, 0.18f, 0.03f)
            curveToRelative(0.17f, 0f, 0.34f, -0.09f, 0.43f, -0.25f)
            lineToRelative(2f, -3.46f)
            curveToRelative(0.12f, -0.22f, 0.07f, -0.49f, -0.12f, -0.64f)
            lineToRelative(-2.11f, -1.65f)
            close()
            moveTo(17.45f, 11.27f)
            curveToRelative(0.04f, 0.31f, 0.05f, 0.52f, 0.05f, 0.73f)
            curveToRelative(0f, 0.21f, -0.02f, 0.43f, -0.05f, 0.73f)
            lineToRelative(-0.14f, 1.13f)
            lineToRelative(0.89f, 0.7f)
            lineToRelative(1.08f, 0.84f)
            lineToRelative(-0.7f, 1.21f)
            lineToRelative(-1.27f, -0.51f)
            lineToRelative(-1.04f, -0.42f)
            lineToRelative(-0.9f, 0.68f)
            curveToRelative(-0.43f, 0.32f, -0.84f, 0.56f, -1.25f, 0.73f)
            lineToRelative(-1.06f, 0.43f)
            lineToRelative(-0.16f, 1.13f)
            lineToRelative(-0.2f, 1.35f)
            horizontalLineToRelative(-1.4f)
            lineToRelative(-0.19f, -1.35f)
            lineToRelative(-0.16f, -1.13f)
            lineToRelative(-1.06f, -0.43f)
            curveToRelative(-0.43f, -0.18f, -0.83f, -0.41f, -1.23f, -0.71f)
            lineToRelative(-0.91f, -0.7f)
            lineToRelative(-1.06f, 0.43f)
            lineToRelative(-1.27f, 0.51f)
            lineToRelative(-0.7f, -1.21f)
            lineToRelative(1.08f, -0.84f)
            lineToRelative(0.89f, -0.7f)
            lineToRelative(-0.14f, -1.13f)
            curveToRelative(-0.03f, -0.31f, -0.05f, -0.54f, -0.05f, -0.74f)
            reflectiveCurveToRelative(0.02f, -0.43f, 0.05f, -0.73f)
            lineToRelative(0.14f, -1.13f)
            lineToRelative(-0.89f, -0.7f)
            lineToRelative(-1.08f, -0.84f)
            lineToRelative(0.7f, -1.21f)
            lineToRelative(1.27f, 0.51f)
            lineToRelative(1.04f, 0.42f)
            lineToRelative(0.9f, -0.68f)
            curveToRelative(0.43f, -0.32f, 0.84f, -0.56f, 1.25f, -0.73f)
            lineToRelative(1.06f, -0.43f)
            lineToRelative(0.16f, -1.13f)
            lineToRelative(0.2f, -1.35f)
            horizontalLineToRelative(1.39f)
            lineToRelative(0.19f, 1.35f)
            lineToRelative(0.16f, 1.13f)
            lineToRelative(1.06f, 0.43f)
            curveToRelative(0.43f, 0.18f, 0.83f, 0.41f, 1.23f, 0.71f)
            lineToRelative(0.91f, 0.7f)
            lineToRelative(1.06f, -0.43f)
            lineToRelative(1.27f, -0.51f)
            lineToRelative(0.7f, 1.21f)
            lineToRelative(-1.07f, 0.85f)
            lineToRelative(-0.89f, 0.7f)
            lineToRelative(0.14f, 1.13f)
            close()
            moveTo(12f, 8f)
            curveToRelative(-2.21f, 0f, -4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            close()
            moveTo(12f, 14f)
            curveToRelative(-1.1f, 0f, -2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            reflectiveCurveToRelative(2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            close()
        }
    }.also { _Settings = it }

private var _SettingsBackupRestore: ImageVector? = null
val Icons.Outlined.SettingsBackupRestore: ImageVector
    get() = _SettingsBackupRestore ?: buildMaterialIcon(
        name = "Outlined.SettingsBackupRestore",
    ) {
        iconPath() {
            moveTo(14f, 12f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            reflectiveCurveToRelative(2f, -0.9f, 2f, -2f)
            close()
            moveTo(12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            lineTo(0f, 12f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            lineTo(5f, 12f)
            curveToRelative(0f, -3.87f, 3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveToRelative(-3.13f, 7f, -7f, 7f)
            curveToRelative(-1.51f, 0f, -2.91f, -0.49f, -4.06f, -1.3f)
            lineToRelative(-1.42f, 1.44f)
            curveTo(8.04f, 20.3f, 9.94f, 21f, 12f, 21f)
            curveToRelative(4.97f, 0f, 9f, -4.03f, 9f, -9f)
            reflectiveCurveToRelative(-4.03f, -9f, -9f, -9f)
            close()
        }
    }.also { _SettingsBackupRestore = it }

private var _Share: ImageVector? = null
val Icons.Outlined.Share: ImageVector
    get() = _Share ?: buildMaterialIcon(
        name = "Outlined.Share",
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
            reflectiveCurveToRelative(2.92f, -1.31f, 2.92f, -2.92f)
            curveToRelative(0f, -1.61f, -1.31f, -2.92f, -2.92f, -2.92f)
            close()
            moveTo(18f, 4f)
            curveToRelative(0.55f, 0f, 1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            reflectiveCurveToRelative(-1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            close()
            moveTo(6f, 13f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
            moveTo(18f, 20.02f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            reflectiveCurveToRelative(1f, 0.45f, 1f, 1f)
            reflectiveCurveToRelative(-0.45f, 1f, -1f, 1f)
            close()
        }
    }.also { _Share = it }

private var _Shield: ImageVector? = null
val Icons.Outlined.Shield: ImageVector
    get() = _Shield ?: buildMaterialIcon(
        name = "Outlined.Shield",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            lineTo(4f, 5f)
            verticalLineToRelative(6.09f)
            curveToRelative(0f, 5.05f, 3.41f, 9.76f, 8f, 10.91f)
            curveToRelative(4.59f, -1.15f, 8f, -5.86f, 8f, -10.91f)
            verticalLineTo(5f)
            lineTo(12f, 2f)
            close()
            moveTo(18f, 11.09f)
            curveToRelative(0f, 4f, -2.55f, 7.7f, -6f, 8.83f)
            curveToRelative(-3.45f, -1.13f, -6f, -4.82f, -6f, -8.83f)
            verticalLineToRelative(-4.7f)
            lineToRelative(6f, -2.25f)
            lineToRelative(6f, 2.25f)
            verticalLineTo(11.09f)
            close()
        }
    }.also { _Shield = it }

private var _Shuffle: ImageVector? = null
val Icons.Outlined.Shuffle: ImageVector
    get() = _Shuffle ?: buildMaterialIcon(
        name = "Outlined.Shuffle",
    ) {
        iconPath() {
            moveTo(10.59f, 9.17f)
            lineTo(5.41f, 4f)
            lineTo(4f, 5.41f)
            lineToRelative(5.17f, 5.17f)
            lineToRelative(1.42f, -1.41f)
            close()
            moveTo(14.5f, 4f)
            lineToRelative(2.04f, 2.04f)
            lineTo(4f, 18.59f)
            lineTo(5.41f, 20f)
            lineTo(17.96f, 7.46f)
            lineTo(20f, 9.5f)
            lineTo(20f, 4f)
            horizontalLineToRelative(-5.5f)
            close()
            moveTo(14.83f, 13.41f)
            lineToRelative(-1.41f, 1.41f)
            lineToRelative(3.13f, 3.13f)
            lineTo(14.5f, 20f)
            lineTo(20f, 20f)
            verticalLineToRelative(-5.5f)
            lineToRelative(-2.04f, 2.04f)
            lineToRelative(-3.13f, -3.13f)
            close()
        }
    }.also { _Shuffle = it }

private var _SkipNext: ImageVector? = null
val Icons.Outlined.SkipNext: ImageVector
    get() = _SkipNext ?: buildMaterialIcon(
        name = "Outlined.SkipNext",
    ) {
        iconPath() {
            moveTo(6f, 18f)
            lineToRelative(8.5f, -6f)
            lineTo(6f, 6f)
            verticalLineToRelative(12f)
            close()
            moveTo(8f, 9.86f)
            lineTo(11.03f, 12f)
            lineTo(8f, 14.14f)
            lineTo(8f, 9.86f)
            close()
            moveTo(16f, 6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _SkipNext = it }

private var _SkipPrevious: ImageVector? = null
val Icons.Outlined.SkipPrevious: ImageVector
    get() = _SkipPrevious ?: buildMaterialIcon(
        name = "Outlined.SkipPrevious",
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
            lineToRelative(-8.5f, 6f)
            close()
            moveTo(16f, 14.14f)
            lineTo(12.97f, 12f)
            lineTo(16f, 9.86f)
            verticalLineToRelative(4.28f)
            close()
        }
    }.also { _SkipPrevious = it }

private var _Sort: ImageVector? = null
val Icons.Outlined.Sort: ImageVector
    get() = _Sort ?: buildMaterialIcon(
        name = "Outlined.Sort",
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

private var _Star: ImageVector? = null
val Icons.Outlined.Star: ImageVector
    get() = _Star ?: buildMaterialIcon(
        name = "Outlined.Star",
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
            lineTo(12f, 17.27f)
            close()
        }
    }.also { _Star = it }

private var _StarBorder: ImageVector? = null
val Icons.Outlined.StarBorder: ImageVector
    get() = _StarBorder ?: buildMaterialIcon(
        name = "Outlined.StarBorder",
    ) {
        iconPath() {
            moveTo(22f, 9.24f)
            lineToRelative(-7.19f, -0.62f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineToRelative(5.46f, 4.73f)
            lineTo(5.82f, 21f)
            lineTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineToRelative(-1.63f, -7.03f)
            lineTo(22f, 9.24f)
            close()
            moveTo(12f, 15.4f)
            lineToRelative(-3.76f, 2.27f)
            lineToRelative(1f, -4.28f)
            lineToRelative(-3.32f, -2.88f)
            lineToRelative(4.38f, -0.38f)
            lineTo(12f, 6.1f)
            lineToRelative(1.71f, 4.04f)
            lineToRelative(4.38f, 0.38f)
            lineToRelative(-3.32f, 2.88f)
            lineToRelative(1f, 4.28f)
            lineTo(12f, 15.4f)
            close()
        }
    }.also { _StarBorder = it }

private var _StarOutline: ImageVector? = null
val Icons.Outlined.StarOutline: ImageVector
    get() = _StarOutline ?: buildMaterialIcon(
        name = "Outlined.StarOutline",
    ) {
        iconPath() {
            moveTo(22f, 9.24f)
            lineToRelative(-7.19f, -0.62f)
            lineTo(12f, 2f)
            lineTo(9.19f, 8.63f)
            lineTo(2f, 9.24f)
            lineToRelative(5.46f, 4.73f)
            lineTo(5.82f, 21f)
            lineTo(12f, 17.27f)
            lineTo(18.18f, 21f)
            lineToRelative(-1.63f, -7.03f)
            lineTo(22f, 9.24f)
            close()
            moveTo(12f, 15.4f)
            lineToRelative(-3.76f, 2.27f)
            lineToRelative(1f, -4.28f)
            lineToRelative(-3.32f, -2.88f)
            lineToRelative(4.38f, -0.38f)
            lineTo(12f, 6.1f)
            lineToRelative(1.71f, 4.04f)
            lineToRelative(4.38f, 0.38f)
            lineToRelative(-3.32f, 2.88f)
            lineToRelative(1f, 4.28f)
            lineTo(12f, 15.4f)
            close()
        }
    }.also { _StarOutline = it }

private var _Stop: ImageVector? = null
val Icons.Outlined.Stop: ImageVector
    get() = _Stop ?: buildMaterialIcon(
        name = "Outlined.Stop",
    ) {
        iconPath() {
            moveTo(16f, 8f)
            verticalLineToRelative(8f)
            horizontalLineTo(8f)
            verticalLineTo(8f)
            horizontalLineToRelative(8f)
            moveToRelative(2f, -2f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            horizontalLineToRelative(12f)
            verticalLineTo(6f)
            close()
        }
    }.also { _Stop = it }

private var _Storage: ImageVector? = null
val Icons.Outlined.Storage: ImageVector
    get() = _Storage ?: buildMaterialIcon(
        name = "Outlined.Storage",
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

private var _Storefront: ImageVector? = null
val Icons.Outlined.Storefront: ImageVector
    get() = _Storefront ?: buildMaterialIcon(
        name = "Outlined.Storefront",
    ) {
        iconPath() {
            moveTo(21.9f, 8.89f)
            lineToRelative(-1.05f, -4.37f)
            curveToRelative(-0.22f, -0.9f, -1f, -1.52f, -1.91f, -1.52f)
            horizontalLineTo(5.05f)
            curveTo(4.15f, 3f, 3.36f, 3.63f, 3.15f, 4.52f)
            lineTo(2.1f, 8.89f)
            curveToRelative(-0.24f, 1.02f, -0.02f, 2.06f, 0.62f, 2.88f)
            curveTo(2.8f, 11.88f, 2.91f, 11.96f, 3f, 12.06f)
            verticalLineTo(19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-6.94f)
            curveToRelative(0.09f, -0.09f, 0.2f, -0.18f, 0.28f, -0.28f)
            curveTo(21.92f, 10.96f, 22.15f, 9.91f, 21.9f, 8.89f)
            close()
            moveTo(18.91f, 4.99f)
            lineToRelative(1.05f, 4.37f)
            curveToRelative(0.1f, 0.42f, 0.01f, 0.84f, -0.25f, 1.17f)
            curveTo(19.57f, 10.71f, 19.27f, 11f, 18.77f, 11f)
            curveToRelative(-0.61f, 0f, -1.14f, -0.49f, -1.21f, -1.14f)
            lineTo(16.98f, 5f)
            lineTo(18.91f, 4.99f)
            close()
            moveTo(13f, 5f)
            horizontalLineToRelative(1.96f)
            lineToRelative(0.54f, 4.52f)
            curveToRelative(0.05f, 0.39f, -0.07f, 0.78f, -0.33f, 1.07f)
            curveTo(14.95f, 10.85f, 14.63f, 11f, 14.22f, 11f)
            curveTo(13.55f, 11f, 13f, 10.41f, 13f, 9.69f)
            verticalLineTo(5f)
            close()
            moveTo(8.49f, 9.52f)
            lineTo(9.04f, 5f)
            horizontalLineTo(11f)
            verticalLineToRelative(4.69f)
            curveTo(11f, 10.41f, 10.45f, 11f, 9.71f, 11f)
            curveToRelative(-0.34f, 0f, -0.65f, -0.15f, -0.89f, -0.41f)
            curveTo(8.57f, 10.3f, 8.45f, 9.91f, 8.49f, 9.52f)
            close()
            moveTo(4.04f, 9.36f)
            lineTo(5.05f, 5f)
            horizontalLineToRelative(1.97f)
            lineTo(6.44f, 9.86f)
            curveTo(6.36f, 10.51f, 5.84f, 11f, 5.23f, 11f)
            curveToRelative(-0.49f, 0f, -0.8f, -0.29f, -0.93f, -0.47f)
            curveTo(4.03f, 10.21f, 3.94f, 9.78f, 4.04f, 9.36f)
            close()
            moveTo(5f, 19f)
            verticalLineToRelative(-6.03f)
            curveTo(5.08f, 12.98f, 5.15f, 13f, 5.23f, 13f)
            curveToRelative(0.87f, 0f, 1.66f, -0.36f, 2.24f, -0.95f)
            curveToRelative(0.6f, 0.6f, 1.4f, 0.95f, 2.31f, 0.95f)
            curveToRelative(0.87f, 0f, 1.65f, -0.36f, 2.23f, -0.93f)
            curveToRelative(0.59f, 0.57f, 1.39f, 0.93f, 2.29f, 0.93f)
            curveToRelative(0.84f, 0f, 1.64f, -0.35f, 2.24f, -0.95f)
            curveToRelative(0.58f, 0.59f, 1.37f, 0.95f, 2.24f, 0.95f)
            curveToRelative(0.08f, 0f, 0.15f, -0.02f, 0.23f, -0.03f)
            verticalLineTo(19f)
            horizontalLineTo(5f)
            close()
        }
    }.also { _Storefront = it }

private var _SwapHoriz: ImageVector? = null
val Icons.Outlined.SwapHoriz: ImageVector
    get() = _SwapHoriz ?: buildMaterialIcon(
        name = "Outlined.SwapHoriz",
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

private var _SwapVert: ImageVector? = null
val Icons.Outlined.SwapVert: ImageVector
    get() = _SwapVert ?: buildMaterialIcon(
        name = "Outlined.SwapVert",
    ) {
        iconPath() {
            moveTo(16f, 17.01f)
            lineTo(16f, 10f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(7.01f)
            horizontalLineToRelative(-3f)
            lineTo(15f, 21f)
            lineToRelative(4f, -3.99f)
            horizontalLineToRelative(-3f)
            close()
            moveTo(9f, 3f)
            lineTo(5f, 6.99f)
            horizontalLineToRelative(3f)
            lineTo(8f, 14f)
            horizontalLineToRelative(2f)
            lineTo(10f, 6.99f)
            horizontalLineToRelative(3f)
            lineTo(9f, 3f)
            close()
            moveTo(16f, 17.01f)
            lineTo(16f, 10f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(7.01f)
            horizontalLineToRelative(-3f)
            lineTo(15f, 21f)
            lineToRelative(4f, -3.99f)
            horizontalLineToRelative(-3f)
            close()
            moveTo(9f, 3f)
            lineTo(5f, 6.99f)
            horizontalLineToRelative(3f)
            lineTo(8f, 14f)
            horizontalLineToRelative(2f)
            lineTo(10f, 6.99f)
            horizontalLineToRelative(3f)
            lineTo(9f, 3f)
            close()
        }
    }.also { _SwapVert = it }

private var _Sync: ImageVector? = null
val Icons.Outlined.Sync: ImageVector
    get() = _Sync ?: buildMaterialIcon(
        name = "Outlined.Sync",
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

private var _SystemUpdate: ImageVector? = null
val Icons.Outlined.SystemUpdate: ImageVector
    get() = _SystemUpdate ?: buildMaterialIcon(
        name = "Outlined.SystemUpdate",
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

private var _ThumbUp: ImageVector? = null
val Icons.Outlined.ThumbUp: ImageVector
    get() = _ThumbUp ?: buildMaterialIcon(
        name = "Outlined.ThumbUp",
    ) {
        iconPath() {
            moveTo(9f, 21f)
            horizontalLineToRelative(9f)
            curveToRelative(0.83f, 0f, 1.54f, -0.5f, 1.84f, -1.22f)
            lineToRelative(3.02f, -7.05f)
            curveToRelative(0.09f, -0.23f, 0.14f, -0.47f, 0.14f, -0.73f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-6.31f)
            lineToRelative(0.95f, -4.57f)
            lineToRelative(0.03f, -0.32f)
            curveToRelative(0f, -0.41f, -0.17f, -0.79f, -0.44f, -1.06f)
            lineTo(14.17f, 1f)
            lineTo(7.58f, 7.59f)
            curveTo(7.22f, 7.95f, 7f, 8.45f, 7f, 9f)
            verticalLineToRelative(10f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(9f, 9f)
            lineToRelative(4.34f, -4.34f)
            lineTo(12f, 10f)
            horizontalLineToRelative(9f)
            verticalLineToRelative(2f)
            lineToRelative(-3f, 7f)
            horizontalLineTo(9f)
            verticalLineTo(9f)
            close()
            moveTo(1f, 9f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(12f)
            horizontalLineTo(1f)
            close()
        }
    }.also { _ThumbUp = it }

private var _Timer: ImageVector? = null
val Icons.Outlined.Timer: ImageVector
    get() = _Timer ?: buildMaterialIcon(
        name = "Outlined.Timer",
    ) {
        iconPath() {
            moveTo(15f, 1f)
            horizontalLineTo(9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6f)
            verticalLineTo(1f)
            close()
            moveTo(11f, 14f)
            horizontalLineToRelative(2f)
            verticalLineTo(8f)
            horizontalLineToRelative(-2f)
            verticalLineTo(14f)
            close()
            moveTo(19.03f, 7.39f)
            lineToRelative(1.42f, -1.42f)
            curveToRelative(-0.43f, -0.51f, -0.9f, -0.99f, -1.41f, -1.41f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(16.07f, 4.74f, 14.12f, 4f, 12f, 4f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.02f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            curveTo(21f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-3.87f, 0f, -7f, -3.13f, -7f, -7f)
            reflectiveCurveToRelative(3.13f, -7f, 7f, -7f)
            reflectiveCurveToRelative(7f, 3.13f, 7f, 7f)
            reflectiveCurveTo(15.87f, 20f, 12f, 20f)
            close()
        }
    }.also { _Timer = it }

private var _TouchApp: ImageVector? = null
val Icons.Outlined.TouchApp: ImageVector
    get() = _TouchApp ?: buildMaterialIcon(
        name = "Outlined.TouchApp",
    ) {
        iconPath() {
            moveTo(18.19f, 12.44f)
            lineToRelative(-3.24f, -1.62f)
            curveToRelative(1.29f, -1f, 2.12f, -2.56f, 2.12f, -4.32f)
            curveToRelative(0f, -3.03f, -2.47f, -5.5f, -5.5f, -5.5f)
            reflectiveCurveToRelative(-5.5f, 2.47f, -5.5f, 5.5f)
            curveToRelative(0f, 2.13f, 1.22f, 3.98f, 3f, 4.89f)
            verticalLineToRelative(3.26f)
            curveToRelative(-2.15f, -0.46f, -2.02f, -0.44f, -2.26f, -0.44f)
            curveToRelative(-0.53f, 0f, -1.03f, 0.21f, -1.41f, 0.59f)
            lineTo(4f, 16.22f)
            lineToRelative(5.09f, 5.09f)
            curveTo(9.52f, 21.75f, 10.12f, 22f, 10.74f, 22f)
            horizontalLineToRelative(6.3f)
            curveToRelative(0.98f, 0f, 1.81f, -0.7f, 1.97f, -1.67f)
            lineToRelative(0.8f, -4.71f)
            curveTo(20.03f, 14.32f, 19.38f, 13.04f, 18.19f, 12.44f)
            close()
            moveTo(17.84f, 15.29f)
            lineTo(17.04f, 20f)
            horizontalLineToRelative(-6.3f)
            curveToRelative(-0.09f, 0f, -0.17f, -0.04f, -0.24f, -0.1f)
            lineToRelative(-3.68f, -3.68f)
            lineToRelative(4.25f, 0.89f)
            verticalLineTo(6.5f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            curveToRelative(0.28f, 0f, 0.5f, 0.22f, 0.5f, 0.5f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(1.76f)
            lineToRelative(3.46f, 1.73f)
            curveTo(17.69f, 14.43f, 17.91f, 14.86f, 17.84f, 15.29f)
            close()
            moveTo(8.07f, 6.5f)
            curveToRelative(0f, -1.93f, 1.57f, -3.5f, 3.5f, -3.5f)
            reflectiveCurveToRelative(3.5f, 1.57f, 3.5f, 3.5f)
            curveToRelative(0f, 0.95f, -0.38f, 1.81f, -1f, 2.44f)
            verticalLineTo(6.5f)
            curveToRelative(0f, -1.38f, -1.12f, -2.5f, -2.5f, -2.5f)
            curveToRelative(-1.38f, 0f, -2.5f, 1.12f, -2.5f, 2.5f)
            verticalLineToRelative(2.44f)
            curveTo(8.45f, 8.31f, 8.07f, 7.45f, 8.07f, 6.5f)
            close()
        }
    }.also { _TouchApp = it }

private var _Translate: ImageVector? = null
val Icons.Outlined.Translate: ImageVector
    get() = _Translate ?: buildMaterialIcon(
        name = "Outlined.Translate",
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

private var _Tune: ImageVector? = null
val Icons.Outlined.Tune: ImageVector
    get() = _Tune ?: buildMaterialIcon(
        name = "Outlined.Tune",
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

private var _Update: ImageVector? = null
val Icons.Outlined.Update: ImageVector
    get() = _Update ?: buildMaterialIcon(
        name = "Outlined.Update",
    ) {
        iconPath() {
            moveTo(11f, 8f)
            verticalLineToRelative(5f)
            lineToRelative(4.25f, 2.52f)
            lineToRelative(0.77f, -1.28f)
            lineToRelative(-3.52f, -2.09f)
            verticalLineTo(8f)
            horizontalLineTo(11f)
            close()
            moveTo(21f, 10f)
            verticalLineTo(3f)
            lineToRelative(-2.64f, 2.64f)
            curveTo(16.74f, 4.01f, 14.49f, 3f, 12f, 3f)
            curveToRelative(-4.97f, 0f, -9f, 4.03f, -9f, 9f)
            reflectiveCurveToRelative(4.03f, 9f, 9f, 9f)
            reflectiveCurveToRelative(9f, -4.03f, 9f, -9f)
            horizontalLineToRelative(-2f)
            curveToRelative(0f, 3.86f, -3.14f, 7f, -7f, 7f)
            reflectiveCurveToRelative(-7f, -3.14f, -7f, -7f)
            reflectiveCurveToRelative(3.14f, -7f, 7f, -7f)
            curveToRelative(1.93f, 0f, 3.68f, 0.79f, 4.95f, 2.05f)
            lineTo(14f, 10f)
            horizontalLineTo(21f)
            close()
        }
    }.also { _Update = it }

private var _Vibration: ImageVector? = null
val Icons.Outlined.Vibration: ImageVector
    get() = _Vibration ?: buildMaterialIcon(
        name = "Outlined.Vibration",
    ) {
        iconPath() {
            moveTo(0f, 15f)
            horizontalLineToRelative(2f)
            lineTo(2f, 9f)
            lineTo(0f, 9f)
            verticalLineToRelative(6f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            lineTo(5f, 7f)
            lineTo(3f, 7f)
            verticalLineToRelative(10f)
            close()
            moveTo(22f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            lineTo(24f, 9f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(19f, 17f)
            horizontalLineToRelative(2f)
            lineTo(21f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(10f)
            close()
            moveTo(16.5f, 3f)
            horizontalLineToRelative(-9f)
            curveTo(6.67f, 3f, 6f, 3.67f, 6f, 4.5f)
            verticalLineToRelative(15f)
            curveToRelative(0f, 0.83f, 0.67f, 1.5f, 1.5f, 1.5f)
            horizontalLineToRelative(9f)
            curveToRelative(0.83f, 0f, 1.5f, -0.67f, 1.5f, -1.5f)
            verticalLineToRelative(-15f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            close()
            moveTo(16f, 19f)
            lineTo(8f, 19f)
            lineTo(8f, 5f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(14f)
            close()
        }
    }.also { _Vibration = it }

private var _ViewCarousel: ImageVector? = null
val Icons.Outlined.ViewCarousel: ImageVector
    get() = _ViewCarousel ?: buildMaterialIcon(
        name = "Outlined.ViewCarousel",
    ) {
        iconPath() {
            moveTo(2f, 7f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(10f)
            horizontalLineTo(2f)
            verticalLineTo(7f)
            close()
            moveTo(7f, 19f)
            horizontalLineToRelative(10f)
            verticalLineTo(5f)
            horizontalLineTo(7f)
            verticalLineTo(19f)
            close()
            moveTo(9f, 7f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(10f)
            horizontalLineTo(9f)
            verticalLineTo(7f)
            close()
            moveTo(18f, 7f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(10f)
            horizontalLineToRelative(-4f)
            verticalLineTo(7f)
            close()
        }
    }.also { _ViewCarousel = it }

private var _ViewColumn: ImageVector? = null
val Icons.Outlined.ViewColumn: ImageVector
    get() = _ViewColumn ?: buildMaterialIcon(
        name = "Outlined.ViewColumn",
    ) {
        iconPath() {
            moveTo(3f, 5f)
            verticalLineToRelative(14f)
            horizontalLineToRelative(18f)
            verticalLineTo(5f)
            horizontalLineTo(3f)
            close()
            moveTo(8.33f, 17f)
            horizontalLineTo(5f)
            verticalLineTo(7f)
            horizontalLineToRelative(3.33f)
            verticalLineTo(17f)
            close()
            moveTo(13.67f, 17f)
            horizontalLineToRelative(-3.33f)
            verticalLineTo(7f)
            horizontalLineToRelative(3.33f)
            verticalLineTo(17f)
            close()
            moveTo(19f, 17f)
            horizontalLineToRelative(-3.33f)
            verticalLineTo(7f)
            horizontalLineTo(19f)
            verticalLineTo(17f)
            close()
        }
    }.also { _ViewColumn = it }

private var _ViewHeadline: ImageVector? = null
val Icons.Outlined.ViewHeadline: ImageVector
    get() = _ViewHeadline ?: buildMaterialIcon(
        name = "Outlined.ViewHeadline",
    ) {
        iconPath() {
            moveTo(4f, 15f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            lineTo(4f, 13f)
            verticalLineToRelative(2f)
            close()
            moveTo(4f, 19f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            lineTo(4f, 17f)
            verticalLineToRelative(2f)
            close()
            moveTo(4f, 11f)
            horizontalLineToRelative(16f)
            lineTo(20f, 9f)
            lineTo(4f, 9f)
            verticalLineToRelative(2f)
            close()
            moveTo(4f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            lineTo(20f, 5f)
            lineTo(4f, 5f)
            close()
        }
    }.also { _ViewHeadline = it }

private var _Visibility: ImageVector? = null
val Icons.Outlined.Visibility: ImageVector
    get() = _Visibility ?: buildMaterialIcon(
        name = "Outlined.Visibility",
    ) {
        iconPath() {
            moveTo(12f, 6f)
            curveToRelative(3.79f, 0f, 7.17f, 2.13f, 8.82f, 5.5f)
            curveTo(19.17f, 14.87f, 15.79f, 17f, 12f, 17f)
            reflectiveCurveToRelative(-7.17f, -2.13f, -8.82f, -5.5f)
            curveTo(4.83f, 8.13f, 8.21f, 6f, 12f, 6f)
            moveToRelative(0f, -2f)
            curveTo(7f, 4f, 2.73f, 7.11f, 1f, 11.5f)
            curveTo(2.73f, 15.89f, 7f, 19f, 12f, 19f)
            reflectiveCurveToRelative(9.27f, -3.11f, 11f, -7.5f)
            curveTo(21.27f, 7.11f, 17f, 4f, 12f, 4f)
            close()
            moveTo(12f, 9f)
            curveToRelative(1.38f, 0f, 2.5f, 1.12f, 2.5f, 2.5f)
            reflectiveCurveTo(13.38f, 14f, 12f, 14f)
            reflectiveCurveToRelative(-2.5f, -1.12f, -2.5f, -2.5f)
            reflectiveCurveTo(10.62f, 9f, 12f, 9f)
            moveToRelative(0f, -2f)
            curveToRelative(-2.48f, 0f, -4.5f, 2.02f, -4.5f, 4.5f)
            reflectiveCurveTo(9.52f, 16f, 12f, 16f)
            reflectiveCurveToRelative(4.5f, -2.02f, 4.5f, -4.5f)
            reflectiveCurveTo(14.48f, 7f, 12f, 7f)
            close()
        }
    }.also { _Visibility = it }

private var _VisibilityOff: ImageVector? = null
val Icons.Outlined.VisibilityOff: ImageVector
    get() = _VisibilityOff ?: buildMaterialIcon(
        name = "Outlined.VisibilityOff",
    ) {
        iconPath() {
            moveTo(12f, 6f)
            curveToRelative(3.79f, 0f, 7.17f, 2.13f, 8.82f, 5.5f)
            curveToRelative(-0.59f, 1.22f, -1.42f, 2.27f, -2.41f, 3.12f)
            lineToRelative(1.41f, 1.41f)
            curveToRelative(1.39f, -1.23f, 2.49f, -2.77f, 3.18f, -4.53f)
            curveTo(21.27f, 7.11f, 17f, 4f, 12f, 4f)
            curveToRelative(-1.27f, 0f, -2.49f, 0.2f, -3.64f, 0.57f)
            lineToRelative(1.65f, 1.65f)
            curveTo(10.66f, 6.09f, 11.32f, 6f, 12f, 6f)
            close()
            moveTo(10.93f, 7.14f)
            lineTo(13f, 9.21f)
            curveToRelative(0.57f, 0.25f, 1.03f, 0.71f, 1.28f, 1.28f)
            lineToRelative(2.07f, 2.07f)
            curveToRelative(0.08f, -0.34f, 0.14f, -0.7f, 0.14f, -1.07f)
            curveTo(16.5f, 9.01f, 14.48f, 7f, 12f, 7f)
            curveToRelative(-0.37f, 0f, -0.72f, 0.05f, -1.07f, 0.14f)
            close()
            moveTo(2.01f, 3.87f)
            lineToRelative(2.68f, 2.68f)
            curveTo(3.06f, 7.83f, 1.77f, 9.53f, 1f, 11.5f)
            curveTo(2.73f, 15.89f, 7f, 19f, 12f, 19f)
            curveToRelative(1.52f, 0f, 2.98f, -0.29f, 4.32f, -0.82f)
            lineToRelative(3.42f, 3.42f)
            lineToRelative(1.41f, -1.41f)
            lineTo(3.42f, 2.45f)
            lineTo(2.01f, 3.87f)
            close()
            moveTo(9.51f, 11.37f)
            lineToRelative(2.61f, 2.61f)
            curveToRelative(-0.04f, 0.01f, -0.08f, 0.02f, -0.12f, 0.02f)
            curveToRelative(-1.38f, 0f, -2.5f, -1.12f, -2.5f, -2.5f)
            curveToRelative(0f, -0.05f, 0.01f, -0.08f, 0.01f, -0.13f)
            close()
            moveTo(6.11f, 7.97f)
            lineToRelative(1.75f, 1.75f)
            curveToRelative(-0.23f, 0.55f, -0.36f, 1.15f, -0.36f, 1.78f)
            curveToRelative(0f, 2.48f, 2.02f, 4.5f, 4.5f, 4.5f)
            curveToRelative(0.63f, 0f, 1.23f, -0.13f, 1.77f, -0.36f)
            lineToRelative(0.98f, 0.98f)
            curveToRelative(-0.88f, 0.24f, -1.8f, 0.38f, -2.75f, 0.38f)
            curveToRelative(-3.79f, 0f, -7.17f, -2.13f, -8.82f, -5.5f)
            curveToRelative(0.7f, -1.43f, 1.72f, -2.61f, 2.93f, -3.53f)
            close()
        }
    }.also { _VisibilityOff = it }

private var _Warning: ImageVector? = null
val Icons.Outlined.Warning: ImageVector
    get() = _Warning ?: buildMaterialIcon(
        name = "Outlined.Warning",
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
val Icons.Outlined.Wifi: ImageVector
    get() = _Wifi ?: buildMaterialIcon(
        name = "Outlined.Wifi",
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
val Icons.Outlined.WifiOff: ImageVector
    get() = _WifiOff ?: buildMaterialIcon(
        name = "Outlined.WifiOff",
    ) {
        iconPath() {
            moveTo(21f, 11f)
            lineToRelative(2f, -2f)
            curveToRelative(-3.73f, -3.73f, -8.87f, -5.15f, -13.7f, -4.31f)
            lineToRelative(2.58f, 2.58f)
            curveToRelative(3.3f, -0.02f, 6.61f, 1.22f, 9.12f, 3.73f)
            close()
            moveTo(19f, 13f)
            curveToRelative(-1.08f, -1.08f, -2.36f, -1.85f, -3.72f, -2.33f)
            lineToRelative(3.02f, 3.02f)
            lineToRelative(0.7f, -0.69f)
            close()
            moveTo(9f, 17f)
            lineToRelative(3f, 3f)
            lineToRelative(3f, -3f)
            curveToRelative(-1.65f, -1.66f, -4.34f, -1.66f, -6f, 0f)
            close()
            moveTo(3.41f, 1.64f)
            lineTo(2f, 3.05f)
            lineTo(5.05f, 6.1f)
            curveTo(3.59f, 6.83f, 2.22f, 7.79f, 1f, 9f)
            lineToRelative(2f, 2f)
            curveToRelative(1.23f, -1.23f, 2.65f, -2.16f, 4.17f, -2.78f)
            lineToRelative(2.24f, 2.24f)
            curveTo(7.79f, 10.89f, 6.27f, 11.74f, 5f, 13f)
            lineToRelative(2f, 2f)
            curveToRelative(1.35f, -1.35f, 3.11f, -2.04f, 4.89f, -2.06f)
            lineToRelative(7.08f, 7.08f)
            lineToRelative(1.41f, -1.41f)
            lineTo(3.41f, 1.64f)
            close()
        }
    }.also { _WifiOff = it }

private var _ZoomIn: ImageVector? = null
val Icons.Outlined.ZoomIn: ImageVector
    get() = _ZoomIn ?: buildMaterialIcon(
        name = "Outlined.ZoomIn",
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
            moveTo(10f, 7f)
            lineTo(9f, 7f)
            verticalLineToRelative(2f)
            lineTo(7f, 9f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            lineTo(12f, 9f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _ZoomIn = it }

private var _ZoomOutMap: ImageVector? = null
val Icons.Outlined.ZoomOutMap: ImageVector
    get() = _ZoomOutMap ?: buildMaterialIcon(
        name = "Outlined.ZoomOutMap",
    ) {
        iconPath() {
            moveTo(15f, 3f)
            lineToRelative(2.3f, 2.3f)
            lineToRelative(-2.89f, 2.87f)
            lineToRelative(1.42f, 1.42f)
            lineTo(18.7f, 6.7f)
            lineTo(21f, 9f)
            lineTo(21f, 3f)
            horizontalLineToRelative(-6f)
            close()
            moveTo(3f, 9f)
            lineToRelative(2.3f, -2.3f)
            lineToRelative(2.87f, 2.89f)
            lineToRelative(1.42f, -1.42f)
            lineTo(6.7f, 5.3f)
            lineTo(9f, 3f)
            lineTo(3f, 3f)
            verticalLineToRelative(6f)
            close()
            moveTo(9f, 21f)
            lineToRelative(-2.3f, -2.3f)
            lineToRelative(2.89f, -2.87f)
            lineToRelative(-1.42f, -1.42f)
            lineTo(5.3f, 17.3f)
            lineTo(3f, 15f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(6f)
            close()
            moveTo(21f, 15f)
            lineToRelative(-2.3f, 2.3f)
            lineToRelative(-2.87f, -2.89f)
            lineToRelative(-1.42f, 1.42f)
            lineToRelative(2.89f, 2.87f)
            lineTo(15f, 21f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(-6f)
            close()
        }
    }.also { _ZoomOutMap = it }

