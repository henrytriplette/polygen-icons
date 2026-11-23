# polygen-icons

Dot-matrix app icons in three sets: **Clock**, after the **Nothing OS 5.0** lock-screen clock
faces, **Bold**, where the glyph is the whole icon, and **Quiet**, a small glyph on a plain
ground. In the
[triplet·design / antigrav-style](https://github.com/henrytriplette/antigrav-style) voice:
black ground, hairlines, one red accent, Doto read-outs. Sibling of `polygen-watch`.

Built for the **Xiaomi 15 Ultra** (HyperOS 3 · Android 16), works on any launcher.

<p align="center">
  <img src="docs/screenshots/05-home.png" alt="Dressed icons on the home screen" width="270" />
  <img src="docs/screenshots/01-pack.png" alt="01 · Pack" width="270" />
  <img src="docs/screenshots/03-make.png" alt="02 · Make" width="270" />
</p>

## Faces

Twelve faces in three sets, the same glyphs across all of them: Clock on the left, Bold in the
middle, Quiet on the right.

![All three sets](docs/sheet-sets.png)

Each face takes one of NOS 5.0's eight clock hues (red, orange, amber, lime, green, cyan,
blue, violet) or mono, on a dark or light ground.

### 01 · Clock

| Face | After | Look |
| --- | --- | --- |
| **Matrix** | the classic Nothing dot display | lit cells over a ghost grid, red dot at twelve |
| **Gooey** | NOS 5.0 *Gooey* | fat cells bridged into one fluid shape, in the hue |
| **Micro** | NOS 5.0 *Micrographics* | hardware dial: 60-tick ring, micro label + index, square cells |
| **Segment** | segmented analogue faces | twelve arc segments, a run lit from twelve o'clock |

| Matrix | Gooey |
| --- | --- |
| ![Matrix](docs/sheet-matrix.png) | ![Gooey](docs/sheet-gooey.png) |
| **Micro** | **Segment** |
| ![Micro](docs/sheet-micro.png) | ![Segment](docs/sheet-segment.png) |

Every Clock face in every hue, dark ground then light:

![Clock hues](docs/sheet-hues.png)

### 02 · Bold

No dial and no marker at twelve. Every glyph is fitted to the same box, so it reads at launcher
size and fills the icon the way an app icon does.

| Face | Look |
| --- | --- |
| **Tile** | a plate of the hue, with the glyph punched out in chunky square cells |
| **Riso** | a two-colour print: solid glyph, with the hue landing off register behind it |
| **Neon** | one tube down the middle of every stroke: glow, tube and hot core, nested |
| **Pop** | a halftone sun in the hue behind a solid glyph with a cut-out keyline |

| Tile | Riso |
| --- | --- |
| ![Tile](docs/sheet-tile.png) | ![Riso](docs/sheet-riso.png) |
| **Neon** | **Pop** |
| ![Neon](docs/sheet-neon.png) | ![Pop](docs/sheet-pop.png) |

Every Bold face in every hue, dark ground then light:

![Bold hues](docs/sheet-hues-bold.png)

On a home screen, restyled in one tap from 03 · Pinned:

| Tile | Riso |
| --- | --- |
| ![Tile on the home screen](docs/screenshots/11-home-tile.png) | ![Riso on the home screen](docs/screenshots/12-home-riso.png) |
| **Neon** | **Pop** |
| ![Neon on the home screen](docs/screenshots/13-home-neon.png) | ![Pop on the home screen](docs/screenshots/14-home-pop.png) |

### 03 · Quiet

The minimal set. The glyph is smaller than in Bold, the ground is left bare, and the hue is
used once.

| Face | Look |
| --- | --- |
| **Line** | the glyph redrawn as vector line art, with a single mark of the hue |
| **Dot** | fine dots on a bare ground: Matrix without the grid or the marker |
| **Tone** | tone on tone: the same line art, heavier and in the hue, on a ground tinted with it |
| **Flat** | the glyph as one flat shape in the hue |

| Line | Dot |
| --- | --- |
| ![Line](docs/sheet-line.png) | ![Dot](docs/sheet-dot.png) |
| **Tone** | **Flat** |
| ![Tone](docs/sheet-tone.png) | ![Flat](docs/sheet-flat.png) |

Every Quiet face in every hue, dark ground then light:

![Quiet hues](docs/sheet-hues-quiet.png)

On a home screen (Pixel emulator; Line and Tone also checked on a Xiaomi 15 Ultra, where
*Restyle all* redrew 13 shortcuts in place):

| Line | Dot |
| --- | --- |
| ![Line on the home screen](docs/screenshots/21-home-line.png) | ![Dot on the home screen](docs/screenshots/22-home-dot.png) |
| **Tone** | **Flat** |
| ![Tone on the home screen](docs/screenshots/23-home-tone.png) | ![Flat on the home screen](docs/screenshots/24-home-flat.png) |

## The app

