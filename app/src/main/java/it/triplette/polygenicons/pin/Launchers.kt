package it.triplette.polygenicons.pin

import android.content.Context
import android.content.Intent
import android.net.Uri

/** Launchers the static icon pack can be applied in, and how. */
enum class Launcher(val title: String, val packageName: String, val note: String) {
    HYPEROS("HyperOS launcher", "com.miui.home", "No icon packs · pin shortcuts from 02 · make"),
    NOVA("Nova Launcher", "com.teslacoilsw.launcher", "Applies in one tap"),
    SMART("Smart Launcher", "ginlemon.flowerfree", "Applies in one tap"),
    LAWNCHAIR("Lawnchair", "app.lawnchair", "Launcher settings → icon pack"),
    NIAGARA("Niagara", "bitpit.launcher", "Launcher settings → icon pack"),
    KVAESITSO("Kvaesitso", "de.mm20.launcher2.release", "Launcher settings → icon pack"),
    NOTHING("Nothing Launcher", "com.nothing.launcher", "Launcher settings → icon pack");

    /** Takes the pack itself (everything except HyperOS's System Launcher). */
    val readsPacks: Boolean get() = this != HYPEROS

    /** Direct apply intent where the launcher has one; otherwise its own launch intent. */
    fun applyIntent(context: Context): Intent? {
        val pack = context.packageName
        val direct = when (this) {
            NOVA -> Intent("com.teslacoilsw.launcher.APPLY_ICON_THEME")
                .setPackage(packageName)
                .putExtra("com.teslacoilsw.launcher.extra.ICON_THEME_TYPE", "GO")
                .putExtra("com.teslacoilsw.launcher.extra.ICON_THEME_PACKAGE", pack)
            SMART -> Intent("ginlemon.smartlauncher.setGSLTHEME").putExtra("package", pack)
            else -> null
        }
        return (direct ?: context.packageManager.getLaunchIntentForPackage(packageName))
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun storeIntent(): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
