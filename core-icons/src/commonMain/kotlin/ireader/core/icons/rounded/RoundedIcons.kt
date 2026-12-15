@file:Suppress("UnusedReceiverParameter")

package ireader.core.icons.rounded

import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import ireader.core.icons.Icons
import ireader.core.icons.buildMaterialIcon
import ireader.core.icons.iconPath

private var _BrokenImage: ImageVector? = null
val Icons.Rounded.BrokenImage: ImageVector
    get() = _BrokenImage ?: buildMaterialIcon(
        name = "Rounded.BrokenImage",
    ) {
        iconPath() {
            moveTo(21f, 5f)
            verticalLineToRelative(6.59f)
            lineToRelative(-2.29f, -2.3f)
            curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0f)
            lineTo(14f, 12.59f)
            lineTo(10.71f, 9.3f)
            curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
            lineTo(6f, 12.59f)
            lineTo(3f, 9.58f)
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
            lineToRelative(2.29f, 2.29f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(3.3f, -3.3f)
            lineToRelative(3.29f, 3.29f)
            curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0f)
            lineToRelative(3.3f, -3.28f)
            close()
        }
    }.also { _BrokenImage = it }

