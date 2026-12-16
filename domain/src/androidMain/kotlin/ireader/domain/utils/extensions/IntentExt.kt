package ireader.domain.utils.extensions

import android.content.Context
import android.content.Intent

fun launchMainActivityIntent(context: Context): Intent {
    val packageManager = context.packageManager
    return checkNotNull(packageManager.getLaunchIntentForPackage(context.packageName)) {
        "No launch intent found for package ${context.packageName}"
    }
}
