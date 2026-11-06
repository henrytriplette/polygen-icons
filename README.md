# polygen-icons

Dot-matrix app icons after the **Nothing OS 5.0** lock-screen clock faces, in the
[triplet·design / antigrav-style](https://github.com/henrytriplette/antigrav-style) voice:
black ground, hairlines, one red accent, Doto read-outs. Sibling of `polygen-watch`.

Built for the **Xiaomi 15 Ultra** (HyperOS 3 · Android 16), works on any launcher.

<p align="center">
  <img src="docs/screenshots/05-home.png" alt="Dressed icons on the home screen" width="270" />
  <img src="docs/screenshots/01-pack.png" alt="01 · Pack" width="270" />
  <img src="docs/screenshots/03-make.png" alt="02 · Make" width="270" />
</p>

## Faces

| Face | After | Look |
| --- | --- | --- |
| **Matrix** | the classic Nothing dot display | lit cells over a ghost grid, red dot at twelve |
| **Gooey** | NOS 5.0 *Gooey* | fat cells bridged into one fluid shape, in the hue |
| **Micro** | NOS 5.0 *Micrographics* | hardware dial: 60-tick ring, micro label + index, square cells |
| **Segment** | segmented analogue faces | twelve arc segments, a run lit from twelve o'clock |

Each face takes one of NOS 5.0's eight clock hues (red, orange, amber, lime, green, cyan,
blue, violet) or mono, on a dark or light ground.

| Matrix | Gooey |
| --- | --- |
| ![Matrix](docs/sheet-matrix.png) | ![Gooey](docs/sheet-gooey.png) |
| **Micro** | **Segment** |
| ![Micro](docs/sheet-micro.png) | ![Segment](docs/sheet-segment.png) |

Every face in every hue, dark ground then light:

![Hues](docs/sheet-hues.png)

## The app

| 01 · Pack | 02 · Make | Choose app |
| --- | --- | --- |
| ![Pack in Gooey](docs/screenshots/02-pack-gooey.png) | ![Make](docs/screenshots/03-make.png) | ![App picker](docs/screenshots/04-picker.png) |
| **03 · Pinned** | **04 · Apply** | **Home screen** |
| ![Pinned](docs/screenshots/06-pinned.png) | ![Apply](docs/screenshots/07-apply.png) | ![Home](docs/screenshots/05-home.png) |

- **01 · Pack**: the 52-glyph library in the current face · hue · ground, with a HyperOS
  (rounded square) or circle preview mask. Tap a glyph to dress an app with it.
- **02 · Make**: pick an app (each one shows the glyph the app map gives it, or its
  initial), compare before → after, change glyph, face, hue, ground and label, then pin.
- **03 · Pinned**: every dressed shortcut, whether it is still on the home screen, and
  *Restyle all* to redraw them in the current look.
- **04 · Apply**: this phone and its launcher, the HyperOS shortcut permission, the icon pack
  for third-party launchers, and the app theme.

Screenshots are from a Pixel 8 emulator (API 36). Pixel Launcher puts the publishing app's
icon as a small badge on any pinned shortcut, and the shortcut API can't turn that off.

## Two ways onto the home screen

**Pinned shortcuts (02 · Make)** work on every launcher, including the **HyperOS System
Launcher**, which reads no third-party icon packs. Icons are 432 px adaptive bitmaps, so
each launcher masks them to its own shape. Re-pinning an app redraws it in place.

HyperOS asks before a sideloaded app adds shortcuts, with a *Deny / Allow* prompt that denies
itself after 3 s. Until the permission is granted, 02 · Make leads with **Allow shortcuts**,
which opens the app's HyperOS permission page: *Other permissions → Home screen shortcuts →
Allow*. After that, pins land without a prompt (checked on a Xiaomi 15 Ultra, HyperOS 3.0).

**Icon pack (04 · Apply)** for Nova, Smart Launcher, Lawnchair, Niagara, Kvaesitso, Nothing
Launcher and anything that reads ADW/Nova packs: 52 icons in Matrix · red · dark, mapped to
143 app components (HyperOS 3 system apps first), plus `pg_iconback` for unmapped apps and an
`ACTION_PICK_ICON` picker that returns icons in whatever style the app is set to.

## Layout

| Module | What |
| --- | --- |
| `iconkit/` | Pure Kotlin: glyphs (`Glyphs.kt`, `DotFont.kt`), faces (`Faces.kt`), hues/marks (`Marks.kt`), app map (`AppMap.kt`) |
| `generator/` | Java2D backend: renders pack PNGs, `appfilter.xml`, `drawable.xml`, launcher icon and `docs/` sheets |
| `app/` | Compose app; `render/IconPainter.kt` is the Canvas backend for the same marks |

Glyphs are ASCII art (`#` lit, `*` accent, `.` off). After editing glyphs or the app map:

```sh
./gradlew :generator:run      # regenerate pack resources + contact sheets
./gradlew :app:assembleDebug
```

Release builds read signing from `keystore.properties` or the `POLYGEN_*` environment
variables, like `polygen-watch`; without either the release APK is left unsigned.

Fonts (Doto, Space Mono, Space Grotesk) are SIL OFL 1.1; see `app/src/main/res/raw/licenses.txt`.
