package it.triplette.polygenicons.pin

import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings

/**
 * Xiaomi specifics. HyperOS's System Launcher (com.miui.home) reads no third-party icon packs, so
 * on these phones icons arrive as pinned shortcuts — which HyperOS gates behind a per-app
 * "Home screen shortcuts" permission that is off for side-loaded apps.
 */
object HyperOs {
    /** MIUI's private app-op for "Home screen shortcuts". */
    private const val OP_INSTALL_SHORTCUT = 10017

    @SuppressLint("PrivateApi")
    private fun prop(key: String): String = runCatching {
        Class.forName("android.os.SystemProperties").getMethod("get", String::class.java).invoke(null, key) as String
    }.getOrDefault("")

    val isXiaomi: Boolean by lazy {
        Build.MANUFACTURER.equals("Xiaomi", ignoreCase = true) || prop("ro.mi.os.version.name").isNotEmpty()
    }

    /** "HyperOS 3.0", "MIUI 14", or null off Xiaomi. */
    val osName: String? by lazy {
        val hyper = prop("ro.mi.os.version.name")
        val miui = prop("ro.miui.ui.version.name")
        when {
            hyper.isNotEmpty() -> "HyperOS " + hyper.removePrefix("OS")
            miui.isNotEmpty() -> "MIUI " + miui.removePrefix("V")
            else -> null
        }
    }

    /** "Xiaomi 15 Ultra" rather than the model code. */
    val deviceName: String by lazy {
        prop("ro.product.marketname").ifEmpty { "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}" }
    }

    /**
     * Whether HyperOS lets this app put shortcuts on the home screen without asking. false covers
     * both "ask" and "denied" (HyperOS reports both as ignore; ask shows a 3-second prompt on pin).
     * null when it can't be read (not a Xiaomi phone, or the hidden app-op call is refused).
     */
    fun shortcutsAllowed(context: Context): Boolean? {
        if (!isXiaomi) return null
        return runCatching {
            val ops = context.getSystemService(AppOpsManager::class.java)
            val check = AppOpsManager::class.java.getMethod(
                "checkOpNoThrow", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, String::class.java,
            )
            check.invoke(ops, OP_INSTALL_SHORTCUT, Process.myUid(), context.packageName) as Int == AppOpsManager.MODE_ALLOWED
        }.getOrNull()
    }

    /** Opens this app's HyperOS permission page (falls back to the stock app-info page). */
    fun openPermissions(context: Context) {
        val miui = Intent("miui.intent.action.APP_PERM_EDITOR")
            .setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
            .putExtra("extra_pkgname", context.packageName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val stock = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(miui) }.onFailure { context.startActivity(stock) }
    }
}
