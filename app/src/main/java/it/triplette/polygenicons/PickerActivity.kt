package it.triplette.polygenicons

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import it.triplette.polygenicons.data.PreviewShape
import it.triplette.polygenicons.data.Store
import it.triplette.polygenicons.kit.Face
import it.triplette.polygenicons.kit.Glyph
import it.triplette.polygenicons.kit.Glyphs
import it.triplette.polygenicons.kit.Ground
import it.triplette.polygenicons.kit.Hue
import it.triplette.polygenicons.kit.IconSpec
import it.triplette.polygenicons.render.IconPainter
import it.triplette.polygenicons.ui.IconPreview
import it.triplette.polygenicons.ui.components.Caption
import it.triplette.polygenicons.ui.components.SectionHeader
import it.triplette.polygenicons.ui.components.dotGrid
import it.triplette.polygenicons.ui.theme.Pg
import it.triplette.polygenicons.ui.theme.PgTheme

/**
 * ACTION_PICK_ICON from Nova, Lawnchair and friends: choose one glyph for one app. Returns the
 * icon in the style currently set in the app, as a finished bitmap.
 */
class PickerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(this)
        val style = store.style
        setContent {
            PgTheme(store.theme) {
                val c = Pg.colors
                Column(
                    Modifier
                        .fillMaxSize()
                        .background(c.bg)
                        .dotGrid(c.dot)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                ) {
                    SectionHeader("PICK", "Icon", note = "${style.face.title} · ${style.hue.title}")
                    Spacer(Modifier.height(8.dp))
                    Caption("Style follows Polygen Icons → 01 · Pack.")
                    Spacer(Modifier.height(16.dp))
                    Glyphs.all.chunked(5).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            row.forEach { glyph ->
                                val spec = IconSpec(glyph, style.face, style.hue, style.ground)
                                IconPreview(
                                    spec, 56.dp, PreviewShape.CIRCLE,
                                    Modifier.clickable(role = Role.Button) { finishWith(glyph, spec) },
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    private fun finishWith(glyph: Glyph, spec: IconSpec) {
        val result = Intent().putExtra("icon", IconPainter.masked(spec, 192, PreviewShape.CIRCLE))
        // The pack drawable is the same picture only in the pack's own style.
        val packStyle = spec.face == Face.MATRIX && spec.hue == Hue.RED && spec.ground == Ground.DARK
        val res = resources.getIdentifier("pg_${glyph.id}", "drawable", packageName)
        if (packStyle && res != 0) {
            @Suppress("DEPRECATION")
            result.putExtra(Intent.EXTRA_SHORTCUT_ICON_RESOURCE, Intent.ShortcutIconResource.fromContext(this, res))
        }
        setResult(Activity.RESULT_OK, result)
        finish()
    }
}