| 01 · Pack | 02 · Make | Choose app |
| --- | --- | --- |
| ![Pack in Gooey](docs/screenshots/02-pack-gooey.png) | ![Make](docs/screenshots/03-make.png) | ![App picker](docs/screenshots/04-picker.png) |
| **03 · Pinned** | **04 · Apply** | **Home screen** |
| ![Pinned](docs/screenshots/06-pinned.png) | ![Apply](docs/screenshots/07-apply.png) | ![Home](docs/screenshots/05-home.png) |
| **Pack in Tile** | **Pack in Riso** | **Pack in Neon** |
| ![Pack in Tile](docs/screenshots/08-pack-tile.png) | ![Pack in Riso](docs/screenshots/09-pack-riso.png) | ![Pack in Neon](docs/screenshots/10-pack-neon.png) |
| **Pack in Line** | **Pack in Dot** | **Pack in Tone** |
| ![Pack in Line](docs/screenshots/18-pack-line.png) | ![Pack in Dot](docs/screenshots/19-pack-dot.png) | ![Pack in Tone](docs/screenshots/20-pack-tone.png) |

- **01 · Pack**: the 52-glyph library in the current face · hue · ground, with a HyperOS
  (rounded square) or circle preview mask. Tap a glyph to dress an app with it.
- **02 · Make**: pick an app (each one shows the glyph the app map gives it, or its
  initial), compare before → after, change glyph, face, hue, ground and label, then pin.
  *Dress many apps* does the same for a whole list in one look.
- **03 · Pinned**: every dressed shortcut, whether it is still on the home screen, and
  *Restyle all* to redraw them in the current look.
- **04 · Apply**: this phone and its launcher, the HyperOS shortcut permission, the icon pack
  for third-party launchers, and the app theme.

Screenshots are from a Pixel 8 emulator (API 36). Pixel Launcher puts the publishing app's
icon as a small badge on any pinned shortcut, and the shortcut API can't turn that off; the
app's icon is a plain hexagon so the badge stays quiet. The HyperOS System Launcher adds no
badge: on a Xiaomi 15 Ultra (HyperOS 3.0) pinned icons show only the icon, clipped to its
rounded square.

## Two ways onto the home screen

**Pinned shortcuts (02 · Make)** work on every launcher, including the **HyperOS System
Launcher**, which reads no third-party icon packs. Icons are 432 px adaptive bitmaps, so
each launcher masks them to its own shape. Re-pinning an app redraws it in place.

HyperOS asks before a sideloaded app adds shortcuts, with a *Deny / Allow* prompt that denies
itself after 3 s. Until the permission is granted, 02 · Make leads with **Allow shortcuts**,
which opens the app's HyperOS permission page: *Other permissions → Home screen shortcuts →
Allow*. After that, pins land without a prompt (checked on a Xiaomi 15 Ultra, HyperOS 3.0).

**Dress many apps (02 · Make)** pins a ticked list in one face · hue · ground. It starts with
every mapped app that isn't dressed yet; shortcuts already on the home screen keep their glyph
and label and just redraw.

| Pick | Running | Result |
| --- | --- | --- |
| ![Dress many](docs/screenshots/15-bulk.png) | ![Bulk run in progress](docs/screenshots/16-bulk-running.png) | ![Home screen after a bulk run](docs/screenshots/17-bulk-home.png) |

Pins go one at a time, each waiting until the icon has landed. The queue waits if you leave the
app, because a launcher only accepts pin requests from the foreground. A dismissed prompt or an
icon that never lands ends the run with the rest still ticked, so *Continue* picks up from there.

Launchers that confirm each pin ask once per app, and the original icons stay where they are. Pixel
Launcher holds confirmed pins until you return to the home screen and places them with the icon
from that moment, so go home once before redrawing icons you just pinned. The bulk run has been
tested on Pixel Launcher only, not yet on HyperOS.

**Icon pack (04 · Apply)** for Nova, Smart Launcher, Lawnchair, Niagara, Kvaesitso, Nothing
Launcher and anything that reads ADW/Nova packs: 52 icons in Matrix · red · dark, mapped to
143 app components (HyperOS 3 system apps first), plus `pg_iconback` for unmapped apps and an
`ACTION_PICK_ICON` picker that returns icons in whatever style the app is set to.

## Layout

| Module | What |
| --- | --- |
| `iconkit/` | Pure Kotlin: glyphs (`Glyphs.kt`, `DotFont.kt`), line drawings (`Strokes.kt`), faces (`Faces.kt`), hues/marks (`Marks.kt`), app map (`AppMap.kt`) |
| `generator/` | Java2D backend: renders pack PNGs, `appfilter.xml`, `drawable.xml`, launcher icon and `docs/` sheets |
| `app/` | Compose app; `render/IconPainter.kt` is the Canvas backend for the same marks |

Glyphs are ASCII art (`#` lit, `*` accent, `.` off). Line can't be traced from cells, so each
glyph and letter also has a vector drawing in `Strokes.kt`, on a 24-unit grid; a new glyph needs
both. After editing glyphs or the app map:

```sh
./gradlew :generator:run      # regenerate pack resources + contact sheets
./gradlew :app:assembleDebug
```

Release builds read signing from `keystore.properties` or the `POLYGEN_*` environment
variables, like `polygen-watch`; without either the release APK is left unsigned.

Fonts (Doto, Space Mono, Space Grotesk) are SIL OFL 1.1; see `app/src/main/res/raw/licenses.txt`.
