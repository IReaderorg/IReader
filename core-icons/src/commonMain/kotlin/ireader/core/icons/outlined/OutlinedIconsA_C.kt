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

