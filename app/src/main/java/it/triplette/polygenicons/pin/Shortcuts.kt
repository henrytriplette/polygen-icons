package it.triplette.polygenicons.pin

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import it.triplette.polygenicons.data.PinnedIcon
import it.triplette.polygenicons.render.IconPainter

/**
 * Dressed icons as pinned shortcuts: the one route that works on every launcher, HyperOS's
 * System Launcher included. Each app gets one shortcut id, so re-pinning updates in place.
 */
object Shortcuts {
    /** 108dp at xxxhdpi: crisp on the 15 Ultra's 450dpi panel and on larger home grids. */
    private const val ICON_PX = 432

    enum class Result { REQUESTED, UPDATED, UNSUPPORTED, FAILED }

    fun supported(context: Context) = ShortcutManagerCompat.isRequestPinShortcutSupported(context)

    /** Ids of our shortcuts currently on the home screen. */
    fun pinnedIds(context: Context): Set<String> = runCatching {
        ShortcutManagerCompat.getShortcuts(context, ShortcutManagerCompat.FLAG_MATCH_PINNED).map { it.id }.toSet()
    }.getOrDefault(emptySet())

    private fun info(context: Context, icon: PinnedIcon): ShortcutInfoCompat {
        val launch = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(icon.packageName, icon.activity))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return ShortcutInfoCompat.Builder(context, icon.id)
            .setShortLabel(icon.label)
            .setLongLabel(icon.label)
            .setIcon(IconCompat.createWithAdaptiveBitmap(IconPainter.adaptive(icon.spec(), ICON_PX)))
            .setIntent(launch)
            .build()
    }

    /** Pins [icon], or redraws it in place when that app's shortcut is already on the home screen. */
    fun pin(context: Context, icon: PinnedIcon): Result {
        if (icon.id in pinnedIds(context)) {
            return if (update(context, listOf(icon))) Result.UPDATED else Result.FAILED
        }
        if (!supported(context)) return Result.UNSUPPORTED
        return runCatching { ShortcutManagerCompat.requestPinShortcut(context, info(context, icon), null) }
            .getOrDefault(false)
            .let { if (it) Result.REQUESTED else Result.FAILED }
    }

    /** Redraws shortcuts that are already pinned. Ones no longer on the home screen are skipped. */
    fun update(context: Context, icons: List<PinnedIcon>): Boolean {
        val live = pinnedIds(context)
        val targets = icons.filter { it.id in live }
        if (targets.isEmpty()) return false
        return runCatching { ShortcutManagerCompat.updateShortcuts(context, targets.map { info(context, it) }) }
            .getOrDefault(false)
    }
}
