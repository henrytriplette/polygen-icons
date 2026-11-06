package it.triplette.polygenicons.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import it.triplette.polygenicons.kit.AppMap
import it.triplette.polygenicons.kit.Glyph

/** A launchable app on this phone. */
data class InstalledApp(
    val packageName: String,
    val activity: String,
    val label: String,
    /** The glyph the app map gives it; null means it would wear its initial. */
    val mapped: Glyph?,
) {
    val glyph: Glyph get() = AppMap.glyphOrLetter(packageName, label)

    fun icon(context: Context): Drawable? = runCatching {
        context.packageManager.getActivityIcon(android.content.ComponentName(packageName, activity))
    }.getOrNull()
}

object Apps {
    /** Every launcher activity except our own, sorted by label. Call off the main thread. */
    fun load(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .asSequence()
            .map { it.activityInfo }
            .filter { it.packageName != context.packageName }
            .map {
                InstalledApp(
                    packageName = it.packageName,
                    activity = it.name,
                    label = it.loadLabel(pm).toString().trim(),
                    mapped = AppMap.glyphFor(it.packageName),
                )
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /** Package of the launcher that handles HOME right now. */
    fun defaultLauncher(context: Context): String? {
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return context.packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)
            ?.activityInfo?.packageName?.takeIf { it != "android" }
    }

    fun isInstalled(context: Context, packageName: String): Boolean =
        runCatching { context.packageManager.getPackageInfo(packageName, 0) }.isSuccess
}
