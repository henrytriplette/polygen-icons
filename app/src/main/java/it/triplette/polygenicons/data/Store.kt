package it.triplette.polygenicons.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import it.triplette.polygenicons.kit.Face
import it.triplette.polygenicons.kit.Glyph
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.kit.Ground
import it.triplette.polygenicons.kit.Hue
import it.triplette.polygenicons.kit.IconSpec
import org.json.JSONArray
import org.json.JSONObject

enum class ThemeMode { SYSTEM, DARK, LIGHT }

/** How previews are masked: HyperOS's rounded square, or the icon-pack disc. */
enum class PreviewShape { HYPER, CIRCLE }

/** The look every new icon starts from, and what "restyle all" applies. */
data class Style(
    val face: Face = Face.MATRIX,
    val hue: Hue = Hue.RED,
    val ground: Ground = Ground.DARK,
)

/** One dressed shortcut, as pinned on the home screen. */
data class PinnedIcon(
    val packageName: String,
    val activity: String,
    val label: String,
    val glyphId: String,
    val style: Style,
    val index: Int,
) {
    /** One shortcut per app: pinning the same app again updates it in place. */
    val id: String get() = "pg_$packageName"

    val glyph: Glyph get() = Glyphs.find(glyphId) ?: Glyphs.letter(label.firstOrNull() ?: '?')

    fun spec() = IconSpec(glyph, style.face, style.hue, style.ground, IconSpec.codeFor(label), index)
}

/** Plain SharedPreferences: a few enums and a short JSON list of pinned icons. */
class Store(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("polygen_icons", Context.MODE_PRIVATE)

    var theme: ThemeMode
        get() = prefs.enum("theme", ThemeMode.DARK)
        set(value) = prefs.edit { putString("theme", value.name) }

    var shape: PreviewShape
        get() = prefs.enum("shape", PreviewShape.HYPER)
        set(value) = prefs.edit { putString("shape", value.name) }

    var style: Style
        get() = Style(
            face = prefs.enum("face", Face.MATRIX),
            hue = prefs.enum("hue", Hue.RED),
            ground = prefs.enum("ground", Ground.DARK),
        )
        set(value) = prefs.edit {
            putString("face", value.face.name)
            putString("hue", value.hue.name)
            putString("ground", value.ground.name)
        }

    var pinned: List<PinnedIcon>
        get() = runCatching { parse(prefs.getString("pinned", null) ?: "[]") }.getOrDefault(emptyList())
        set(value) = prefs.edit { putString("pinned", serialize(value)) }

    /** Adds or replaces the entry for the same app, keeping its place in the list. */
    fun upsert(icon: PinnedIcon) {
        val list = pinned.toMutableList()
        val at = list.indexOfFirst { it.id == icon.id }
        if (at >= 0) list[at] = icon else list += icon
        pinned = list
    }

    fun nextIndex(): Int = (pinned.maxOfOrNull { it.index } ?: 0) + 1

    private fun serialize(list: List<PinnedIcon>): String = JSONArray().apply {
        list.forEach {
            put(JSONObject().apply {
                put("pkg", it.packageName)
                put("activity", it.activity)
                put("label", it.label)
                put("glyph", it.glyphId)
                put("face", it.style.face.name)
                put("hue", it.style.hue.name)
                put("ground", it.style.ground.name)
                put("index", it.index)
            })
        }
    }.toString()

    private fun parse(json: String): List<PinnedIcon> {
        val array = JSONArray(json)
        return List(array.length()) { i ->
            val o = array.getJSONObject(i)
            PinnedIcon(
                packageName = o.getString("pkg"),
                activity = o.getString("activity"),
                label = o.getString("label"),
                glyphId = o.getString("glyph"),
                style = Style(
                    face = enumOr(o.optString("face"), Face.MATRIX),
                    hue = enumOr(o.optString("hue"), Hue.RED),
                    ground = enumOr(o.optString("ground"), Ground.DARK),
                ),
                index = o.optInt("index", i + 1),
            )
        }
    }
}

private inline fun <reified T : Enum<T>> enumOr(name: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == name } ?: default

private inline fun <reified T : Enum<T>> SharedPreferences.enum(key: String, default: T): T =
    enumOr(getString(key, null), default)
