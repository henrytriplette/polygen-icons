package it.triplette.polygenicons.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import it.triplette.polygenicons.data.Apps
import it.triplette.polygenicons.data.InstalledApp
import it.triplette.polygenicons.data.PinnedIcon
import it.triplette.polygenicons.data.PreviewShape
import it.triplette.polygenicons.data.Store
import it.triplette.polygenicons.data.Style
import it.triplette.polygenicons.data.ThemeMode
import it.triplette.polygenicons.kit.Glyph
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.pin.HyperOs
import it.triplette.polygenicons.pin.Shortcuts

enum class Tab(val index: String, val title: String) {
    PACK("01", "Pack"),
    MAKE("02", "Make"),
    PINNED("03", "Pinned"),
    APPLY("04", "Apply"),
}

/** Everything the screens read, backed by [Store]. Lives as long as the activity. */
class IconsState(private val context: Context) {
    private val store = Store(context)

    var tab by mutableStateOf(Tab.PACK)
    var theme by mutableStateOf(store.theme)
        private set
    var shape by mutableStateOf(store.shape)
        private set
    var style by mutableStateOf(store.style)
        private set
    var pinned by mutableStateOf(store.pinned)
        private set
    /** Our shortcut ids the launcher reports as on the home screen. */
    var onHome by mutableStateOf(emptySet<String>())
        private set
    var shortcutsAllowed by mutableStateOf<Boolean?>(null)
        private set
    var defaultLauncher by mutableStateOf<String?>(null)
        private set
    var apps by mutableStateOf<List<InstalledApp>?>(null)

    // --- the icon being made ---------------------------------------------------------------
    var picking by mutableStateOf(false)
    var target by mutableStateOf<InstalledApp?>(null)
        private set
    /** null = the app's own mapped glyph (or its initial). */
    var glyph by mutableStateOf<Glyph?>(null)
    var label by mutableStateOf("")
    var notice by mutableStateOf<String?>(null)

    fun refresh() {
        onHome = Shortcuts.pinnedIds(context)
        shortcutsAllowed = HyperOs.shortcutsAllowed(context)
        defaultLauncher = Apps.defaultLauncher(context)
    }

    fun updateTheme(mode: ThemeMode) { theme = mode; store.theme = mode }
    fun updateShape(value: PreviewShape) { shape = value; store.shape = value }
    fun updateStyle(value: Style) { style = value; store.style = value }

    fun choose(app: InstalledApp) {
        target = app
        label = app.label
        picking = false
        notice = null
    }

    /** From the pack grid: wear this glyph, then pick the app if none is chosen yet. */
    fun useGlyph(g: Glyph) {
        glyph = g
        tab = Tab.MAKE
        notice = null
        if (target == null) picking = true
    }

    /** From the pinned list: load a shortcut back into the maker. */
    fun edit(icon: PinnedIcon) {
        target = apps?.firstOrNull { it.packageName == icon.packageName }
            ?: InstalledApp(icon.packageName, icon.activity, icon.label, null)
        glyph = icon.glyph.takeIf { it.id != target?.glyph?.id }
        label = icon.label
        updateStyle(icon.style)
        notice = null
        tab = Tab.MAKE
    }

    val draftGlyph: Glyph get() = glyph ?: target?.glyph ?: Glyphs.POLYGEN

    private fun draftIndex(app: InstalledApp): Int =
        pinned.firstOrNull { it.packageName == app.packageName }?.index ?: store.nextIndex()

    val draftSpec: IconSpec
        get() = IconSpec(
            draftGlyph, style.face, style.hue, style.ground,
            IconSpec.codeFor(label.ifBlank { draftGlyph.title }),
            target?.let { draftIndex(it) } ?: 1,
        )

    fun isOnHome(app: InstalledApp?) = app != null && "pg_${app.packageName}" in onHome

    fun pin() {
        val app = target ?: return
        val icon = PinnedIcon(
            packageName = app.packageName,
            activity = app.activity,
            label = label.trim().ifEmpty { app.label },
            glyphId = draftGlyph.id,
            style = style,
            index = draftIndex(app),
        )
        val result = Shortcuts.pin(context, icon)
        if (result == Shortcuts.Result.REQUESTED || result == Shortcuts.Result.UPDATED) {
            store.upsert(icon)
            pinned = store.pinned
        }
        notice = when (result) {
            Shortcuts.Result.UPDATED -> "Redrawn in place on the home screen."
            Shortcuts.Result.REQUESTED ->
                if (HyperOs.isXiaomi) "Sent to HyperOS. Nothing appeared? Its prompt timed out: use Allow shortcuts, then pin again."
                else "Sent to the launcher. Confirm the prompt to place it."
            Shortcuts.Result.UNSUPPORTED -> "This launcher doesn't take pinned shortcuts. Use the icon pack from 04 · Apply."
            Shortcuts.Result.FAILED -> "The launcher refused the shortcut."
        }
        refresh()
    }

    /** Applies the current style to every pinned icon, redrawing the ones on the home screen. */
    fun restyleAll(): Int {
        val restyled = pinned.map { it.copy(style = style) }
        store.pinned = restyled
        pinned = restyled
        Shortcuts.update(context, restyled)
        refresh()
        return restyled.count { it.id in onHome }
    }

    /** Drops entries whose shortcut was removed from the home screen. */
    fun forgetRemoved() {
        val kept = pinned.filter { it.id in onHome }
        store.pinned = kept
        pinned = kept
    }
}
