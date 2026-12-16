package ireader.core.system

import kotlin.time.ExperimentalTime

actual object SystemCompat {
    @OptIn(ExperimentalTime::class)
    actual fun currentTimeMillis(): Long {
        return kotlin.time.Clock.System.now().toEpochMilliseconds()
    }
    
    actual fun gc() {
        // No-op on iOS - ARC handles memory management
    }
    
    actual fun getProperty(key: String): String? {
        // System properties are JVM-specific, return null on iOS
        return null
    }
}

actual class RuntimeCompat {
    actual fun totalMemory(): Long {
        return platform.Foundation.NSProcessInfo.processInfo.physicalMemory.toLong()
    }

    actual fun freeMemory(): Long {
        // iOS does not expose JVM-style heap free memory; return 0L rather than an estimate
        return 0L
    }

    actual fun maxMemory(): Long {
        return platform.Foundation.NSProcessInfo.processInfo.physicalMemory.toLong()
    }

    actual fun availableProcessors(): Int {
        return platform.Foundation.NSProcessInfo.processInfo.processorCount.toInt().coerceAtLeast(1)
    }

    actual companion object {
        actual fun getRuntime(): RuntimeCompat = RuntimeCompat()
    }
}

actual object ThreadCompat {
    actual fun sleep(millis: Long) {
        platform.Foundation.NSThread.sleepForTimeInterval(millis / 1000.0)
    }
}
