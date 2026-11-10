package it.triplette.polygenicons.ui

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    /** False while something, such as a launcher's pin prompt, sits on top of the app. */
    var resumed by mutableStateOf(false)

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

    // --- dressing many apps at once ---------------------------------------------------------

    var bulkOpen by mutableStateOf(false)
    /** Packages still to dress. Each one leaves as it lands, so a stopped run can just continue. */
    var bulkPicked by mutableStateOf(emptySet<String>())
    var bulkRun by mutableStateOf<BulkRun?>(null)
        private set
    private var bulkJob: Job? = null

    fun openBulk() {
        bulkRun = null
        bulkOpen = true
    }

    /** Apps with a glyph of their own that aren't dressed yet. */
    fun pickUndressed() {
        bulkPicked = apps.orEmpty().filter { it.mapped != null && !isOnHome(it) }.map { it.packageName }.toSet()
    }

    /** The icon [app] would get now. A shortcut already pinned keeps its glyph, label and index. */
    fun bulkIcon(app: InstalledApp, index: Int = 1): PinnedIcon {
        val existing = pinned.firstOrNull { it.packageName == app.packageName }
        return PinnedIcon(
            packageName = app.packageName,
            activity = app.activity,
            label = existing?.label ?: app.label,
            glyphId = existing?.glyphId ?: app.glyph.id,
            style = style,
            index = existing?.index ?: index,
        )
    }

    fun startBulk(scope: CoroutineScope) {
        val queue = apps.orEmpty().filter { it.packageName in bulkPicked }
        if (queue.isEmpty() || bulkJob?.isActive == true) return
        bulkRun = BulkRun(total = queue.size)
        bulkJob = scope.launch { runBulk(queue) }
    }

    fun stopBulk() {
        bulkJob?.cancel()
        bulkRun = bulkRun?.copy(current = null, end = BulkEnd.STOPPED)
    }

    /**
     * One at a time, waiting for each icon to land: launchers that confirm can only show one prompt,
     * and a pin request is refused unless we're in the foreground. Any miss ends the run, since the
     * next app would hit the same dismissed prompt or missing permission.
     */
    private suspend fun runBulk(queue: List<InstalledApp>) {
        queue.forEach { app ->
            // Pin requests need the foreground: if the user left, wait for them to come back.
            snapshotFlow { resumed }.first { it }
            bulkRun = bulkRun?.copy(current = app)
            // Lets the launcher settle the last icon before it has to find a cell for this one.
            delay(BULK_GAP_MS)
            val icon = bulkIcon(app, store.nextIndex())
            val result = withContext(Dispatchers.Default) { Shortcuts.pin(context, icon) }
            val end = when (result) {
                Shortcuts.Result.UPDATED -> null
                Shortcuts.Result.REQUESTED -> awaitPlaced(icon.id)
                Shortcuts.Result.UNSUPPORTED -> BulkEnd.UNSUPPORTED
                Shortcuts.Result.FAILED -> BulkEnd.MISSED
            }
            if (end != null) {
                bulkRun = bulkRun?.copy(end = end)
                return
            }
            store.upsert(icon)
            pinned = store.pinned
            onHome = onHome + icon.id
            bulkPicked = bulkPicked - app.packageName
            bulkRun = bulkRun?.let {
                val redrawn = result == Shortcuts.Result.UPDATED
                it.copy(done = it.done + 1, placed = it.placed + if (redrawn) 0 else 1, redrawn = it.redrawn + if (redrawn) 1 else 0)
            }
        }
        bulkRun = bulkRun?.copy(current = null, end = BulkEnd.DONE)
    }

    /** Null once [id] is on the home screen, otherwise why it never got there. */
    private suspend fun awaitPlaced(id: String): BulkEnd? {
        var limit = BULK_PROMPT_MS
        var waited = 0L
        var asked = false
        while (true) {
            if (id in withContext(Dispatchers.IO) { Shortcuts.pinnedIds(context) }) return null
            if (!resumed) {
                // A launcher's prompt is on top of us: the user takes as long as they like.
                asked = true
                snapshotFlow { resumed }.first { it }
                waited = 0L
                limit = BULK_SETTLE_MS
            }
            if (waited >= limit) return if (asked) BulkEnd.DISMISSED else BulkEnd.MISSED
            delay(BULK_POLL_MS)
            waited += BULK_POLL_MS
        }
    }

    private companion object {
        const val BULK_GAP_MS = 350L
        const val BULK_POLL_MS = 250L
        /** Longer than the 3 s HyperOS's own prompt stays up. */
        const val BULK_PROMPT_MS = 6000L
        const val BULK_SETTLE_MS = 2500L
    }
}

enum class BulkEnd { DONE, STOPPED, DISMISSED, MISSED, UNSUPPORTED }

/** Where a bulk run has got to. [end] is null while it's going. */
data class BulkRun(
    val total: Int,
    val done: Int = 0,
    val placed: Int = 0,
    val redrawn: Int = 0,
    val current: InstalledApp? = null,
    val end: BulkEnd? = null,
) {
    val running: Boolean get() = end == null
}
