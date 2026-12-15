@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.outlined

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _AccountCircle: ImageVector? = null
val Icons.Outlined.AccountCircle: ImageVector
    get() = _AccountCircle ?: buildMaterialIcon(
        name = "Outlined.AccountCircle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(7.35f, 18.5f)
            curveTo(8.66f, 17.56f, 10.26f, 17f, 12f, 17f)
            reflectiveCurveToRelative(3.34f, 0.56f, 4.65f, 1.5f)
            curveTo(15.34f, 19.44f, 13.74f, 20f, 12f, 20f)
            reflectiveCurveTo(8.66f, 19.44f, 7.35f, 18.5f)
            close()
            moveTo(18.14f, 17.12f)
            lineTo(18.14f, 17.12f)
            curveTo(16.45f, 15.8f, 14.32f, 15f, 12f, 15f)
            reflectiveCurveToRelative(-4.45f, 0.8f, -6.14f, 2.12f)
            lineToRelative(0f, 0f)
            curveTo(4.7f, 15.73f, 4f, 13.95f, 4f, 12f)
            curveToRelative(0f, -4.42f, 3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            curveTo(20f, 13.95f, 19.3f, 15.73f, 18.14f, 17.12f)
            close()
        }
        iconPath() {
            moveTo(12f, 6f)
            curveToRelative(-1.93f, 0f, -3.5f, 1.57f, -3.5f, 3.5f)
            reflectiveCurveTo(10.07f, 13f, 12f, 13f)
            reflectiveCurveToRelative(3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(13.93f, 6f, 12f, 6f)
            close()
            moveTo(12f, 11f)
            curveToRelative(-0.83f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(11.17f, 8f, 12f, 8f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(12.83f, 11f, 12f, 11f)
            close()
        }
    }.also { _AccountCircle = it }

private var _AddPhotoAlternate: ImageVector? = null
val Icons.Outlined.AddPhotoAlternate: ImageVector
    get() = _AddPhotoAlternate ?: buildMaterialIcon(
        name = "Outlined.AddPhotoAlternate",
    ) {
        iconPath() {
            moveTo(18f, 20f)
            lineTo(4f, 20f)
            lineTo(4f, 6f)
            horizontalLineToRelative(9f)
            lineTo(13f, 4f)
            lineTo(4f, 4f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-9f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(9f)
            close()
            moveTo(10.21f, 16.83f)
            lineToRelative(-1.96f, -2.36f)
            lineTo(5.5f, 18f)
            horizontalLineToRelative(11f)
            lineToRelative(-3.54f, -4.71f)
            close()
            moveTo(20f, 4f)
            lineTo(20f, 1f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            curveToRelative(0.01f, 0.01f, 0f, 2f, 0f, 2f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(2.99f)
            curveToRelative(0.01f, 0.01f, 2f, 0f, 2f, 0f)
            lineTo(20f, 6f)
            horizontalLineToRelative(3f)
            lineTo(23f, 4f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _AddPhotoAlternate = it }

private var _AdminPanelSettings: ImageVector? = null
val Icons.Outlined.AdminPanelSettings: ImageVector
    get() = _AdminPanelSettings ?: buildMaterialIcon(
        name = "Outlined.AdminPanelSettings",
    ) {
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(17f, 15.5f)
            moveToRelative(-1.12f, 0f)
            arcToRelative(1.12f, 1.12f, 0f, true, true, 2.24f, 0f)
            arcToRelative(1.12f, 1.12f, 0f, true, true, -2.24f, 0f)
        }
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(17f, 17.5f)
            curveToRelative(-0.73f, 0f, -2.19f, 0.36f, -2.24f, 1.08f)
            curveToRelative(0.5f, 0.71f, 1.32f, 1.17f, 2.24f, 1.17f)
            reflectiveCurveToRelative(1.74f, -0.46f, 2.24f, -1.17f)
            curveTo(19.19f, 17.86f, 17.73f, 17.5f, 17f, 17.5f)
            close()
        }
        iconPath(pathFillType = PathFillType.EvenOdd) {
            moveTo(18f, 11.09f)
            verticalLineTo(6.27f)
            lineTo(10.5f, 3f)
            lineTo(3f, 6.27f)
            verticalLineToRelative(4.91f)
            curveToRelative(0f, 4.54f, 3.2f, 8.79f, 7.5f, 9.82f)
            curveToRelative(0.55f, -0.13f, 1.08f, -0.32f, 1.6f, -0.55f)
            curveTo(13.18f, 21.99f, 14.97f, 23f, 17f, 23f)
            curveToRelative(3.31f, 0f, 6f, -2.69f, 6f, -6f)
            curveTo(23f, 14.03f, 20.84f, 11.57f, 18f, 11.09f)
            close()
            moveTo(11f, 17f)
            curveToRelative(0f, 0.56f, 0.08f, 1.11f, 0.23f, 1.62f)
            curveToRelative(-0.24f, 0.11f, -0.48f, 0.22f, -0.73f, 0.3f)
            curveToRelative(-3.17f, -1f, -5.5f, -4.24f, -5.5f, -7.74f)
            verticalLineToRelative(-3.6f)
            lineToRelative(5.5f, -2.4f)
            lineToRelative(5.5f, 2.4f)
            verticalLineToRelative(3.51f)
            curveTo(13.16f, 11.57f, 11f, 14.03f, 11f, 17f)
            close()
            moveTo(17f, 21f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            curveToRelative(0f, -2.21f, 1.79f, -4f, 4f, -4f)
            reflectiveCurveToRelative(4f, 1.79f, 4f, 4f)
            curveTo(21f, 19.21f, 19.21f, 21f, 17f, 21f)
            close()
        }
    }.also { _AdminPanelSettings = it }

private var _Analytics: ImageVector? = null
val Icons.Outlined.Analytics: ImageVector
    get() = _Analytics ?: buildMaterialIcon(
        name = "Outlined.Analytics",
    ) {
        iconPath() {
            moveTo(19f, 3f)
            horizontalLineTo(5f)
            curveTo(3.9f, 3f, 3f, 3.9f, 3f, 5f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(5f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            close()
            moveTo(19f, 19f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            horizontalLineToRelative(14f)
            verticalLineTo(19f)
            close()
        }
        iconPath() {
            moveTo(7f, 12f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(-2f)
            close()
        }
        iconPath() {
            moveTo(15f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(10f)
            horizontalLineToRelative(-2f)
            close()
        }
        iconPath() {
            moveTo(11f, 14f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            close()
        }
        iconPath() {
            moveTo(11f, 10f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
        }
    }.also { _Analytics = it }

private var _Animation: ImageVector? = null
val Icons.Outlined.Animation: ImageVector
    get() = _Animation ?: buildMaterialIcon(
        name = "Outlined.Animation",
    ) {
        iconPath() {
            moveTo(15f, 2f)
            curveToRelative(-2.71f, 0f, -5.05f, 1.54f, -6.22f, 3.78f)
            curveToRelative(-1.28f, 0.67f, -2.34f, 1.72f, -3f, 3f)
            curveTo(3.54f, 9.95f, 2f, 12.29f, 2f, 15f)
            curveToRelative(0f, 3.87f, 3.13f, 7f, 7f, 7f)
            curveToRelative(2.71f, 0f, 5.05f, -1.54f, 6.22f, -3.78f)
            curveToRelative(1.28f, -0.67f, 2.34f, -1.72f, 3f, -3f)
            curveTo(20.46f, 14.05f, 22f, 11.71f, 22f, 9f)
            curveTo(22f, 5.13f, 18.87f, 2f, 15f, 2f)
            close()
            moveTo(9f, 20f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            curveToRelative(0f, -1.12f, 0.37f, -2.16f, 1f, -3f)
            curveToRelative(0f, 3.87f, 3.13f, 7f, 7f, 7f)
            curveTo(11.16f, 19.63f, 10.12f, 20f, 9f, 20f)
            close()
            moveTo(12f, 17f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            curveToRelative(0f, -1.12f, 0.37f, -2.16f, 1f, -3f)
            curveToRelative(0f, 3.86f, 3.13f, 6.99f, 7f, 7f)
            curveTo(14.16f, 16.63f, 13.12f, 17f, 12f, 17f)
            close()
            moveTo(16.7f, 13.7f)
            curveTo(16.17f, 13.89f, 15.6f, 14f, 15f, 14f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            curveToRelative(0f, -0.6f, 0.11f, -1.17f, 0.3f, -1.7f)
            curveTo(10.83f, 7.11f, 11.4f, 7f, 12f, 7f)
            curveToRelative(2.76f, 0f, 5f, 2.24f, 5f, 5f)
            curveTo(17f, 12.6f, 16.89f, 13.17f, 16.7f, 13.7f)
            close()
            moveTo(19f, 12f)
            curveToRelative(0f, -3.86f, -3.13f, -6.99f, -7f, -7f)
            curveToRelative(0.84f, -0.63f, 1.87f, -1f, 3f, -1f)
            curveToRelative(2.76f, 0f, 5f, 2.24f, 5f, 5f)
            curveTo(20f, 10.12f, 19.63f, 11.16f, 19f, 12f)
            close()
        }
    }.also { _Animation = it }

private var _Apps: ImageVector? = null
val Icons.Outlined.Apps: ImageVector
    get() = _Apps ?: buildMaterialIcon(
        name = "Outlined.Apps",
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
val Icons.Outlined.Archive: ImageVector
    get() = _Archive ?: buildMaterialIcon(
        name = "Outlined.Archive",
    ) {
        iconPath() {
            moveTo(20.54f, 5.23f)
            lineToRelative(-1.39f, -1.68f)
            curveTo(18.88f, 3.21f, 18.47f, 3f, 18f, 3f)
            lineTo(6f, 3f)
            curveToRelative(-0.47f, 0f, -0.88f, 0.21f, -1.16f, 0.55f)
            lineTo(3.46f, 5.23f)
            curveTo(3.17f, 5.57f, 3f, 6.02f, 3f, 6.5f)
            lineTo(3f, 19f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 6.5f)
            curveToRelative(0f, -0.48f, -0.17f, -0.93f, -0.46f, -1.27f)
            close()
            moveTo(6.24f, 5f)
            horizontalLineToRelative(11.52f)
            lineToRelative(0.81f, 0.97f)
            lineTo(5.44f, 5.97f)
            lineToRelative(0.8f, -0.97f)
            close()
            moveTo(5f, 19f)
            lineTo(5f, 8f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(11f)
            lineTo(5f, 19f)
            close()
            moveTo(13.45f, 10f)
            horizontalLineToRelative(-2.9f)
            verticalLineToRelative(3f)
            lineTo(8f, 13f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            horizontalLineToRelative(-2.55f)
            close()
        }
    }.also { _Archive = it }

private var _AspectRatio: ImageVector? = null
val Icons.Outlined.AspectRatio: ImageVector
    get() = _AspectRatio ?: buildMaterialIcon(
        name = "Outlined.AspectRatio",
    ) {
        iconPath() {
            moveTo(19f, 12f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(-5f)
            close()
            moveTo(7f, 9f)
            horizontalLineToRelative(3f)
            lineTo(10f, 7f)
            lineTo(5f, 7f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(2f)
            lineTo(7f, 9f)
            close()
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
            moveTo(21f, 19.01f)
            lineTo(3f, 19.01f)
            lineTo(3f, 4.99f)
            horizontalLineToRelative(18f)
            verticalLineToRelative(14.02f)
            close()
        }
    }.also { _AspectRatio = it }

private var _AutoAwesome: ImageVector? = null
val Icons.Outlined.AutoAwesome: ImageVector
    get() = _AutoAwesome ?: buildMaterialIcon(
        name = "Outlined.AutoAwesome",
    ) {
        iconPath() {
            moveTo(19f, 9f)
            lineToRelative(1.25f, -2.75f)
            lineToRelative(2.75f, -1.25f)
            lineToRelative(-2.75f, -1.25f)
            lineToRelative(-1.25f, -2.75f)
            lineToRelative(-1.25f, 2.75f)
            lineToRelative(-2.75f, 1.25f)
            lineToRelative(2.75f, 1.25f)
            close()
        }
        iconPath() {
            moveTo(19f, 15f)
            lineToRelative(-1.25f, 2.75f)
            lineToRelative(-2.75f, 1.25f)
            lineToRelative(2.75f, 1.25f)
            lineToRelative(1.25f, 2.75f)
            lineToRelative(1.25f, -2.75f)
            lineToRelative(2.75f, -1.25f)
            lineToRelative(-2.75f, -1.25f)
            close()
        }
        iconPath() {
            moveTo(11.5f, 9.5f)
            lineTo(9f, 4f)
            lineTo(6.5f, 9.5f)
            lineTo(1f, 12f)
            lineToRelative(5.5f, 2.5f)
            lineTo(9f, 20f)
            lineToRelative(2.5f, -5.5f)
            lineTo(17f, 12f)
            lineTo(11.5f, 9.5f)
            close()
            moveTo(9.99f, 12.99f)
            lineTo(9f, 15.17f)
            lineToRelative(-0.99f, -2.18f)
            lineTo(5.83f, 12f)
            lineToRelative(2.18f, -0.99f)
            lineTo(9f, 8.83f)
            lineToRelative(0.99f, 2.18f)
            lineTo(12.17f, 12f)
            lineTo(9.99f, 12.99f)
            close()
        }
    }.also { _AutoAwesome = it }

private var _AutoDelete: ImageVector? = null
val Icons.Outlined.AutoDelete: ImageVector
    get() = _AutoDelete ?: buildMaterialIcon(
        name = "Outlined.AutoDelete",
    ) {
        iconPath() {
            moveTo(15f, 2f)
            lineToRelative(-3.5f, 0f)
            lineToRelative(-1f, -1f)
            lineToRelative(-5f, 0f)
            lineToRelative(-1f, 1f)
            lineToRelative(-3.5f, 0f)
            lineToRelative(0f, 2f)
            lineToRelative(14f, 0f)
            close()
        }
        iconPath() {
            moveTo(16f, 9f)
            curveToRelative(-0.7f, 0f, -1.37f, 0.1f, -2f, 0.29f)
            verticalLineTo(5f)
            horizontalLineTo(2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(5.68f)
            curveToRelative(1.12f, 2.36f, 3.53f, 4f, 6.32f, 4f)
            curveToRelative(3.87f, 0f, 7f, -3.13f, 7f, -7f)
            curveTo(23f, 12.13f, 19.87f, 9f, 16f, 9f)
            close()
            moveTo(9f, 16f)
            curveToRelative(0f, 0.34f, 0.03f, 0.67f, 0.08f, 1f)
            horizontalLineTo(4f)
            verticalLineTo(7f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(3.26f)
            curveTo(10.19f, 11.53f, 9f, 13.62f, 9f, 16f)
            close()
            moveTo(16f, 21f)
            curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
            reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
            reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
            reflectiveCurveTo(18.76f, 21f, 16f, 21f)
            close()
        }
        iconPath() {
            moveTo(16.5f, 12f)
            lineToRelative(-1.5f, 0f)
            lineToRelative(0f, 5f)
            lineToRelative(3.6f, 2.1f)
            lineToRelative(0.8f, -1.2f)
            lineToRelative(-2.9f, -1.7f)
            close()
        }
    }.also { _AutoDelete = it }

private var _AutoMode: ImageVector? = null
val Icons.Outlined.AutoMode: ImageVector
    get() = _AutoMode ?: buildMaterialIcon(
        name = "Outlined.AutoMode",
    ) {
        iconPath() {
            moveTo(19.03f, 3.56f)
            curveToRelative(-1.67f, -1.39f, -3.74f, -2.3f, -6.03f, -2.51f)
            verticalLineToRelative(2.01f)
            curveToRelative(1.73f, 0.19f, 3.31f, 0.88f, 4.61f, 1.92f)
            lineTo(19.03f, 3.56f)
            close()
        }
        iconPath() {
            moveTo(11f, 3.06f)
            verticalLineTo(1.05f)
            curveTo(8.71f, 1.25f, 6.64f, 2.17f, 4.97f, 3.56f)
            lineToRelative(1.42f, 1.42f)
            curveTo(7.69f, 3.94f, 9.27f, 3.25f, 11f, 3.06f)
            close()
        }
        iconPath() {
            moveTo(4.98f, 6.39f)
            lineTo(3.56f, 4.97f)
            curveTo(2.17f, 6.64f, 1.26f, 8.71f, 1.05f, 11f)
            horizontalLineToRelative(2.01f)
            curveTo(3.25f, 9.27f, 3.94f, 7.69f, 4.98f, 6.39f)
            close()
        }
        iconPath() {
            moveTo(20.94f, 11f)
            horizontalLineToRelative(2.01f)
            curveToRelative(-0.21f, -2.29f, -1.12f, -4.36f, -2.51f, -6.03f)
            lineToRelative(-1.42f, 1.42f)
            curveTo(20.06f, 7.69f, 20.75f, 9.27f, 20.94f, 11f)
            close()
        }
        iconPath() {
            moveTo(7f, 12f)
            lineToRelative(3.44f, 1.56f)
            lineToRelative(1.56f, 3.44f)
            lineToRelative(1.56f, -3.44f)
            lineToRelative(3.44f, -1.56f)
            lineToRelative(-3.44f, -1.56f)
            lineToRelative(-1.56f, -3.44f)
            lineToRelative(-1.56f, 3.44f)
            close()
        }
        iconPath() {
            moveTo(12f, 21f)
            curveToRelative(-3.11f, 0f, -5.85f, -1.59f, -7.46f, -4f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineTo(1f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2.7f)
            curveToRelative(1.99f, 2.84f, 5.27f, 4.7f, 9f, 4.7f)
            curveToRelative(4.87f, 0f, 9f, -3.17f, 10.44f, -7.56f)
            lineToRelative(-1.96f, -0.45f)
            curveTo(19.25f, 18.48f, 15.92f, 21f, 12f, 21f)
            close()
        }
    }.also { _AutoMode = it }

private var _AutoStories: ImageVector? = null
val Icons.Outlined.AutoStories: ImageVector
    get() = _AutoStories ?: buildMaterialIcon(
        name = "Outlined.AutoStories",
    ) {
        iconPath() {
            moveTo(22.47f, 5.2f)
            curveTo(22f, 4.96f, 21.51f, 4.76f, 21f, 4.59f)
            verticalLineToRelative(12.03f)
            curveTo(19.86f, 16.21f, 18.69f, 16f, 17.5f, 16f)
            curveToRelative(-1.9f, 0f, -3.78f, 0.54f, -5.5f, 1.58f)
            verticalLineTo(5.48f)
            curveTo(10.38f, 4.55f, 8.51f, 4f, 6.5f, 4f)
            curveTo(4.71f, 4f, 3.02f, 4.44f, 1.53f, 5.2f)
            curveTo(1.2f, 5.36f, 1f, 5.71f, 1f, 6.08f)
            verticalLineToRelative(12.08f)
            curveToRelative(0f, 0.58f, 0.47f, 0.99f, 1f, 0.99f)
            curveToRelative(0.16f, 0f, 0.32f, -0.04f, 0.48f, -0.12f)
            curveTo(3.69f, 18.4f, 5.05f, 18f, 6.5f, 18f)
            curveToRelative(2.07f, 0f, 3.98f, 0.82f, 5.5f, 2f)
            curveToRelative(1.52f, -1.18f, 3.43f, -2f, 5.5f, -2f)
            curveToRelative(1.45f, 0f, 2.81f, 0.4f, 4.02f, 1.04f)
            curveToRelative(0.16f, 0.08f, 0.32f, 0.12f, 0.48f, 0.12f)
            curveToRelative(0.52f, 0f, 1f, -0.41f, 1f, -0.99f)
            verticalLineTo(6.08f)
            curveTo(23f, 5.71f, 22.8f, 5.36f, 22.47f, 5.2f)
            close()
            moveTo(10f, 16.62f)
            curveTo(8.86f, 16.21f, 7.69f, 16f, 6.5f, 16f)
            curveToRelative(-1.19f, 0f, -2.36f, 0.21f, -3.5f, 0.62f)
            verticalLineTo(6.71f)
            curveTo(4.11f, 6.24f, 5.28f, 6f, 6.5f, 6f)
            curveTo(7.7f, 6f, 8.89f, 6.25f, 10f, 6.72f)
            verticalLineTo(16.62f)
            close()
            moveTo(19f, 0.5f)
            lineToRelative(-5f, 5f)
            verticalLineTo(15f)
            lineToRelative(5f, -4.5f)
            verticalLineTo(0.5f)
            close()
        }
    }.also { _AutoStories = it }

private var _Backup: ImageVector? = null
val Icons.Outlined.Backup: ImageVector
    get() = _Backup ?: buildMaterialIcon(
        name = "Outlined.Backup",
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
            curveToRelative(0f, -2.05f, 1.53f, -3.76f, 3.56f, -3.97f)
            lineToRelative(1.07f, -0.11f)
            lineToRelative(0.5f, -0.95f)
            curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
            curveToRelative(2.62f, 0f, 4.88f, 1.86f, 5.39f, 4.43f)
            lineToRelative(0.3f, 1.5f)
            lineToRelative(1.53f, 0.11f)
            curveToRelative(1.56f, 0.1f, 2.78f, 1.41f, 2.78f, 2.96f)
            curveToRelative(0f, 1.65f, -1.35f, 3f, -3f, 3f)
            close()
            moveTo(8f, 13f)
            horizontalLineToRelative(2.55f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2.9f)
            verticalLineToRelative(-3f)
            horizontalLineTo(16f)
            lineToRelative(-4f, -4f)
            close()
        }
    }.also { _Backup = it }

private var _Block: ImageVector? = null
val Icons.Outlined.Block: ImageVector
    get() = _Block ?: buildMaterialIcon(
        name = "Outlined.Block",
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

private var _Bolt: ImageVector? = null
val Icons.Outlined.Bolt: ImageVector
    get() = _Bolt ?: buildMaterialIcon(
        name = "Outlined.Bolt",
    ) {
        iconPath() {
            moveTo(11f, 21f)
            horizontalLineToRelative(-1f)
            lineToRelative(1f, -7f)
            horizontalLineTo(7.5f)
            curveToRelative(-0.88f, 0f, -0.33f, -0.75f, -0.31f, -0.78f)
            curveTo(8.48f, 10.94f, 10.42f, 7.54f, 13.01f, 3f)
            horizontalLineToRelative(1f)
            lineToRelative(-1f, 7f)
            horizontalLineToRelative(3.51f)
            curveToRelative(0.4f, 0f, 0.62f, 0.19f, 0.4f, 0.66f)
            curveTo(12.97f, 17.55f, 11f, 21f, 11f, 21f)
            close()
        }
    }.also { _Bolt = it }

private var _Book: ImageVector? = null
val Icons.Outlined.Book: ImageVector
    get() = _Book ?: buildMaterialIcon(
        name = "Outlined.Book",
    ) {
        iconPath() {
            moveTo(18f, 2f)
            lineTo(6f, 2f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(16f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(20f, 4f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(9f, 4f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(5f)
            lineToRelative(-1f, -0.75f)
            lineTo(9f, 9f)
            lineTo(9f, 4f)
            close()
            moveTo(18f, 20f)
            lineTo(6f, 20f)
            lineTo(6f, 4f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(9f)
            lineToRelative(3f, -2.25f)
            lineTo(13f, 13f)
            lineTo(13f, 4f)
            horizontalLineToRelative(5f)
            verticalLineToRelative(16f)
            close()
        }
    }.also { _Book = it }

private var _BookmarkAdd: ImageVector? = null
val Icons.Outlined.BookmarkAdd: ImageVector
    get() = _BookmarkAdd ?: buildMaterialIcon(
        name = "Outlined.BookmarkAdd",
    ) {
        iconPath() {
            moveTo(17f, 11f)
            verticalLineToRelative(6.97f)
            lineToRelative(-5f, -2.14f)
            lineToRelative(-5f, 2.14f)
            verticalLineTo(5f)
            horizontalLineToRelative(6f)
            verticalLineTo(3f)
            horizontalLineTo(7f)
            curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
            verticalLineToRelative(16f)
            lineToRelative(7f, -3f)
            lineToRelative(7f, 3f)
            verticalLineTo(11f)
            horizontalLineTo(17f)
            close()
            moveTo(21f, 7f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            verticalLineTo(7f)
            horizontalLineToRelative(-2f)
            verticalLineTo(5f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(7f)
            close()
        }
    }.also { _BookmarkAdd = it }

private var _Build: ImageVector? = null
val Icons.Outlined.Build: ImageVector
    get() = _Build ?: buildMaterialIcon(
        name = "Outlined.Build",
    ) {
        iconPath() {
            moveTo(22.61f, 18.99f)
            lineToRelative(-9.08f, -9.08f)
            curveToRelative(0.93f, -2.34f, 0.45f, -5.1f, -1.44f, -7f)
            curveTo(9.79f, 0.61f, 6.21f, 0.4f, 3.66f, 2.26f)
            lineTo(7.5f, 6.11f)
            lineTo(6.08f, 7.52f)
            lineTo(2.25f, 3.69f)
            curveTo(0.39f, 6.23f, 0.6f, 9.82f, 2.9f, 12.11f)
            curveToRelative(1.86f, 1.86f, 4.57f, 2.35f, 6.89f, 1.48f)
            lineToRelative(9.11f, 9.11f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(2.3f, -2.3f)
            curveToRelative(0.4f, -0.38f, 0.4f, -1.01f, 0f, -1.41f)
            close()
            moveTo(19.61f, 20.59f)
            lineToRelative(-9.46f, -9.46f)
            curveToRelative(-0.61f, 0.45f, -1.29f, 0.72f, -2f, 0.82f)
            curveToRelative(-1.36f, 0.2f, -2.79f, -0.21f, -3.83f, -1.25f)
            curveTo(3.37f, 9.76f, 2.93f, 8.5f, 3f, 7.26f)
            lineToRelative(3.09f, 3.09f)
            lineToRelative(4.24f, -4.24f)
            lineToRelative(-3.09f, -3.09f)
            curveToRelative(1.24f, -0.07f, 2.49f, 0.37f, 3.44f, 1.31f)
            curveToRelative(1.08f, 1.08f, 1.49f, 2.57f, 1.24f, 3.96f)
            curveToRelative(-0.12f, 0.71f, -0.42f, 1.37f, -0.88f, 1.96f)
            lineToRelative(9.45f, 9.45f)
            lineToRelative(-0.88f, 0.89f)
            close()
        }
    }.also { _Build = it }

private var _Cached: ImageVector? = null
val Icons.Outlined.Cached: ImageVector
    get() = _Cached ?: buildMaterialIcon(
        name = "Outlined.Cached",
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

private var _Category: ImageVector? = null
val Icons.Outlined.Category: ImageVector
    get() = _Category ?: buildMaterialIcon(
        name = "Outlined.Category",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            lineToRelative(-5.5f, 9f)
            horizontalLineToRelative(11f)
            lineTo(12f, 2f)
            close()
            moveTo(12f, 5.84f)
            lineTo(13.93f, 9f)
            horizontalLineToRelative(-3.87f)
            lineTo(12f, 5.84f)
            close()
            moveTo(17.5f, 13f)
            curveToRelative(-2.49f, 0f, -4.5f, 2.01f, -4.5f, 4.5f)
            reflectiveCurveToRelative(2.01f, 4.5f, 4.5f, 4.5f)
            reflectiveCurveToRelative(4.5f, -2.01f, 4.5f, -4.5f)
            reflectiveCurveToRelative(-2.01f, -4.5f, -4.5f, -4.5f)
            close()
            moveTo(17.5f, 20f)
            curveToRelative(-1.38f, 0f, -2.5f, -1.12f, -2.5f, -2.5f)
            reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
            reflectiveCurveToRelative(2.5f, 1.12f, 2.5f, 2.5f)
            reflectiveCurveToRelative(-1.12f, 2.5f, -2.5f, 2.5f)
            close()
            moveTo(3f, 21.5f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(-8f)
            lineTo(3f, 13.5f)
            verticalLineToRelative(8f)
            close()
            moveTo(5f, 15.5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            lineTo(5f, 19.5f)
            verticalLineToRelative(-4f)
            close()
        }
    }.also { _Category = it }

private var _Check: ImageVector? = null
val Icons.Outlined.Check: ImageVector
    get() = _Check ?: buildMaterialIcon(
        name = "Outlined.Check",
    ) {
        iconPath() {
            moveTo(9f, 16.17f)
            lineTo(4.83f, 12f)
            lineToRelative(-1.42f, 1.41f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(9f, 16.17f)
            close()
        }
    }.also { _Check = it }

private var _CheckCircle: ImageVector? = null
val Icons.Outlined.CheckCircle: ImageVector
    get() = _CheckCircle ?: buildMaterialIcon(
        name = "Outlined.CheckCircle",
    ) {
        iconPath() {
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
            moveTo(16.59f, 7.58f)
            lineTo(10f, 14.17f)
            lineToRelative(-2.59f, -2.58f)
            lineTo(6f, 13f)
            lineToRelative(4f, 4f)
            lineToRelative(8f, -8f)
            close()
        }
    }.also { _CheckCircle = it }

private var _CheckCircleOutline: ImageVector? = null
val Icons.Outlined.CheckCircleOutline: ImageVector
    get() = _CheckCircleOutline ?: buildMaterialIcon(
        name = "Outlined.CheckCircleOutline",
    ) {
        iconPath() {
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
            moveTo(16.59f, 7.58f)
            lineTo(10f, 14.17f)
            lineToRelative(-2.59f, -2.58f)
            lineTo(6f, 13f)
            lineToRelative(4f, 4f)
            lineToRelative(8f, -8f)
            close()
        }
    }.also { _CheckCircleOutline = it }

private var _Circle: ImageVector? = null
val Icons.Outlined.Circle: ImageVector
    get() = _Circle ?: buildMaterialIcon(
        name = "Outlined.Circle",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.47f, 2f, 2f, 6.47f, 2f, 12f)
            curveToRelative(0f, 5.53f, 4.47f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.47f, 10f, -10f)
            curveTo(22f, 6.47f, 17.53f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.42f, 0f, -8f, -3.58f, -8f, -8f)
            curveToRelative(0f, -4.42f, 3.58f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.58f, 8f, 8f)
            curveTo(20f, 16.42f, 16.42f, 20f, 12f, 20f)
            close()
        }
    }.also { _Circle = it }

private var _CleaningServices: ImageVector? = null
val Icons.Outlined.CleaningServices: ImageVector
    get() = _CleaningServices ?: buildMaterialIcon(
        name = "Outlined.CleaningServices",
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
            moveTo(11f, 3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(8f)
            horizontalLineToRelative(-2f)
            verticalLineTo(3f)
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

private var _ClearAll: ImageVector? = null
val Icons.Outlined.ClearAll: ImageVector
    get() = _ClearAll ?: buildMaterialIcon(
        name = "Outlined.ClearAll",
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
val Icons.Outlined.Close: ImageVector
    get() = _Close ?: buildMaterialIcon(
        name = "Outlined.Close",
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
            lineTo(19f, 6.41f)
            close()
        }
    }.also { _Close = it }

private var _Cloud: ImageVector? = null
val Icons.Outlined.Cloud: ImageVector
    get() = _Cloud ?: buildMaterialIcon(
        name = "Outlined.Cloud",
    ) {
        iconPath() {
            moveTo(12f, 6f)
            curveToRelative(2.62f, 0f, 4.88f, 1.86f, 5.39f, 4.43f)
            lineToRelative(0.3f, 1.5f)
            lineToRelative(1.53f, 0.11f)
            curveToRelative(1.56f, 0.1f, 2.78f, 1.41f, 2.78f, 2.96f)
            curveToRelative(0f, 1.65f, -1.35f, 3f, -3f, 3f)
            horizontalLineTo(6f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            curveToRelative(0f, -2.05f, 1.53f, -3.76f, 3.56f, -3.97f)
            lineToRelative(1.07f, -0.11f)
            lineToRelative(0.5f, -0.95f)
            curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
            moveToRelative(0f, -2f)
            curveTo(9.11f, 4f, 6.6f, 5.64f, 5.35f, 8.04f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(13f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            close()
        }
    }.also { _Cloud = it }

private var _CloudDownload: ImageVector? = null
val Icons.Outlined.CloudDownload: ImageVector
    get() = _CloudDownload ?: buildMaterialIcon(
        name = "Outlined.CloudDownload",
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
            lineTo(6f, 18f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            curveToRelative(0f, -2.05f, 1.53f, -3.76f, 3.56f, -3.97f)
            lineToRelative(1.07f, -0.11f)
            lineToRelative(0.5f, -0.95f)
            curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
            curveToRelative(2.62f, 0f, 4.88f, 1.86f, 5.39f, 4.43f)
            lineToRelative(0.3f, 1.5f)
            lineToRelative(1.53f, 0.11f)
            curveToRelative(1.56f, 0.1f, 2.78f, 1.41f, 2.78f, 2.96f)
            curveToRelative(0f, 1.65f, -1.35f, 3f, -3f, 3f)
            close()
            moveTo(13.45f, 10f)
            horizontalLineToRelative(-2.9f)
            verticalLineToRelative(3f)
            lineTo(8f, 13f)
            lineToRelative(4f, 4f)
            lineToRelative(4f, -4f)
            horizontalLineToRelative(-2.55f)
            close()
        }
    }.also { _CloudDownload = it }

private var _CloudOff: ImageVector? = null
val Icons.Outlined.CloudOff: ImageVector
    get() = _CloudOff ?: buildMaterialIcon(
        name = "Outlined.CloudOff",
    ) {
        iconPath() {
            moveTo(24f, 15f)
            curveToRelative(0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
            curveTo(18.67f, 6.59f, 15.64f, 4f, 12f, 4f)
            curveToRelative(-1.33f, 0f, -2.57f, 0.36f, -3.65f, 0.97f)
            lineToRelative(1.49f, 1.49f)
            curveTo(10.51f, 6.17f, 11.23f, 6f, 12f, 6f)
            curveToRelative(3.04f, 0f, 5.5f, 2.46f, 5.5f, 5.5f)
            verticalLineToRelative(0.5f)
            horizontalLineTo(19f)
            curveToRelative(1.66f, 0f, 3f, 1.34f, 3f, 3f)
            curveToRelative(0f, 0.99f, -0.48f, 1.85f, -1.21f, 2.4f)
            lineToRelative(1.41f, 1.41f)
            curveToRelative(1.09f, -0.92f, 1.8f, -2.27f, 1.8f, -3.81f)
            close()
            moveTo(4.41f, 3.86f)
            lineTo(3f, 5.27f)
            lineToRelative(2.77f, 2.77f)
            horizontalLineToRelative(-0.42f)
            curveTo(2.34f, 8.36f, 0f, 10.91f, 0f, 14f)
            curveToRelative(0f, 3.31f, 2.69f, 6f, 6f, 6f)
            horizontalLineToRelative(11.73f)
            lineToRelative(2f, 2f)
            lineToRelative(1.41f, -1.41f)
            lineTo(4.41f, 3.86f)
            close()
            moveTo(6f, 18f)
            curveToRelative(-2.21f, 0f, -4f, -1.79f, -4f, -4f)
            reflectiveCurveToRelative(1.79f, -4f, 4f, -4f)
            horizontalLineToRelative(1.73f)
            lineToRelative(8f, 8f)
            horizontalLineTo(6f)
            close()
        }
    }.also { _CloudOff = it }

private var _CloudSync: ImageVector? = null
val Icons.Outlined.CloudSync: ImageVector
    get() = _CloudSync ?: buildMaterialIcon(
        name = "Outlined.CloudSync",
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
            moveTo(21.51f, 18f)
            lineTo(21.51f, 18f)
            lineTo(15f, 18f)
            curveToRelative(-0.55f, 0f, -1f, -0.45f, -1f, -1f)
            reflectiveCurveToRelative(0.45f, -1f, 1f, -1f)
            horizontalLineToRelative(1.25f)
            verticalLineToRelative(-0.25f)
            curveToRelative(0f, -0.97f, 0.78f, -1.75f, 1.75f, -1.75f)
            reflectiveCurveToRelative(1.75f, 0.78f, 1.75f, 1.75f)
            verticalLineTo(17f)
            curveToRelative(0f, 0f, 1.75f, 0f, 1.76f, 0f)
            curveToRelative(0.28f, 0f, 0.5f, 0.22f, 0.5f, 0.5f)
            curveTo(22f, 17.77f, 21.78f, 18f, 21.51f, 18f)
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
val Icons.Outlined.CloudUpload: ImageVector
    get() = _CloudUpload ?: buildMaterialIcon(
        name = "Outlined.CloudUpload",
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
            curveToRelative(0f, -2.05f, 1.53f, -3.76f, 3.56f, -3.97f)
            lineToRelative(1.07f, -0.11f)
            lineToRelative(0.5f, -0.95f)
            curveTo(8.08f, 7.14f, 9.94f, 6f, 12f, 6f)
            curveToRelative(2.62f, 0f, 4.88f, 1.86f, 5.39f, 4.43f)
            lineToRelative(0.3f, 1.5f)
            lineToRelative(1.53f, 0.11f)
            curveToRelative(1.56f, 0.1f, 2.78f, 1.41f, 2.78f, 2.96f)
            curveToRelative(0f, 1.65f, -1.35f, 3f, -3f, 3f)
            close()
            moveTo(8f, 13f)
            horizontalLineToRelative(2.55f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(2.9f)
            verticalLineToRelative(-3f)
            horizontalLineTo(16f)
            lineToRelative(-4f, -4f)
            close()
        }
    }.also { _CloudUpload = it }

private var _Code: ImageVector? = null
val Icons.Outlined.Code: ImageVector
    get() = _Code ?: buildMaterialIcon(
        name = "Outlined.Code",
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

private var _Compress: ImageVector? = null
val Icons.Outlined.Compress: ImageVector
    get() = _Compress ?: buildMaterialIcon(
        name = "Outlined.Compress",
    ) {
        iconPath() {
            moveTo(4f, 9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineTo(9f)
            horizontalLineTo(4f)
            close()
            moveTo(16f, 4f)
            lineToRelative(-1.41f, -1.41f)
            lineTo(13f, 4.17f)
            verticalLineTo(1f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(3.19f)
            lineTo(9.39f, 2.61f)
            lineTo(8f, 4f)
            lineToRelative(4f, 4f)
            lineTo(16f, 4f)
            close()
            moveTo(4f, 14f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            horizontalLineTo(4f)
            verticalLineTo(14f)
            close()
            moveTo(8f, 19f)
            lineToRelative(1.39f, 1.39f)
            lineTo(11f, 18.81f)
            verticalLineTo(22f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.17f)
            lineToRelative(1.59f, 1.59f)
            lineTo(16f, 19f)
            lineToRelative(-4f, -4f)
            lineTo(8f, 19f)
            close()
        }
    }.also { _Compress = it }

private var _ContentCopy: ImageVector? = null
val Icons.Outlined.ContentCopy: ImageVector
    get() = _ContentCopy ?: buildMaterialIcon(
        name = "Outlined.ContentCopy",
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

private var _CropFree: ImageVector? = null
val Icons.Outlined.CropFree: ImageVector
    get() = _CropFree ?: buildMaterialIcon(
        name = "Outlined.CropFree",
    ) {
        iconPath() {
            moveTo(3f, 5f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            lineTo(5f, 5f)
            horizontalLineToRelative(4f)
            lineTo(9f, 3f)
            lineTo(5f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            close()
            moveTo(5f, 15f)
            lineTo(3f, 15f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            lineTo(5f, 19f)
            verticalLineToRelative(-4f)
            close()
            moveTo(19f, 19f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            close()
            moveTo(19f, 3f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            lineTo(21f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
        }
    }.also { _CropFree = it }

private var _DataUsage: ImageVector? = null
val Icons.Outlined.DataUsage: ImageVector
    get() = _DataUsage ?: buildMaterialIcon(
        name = "Outlined.DataUsage",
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

private var _Delete: ImageVector? = null
val Icons.Outlined.Delete: ImageVector
    get() = _Delete ?: buildMaterialIcon(
        name = "Outlined.Delete",
    ) {
        iconPath() {
            moveTo(16f, 9f)
            verticalLineToRelative(10f)
            horizontalLineTo(8f)
            verticalLineTo(9f)
            horizontalLineToRelative(8f)
            moveToRelative(-1.5f, -6f)
            horizontalLineToRelative(-5f)
            lineToRelative(-1f, 1f)
            horizontalLineTo(5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(14f)
            verticalLineTo(4f)
            horizontalLineToRelative(-3.5f)
            lineToRelative(-1f, -1f)
            close()
            moveTo(18f, 7f)
            horizontalLineTo(6f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(8f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineTo(7f)
            close()
        }
    }.also { _Delete = it }

private var _DeleteSweep: ImageVector? = null
val Icons.Outlined.DeleteSweep: ImageVector
    get() = _DeleteSweep ?: buildMaterialIcon(
        name = "Outlined.DeleteSweep",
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
            moveTo(5f, 10f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(8f)
            lineTo(5f, 18f)
            verticalLineToRelative(-8f)
            close()
            moveTo(10f, 4f)
            lineTo(6f, 4f)
            lineTo(5f, 5f)
            lineTo(2f, 5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(12f)
            lineTo(14f, 5f)
            horizontalLineToRelative(-3f)
            close()
        }
    }.also { _DeleteSweep = it }

private var _Deselect: ImageVector? = null
val Icons.Outlined.Deselect: ImageVector
    get() = _Deselect ?: buildMaterialIcon(
        name = "Outlined.Deselect",
    ) {
        iconPath() {
            moveTo(3f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            verticalLineTo(13f)
            close()
            moveTo(7f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineTo(7f)
            verticalLineTo(21f)
            close()
            moveTo(13f, 3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            close()
            moveTo(19f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            curveTo(21f, 3.9f, 20.1f, 3f, 19f, 3f)
            close()
            moveTo(5f, 21f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            curveTo(3f, 20.1f, 3.9f, 21f, 5f, 21f)
            close()
            moveTo(3f, 17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineTo(3f)
            verticalLineTo(17f)
            close()
            moveTo(11f, 21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineTo(21f)
            close()
            moveTo(19f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-2f)
            verticalLineTo(13f)
            close()
            moveTo(19f, 9f)
            horizontalLineToRelative(2f)
            verticalLineTo(7f)
            horizontalLineToRelative(-2f)
            verticalLineTo(9f)
            close()
            moveTo(15f, 5f)
            horizontalLineToRelative(2f)
            verticalLineTo(3f)
            horizontalLineToRelative(-2f)
            verticalLineTo(5f)
            close()
            moveTo(7.83f, 5f)
            lineTo(7f, 4.17f)
            verticalLineTo(3f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineTo(7.83f)
            close()
            moveTo(19.83f, 17f)
            lineTo(19f, 16.17f)
            verticalLineTo(15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineTo(19.83f)
            close()
            moveTo(21.19f, 21.19f)
            lineTo(2.81f, 2.81f)
            lineTo(1.39f, 4.22f)
            lineTo(4.17f, 7f)
            horizontalLineTo(3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(2f, 2f)
            verticalLineTo(17f)
            horizontalLineToRelative(7.17f)
            lineToRelative(2f, 2f)
            horizontalLineTo(15f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-1.17f)
            lineToRelative(2.78f, 2.78f)
            lineTo(21.19f, 21.19f)
            close()
            moveTo(9f, 15f)
            verticalLineToRelative(-3.17f)
            lineTo(12.17f, 15f)
            horizontalLineTo(9f)
            close()
            moveTo(15f, 12.17f)
            verticalLineTo(9f)
            horizontalLineToRelative(-3.17f)
            lineToRelative(-2f, -2f)
            horizontalLineTo(17f)
            verticalLineToRelative(7.17f)
            lineTo(15f, 12.17f)
            close()
        }
    }.also { _Deselect = it }

private var _DeveloperMode: ImageVector? = null
val Icons.Outlined.DeveloperMode: ImageVector
    get() = _DeveloperMode ?: buildMaterialIcon(
        name = "Outlined.DeveloperMode",
    ) {
        iconPath() {
            moveTo(7f, 5f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(2f)
            lineTo(19f, 3f)
            curveToRelative(0f, -1.1f, -0.9f, -1.99f, -2f, -1.99f)
            lineTo(7f, 1f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(4f)
            horizontalLineToRelative(2f)
            lineTo(7f, 5f)
            close()
            moveTo(15.41f, 16.59f)
            lineTo(20f, 12f)
            lineToRelative(-4.59f, -4.59f)
            lineTo(14f, 8.83f)
            lineTo(17.17f, 12f)
            lineTo(14f, 15.17f)
            lineToRelative(1.41f, 1.42f)
            close()
            moveTo(10f, 15.17f)
            lineTo(6.83f, 12f)
            lineTo(10f, 8.83f)
            lineTo(8.59f, 7.41f)
            lineTo(4f, 12f)
            lineToRelative(4.59f, 4.59f)
            lineTo(10f, 15.17f)
            close()
            moveTo(17f, 19f)
            lineTo(7f, 19f)
            verticalLineToRelative(-2f)
            lineTo(5f, 17f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(10f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(2f)
            close()
        }
    }.also { _DeveloperMode = it }

private var _DisplaySettings: ImageVector? = null
val Icons.Outlined.DisplaySettings: ImageVector
    get() = _DisplaySettings ?: buildMaterialIcon(
        name = "Outlined.DisplaySettings",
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

private var _Dns: ImageVector? = null
val Icons.Outlined.Dns: ImageVector
    get() = _Dns ?: buildMaterialIcon(
        name = "Outlined.Dns",
    ) {
        iconPath() {
            moveTo(19f, 15f)
            verticalLineToRelative(4f)
            horizontalLineTo(5f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(14f)
            moveToRelative(1f, -2f)
            horizontalLineTo(4f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
            moveTo(7f, 18.5f)
            curveToRelative(-0.82f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveToRelative(0.68f, -1.5f, 1.5f, -1.5f)
            reflectiveCurveToRelative(1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveToRelative(-0.67f, 1.5f, -1.5f, 1.5f)
            close()
            moveTo(19f, 5f)
            verticalLineToRelative(4f)
            horizontalLineTo(5f)
            verticalLineTo(5f)
            horizontalLineToRelative(14f)
            moveToRelative(1f, -2f)
            horizontalLineTo(4f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(6f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(16f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineTo(4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            close()
            moveTo(7f, 8.5f)
            curveToRelative(-0.82f, 0f, -1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(6.18f, 5.5f, 7f, 5.5f)
            reflectiveCurveToRelative(1.5f, 0.68f, 1.5f, 1.5f)
            reflectiveCurveTo(7.83f, 8.5f, 7f, 8.5f)
            close()
        }
    }.also { _Dns = it }

private var _DoNotDisturb: ImageVector? = null
val Icons.Outlined.DoNotDisturb: ImageVector
    get() = _DoNotDisturb ?: buildMaterialIcon(
        name = "Outlined.DoNotDisturb",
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
            curveToRelative(0f, -1.85f, 0.63f, -3.55f, 1.69f, -4.9f)
            lineTo(16.9f, 18.31f)
            curveTo(15.55f, 19.37f, 13.85f, 20f, 12f, 20f)
            close()
            moveTo(18.31f, 16.9f)
            lineTo(7.1f, 5.69f)
            curveTo(8.45f, 4.63f, 10.15f, 4f, 12f, 4f)
            curveToRelative(4.42f, 0f, 8f, 3.58f, 8f, 8f)
            curveTo(20f, 13.85f, 19.37f, 15.55f, 18.31f, 16.9f)
            close()
        }
    }.also { _DoNotDisturb = it }

private var _Done: ImageVector? = null
val Icons.Outlined.Done: ImageVector
    get() = _Done ?: buildMaterialIcon(
        name = "Outlined.Done",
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
val Icons.Outlined.DoneAll: ImageVector
    get() = _DoneAll ?: buildMaterialIcon(
        name = "Outlined.DoneAll",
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
val Icons.Outlined.DoneOutline: ImageVector
    get() = _DoneOutline ?: buildMaterialIcon(
        name = "Outlined.DoneOutline",
    ) {
        iconPath() {
            moveTo(19.77f, 4.93f)
            lineToRelative(1.4f, 1.4f)
            lineTo(8.43f, 19.07f)
            lineToRelative(-5.6f, -5.6f)
            lineToRelative(1.4f, -1.4f)
            lineToRelative(4.2f, 4.2f)
            lineTo(19.77f, 4.93f)
            moveToRelative(0f, -2.83f)
            lineTo(8.43f, 13.44f)
            lineToRelative(-4.2f, -4.2f)
            lineTo(0f, 13.47f)
            lineToRelative(8.43f, 8.43f)
            lineTo(24f, 6.33f)
            lineTo(19.77f, 2.1f)
            close()
        }
    }.also { _DoneOutline = it }

private var _Download: ImageVector? = null
val Icons.Outlined.Download: ImageVector
    get() = _Download ?: buildMaterialIcon(
        name = "Outlined.Download",
    ) {
        iconPath() {
            moveTo(19f, 9f)
            horizontalLineToRelative(-4f)
            lineTo(15f, 3f)
            lineTo(9f, 3f)
            verticalLineToRelative(6f)
            lineTo(5f, 9f)
            lineToRelative(7f, 7f)
            lineToRelative(7f, -7f)
            close()
            moveTo(11f, 11f)
            lineTo(11f, 5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(1.17f)
            lineTo(12f, 13.17f)
            lineTo(9.83f, 11f)
            lineTo(11f, 11f)
            close()
            moveTo(5f, 18f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(2f)
            lineTo(5f, 20f)
            close()
        }
    }.also { _Download = it }

private var _DownloadDone: ImageVector? = null
val Icons.Outlined.DownloadDone: ImageVector
    get() = _DownloadDone ?: buildMaterialIcon(
        name = "Outlined.DownloadDone",
    ) {
        iconPath() {
            moveTo(5f, 18f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(2f)
            lineTo(5f, 20f)
            verticalLineToRelative(-2f)
            close()
            moveTo(9.6f, 15.3f)
            lineTo(5f, 10.7f)
            lineToRelative(2f, -1.9f)
            lineToRelative(2.6f, 2.6f)
            lineTo(17f, 4f)
            lineToRelative(2f, 2f)
            lineToRelative(-9.4f, 9.3f)
            close()
        }
    }.also { _DownloadDone = it }

private var _DownloadForOffline: ImageVector? = null
val Icons.Outlined.DownloadForOffline: ImageVector
    get() = _DownloadForOffline ?: buildMaterialIcon(
        name = "Outlined.DownloadForOffline",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.49f, 2f, 2f, 6.49f, 2f, 12f)
            reflectiveCurveToRelative(4.49f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.49f, 10f, -10f)
            reflectiveCurveTo(17.51f, 2f, 12f, 2f)
            close()
            moveTo(12f, 20f)
            curveToRelative(-4.41f, 0f, -8f, -3.59f, -8f, -8f)
            reflectiveCurveToRelative(3.59f, -8f, 8f, -8f)
            reflectiveCurveToRelative(8f, 3.59f, 8f, 8f)
            reflectiveCurveTo(16.41f, 20f, 12f, 20f)
            close()
            moveTo(14.59f, 8.59f)
            lineTo(16f, 10f)
            lineToRelative(-4f, 4f)
            lineToRelative(-4f, -4f)
            lineToRelative(1.41f, -1.41f)
            lineTo(11f, 10.17f)
            verticalLineTo(6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(4.17f)
            lineTo(14.59f, 8.59f)
            close()
            moveTo(17f, 17f)
            horizontalLineTo(7f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(10f)
            verticalLineTo(17f)
            close()
        }
    }.also { _DownloadForOffline = it }

private var _EmojiEvents: ImageVector? = null
val Icons.Outlined.EmojiEvents: ImageVector
    get() = _EmojiEvents ?: buildMaterialIcon(
        name = "Outlined.EmojiEvents",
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
            moveTo(12f, 14f)
            curveToRelative(-1.65f, 0f, -3f, -1.35f, -3f, -3f)
            verticalLineTo(5f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(6f)
            curveTo(15f, 12.65f, 13.65f, 14f, 12f, 14f)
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
val Icons.Outlined.Error: ImageVector
    get() = _Error ?: buildMaterialIcon(
        name = "Outlined.Error",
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
val Icons.Outlined.ErrorOutline: ImageVector
    get() = _ErrorOutline ?: buildMaterialIcon(
        name = "Outlined.ErrorOutline",
    ) {
        iconPath() {
            moveTo(11f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-2f)
            close()
            moveTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
            lineTo(11f, 7f)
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

private var _Explore: ImageVector? = null
val Icons.Outlined.Explore: ImageVector
    get() = _Explore ?: buildMaterialIcon(
        name = "Outlined.Explore",
    ) {
        iconPath() {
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
            moveTo(6.5f, 17.5f)
            lineToRelative(7.51f, -3.49f)
            lineTo(17.5f, 6.5f)
            lineTo(9.99f, 9.99f)
            lineTo(6.5f, 17.5f)
            close()
            moveTo(12f, 10.9f)
            curveToRelative(0.61f, 0f, 1.1f, 0.49f, 1.1f, 1.1f)
            reflectiveCurveToRelative(-0.49f, 1.1f, -1.1f, 1.1f)
            reflectiveCurveToRelative(-1.1f, -0.49f, -1.1f, -1.1f)
            reflectiveCurveToRelative(0.49f, -1.1f, 1.1f, -1.1f)
            close()
        }
    }.also { _Explore = it }

private var _Extension: ImageVector? = null
val Icons.Outlined.Extension: ImageVector
    get() = _Extension ?: buildMaterialIcon(
        name = "Outlined.Extension",
    ) {
        iconPath() {
            moveTo(10.5f, 4.5f)
            curveToRelative(0.28f, 0f, 0.5f, 0.22f, 0.5f, 0.5f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(6f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            curveToRelative(0.28f, 0f, 0.5f, 0.22f, 0.5f, 0.5f)
            reflectiveCurveToRelative(-0.22f, 0.5f, -0.5f, 0.5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2.12f)
            curveToRelative(-0.68f, -1.75f, -2.39f, -3f, -4.38f, -3f)
            reflectiveCurveToRelative(-3.7f, 1.25f, -4.38f, 3f)
            horizontalLineTo(4f)
            verticalLineToRelative(-2.12f)
            curveToRelative(1.75f, -0.68f, 3f, -2.39f, 3f, -4.38f)
            curveToRelative(0f, -1.99f, -1.24f, -3.7f, -2.99f, -4.38f)
            lineTo(4f, 7f)
            horizontalLineToRelative(6f)
            verticalLineTo(5f)
            curveToRelative(0f, -0.28f, 0.22f, -0.5f, 0.5f, -0.5f)
            moveToRelative(0f, -2f)
            curveTo(9.12f, 2.5f, 8f, 3.62f, 8f, 5f)
            horizontalLineTo(4f)
            curveToRelative(-1.1f, 0f, -1.99f, 0.9f, -1.99f, 2f)
            verticalLineToRelative(3.8f)
            horizontalLineToRelative(0.29f)
            curveToRelative(1.49f, 0f, 2.7f, 1.21f, 2.7f, 2.7f)
            reflectiveCurveToRelative(-1.21f, 2.7f, -2.7f, 2.7f)
            horizontalLineTo(2f)
            verticalLineTo(20f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(3.8f)
            verticalLineToRelative(-0.3f)
            curveToRelative(0f, -1.49f, 1.21f, -2.7f, 2.7f, -2.7f)
            reflectiveCurveToRelative(2.7f, 1.21f, 2.7f, 2.7f)
            verticalLineToRelative(0.3f)
            horizontalLineTo(17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-4f)
            curveToRelative(1.38f, 0f, 2.5f, -1.12f, 2.5f, -2.5f)
            reflectiveCurveTo(20.38f, 11f, 19f, 11f)
            verticalLineTo(7f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, -1.38f, -1.12f, -2.5f, -2.5f, -2.5f)
            close()
        }
    }.also { _Extension = it }

private var _Favorite: ImageVector? = null
val Icons.Outlined.Favorite: ImageVector
    get() = _Favorite ?: buildMaterialIcon(
        name = "Outlined.Favorite",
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
val Icons.Outlined.FavoriteBorder: ImageVector
    get() = _FavoriteBorder ?: buildMaterialIcon(
        name = "Outlined.FavoriteBorder",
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

private var _FiberNew: ImageVector? = null
val Icons.Outlined.FiberNew: ImageVector
    get() = _FiberNew ?: buildMaterialIcon(
        name = "Outlined.FiberNew",
    ) {
        iconPath() {
            moveTo(7.25f, 12.5f)
            lineTo(4.75f, 9f)
            lineTo(3.5f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(1.25f)
            verticalLineToRelative(-3.5f)
            lineTo(7.3f, 15f)
            horizontalLineToRelative(1.2f)
            lineTo(8.5f, 9f)
            lineTo(7.25f, 9f)
            close()
            moveTo(9.5f, 15f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-1.25f)
            lineTo(11f, 13.75f)
            verticalLineToRelative(-1.11f)
            horizontalLineToRelative(2.5f)
            verticalLineToRelative(-1.26f)
            lineTo(11f, 11.38f)
            verticalLineToRelative(-1.12f)
            horizontalLineToRelative(2.5f)
            lineTo(13.5f, 9f)
            horizontalLineToRelative(-4f)
            close()
            moveTo(19.25f, 9f)
            verticalLineToRelative(4.5f)
            horizontalLineToRelative(-1.12f)
            lineTo(18.13f, 9.99f)
            horizontalLineToRelative(-1.25f)
            verticalLineToRelative(3.52f)
            horizontalLineToRelative(-1.13f)
            lineTo(15.75f, 9f)
            lineTo(14.5f, 9f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(20.5f, 9f)
            horizontalLineToRelative(-1.25f)
            close()
        }
    }.also { _FiberNew = it }

private var _FileUpload: ImageVector? = null
val Icons.Outlined.FileUpload: ImageVector
    get() = _FileUpload ?: buildMaterialIcon(
        name = "Outlined.FileUpload",
    ) {
        iconPath() {
            moveTo(18f, 15f)
            verticalLineToRelative(3f)
            horizontalLineTo(6f)
            verticalLineToRelative(-3f)
            horizontalLineTo(4f)
            verticalLineToRelative(3f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(12f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-3f)
            horizontalLineTo(18f)
            close()
            moveTo(7f, 9f)
            lineToRelative(1.41f, 1.41f)
            lineTo(11f, 7.83f)
            verticalLineTo(16f)
            horizontalLineToRelative(2f)
            verticalLineTo(7.83f)
            lineToRelative(2.59f, 2.58f)
            lineTo(17f, 9f)
            lineToRelative(-5f, -5f)
            lineTo(7f, 9f)
            close()
        }
    }.also { _FileUpload = it }

private var _FilterAlt: ImageVector? = null
val Icons.Outlined.FilterAlt: ImageVector
    get() = _FilterAlt ?: buildMaterialIcon(
        name = "Outlined.FilterAlt",
    ) {
        iconPath() {
            moveTo(7f, 6f)
            horizontalLineToRelative(10f)
            lineToRelative(-5.01f, 6.3f)
            lineTo(7f, 6f)
            close()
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

private var _FilterBAndW: ImageVector? = null
val Icons.Outlined.FilterBAndW: ImageVector
    get() = _FilterBAndW ?: buildMaterialIcon(
        name = "Outlined.FilterBAndW",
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
            moveTo(19f, 19f)
            lineToRelative(-7f, -8f)
            verticalLineToRelative(8f)
            lineTo(5f, 19f)
            lineToRelative(7f, -8f)
            lineTo(12f, 5f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(14f)
            close()
        }
    }.also { _FilterBAndW = it }

private var _FilterList: ImageVector? = null
val Icons.Outlined.FilterList: ImageVector
    get() = _FilterList ?: buildMaterialIcon(
        name = "Outlined.FilterList",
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

private var _Fingerprint: ImageVector? = null
val Icons.Outlined.Fingerprint: ImageVector
    get() = _Fingerprint ?: buildMaterialIcon(
        name = "Outlined.Fingerprint",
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
            reflectiveCurveToRelative(-4.66f, 1.97f, -4.66f, 4.39f)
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
            reflectiveCurveToRelative(3.08f, 1.32f, 3.08f, 2.94f)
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

private var _Flag: ImageVector? = null
val Icons.Outlined.Flag: ImageVector
    get() = _Flag ?: buildMaterialIcon(
        name = "Outlined.Flag",
    ) {
        iconPath() {
            moveTo(12.36f, 6f)
            lineToRelative(0.4f, 2f)
            horizontalLineTo(18f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-3.36f)
            lineToRelative(-0.4f, -2f)
            horizontalLineTo(7f)
            verticalLineTo(6f)
            horizontalLineToRelative(5.36f)
            moveTo(14f, 4f)
            horizontalLineTo(5f)
            verticalLineToRelative(17f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-7f)
            horizontalLineToRelative(5.6f)
            lineToRelative(0.4f, 2f)
            horizontalLineToRelative(7f)
            verticalLineTo(6f)
            horizontalLineToRelative(-5.6f)
            lineTo(14f, 4f)
            close()
        }
    }.also { _Flag = it }

private var _FlashOn: ImageVector? = null
val Icons.Outlined.FlashOn: ImageVector
    get() = _FlashOn ?: buildMaterialIcon(
        name = "Outlined.FlashOn",
    ) {
        iconPath() {
            moveTo(7f, 2f)
            verticalLineToRelative(11f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(9f)
            lineToRelative(7f, -12f)
            horizontalLineToRelative(-4f)
            lineToRelative(3f, -8f)
            close()
        }
    }.also { _FlashOn = it }

private var _Folder: ImageVector? = null
val Icons.Outlined.Folder: ImageVector
    get() = _Folder ?: buildMaterialIcon(
        name = "Outlined.Folder",
    ) {
        iconPath() {
            moveTo(9.17f, 6f)
            lineToRelative(2f, 2f)
            horizontalLineTo(20f)
            verticalLineToRelative(10f)
            horizontalLineTo(4f)
            verticalLineTo(6f)
            horizontalLineToRelative(5.17f)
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

private var _FolderOff: ImageVector? = null
val Icons.Outlined.FolderOff: ImageVector
    get() = _FolderOff ?: buildMaterialIcon(
        name = "Outlined.FolderOff",
    ) {
        iconPath() {
            moveTo(20f, 6f)
            horizontalLineToRelative(-8f)
            lineToRelative(-2f, -2f)
            horizontalLineTo(7.17f)
            lineToRelative(4f, 4f)
            horizontalLineTo(20f)
            verticalLineToRelative(9.17f)
            lineToRelative(1.76f, 1.76f)
            curveTo(21.91f, 18.65f, 22f, 18.34f, 22f, 18f)
            verticalLineTo(8f)
            curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
            close()
        }
        iconPath() {
            moveTo(2.1f, 2.1f)
            lineTo(0.69f, 3.51f)
            lineToRelative(1.56f, 1.56f)
            curveTo(2.1f, 5.35f, 2.01f, 5.66f, 2.01f, 6f)
            lineTo(2f, 18f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(13.17f)
            lineToRelative(3.31f, 3.31f)
            lineToRelative(1.41f, -1.41f)
            lineTo(2.1f, 2.1f)
            close()
            moveTo(4f, 18f)
            verticalLineTo(6.83f)
            lineTo(15.17f, 18f)
            horizontalLineTo(4f)
            close()
        }
    }.also { _FolderOff = it }

private var _FolderOpen: ImageVector? = null
val Icons.Outlined.FolderOpen: ImageVector
    get() = _FolderOpen ?: buildMaterialIcon(
        name = "Outlined.FolderOpen",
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

private var _Fullscreen: ImageVector? = null
val Icons.Outlined.Fullscreen: ImageVector
    get() = _Fullscreen ?: buildMaterialIcon(
        name = "Outlined.Fullscreen",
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

private var _GridOn: ImageVector? = null
val Icons.Outlined.GridOn: ImageVector
    get() = _GridOn ?: buildMaterialIcon(
        name = "Outlined.GridOn",
    ) {
        iconPath() {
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
            moveTo(8f, 20f)
            lineTo(4f, 20f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(8f, 14f)
            lineTo(4f, 14f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(8f, 8f)
            lineTo(4f, 8f)
            lineTo(4f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(14f, 20f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(14f, 14f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(14f, 8f)
            horizontalLineToRelative(-4f)
            lineTo(10f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(20f, 20f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(20f, 14f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
            moveTo(20f, 8f)
            horizontalLineToRelative(-4f)
            lineTo(16f, 4f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(4f)
            close()
        }
    }.also { _GridOn = it }

private var _Group: ImageVector? = null
val Icons.Outlined.Group: ImageVector
    get() = _Group ?: buildMaterialIcon(
        name = "Outlined.Group",
    ) {
        iconPath() {
            moveTo(9f, 13.75f)
            curveToRelative(-2.34f, 0f, -7f, 1.17f, -7f, 3.5f)
            lineTo(2f, 19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-1.75f)
            curveToRelative(0f, -2.33f, -4.66f, -3.5f, -7f, -3.5f)
            close()
            moveTo(4.34f, 17f)
            curveToRelative(0.84f, -0.58f, 2.87f, -1.25f, 4.66f, -1.25f)
            reflectiveCurveToRelative(3.82f, 0.67f, 4.66f, 1.25f)
            lineTo(4.34f, 17f)
            close()
            moveTo(9f, 12f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(10.93f, 5f, 9f, 5f)
            reflectiveCurveTo(5.5f, 6.57f, 5.5f, 8.5f)
            reflectiveCurveTo(7.07f, 12f, 9f, 12f)
            close()
            moveTo(9f, 7f)
            curveToRelative(0.83f, 0f, 1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(9.83f, 10f, 9f, 10f)
            reflectiveCurveToRelative(-1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(8.17f, 7f, 9f, 7f)
            close()
            moveTo(16.04f, 13.81f)
            curveToRelative(1.16f, 0.84f, 1.96f, 1.96f, 1.96f, 3.44f)
            lineTo(18f, 19f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-1.75f)
            curveToRelative(0f, -2.02f, -3.5f, -3.17f, -5.96f, -3.44f)
            close()
            moveTo(15f, 12f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(16.93f, 5f, 15f, 5f)
            curveToRelative(-0.54f, 0f, -1.04f, 0.13f, -1.5f, 0.35f)
            curveToRelative(0.63f, 0.89f, 1f, 1.98f, 1f, 3.15f)
            reflectiveCurveToRelative(-0.37f, 2.26f, -1f, 3.15f)
            curveToRelative(0.46f, 0.22f, 0.96f, 0.35f, 1.5f, 0.35f)
            close()
        }
    }.also { _Group = it }

private var _HighQuality: ImageVector? = null
val Icons.Outlined.HighQuality: ImageVector
    get() = _HighQuality ?: buildMaterialIcon(
        name = "Outlined.HighQuality",
    ) {
        iconPath() {
            moveTo(19f, 4f)
            lineTo(5f, 4f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 6f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(19f, 18f)
            lineTo(5f, 18f)
            lineTo(5f, 6f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(12f)
            close()
            moveTo(7.5f, 13f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            lineTo(11f, 15f)
            lineTo(11f, 9f)
            lineTo(9.5f, 9f)
            verticalLineToRelative(2.5f)
            horizontalLineToRelative(-2f)
            lineTo(7.5f, 9f)
            lineTo(6f, 9f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(1.5f)
            close()
            moveTo(14f, 15f)
            horizontalLineToRelative(0.75f)
            verticalLineToRelative(1.5f)
            horizontalLineToRelative(1.5f)
            lineTo(16.25f, 15f)
            lineTo(17f, 15f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-4f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-3f)
            curveToRelative(-0.55f, 0f, -1f, 0.45f, -1f, 1f)
            verticalLineToRelative(4f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            close()
            moveTo(14.5f, 10.5f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(-3f)
            close()
        }
    }.also { _HighQuality = it }

private var _History: ImageVector? = null
val Icons.Outlined.History: ImageVector
    get() = _History ?: buildMaterialIcon(
        name = "Outlined.History",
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
            lineToRelative(4.25f, 2.52f)
            lineToRelative(0.77f, -1.28f)
            lineToRelative(-3.52f, -2.09f)
            lineTo(13.5f, 8f)
            close()
        }
    }.also { _History = it }

private var _Image: ImageVector? = null
val Icons.Outlined.Image: ImageVector
    get() = _Image ?: buildMaterialIcon(
        name = "Outlined.Image",
    ) {
        iconPath() {
            moveTo(19f, 5f)
            verticalLineToRelative(14f)
            lineTo(5f, 19f)
            lineTo(5f, 5f)
            horizontalLineToRelative(14f)
            moveToRelative(0f, -2f)
            lineTo(5f, 3f)
            curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 5f)
            curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
            close()
            moveTo(14.14f, 11.86f)
            lineToRelative(-3f, 3.87f)
            lineTo(9f, 13.14f)
            lineTo(6f, 17f)
            horizontalLineToRelative(12f)
            lineToRelative(-3.86f, -5.14f)
            close()
        }
    }.also { _Image = it }

private var _Info: ImageVector? = null
val Icons.Outlined.Info: ImageVector
    get() = _Info ?: buildMaterialIcon(
        name = "Outlined.Info",
    ) {
        iconPath() {
            moveTo(11f, 7f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(-2f)
            close()
            moveTo(11f, 11f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(-2f)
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
        }
    }.also { _Info = it }

private var _Key: ImageVector? = null
val Icons.Outlined.Key: ImageVector
    get() = _Key ?: buildMaterialIcon(
        name = "Outlined.Key",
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

private var _Label: ImageVector? = null
val Icons.Outlined.Label: ImageVector
    get() = _Label ?: buildMaterialIcon(
        name = "Outlined.Label",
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

private var _Language: ImageVector? = null
val Icons.Outlined.Language: ImageVector
    get() = _Language ?: buildMaterialIcon(
        name = "Outlined.Language",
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
            reflectiveCurveToRelative(0.06f, 1.34f, 0.14f, 2f)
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
            reflectiveCurveToRelative(0.07f, -1.35f, 0.16f, -2f)
            horizontalLineToRelative(4.68f)
            curveToRelative(0.09f, 0.65f, 0.16f, 1.32f, 0.16f, 2f)
            reflectiveCurveToRelative(-0.07f, 1.34f, -0.16f, 2f)
            close()
            moveTo(14.59f, 19.56f)
            curveToRelative(0.6f, -1.11f, 1.06f, -2.31f, 1.38f, -3.56f)
            horizontalLineToRelative(2.95f)
            curveToRelative(-0.96f, 1.65f, -2.49f, 2.93f, -4.33f, 3.56f)
            close()
            moveTo(16.36f, 14f)
            curveToRelative(0.08f, -0.66f, 0.14f, -1.32f, 0.14f, -2f)
            reflectiveCurveToRelative(-0.06f, -1.34f, -0.14f, -2f)
            horizontalLineToRelative(3.38f)
            curveToRelative(0.16f, 0.64f, 0.26f, 1.31f, 0.26f, 2f)
            reflectiveCurveToRelative(-0.1f, 1.36f, -0.26f, 2f)
            horizontalLineToRelative(-3.38f)
            close()
        }
    }.also { _Language = it }

private var _Lightbulb: ImageVector? = null
val Icons.Outlined.Lightbulb: ImageVector
    get() = _Lightbulb ?: buildMaterialIcon(
        name = "Outlined.Lightbulb",
    ) {
        iconPath() {
            moveTo(9f, 21f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(4f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-1f)
            lineTo(9f, 20f)
            verticalLineToRelative(1f)
            close()
            moveTo(12f, 2f)
            curveTo(8.14f, 2f, 5f, 5.14f, 5f, 9f)
            curveToRelative(0f, 2.38f, 1.19f, 4.47f, 3f, 5.74f)
            lineTo(8f, 17f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            horizontalLineToRelative(6f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            verticalLineToRelative(-2.26f)
            curveToRelative(1.81f, -1.27f, 3f, -3.36f, 3f, -5.74f)
            curveToRelative(0f, -3.86f, -3.14f, -7f, -7f, -7f)
            close()
            moveTo(14.85f, 13.1f)
            lineToRelative(-0.85f, 0.6f)
            lineTo(14f, 16f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-2.3f)
            lineToRelative(-0.85f, -0.6f)
            curveTo(7.8f, 12.16f, 7f, 10.63f, 7f, 9f)
            curveToRelative(0f, -2.76f, 2.24f, -5f, 5f, -5f)
            reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
            curveToRelative(0f, 1.63f, -0.8f, 3.16f, -2.15f, 4.1f)
            close()
        }
    }.also { _Lightbulb = it }

private var _Link: ImageVector? = null
val Icons.Outlined.Link: ImageVector
    get() = _Link ?: buildMaterialIcon(
        name = "Outlined.Link",
    ) {
        iconPath() {
            moveTo(17f, 7f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            curveToRelative(1.65f, 0f, 3f, 1.35f, 3f, 3f)
            reflectiveCurveToRelative(-1.35f, 3f, -3f, 3f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            curveToRelative(2.76f, 0f, 5f, -2.24f, 5f, -5f)
            reflectiveCurveToRelative(-2.24f, -5f, -5f, -5f)
            close()
            moveTo(11f, 15f)
            lineTo(7f, 15f)
            curveToRelative(-1.65f, 0f, -3f, -1.35f, -3f, -3f)
            reflectiveCurveToRelative(1.35f, -3f, 3f, -3f)
            horizontalLineToRelative(4f)
            lineTo(11f, 7f)
            lineTo(7f, 7f)
            curveToRelative(-2.76f, 0f, -5f, 2.24f, -5f, 5f)
            reflectiveCurveToRelative(2.24f, 5f, 5f, 5f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            close()
            moveTo(8f, 11f)
            horizontalLineToRelative(8f)
            verticalLineToRelative(2f)
            lineTo(8f, 13f)
            close()
        }
    }.also { _Link = it }

private var _Lock: ImageVector? = null
val Icons.Outlined.Lock: ImageVector
    get() = _Lock ?: buildMaterialIcon(
        name = "Outlined.Lock",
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
            moveTo(9f, 6f)
            curveToRelative(0f, -1.66f, 1.34f, -3f, 3f, -3f)
            reflectiveCurveToRelative(3f, 1.34f, 3f, 3f)
            verticalLineToRelative(2f)
            lineTo(9f, 8f)
            lineTo(9f, 6f)
            close()
            moveTo(18f, 20f)
            lineTo(6f, 20f)
            lineTo(6f, 10f)
            horizontalLineToRelative(12f)
            verticalLineToRelative(10f)
            close()
            moveTo(12f, 17f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            reflectiveCurveToRelative(-0.9f, -2f, -2f, -2f)
            reflectiveCurveToRelative(-2f, 0.9f, -2f, 2f)
            reflectiveCurveToRelative(0.9f, 2f, 2f, 2f)
            close()
        }
    }.also { _Lock = it }

private var _Memory: ImageVector? = null
val Icons.Outlined.Memory: ImageVector
    get() = _Memory ?: buildMaterialIcon(
        name = "Outlined.Memory",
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

private var _MenuBook: ImageVector? = null
val Icons.Outlined.MenuBook: ImageVector
    get() = _MenuBook ?: buildMaterialIcon(
        name = "Outlined.MenuBook",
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

private var _Mic: ImageVector? = null
val Icons.Outlined.Mic: ImageVector
    get() = _Mic ?: buildMaterialIcon(
        name = "Outlined.Mic",
    ) {
        iconPath() {
            moveTo(12f, 14f)
            curveToRelative(1.66f, 0f, 3f, -1.34f, 3f, -3f)
            verticalLineTo(5f)
            curveToRelative(0f, -1.66f, -1.34f, -3f, -3f, -3f)
            reflectiveCurveTo(9f, 3.34f, 9f, 5f)
            verticalLineToRelative(6f)
            curveTo(9f, 12.66f, 10.34f, 14f, 12f, 14f)
            close()
        }
        iconPath() {
            moveTo(17f, 11f)
            curveToRelative(0f, 2.76f, -2.24f, 5f, -5f, 5f)
            reflectiveCurveToRelative(-5f, -2.24f, -5f, -5f)
            horizontalLineTo(5f)
            curveToRelative(0f, 3.53f, 2.61f, 6.43f, 6f, 6.92f)
            verticalLineTo(21f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-3.08f)
            curveToRelative(3.39f, -0.49f, 6f, -3.39f, 6f, -6.92f)
            horizontalLineTo(17f)
            close()
        }
    }.also { _Mic = it }

private var _MoreVert: ImageVector? = null
val Icons.Outlined.MoreVert: ImageVector
    get() = _MoreVert ?: buildMaterialIcon(
        name = "Outlined.MoreVert",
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
val Icons.Outlined.NetworkCheck: ImageVector
    get() = _NetworkCheck ?: buildMaterialIcon(
        name = "Outlined.NetworkCheck",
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
val Icons.Outlined.NewReleases: ImageVector
    get() = _NewReleases ?: buildMaterialIcon(
        name = "Outlined.NewReleases",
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
            moveTo(18.49f, 14.11f)
            lineToRelative(0.26f, 2.79f)
            lineToRelative(-2.74f, 0.62f)
            lineToRelative(-1.43f, 2.41f)
            lineTo(12f, 18.82f)
            lineToRelative(-2.58f, 1.11f)
            lineToRelative(-1.43f, -2.41f)
            lineToRelative(-2.74f, -0.62f)
            lineToRelative(0.26f, -2.8f)
            lineTo(3.66f, 12f)
            lineToRelative(1.85f, -2.12f)
            lineToRelative(-0.26f, -2.78f)
            lineToRelative(2.74f, -0.61f)
            lineToRelative(1.43f, -2.41f)
            lineTo(12f, 5.18f)
            lineToRelative(2.58f, -1.11f)
            lineToRelative(1.43f, 2.41f)
            lineToRelative(2.74f, 0.62f)
            lineToRelative(-0.26f, 2.79f)
            lineTo(20.34f, 12f)
            lineToRelative(-1.85f, 2.11f)
            close()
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
        }
    }.also { _NewReleases = it }

private var _Notifications: ImageVector? = null
val Icons.Outlined.Notifications: ImageVector
    get() = _Notifications ?: buildMaterialIcon(
        name = "Outlined.Notifications",
    ) {
        iconPath() {
            moveTo(12f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(18f, 16f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -3.07f, -1.63f, -5.64f, -4.5f, -6.32f)
            lineTo(13.5f, 4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveTo(7.64f, 5.36f, 6f, 7.92f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-1f)
            lineToRelative(-2f, -2f)
            close()
            moveTo(16f, 17f)
            lineTo(8f, 17f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -2.48f, 1.51f, -4.5f, 4f, -4.5f)
            reflectiveCurveToRelative(4f, 2.02f, 4f, 4.5f)
            verticalLineToRelative(6f)
            close()
        }
    }.also { _Notifications = it }

private var _NotificationsActive: ImageVector? = null
val Icons.Outlined.NotificationsActive: ImageVector
    get() = _NotificationsActive ?: buildMaterialIcon(
        name = "Outlined.NotificationsActive",
    ) {
        iconPath() {
            moveTo(12f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(18f, 16f)
            verticalLineToRelative(-5f)
            curveToRelative(0f, -3.07f, -1.63f, -5.64f, -4.5f, -6.32f)
            lineTo(13.5f, 4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveTo(7.64f, 5.36f, 6f, 7.92f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-1f)
            lineToRelative(-2f, -2f)
            close()
            moveTo(16f, 17f)
            lineTo(8f, 17f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -2.48f, 1.51f, -4.5f, 4f, -4.5f)
            reflectiveCurveToRelative(4f, 2.02f, 4f, 4.5f)
            verticalLineToRelative(6f)
            close()
            moveTo(7.58f, 4.08f)
            lineTo(6.15f, 2.65f)
            curveTo(3.75f, 4.48f, 2.17f, 7.3f, 2.03f, 10.5f)
            horizontalLineToRelative(2f)
            curveToRelative(0.15f, -2.65f, 1.51f, -4.97f, 3.55f, -6.42f)
            close()
            moveTo(19.97f, 10.5f)
            horizontalLineToRelative(2f)
            curveToRelative(-0.15f, -3.2f, -1.73f, -6.02f, -4.12f, -7.85f)
            lineToRelative(-1.42f, 1.43f)
            curveToRelative(2.02f, 1.45f, 3.39f, 3.77f, 3.54f, 6.42f)
            close()
        }
    }.also { _NotificationsActive = it }

private var _NotificationsOff: ImageVector? = null
val Icons.Outlined.NotificationsOff: ImageVector
    get() = _NotificationsOff ?: buildMaterialIcon(
        name = "Outlined.NotificationsOff",
    ) {
        iconPath() {
            moveTo(12f, 22f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            horizontalLineToRelative(-4f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            close()
            moveTo(12f, 6.5f)
            curveToRelative(2.49f, 0f, 4f, 2.02f, 4f, 4.5f)
            verticalLineToRelative(0.1f)
            lineToRelative(2f, 2f)
            lineTo(18f, 11f)
            curveToRelative(0f, -3.07f, -1.63f, -5.64f, -4.5f, -6.32f)
            lineTo(13.5f, 4f)
            curveToRelative(0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
            reflectiveCurveToRelative(-1.5f, 0.67f, -1.5f, 1.5f)
            verticalLineToRelative(0.68f)
            curveToRelative(-0.24f, 0.06f, -0.47f, 0.15f, -0.69f, 0.23f)
            lineToRelative(1.64f, 1.64f)
            curveToRelative(0.18f, -0.02f, 0.36f, -0.05f, 0.55f, -0.05f)
            close()
            moveTo(5.41f, 3.35f)
            lineTo(4f, 4.76f)
            lineToRelative(2.81f, 2.81f)
            curveTo(6.29f, 8.57f, 6f, 9.74f, 6f, 11f)
            verticalLineToRelative(5f)
            lineToRelative(-2f, 2f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(14.24f)
            lineToRelative(1.74f, 1.74f)
            lineToRelative(1.41f, -1.41f)
            lineTo(5.41f, 3.35f)
            close()
            moveTo(16f, 17f)
            lineTo(8f, 17f)
            verticalLineToRelative(-6f)
            curveToRelative(0f, -0.68f, 0.12f, -1.32f, 0.34f, -1.9f)
            lineTo(16f, 16.76f)
            lineTo(16f, 17f)
            close()
        }
    }.also { _NotificationsOff = it }

private var _Numbers: ImageVector? = null
val Icons.Outlined.Numbers: ImageVector
    get() = _Numbers ?: buildMaterialIcon(
        name = "Outlined.Numbers",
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

private var _OpenInBrowser: ImageVector? = null
val Icons.Outlined.OpenInBrowser: ImageVector
    get() = _OpenInBrowser ?: buildMaterialIcon(
        name = "Outlined.OpenInBrowser",
    ) {
        iconPath() {
            moveTo(19f, 4f)
            lineTo(5f, 4f)
            curveToRelative(-1.11f, 0f, -2f, 0.9f, -2f, 2f)
            verticalLineToRelative(12f)
            curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-2f)
            lineTo(5f, 18f)
            lineTo(5f, 8f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(10f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            lineTo(21f, 6f)
            curveToRelative(0f, -1.1f, -0.89f, -2f, -2f, -2f)
            close()
            moveTo(12f, 10f)
            lineToRelative(-4f, 4f)
            horizontalLineToRelative(3f)
            verticalLineToRelative(6f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-6f)
            horizontalLineToRelative(3f)
            lineToRelative(-4f, -4f)
            close()
        }
    }.also { _OpenInBrowser = it }

private var _Palette: ImageVector? = null
val Icons.Outlined.Palette: ImageVector
    get() = _Palette ?: buildMaterialIcon(
        name = "Outlined.Palette",
    ) {
        iconPath() {
            moveTo(12f, 22f)
            curveTo(6.49f, 22f, 2f, 17.51f, 2f, 12f)
            reflectiveCurveTo(6.49f, 2f, 12f, 2f)
            reflectiveCurveToRelative(10f, 4.04f, 10f, 9f)
            curveToRelative(0f, 3.31f, -2.69f, 6f, -6f, 6f)
            horizontalLineToRelative(-1.77f)
            curveToRelative(-0.28f, 0f, -0.5f, 0.22f, -0.5f, 0.5f)
            curveToRelative(0f, 0.12f, 0.05f, 0.23f, 0.13f, 0.33f)
            curveToRelative(0.41f, 0.47f, 0.64f, 1.06f, 0.64f, 1.67f)
            curveTo(14.5f, 20.88f, 13.38f, 22f, 12f, 22f)
            close()
            moveTo(12f, 4f)
            curveToRelative(-4.41f, 0f, -8f, 3.59f, -8f, 8f)
            reflectiveCurveToRelative(3.59f, 8f, 8f, 8f)
            curveToRelative(0.28f, 0f, 0.5f, -0.22f, 0.5f, -0.5f)
            curveToRelative(0f, -0.16f, -0.08f, -0.28f, -0.14f, -0.35f)
            curveToRelative(-0.41f, -0.46f, -0.63f, -1.05f, -0.63f, -1.65f)
            curveToRelative(0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
            horizontalLineTo(16f)
            curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
            curveTo(20f, 7.14f, 16.41f, 4f, 12f, 4f)
            close()
        }
        iconPath() {
            moveTo(6.5f, 11.5f)
            moveToRelative(-1.5f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        }
        iconPath() {
            moveTo(9.5f, 7.5f)
            moveToRelative(-1.5f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        }
        iconPath() {
            moveTo(14.5f, 7.5f)
            moveToRelative(-1.5f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        }
        iconPath() {
            moveTo(17.5f, 11.5f)
            moveToRelative(-1.5f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
            arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        }
    }.also { _Palette = it }

private var _People: ImageVector? = null
val Icons.Outlined.People: ImageVector
    get() = _People ?: buildMaterialIcon(
        name = "Outlined.People",
    ) {
        iconPath() {
            moveTo(9f, 13.75f)
            curveToRelative(-2.34f, 0f, -7f, 1.17f, -7f, 3.5f)
            lineTo(2f, 19f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-1.75f)
            curveToRelative(0f, -2.33f, -4.66f, -3.5f, -7f, -3.5f)
            close()
            moveTo(4.34f, 17f)
            curveToRelative(0.84f, -0.58f, 2.87f, -1.25f, 4.66f, -1.25f)
            reflectiveCurveToRelative(3.82f, 0.67f, 4.66f, 1.25f)
            lineTo(4.34f, 17f)
            close()
            moveTo(9f, 12f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(10.93f, 5f, 9f, 5f)
            reflectiveCurveTo(5.5f, 6.57f, 5.5f, 8.5f)
            reflectiveCurveTo(7.07f, 12f, 9f, 12f)
            close()
            moveTo(9f, 7f)
            curveToRelative(0.83f, 0f, 1.5f, 0.67f, 1.5f, 1.5f)
            reflectiveCurveTo(9.83f, 10f, 9f, 10f)
            reflectiveCurveToRelative(-1.5f, -0.67f, -1.5f, -1.5f)
            reflectiveCurveTo(8.17f, 7f, 9f, 7f)
            close()
            moveTo(16.04f, 13.81f)
            curveToRelative(1.16f, 0.84f, 1.96f, 1.96f, 1.96f, 3.44f)
            lineTo(18f, 19f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(-1.75f)
            curveToRelative(0f, -2.02f, -3.5f, -3.17f, -5.96f, -3.44f)
            close()
            moveTo(15f, 12f)
            curveToRelative(1.93f, 0f, 3.5f, -1.57f, 3.5f, -3.5f)
            reflectiveCurveTo(16.93f, 5f, 15f, 5f)
            curveToRelative(-0.54f, 0f, -1.04f, 0.13f, -1.5f, 0.35f)
            curveToRelative(0.63f, 0.89f, 1f, 1.98f, 1f, 3.15f)
            reflectiveCurveToRelative(-0.37f, 2.26f, -1f, 3.15f)
            curveToRelative(0.46f, 0.22f, 0.96f, 0.35f, 1.5f, 0.35f)
            close()
        }
    }.also { _People = it }

private var _Person: ImageVector? = null
val Icons.Outlined.Person: ImageVector
    get() = _Person ?: buildMaterialIcon(
        name = "Outlined.Person",
    ) {
        iconPath() {
            moveTo(12f, 6f)
            curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            moveToRelative(0f, 10f)
            curveToRelative(2.7f, 0f, 5.8f, 1.29f, 6f, 2f)
            lineTo(6f, 18f)
            curveToRelative(0.23f, -0.72f, 3.31f, -2f, 6f, -2f)
            moveToRelative(0f, -12f)
            curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            reflectiveCurveToRelative(4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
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

private var _Pets: ImageVector? = null
val Icons.Outlined.Pets: ImageVector
    get() = _Pets ?: buildMaterialIcon(
        name = "Outlined.Pets",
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
val Icons.Outlined.PhoneAndroid: ImageVector
    get() = _PhoneAndroid ?: buildMaterialIcon(
        name = "Outlined.PhoneAndroid",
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
            moveTo(17f, 18f)
            lineTo(7f, 18f)
            lineTo(7f, 4f)
            horizontalLineToRelative(10f)
            verticalLineToRelative(14f)
            close()
            moveTo(14f, 21f)
            horizontalLineToRelative(-4f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(4f)
            verticalLineToRelative(1f)
            close()
        }
    }.also { _PhoneAndroid = it }

private var _PictureAsPdf: ImageVector? = null
val Icons.Outlined.PictureAsPdf: ImageVector
    get() = _PictureAsPdf ?: buildMaterialIcon(
        name = "Outlined.PictureAsPdf",
    ) {
        iconPath() {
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
            moveTo(4f, 6f)
            lineTo(2f, 6f)
            verticalLineToRelative(14f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(14f)
            verticalLineToRelative(-2f)
            lineTo(4f, 20f)
            lineTo(4f, 6f)
            close()
            moveTo(16f, 12f)
            lineTo(16f, 9f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            close()
            moveTo(14f, 9f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(-1f)
            lineTo(14f, 9f)
            close()
            moveTo(18f, 11f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(-1f)
            horizontalLineToRelative(-1f)
            lineTo(18f, 9f)
            horizontalLineToRelative(1f)
            lineTo(19f, 8f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(1f)
            close()
            moveTo(10f, 11f)
            horizontalLineToRelative(1f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(12f, 9f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            lineTo(9f, 8f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(-2f)
            close()
            moveTo(10f, 9f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(1f)
            horizontalLineToRelative(-1f)
            lineTo(10f, 9f)
            close()
        }
    }.also { _PictureAsPdf = it }

private var _PieChart: ImageVector? = null
val Icons.Outlined.PieChart: ImageVector
    get() = _PieChart ?: buildMaterialIcon(
        name = "Outlined.PieChart",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(19.93f, 11f)
            lineTo(13f, 11f)
            lineTo(13f, 4.07f)
            curveToRelative(3.61f, 0.45f, 6.48f, 3.32f, 6.93f, 6.93f)
            close()
            moveTo(4f, 12f)
            curveToRelative(0f, -4.07f, 3.06f, -7.44f, 7f, -7.93f)
            verticalLineToRelative(15.86f)
            curveToRelative(-3.94f, -0.49f, -7f, -3.86f, -7f, -7.93f)
            close()
            moveTo(13f, 19.93f)
            lineTo(13f, 13f)
            horizontalLineToRelative(6.93f)
            curveToRelative(-0.45f, 3.61f, -3.32f, 6.48f, -6.93f, 6.93f)
            close()
        }
    }.also { _PieChart = it }

private var _PlayArrow: ImageVector? = null
val Icons.Outlined.PlayArrow: ImageVector
    get() = _PlayArrow ?: buildMaterialIcon(
        name = "Outlined.PlayArrow",
    ) {
        iconPath() {
            moveTo(10f, 8.64f)
            lineTo(15.27f, 12f)
            lineTo(10f, 15.36f)
            verticalLineTo(8.64f)
            moveTo(8f, 5f)
            verticalLineToRelative(14f)
            lineToRelative(11f, -7f)
            lineTo(8f, 5f)
            close()
        }
    }.also { _PlayArrow = it }

private var _Psychology: ImageVector? = null
val Icons.Outlined.Psychology: ImageVector
    get() = _Psychology ?: buildMaterialIcon(
        name = "Outlined.Psychology",
    ) {
        iconPath() {
            moveTo(15.82f, 7.22f)
            lineToRelative(-1f, 0.4f)
            curveToRelative(-0.21f, -0.16f, -0.43f, -0.29f, -0.67f, -0.39f)
            lineTo(14f, 6.17f)
            curveTo(13.98f, 6.07f, 13.9f, 6f, 13.8f, 6f)
            horizontalLineToRelative(-1.6f)
            curveToRelative(-0.1f, 0f, -0.18f, 0.07f, -0.19f, 0.17f)
            lineToRelative(-0.15f, 1.06f)
            curveToRelative(-0.24f, 0.1f, -0.47f, 0.23f, -0.67f, 0.39f)
            lineToRelative(-1f, -0.4f)
            curveToRelative(-0.09f, -0.03f, -0.2f, 0f, -0.24f, 0.09f)
            lineToRelative(-0.8f, 1.38f)
            curveToRelative(-0.05f, 0.09f, -0.03f, 0.2f, 0.05f, 0.26f)
            lineToRelative(0.85f, 0.66f)
            curveTo(10.02f, 9.73f, 10f, 9.87f, 10f, 10f)
            curveToRelative(0f, 0.13f, 0.01f, 0.26f, 0.03f, 0.39f)
            lineToRelative(-0.84f, 0.66f)
            curveToRelative(-0.08f, 0.06f, -0.1f, 0.17f, -0.05f, 0.25f)
            lineToRelative(0.8f, 1.39f)
            curveToRelative(0.05f, 0.09f, 0.15f, 0.12f, 0.25f, 0.09f)
            lineToRelative(0.99f, -0.4f)
            curveToRelative(0.21f, 0.16f, 0.43f, 0.29f, 0.68f, 0.39f)
            lineTo(12f, 13.83f)
            curveToRelative(0.02f, 0.1f, 0.1f, 0.17f, 0.2f, 0.17f)
            horizontalLineToRelative(1.6f)
            curveToRelative(0.1f, 0f, 0.18f, -0.07f, 0.2f, -0.17f)
            lineToRelative(0.15f, -1.06f)
            curveToRelative(0.24f, -0.1f, 0.47f, -0.23f, 0.67f, -0.39f)
            lineToRelative(0.99f, 0.4f)
            curveToRelative(0.09f, 0.04f, 0.2f, 0f, 0.24f, -0.09f)
            lineToRelative(0.8f, -1.39f)
            curveToRelative(0.05f, -0.09f, 0.03f, -0.19f, -0.05f, -0.25f)
            lineToRelative(-0.83f, -0.66f)
            curveTo(15.99f, 10.26f, 16f, 10.13f, 16f, 10f)
            curveToRelative(0f, -0.14f, -0.01f, -0.27f, -0.03f, -0.39f)
            lineToRelative(0.85f, -0.66f)
            curveToRelative(0.08f, -0.06f, 0.1f, -0.17f, 0.05f, -0.26f)
            lineToRelative(-0.8f, -1.38f)
            curveTo(16.02f, 7.22f, 15.91f, 7.19f, 15.82f, 7.22f)
            close()
            moveTo(13f, 11.43f)
            curveToRelative(-0.79f, 0f, -1.43f, -0.64f, -1.43f, -1.43f)
            reflectiveCurveTo(12.21f, 8.57f, 13f, 8.57f)
            reflectiveCurveToRelative(1.43f, 0.64f, 1.43f, 1.43f)
            reflectiveCurveTo(13.79f, 11.43f, 13f, 11.43f)
            close()
        }
        iconPath() {
            moveTo(19.94f, 9.06f)
            curveToRelative(-0.43f, -3.27f, -3.23f, -5.86f, -6.53f, -6.05f)
            curveTo(13.27f, 3f, 13.14f, 3f, 13f, 3f)
            curveTo(9.47f, 3f, 6.57f, 5.61f, 6.08f, 9f)
            lineToRelative(-1.93f, 3.48f)
            curveTo(3.74f, 13.14f, 4.22f, 14f, 5f, 14f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(2f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            horizontalLineToRelative(1f)
            verticalLineToRelative(3f)
            horizontalLineToRelative(7f)
            verticalLineToRelative(-4.68f)
            curveTo(18.62f, 15.07f, 20.35f, 12.24f, 19.94f, 9.06f)
            close()
            moveTo(14.89f, 14.63f)
            lineTo(14f, 15.05f)
            verticalLineTo(19f)
            horizontalLineToRelative(-3f)
            verticalLineToRelative(-3f)
            horizontalLineTo(8f)
            verticalLineToRelative(-4f)
            horizontalLineTo(6.7f)
            lineToRelative(1.33f, -2.33f)
            curveTo(8.21f, 7.06f, 10.35f, 5f, 13f, 5f)
            curveToRelative(2.76f, 0f, 5f, 2.24f, 5f, 5f)
            curveTo(18f, 12.09f, 16.71f, 13.88f, 14.89f, 14.63f)
            close()
        }
    }.also { _Psychology = it }

private var _Public: ImageVector? = null
val Icons.Outlined.Public: ImageVector
    get() = _Public ?: buildMaterialIcon(
        name = "Outlined.Public",
    ) {
        iconPath() {
            moveTo(12f, 2f)
            curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
            reflectiveCurveToRelative(4.48f, 10f, 10f, 10f)
            reflectiveCurveToRelative(10f, -4.48f, 10f, -10f)
            reflectiveCurveTo(17.52f, 2f, 12f, 2f)
            close()
            moveTo(4f, 12f)
            curveToRelative(0f, -0.61f, 0.08f, -1.21f, 0.21f, -1.78f)
            lineTo(8.99f, 15f)
            verticalLineToRelative(1f)
            curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
            verticalLineToRelative(1.93f)
            curveTo(7.06f, 19.43f, 4f, 16.07f, 4f, 12f)
            close()
            moveTo(17.89f, 17.4f)
            curveToRelative(-0.26f, -0.81f, -1f, -1.4f, -1.9f, -1.4f)
            horizontalLineToRelative(-1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.55f, -0.45f, -1f, -1f, -1f)
            horizontalLineToRelative(-6f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(2f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            lineTo(10.99f, 7f)
            horizontalLineToRelative(2f)
            curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
            verticalLineToRelative(-0.41f)
            curveTo(17.92f, 5.77f, 20f, 8.65f, 20f, 12f)
            curveToRelative(0f, 2.08f, -0.81f, 3.98f, -2.11f, 5.4f)
            close()
        }
    }.also { _Public = it }

private var _PushPin: ImageVector? = null
val Icons.Outlined.PushPin: ImageVector
    get() = _PushPin ?: buildMaterialIcon(
        name = "Outlined.PushPin",
    ) {
        iconPath() {
            moveTo(14f, 4f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 1.12f, 0.37f, 2.16f, 1f, 3f)
            horizontalLineTo(9f)
            curveToRelative(0.65f, -0.86f, 1f, -1.9f, 1f, -3f)
            verticalLineTo(4f)
            horizontalLineTo(14f)
            moveTo(17f, 2f)
            horizontalLineTo(7f)
            curveTo(6.45f, 2f, 6f, 2.45f, 6f, 3f)
            curveToRelative(0f, 0.55f, 0.45f, 1f, 1f, 1f)
            curveToRelative(0f, 0f, 0f, 0f, 0f, 0f)
            lineToRelative(1f, 0f)
            verticalLineToRelative(5f)
            curveToRelative(0f, 1.66f, -1.34f, 3f, -3f, 3f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(5.97f)
            verticalLineToRelative(7f)
            lineToRelative(1f, 1f)
            lineToRelative(1f, -1f)
            verticalLineToRelative(-7f)
            horizontalLineTo(19f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, 0f, 0f, 0f, 0f, 0f)
            curveToRelative(-1.66f, 0f, -3f, -1.34f, -3f, -3f)
            verticalLineTo(4f)
            lineToRelative(1f, 0f)
            curveToRelative(0f, 0f, 0f, 0f, 0f, 0f)
            curveToRelative(0.55f, 0f, 1f, -0.45f, 1f, -1f)
            curveTo(18f, 2.45f, 17.55f, 2f, 17f, 2f)
            lineTo(17f, 2f)
            close()
        }
    }.also { _PushPin = it }

private var _Queue: ImageVector? = null
val Icons.Outlined.Queue: ImageVector
    get() = _Queue ?: buildMaterialIcon(
        name = "Outlined.Queue",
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
            moveTo(13f, 15f)
            horizontalLineToRelative(2f)
            verticalLineToRelative(-4f)
            horizontalLineToRelative(4f)
            lineTo(19f, 9f)
            horizontalLineToRelative(-4f)
            lineTo(15f, 5f)
            horizontalLineToRelative(-2f)
            verticalLineToRelative(4f)
            lineTo(9f, 9f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(4f)
            close()
        }
    }.also { _Queue = it }

private var _RadioButtonUnchecked: ImageVector? = null
val Icons.Outlined.RadioButtonUnchecked: ImageVector
    get() = _RadioButtonUnchecked ?: buildMaterialIcon(
        name = "Outlined.RadioButtonUnchecked",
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
val Icons.Outlined.RateReview: ImageVector
    get() = _RateReview ?: buildMaterialIcon(
        name = "Outlined.RateReview",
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
            moveTo(20f, 16f)
            lineTo(5.17f, 16f)
            lineToRelative(-0.59f, 0.59f)
            lineToRelative(-0.58f, 0.58f)
            lineTo(4f, 4f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(12f)
            close()
            moveTo(10.5f, 14f)
            lineTo(18f, 14f)
            verticalLineToRelative(-2f)
            horizontalLineToRelative(-5.5f)
            close()
            moveTo(14.36f, 8.13f)
            curveToRelative(0.2f, -0.2f, 0.2f, -0.51f, 0f, -0.71f)
            lineToRelative(-1.77f, -1.77f)
            curveToRelative(-0.2f, -0.2f, -0.51f, -0.2f, -0.71f, 0f)
            lineTo(6f, 11.53f)
            lineTo(6f, 14f)
            horizontalLineToRelative(2.47f)
            lineToRelative(5.89f, -5.87f)
            close()
        }
    }.also { _RateReview = it }

private var _RecordVoiceOver: ImageVector? = null
val Icons.Outlined.RecordVoiceOver: ImageVector
    get() = _RecordVoiceOver ?: buildMaterialIcon(
        name = "Outlined.RecordVoiceOver",
    ) {
        iconPath() {
            moveTo(9f, 13f)
            curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
            reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
            reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
            reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
            close()
            moveTo(9f, 7f)
            curveToRelative(1.1f, 0f, 2f, 0.9f, 2f, 2f)
            reflectiveCurveToRelative(-0.9f, 2f, -2f, 2f)
            reflectiveCurveToRelative(-2f, -0.9f, -2f, -2f)
            reflectiveCurveToRelative(0.9f, -2f, 2f, -2f)
            close()
            moveTo(9f, 15f)
            curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(16f)
            verticalLineToRelative(-2f)
            curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
            close()
            moveTo(3f, 19f)
            curveToRelative(0.22f, -0.72f, 3.31f, -2f, 6f, -2f)
            curveToRelative(2.7f, 0f, 5.8f, 1.29f, 6f, 2f)
            lineTo(3f, 19f)
            close()
            moveTo(15.08f, 7.05f)
            curveToRelative(0.84f, 1.18f, 0.84f, 2.71f, 0f, 3.89f)
            lineToRelative(1.68f, 1.69f)
            curveToRelative(2.02f, -2.02f, 2.02f, -5.07f, 0f, -7.27f)
            lineToRelative(-1.68f, 1.69f)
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
val Icons.Outlined.Refresh: ImageVector
    get() = _Refresh ?: buildMaterialIcon(
        name = "Outlined.Refresh",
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

private var _RemoveRedEye: ImageVector? = null
val Icons.Outlined.RemoveRedEye: ImageVector
    get() = _RemoveRedEye ?: buildMaterialIcon(
        name = "Outlined.RemoveRedEye",
    ) {
        iconPath() {
            moveTo(12f, 6.5f)
            curveToRelative(3.79f, 0f, 7.17f, 2.13f, 8.82f, 5.5f)
            curveToRelative(-1.65f, 3.37f, -5.02f, 5.5f, -8.82f, 5.5f)
            reflectiveCurveTo(4.83f, 15.37f, 3.18f, 12f)
            curveTo(4.83f, 8.63f, 8.21f, 6.5f, 12f, 6.5f)
            moveToRelative(0f, -2f)
            curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
            curveToRelative(1.73f, 4.39f, 6f, 7.5f, 11f, 7.5f)
            reflectiveCurveToRelative(9.27f, -3.11f, 11f, -7.5f)
            curveToRelative(-1.73f, -4.39f, -6f, -7.5f, -11f, -7.5f)
            close()
            moveTo(12f, 9.5f)
            curveToRelative(1.38f, 0f, 2.5f, 1.12f, 2.5f, 2.5f)
            reflectiveCurveToRelative(-1.12f, 2.5f, -2.5f, 2.5f)
            reflectiveCurveToRelative(-2.5f, -1.12f, -2.5f, -2.5f)
            reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
            moveToRelative(0f, -2f)
            curveToRelative(-2.48f, 0f, -4.5f, 2.02f, -4.5f, 4.5f)
            reflectiveCurveToRelative(2.02f, 4.5f, 4.5f, 4.5f)
            reflectiveCurveToRelative(4.5f, -2.02f, 4.5f, -4.5f)
            reflectiveCurveToRelative(-2.02f, -4.5f, -4.5f, -4.5f)
            close()
        }
    }.also { _RemoveRedEye = it }

private var _RestartAlt: ImageVector? = null
val Icons.Outlined.RestartAlt: ImageVector
    get() = _RestartAlt ?: buildMaterialIcon(
        name = "Outlined.RestartAlt",
    ) {
        iconPath() {
            moveTo(6f, 13f)
            curveToRelative(0f, -1.65f, 0.67f, -3.15f, 1.76f, -4.24f)
            lineTo(6.34f, 7.34f)
            curveTo(4.9f, 8.79f, 4f, 10.79f, 4f, 13f)
            curveToRelative(0f, 4.08f, 3.05f, 7.44f, 7f, 7.93f)
            verticalLineToRelative(-2.02f)
            curveTo(8.17f, 18.43f, 6f, 15.97f, 6f, 13f)
            close()
            moveTo(20f, 13f)
            curveToRelative(0f, -4.42f, -3.58f, -8f, -8f, -8f)
            curveToRelative(-0.06f, 0f, -0.12f, 0.01f, -0.18f, 0.01f)
            lineToRelative(1.09f, -1.09f)
            lineTo(11.5f, 2.5f)
            lineTo(8f, 6f)
            lineToRelative(3.5f, 3.5f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(-1.08f, -1.08f)
            curveTo(11.89f, 7.01f, 11.95f, 7f, 12f, 7f)
            curveToRelative(3.31f, 0f, 6f, 2.69f, 6f, 6f)
            curveToRelative(0f, 2.97f, -2.17f, 5.43f, -5f, 5.91f)
            verticalLineToRelative(2.02f)
            curveTo(16.95f, 20.44f, 20f, 17.08f, 20f, 13f)
            close()
        }
    }.also { _RestartAlt = it }

private var _Rule: ImageVector? = null
val Icons.Outlined.Rule: ImageVector
    get() = _Rule ?: buildMaterialIcon(
        name = "Outlined.Rule",
    ) {
        iconPath() {
            moveTo(16.54f, 11f)
            lineTo(13f, 7.46f)
            lineToRelative(1.41f, -1.41f)
            lineToRelative(2.12f, 2.12f)
            lineToRelative(4.24f, -4.24f)
            lineToRelative(1.41f, 1.41f)
            lineTo(16.54f, 11f)
            close()
            moveTo(11f, 7f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(7f)
            close()
            moveTo(21f, 13.41f)
            lineTo(19.59f, 12f)
            lineTo(17f, 14.59f)
            lineTo(14.41f, 12f)
            lineTo(13f, 13.41f)
            lineTo(15.59f, 16f)
            lineTo(13f, 18.59f)
            lineTo(14.41f, 20f)
            lineTo(17f, 17.41f)
            lineTo(19.59f, 20f)
            lineTo(21f, 18.59f)
            lineTo(18.41f, 16f)
            lineTo(21f, 13.41f)
            close()
            moveTo(11f, 15f)
            horizontalLineTo(2f)
            verticalLineToRelative(2f)
            horizontalLineToRelative(9f)
            verticalLineTo(15f)
            close()
        }
    }.also { _Rule = it }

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

