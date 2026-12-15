package ireader.domain.di

import ireader.domain.plugins.Platform
import ireader.domain.services.platform.PlatformType

actual fun getPlatformType(): PlatformType = PlatformType.DESKTOP

actual fun getPlatform(): Platform = Platform.DESKTOP
