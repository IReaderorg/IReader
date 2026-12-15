@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.filled

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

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

