# UI REDESIGN — IMPLEMENTATION PROMPT (machine-facing)

Audience: a future Claude Code session. Dense spec. Execute in phases (§17). Cite-tags `[S#]` → §19.
Research date: 2026-12-05. Repo state at time of writing: v0.3.0, commit f1c89c3, 50 levels.

---

## 0. HARD CONSTRAINTS

- Stack fixed: Kotlin 2.5.0, Compose Multiplatform 1.13.0, AGP 9.5.3, targets android / iosArm64 / iosSimulatorArm64 / jvm("desktop") / wasmJs. All UI in `shared/src/commonMain`. Platform code only via `expect/actual` (androidMain, iosMain, desktopMain, wasmJsMain).
- DO NOT change game rules, `Level` text format, `Solver`, or any level layout in `Levels.kt`. `LevelsTest` must stay green unchanged. Add new tests; never weaken existing ones.
- Sandbox cannot reach Google Maven / Actions artifacts. Build + verify via CI (`.github/workflows/build.yml`). Web build lands on `web-dist` branch.
- Every main push builds a release APK keyed by `versionName` in `androidApp/build.gradle.kts`. Bump `versionCode`/`versionName` once per phase PR that ships (0.4.0, 0.5.0, …).
- Character MUST be original (§3.1). No Pac-Man name, shape, colors, ghosts, maze, pellets, sounds. Atari v. Philips held the Pac-Man "gobbler" character and ghost designs to be protectable expression; the maze-chase idea is not [S1].
- Food art: draw as original vectors in code (`ImageVector`/`DrawScope`). DO NOT render food via Unicode emoji `Text` (wasm has no color emoji font; glyphs differ across Android/iOS). Third-party art only if license verified at import time and listed in a Credits screen (§12).
- No ads, no IAP, no energy/lives, no timers in core mode. Premium-feel, relaxed (Two Dots: no timer → plan ahead [S2]).
- Every new user-facing string in one place (`ui/Strings.kt`) to enable localization later.

## 1. CURRENT STATE AUDIT (read before coding)

Files: `ui/App.kt` (291 lines: Palette, GameScreen, Header, StatusLine, Controls, EndCard), `ui/Board.kt` (158: Board, Tile, Player), `game/Game.kt` (immutable `Game(level, path)`; `status`, `moves`, `move`, `moveTo`, `undo`, `restart`, `hint()`), `game/Level.kt`, `game/Levels.kt`, `game/Solver.kt` (`parityOk`, `solveFrom(level,path)`, `countSolutions`).

Defects / gaps → fix:
| # | Where | Problem | Fix |
|---|---|---|---|
| A1 | App.kt GameScreen | `cleared` is `mutableStateListOf` in memory; progress lost on app kill | Persist (§10) |
| A2 | App.kt Header | ‹ › arrows let player jump to any level; no lock, no map | Level map + unlock rules (§8) |
| A3 | App.kt bottom | "Solver: parity ok, N winning routes" debug text shown to players | Remove from player UI; keep behind `DEBUG_OVERLAY` flag (desktop/dev only) |
| A4 | App.kt bottom | Instruction line "Swipe, tap…" always visible | Replace with onboarding (§9); show in Help sheet |
| A5 | Board.kt pointerInput | Swipe = ONE step per gesture; tap only adjacent | Continuous drag path + drag-back-to-undo (§6) |
| A6 | Board.kt Tile | Each tile is its own `Canvas` composable + `animateFloatAsState`; fine at 56 tiles but no shared effects layer | One board `Canvas` + overlay particle layer (§16) |
| A7 | Board.kt Player | Static dark circle with 2 eyes, linear 140ms tween; no facing, no squash, no life | Character system (§3) |
| A8 | everywhere | No sound, no haptics | §11 |
| A9 | everywhere | No semantics: Canvas tiles invisible to TalkBack/VoiceOver | §13 |
| A10 | EndCard | Overlays board, same visual weight for win/fail, no reward beat | Win sheet + fail treatment (§7) |
| A11 | Controls | Material `OutlinedButton` text-only; Restart disabled at start; Hint unlimited and free | Icon buttons + hint economy (§9.3) |
| A12 | Theme | Single hardcoded `Palette`, system font | Design tokens + per-world theme + bundled rounded font (§4) |
| A13 | Board cell | `min(maxW/w, maxH/h, 110.dp)`; 8-wide levels on 360dp phone → ~40dp cells < 48dp target | Full-bleed board, 4dp gutters, drag input tolerates small cells (§6, §13) |
| A14 | Status text | Stuck/early exit only explain in text; stranded tiles not shown | Highlight stranded food on fail (§7.2) |
| A15 | Keyboard | Works (arrows/WASD/Z/U/Backspace/R/H/N/Enter). Keep; add Esc→map, M→mute | — |

## 2. DESIGN PILLARS

1. Theme maps to rule: "Eat everything on the table, save dessert for last." Tile = plate of food. Step on → creature eats it. Leave → empty plate drops away. Exit = covered dessert dish (cloche). Early exit = "dessert before dinner" (fail). This reframes the core insight ("leave nothing behind") as "clean plate" — intuitive for all ages.
2. Every input gets a response within 1 frame (visual) and ≤50ms (sound/haptic). Juice = many small redundant responses to one action [S3][S4].
3. Calm, readable board first; spectacle only at moments (eat, win). No flashing, no constant motion on the board (accessibility §13).
4. Teach by doing; text ≤ 1 short line per level [S5][S6].
5. Progress is always visible and always saved.

## 3. PLAYER CHARACTER (original "chomper")

### 3.1 Identity (originality guardrails)
- Working name `Nom` (placeholder; run a store + trademark search before release; alternates: `Mochi`, `Bitsy`, `Gulp`). Never "-Man", never "Pac".
- Body: soft rounded dumpling / mochi shape seen from 3/4 top-down (matches board camera), slightly wider than tall (w:h ≈ 1.15:1), flattened bottom, two stubby feet, small leaf sprout on head (food theme, also gives silhouette a "top" and a facing cue).
- Mouth: WIDE horizontal frog/hippo-style mouth on the FRONT of the body that opens vertically (jaw drops), showing a dark mouth interior + tongue. NOT a wedge cut from a circle; NOT side-profile.
- Color: coral/peach body (#FF8A65 base, #FFB199 belly highlight, #D9603F shade), dark ink outline 0.035w. NOT yellow. Eyes: two large white ovals with ink pupils, separate from body outline (pupils move independently).
- Avoid list (enforce in review): yellow disc; wedge-mouth; ghosts/chasers; maze walls; pellet rows; "waka" two-tone sound; arcade-black backgrounds.

### 3.2 Rig (draw in code)
`CharacterPainter.draw(scope, state: CharacterPose)` with parameters (all Float):
`x, y` (board px), `facing` (Dir → body yaw: shift mouth/eyes ±0.08w toward dir; for Up show back of head + sprout bigger, mouth hidden), `squashX, squashY` (1=neutral), `hopZ` (0..1 vertical lift, shadow shrinks + fades), `mouthOpen` (0..1), `blink` (0..1), `pupilDx, pupilDy` (-1..1), `belly` (0..1 fill, scales body +0..8%), `mood` enum {Neutral, Happy, Worried, Sad, Bonk}, `sproutWobble` (rad).
Drive with `Animatable`s in a `CharacterController` (state holder, `remember`ed per level). No recomposition per frame: read animatables inside `drawWithCache`/`Canvas` lambda.
Optional alternative: Lottie via Compottie (KMP) — only if a designer supplies JSON; default is code-drawn (zero asset risk, scales with cell size).

### 3.3 Animation states (timings for default motion; §13 reduce-motion halves distances and drops squash)
| State | Trigger | Spec |
|---|---|---|
| Idle | no input | breathe: squashY 1↔0.97 sine 2.4s; blink every rand(2.5–6)s, 120ms; sprout sway ±6°. After 1.5s idle (assist on): pupils glance to a valid neighbor in turn every 0.8s |
| Anticipate | move accepted | 0–40ms: squashX 1.10, squashY 0.88, pupils snap to dir |
| Hop | | 40–170ms: translate tile→tile `FastOutSlowIn`; hopZ arc peak 0.18 cell at mid; stretch squashX 0.94 squashY 1.08 at mid; shadow scale 1→0.7→1 |
| Land + chomp | arrival | 170–210ms: squash 1.12/0.86 then spring back (`spring(dampingRatio=0.45, stiffness=600)`); 170–330ms: mouthOpen 0→1→0→0.6→0 (two bites); food item: scale 1→1.15 (bite1, add bite-mark mask) → 0 with 6–10 crumb particles in item palette; belly += 1/level.size |
| Queue | input during hop | accept up to 2 buffered moves; when buffer non-empty compress remaining anim to 60% |
| Invalid | tap/drag to illegal tile | Bonk: body shakes x ±0.06 cell, 3 cycles 180ms; pupils look at target; `Reject` haptic; soft "boop" |
| Undo | undo/drag-back | Reverse hop to previous tile (same timings ×0.8); food on tile left re-appears via scale 0→1 (spring) with sparkle "un-eat"; plate under destination rises back (reverse sink); belly −= 1/size |
| Last bite ready | remaining==1 & standing next to exit | cloche lid lifts 6° and wiggles; Nom faces dessert, mood Happy |
| Win | Status.Won | lid flies off (arc), Nom eats dessert (3 chomps), belly 1.0 → "burp" (squash 1.2/0.8 + small puff particle), happy hop ×2, confetti of all eaten item types (≤40 particles, 1.2s) |
| Stuck | Status.Stuck | mood Worried: sweat drop, pupils dart to each stranded food (§7.2), body sag squashY 0.94 |
| Early exit | Status.EarlyExit | lid stays shut, Bonk on cloche, mood Sad, "Clean plate first!" bubble |
| Level start | enter level | Nom drops onto start plate from above (hopZ 1→0, 260ms, land squash), plates pop in staggered by (x+y)*18ms, max 400ms total |

## 4. VISUAL DESIGN SYSTEM

### 4.1 Tokens (`ui/theme/Tokens.kt`)
- Spacing: 4, 8, 12, 16, 24, 32 dp. Corner radii: 8 (chips), 16 (cards), 24 (sheets), pill (buttons).
- Elevation by shadow color not Material tonal: 0 / 2dp soft / 8dp sheet.
- Typography: bundle ONE rounded OFL font (candidates: Nunito, Fredoka, Baloo 2 — verify OFL on Google Fonts) via Compose Resources (`compose.components.resources`, `Res.font.*`). Scale: Display 32/700, Title 22/700, Body 16/500, Label 14/600, Caption 12/500. Respect system font scale (use sp; cap level-title at 1.3× to avoid wrap overflow).
- Motion tokens: `fast=120ms`, `base=220ms`, `slow=400ms`; easing `EmphasizedDecelerate` for enter, `FastOutLinearIn` for exit; springs `bouncy(0.45,600)`, `gentle(0.8,300)`.

### 4.2 Color
- Base UI (all worlds): ink #2B2320, paper #FFF8EE, muted #8C7B70, accent coral #FF7A59 (Nom), success #3BB273, warn #FFB020, danger #E5484D. All text ≥4.5:1 on its bg [S7].
- Per-world theme `WorldTheme(tablecloth: Color, tableclothPattern: Pattern, plate: Color, plateRim: Color, accent: Color, music: Track)`. Tablecloth = board background, low-contrast pattern (gingham, dots, stripes) at ≤8% contrast so food reads.
- Dark mode: separate tablecloth tones (deep navy/plum), plates stay light → food contrast preserved.

### 4.3 Board rendering
- Plate (tile): rounded-square plate seen top-down, 0.9 cell, rim ring 0.08w, soft drop shadow offset (0, 0.04w). Plate color neutral cream so any food contrasts.
- Food sits centered, 0.62 cell, with its own 1px-equivalent ink outline (shape legibility at 32dp).
- Gone tile: empty plate after Nom leaves: tilt 8°, drop (translateY 0.25 cell, scale 0.65, alpha→0) 320ms (reuse current sink curve). Optionally a tiny ripple/crumb where it was (static 2 crumbs, alpha 0.25) to mark history without clutter.
- Start plate: same as others but food already being eaten at level start (Nom lands, eats first item as intro).
- Exit: golden plate + silver cloche dome with knob + small star emblem. Shape-distinct (dome) so color-blind safe.
- Valid-move affordance (assist, default ON for levels 1–9, setting thereafter): adjacent edible plates show a soft pulsing rim (alpha 0.25↔0.5, 1.2s), never flashing.
- Hint: target plate gets warm glow ring + Nom pupils locked on it + dotted footprint arc from Nom to it; persists until next move.

## 5. FOOD ITEMS (one per level, 50 distinct)

Rules: one food type for all non-exit tiles of a level; different across levels; worlds group the curriculum and give unlock moments (new world = new tablecloth + music + food family, à la Two Dots worlds tied to mechanics [S2]). Each item must be identifiable by silhouette alone at 28dp (test: render ink-only silhouettes grid; no two confusable). Each item has: `id`, `displayName`, `palette(base, shade, highlight, crumb)`, `idle` micro-anim (optional, ≤ 2% scale or ≤ 4° rotate, period ≥ 2s, phase-offset by tile index so board never pulses in sync), `drawFn(DrawScope, size)`.

| World (levels) | Curriculum (from Levels.kt) | Tablecloth | Foods by level |
|---|---|---|---|
| 1 Orchard (1–9) | intro, rooms | green gingham | 1 apple, 2 pear, 3 cherry pair, 4 strawberry, 5 orange, 6 banana, 7 grape bunch, 8 peach, 9 lemon |
| 2 Bakery (10–16) | bridges | flour-white w/ wheat dots | 10 croissant, 11 cookie (choc chips), 12 donut (sprinkles), 13 cupcake, 14 pretzel, 15 bread loaf, 16 muffin |
| 3 Garden (17–24) | loops | soil-brown stripes | 17 carrot, 18 broccoli, 19 tomato, 20 corn cob, 21 pea pod, 22 mushroom, 23 eggplant, 24 bell pepper |
| 4 Sweet shop (25–29) | large | pink candy stripe | 25 wrapped candy, 26 lollipop, 27 ice-cream cone, 28 chocolate bar, 29 macaron |
| 5 Street food (30–39) | open floors I | red check | 30 pizza slice, 31 burger, 32 taco, 33 hot dog, 34 dumpling, 35 onigiri, 36 sushi roll, 37 fried egg, 38 cheese wedge, 39 pancake stack |
| 6 Grand feast (40–50) | open floors II, finale | navy w/ gold stars | 40 watermelon slice, 41 pineapple, 42 avocado half, 43 coconut, 44 kiwi half, 45 pumpkin, 46 honey pot, 47 popcorn box, 48 waffle, 49 pie slice, 50 birthday cake slice |

- Exit is always the cloche (constant learnable symbol). Under the lid: world dessert revealed on win (W1 apple pie, W2 cream puff, W3 carrot cake, W4 sundae, W5 churro, W6 layered birthday cake).
- Data: `FoodType` enum + `Foods.forLevel(number)`; mapping lives outside `Levels.kt` (keeps level file/test untouched). Tests: 50 levels → 50 distinct foods; every level maps to a world; worlds contiguous.
- Art pipeline: hand-write `ImageVector` builders (paths) in `ui/food/*.kt`, ≤ ~40 path ops each, flat colors + one highlight + one shade + ink outline. Keep a shared style helper (outline width, highlight alpha). Optional sources only after license check: Kenney (CC0, 3D food kit is 3D → not directly usable) [S8]; Microsoft Fluent Emoji (MIT, verify), Noto Emoji (Apache-2.0, verify), OpenMoji (CC BY-SA → share-alike, avoid). If imported SVG: convert to ImageVector, record in `CREDITS.md` + Credits screen.
- Collection meta: each food eaten for the first time enters the "Pantry" book (§14.2).

## 6. INPUT

- Drag path (primary on touch): `pointerInput` with `awaitEachGesture`. On down: if pointer on Nom's tile or adjacent → start trace. On move: map position → cell (use cell center hit radius 0.5 cell; add hysteresis 0.15 cell to avoid jitter at borders). For each newly entered cell: if it equals `path[path.size-2]` → undo; else if in `game.moves` → move; else ignore (no bonk while dragging; bonk only on discrete tap). If pointer skips a cell (fast drag) interpolate along the straight line cell by cell.
- Swipe (keep for one-handed): flick velocity > 800 dp/s and distance < 1 cell → single step in dominant direction (current behavior retained as fallback).
- Tap: adjacent valid → move; previous tile → undo; other → Bonk + Reject haptic.
- Keyboard: keep existing map; add Esc/Backspace-long → map, M → mute, ? → help.
- Moves are applied to `Game` immediately (logic is instant); animation is a presentation queue consuming state diffs. Never block input on animation.
- Edge: drag must not be stolen by the map scroll container (game screen has no scroll).

## 7. FEEDBACK STATES & FLOWS

### 7.1 HUD (game screen layout, portrait, top→bottom)
1. Top bar 56dp: [Back-to-map icon 48dp] [World chip "Orchard · 4/9"] [spacer] [Settings icon 48dp].
2. Title row: "4 · Square room" Title style; lesson as Nom speech bubble (first visit only, tap to dismiss; re-open via (i) button).
3. Board: fills remaining height; side gutters 4dp; centered.
4. Progress: "Plates left: 7" + belly meter (horizontal pill, fills with food color); exit icon at end of the bar.
5. Bottom bar: 3 round icon buttons 56dp (Undo ↺, Restart ⟲, Hint 💡-shaped vector + badge count). Thumb zone; order mirrored in left-handed setting.
Landscape/tablet/desktop (width ≥ 600dp): board left (max square), HUD column right.

### 7.2 Fail states
- Stuck: dim board 20%, stranded plates (unvisited & unreachable) glow danger-outline + pulse once; Nom Worried; bottom sheet (not overlay on board): "Stuck — 3 plates can't be reached." Primary [Undo] secondary [Restart]. Undo returns to play and closes sheet.
- EarlyExit: cloche bonk; sheet "Clean plate first! 5 plates left behind." Same buttons. Show leftover plates highlighted.
- Optional "strand warning" assist (setting, default off after world 1): when a move makes some remaining plate unreachable or creates ≥2 dead-ends (cheap graph check: connected components of remaining tiles + degree-1 count; full `Solver.solveFrom` for ≤ 56 tiles is acceptable off main thread), show a subtle amber crack on those plates immediately. This teaches planning without giving the answer.

### 7.3 Win flow (≤ 2.5s total, tap anywhere to skip to end)
Nom dessert sequence (§3.3) → bottom sheet rises: level name, stars fill one-by-one (each +1 semitone, `Confirm` haptic per star), stats line ("No hints · 2 undos"), new-food card if first clear ("Added to Pantry: Strawberry"), buttons: primary [Next ▶] (full-width, coral), secondary [Replay] [Map]. Enter/N = Next.
- World complete (levels 9,16,24,29,39,50): extra beat — world medal + dessert unlocked + share card (§14.4).

### 7.4 Stars (rules visible on win sheet and map long-press)
★1 clear. ★2 clear with no hint. ★3 clear with no hint and no restart (undo allowed ≤ level.size/4 — avoid punishing exploration; tune with playtests). Store best per level. Gummy Drop critique: ambiguous star rewards confuse — so stars only unlock cosmetics/pantry pages, never gate progress [S9].

## 8. LEVEL MAP (home screen)

- Vertical scrolling "table runner" path through world scenes, bottom→top (saga map). Each node = plate showing that level's food (silhouette grey if locked), level number, 0–3 stars beneath.
- Node states distinct by shape+icon, not color only [S10]: locked (lid closed + lock), open (food visible), current (Nom standing on it, idle anim, gentle pulse ring), cleared (stars), perfect (gold rim).
- World header cards between sections: world name, tablecloth swatch, progress x/y, stars x/3y, dessert reward icon.
- Unlock: level n+1 unlocks on clearing n. Anti-stall window: up to 3 open uncleared levels at once (clearing any opens next), so a stuck player can advance. World k+1 unlocks when world k has all levels cleared OR all but 1.
- On returning from a win: map auto-scrolls to new current node, Nom hops along path to it (600ms), node unlock pop (spring) + sound [S10].
- Top bar: total stars, Pantry button, Daily button (§14.1), Settings.
- App launch: first launch → straight into Level 1 (no menu) [S6]. Later launches → map scrolled to current node with "Continue" FAB (resumes level; restores in-progress path if saved).

## 9. ONBOARDING, HELP, HINTS

### 9.1 Teach by doing (no text walls)
- L1 (corridor): ghost-hand drag animation from Nom across 2 plates; repeats until first move; then hides. Bubble: "Eat them all!" After first step: plate falls → bubble "No going back."
- L2: no help except bubble "Turns work too."
- L3 (loop, exit adjacent to start): bubble "Dessert last!" If player hits early exit → special first-time explanation sheet with 2-frame illustration (wrong vs right) then auto-undo.
- L4: first time Undo appears pulsing after any fail: "Undo takes back one bite."
- Hint button introduced on L5 with a pointer and 3 free hints.
- Contextual tips once each, stored in settings; all re-viewable in Help (?).
Per Apple onboarding guidance: short steps at relevant moments, let player act ASAP, skippable, replayable, defer non-essentials (rating prompt, notifications) until after world 1 [S6].

### 9.2 Help sheet
Rules in 3 illustrated cards (Eat every plate · Plates fall behind you · Dessert last), controls table, accessibility features list (GAG: describe accessibility in-game [S7]).

### 9.3 Hint economy (no money)
- Wallet starts at 3. Earn: +1 per level first 3-starred, +1 per daily puzzle, +2 per world completion. Cap 9.
- Hint = next correct plate (existing `Game.hint()`; runs solver from current path; if null → "No clean route from here — undo" + highlight last bad move: find largest k where `solveFrom(path.take(k))` != null, point to that step).
- When wallet = 0: free "rewind to last good step" still available (uses the k-search) — never hard-block a player.
- After 3 fails on same level: offer one free hint (sheet), not a skip.
- Hint costs a star (★2) — state that clearly on the button tooltip.

## 10. PERSISTENCE & STATE

- Library: `com.russhwolf:multiplatform-settings` (no-arg, supports android/ios/jvm/wasm via localStorage — verify current version & wasmJs support), or `expect class Store` with SharedPreferences / NSUserDefaults / java.util.prefs / localStorage. JSON via kotlinx.serialization.
- Schema `SaveV1 { version=1, levels: Map<Int, LevelRecord(bestStars, cleared, perfect, attempts, hintsUsed)>, wallet: Int, currentLevel: Int, inProgress: {level, path:List<Int>}?, pantry: Set<FoodType>, settings: Settings, tipsSeen: Set<String>, daily: {lastDate, streak, best} }`. Migrations by version.
- Save on every state change debounced 300ms + on lifecycle pause. Never block UI.
- Screen state: simple `sealed interface Screen { Map; Game(level); Pantry; Settings; Daily }` in an `AppState` holder; system back (Android `BackHandler` via expect/actual or CMP `BackHandler` if available in 1.13 — verify) pops to Map. Optional: `org.jetbrains.androidx.navigation:navigation-compose` (verify version matching CMP 1.13).

## 11. SOUND & HAPTICS

### 11.1 Sound
- `expect object Sfx { fun play(id: SfxId, pitch: Float = 1f, volume: Float = 1f); fun setMusic(track: Track?) }`. actuals: Android `SoundPool` (low latency, preload, rate 0.5–2.0 for pitch); iOS `AVAudioEngine` + `AVAudioUnitTimePitch` or pre-rendered pitched variants with `AVAudioPlayer`; desktop `javax.sound.sampled.Clip`; wasm WebAudio (`AudioContext`, `playbackRate`) — must resume context on first user gesture. KMP libs exist (gadulka, compose-media-player, basic-sound) but are geared to media playback; prefer own thin expect/actual for SFX latency.
- Musical feedback: chomp pitch steps up a major pentatonic scale per consecutive bite (C D E G A C' …, wrap after 2 octaves), so a level "plays a melody" ending in a resolving chord on dessert. Undo plays the previous note reversed/softer. Interaction sounds in key with world music (Monument Valley 3: interaction sounds tuned and harmonically in key with scene music [S11]).
- SFX list: chomp(3 variants, random), plate_drop (soft wooden tok), bonk, undo_rewind, hint_chime, lid_wiggle, lid_pop, dessert_jingle, star_1..3 (rising), unlock_pop, world_fanfare (≤3s), ui_tap, sheet_open.
- Music: one calm loop per world (60–90 BPM, ≤ 90s loop, OGG/AAC ≤ 1MB each). Duck music −6dB during win jingle.
- Sources: commission/compose or CC0 packs (Kenney audio packs are CC0 — verify each pack page; freesound CC0 filter). Record origin in CREDITS.md. Never ship un-licensed audio.
- Separate volumes: SFX, Music; master mute. Sound never sole carrier of info [S7].

### 11.2 Haptics
- Use `LocalHapticFeedback.current.performHapticFeedback(type)`. Types available in current Compose: Confirm, ContextClick, GestureEnd, GestureThresholdActivate, KeyboardTap, LongPress, Reject, SegmentFrequentTick, SegmentTick, TextHandleMove, ToggleOff, ToggleOn, VirtualKey [S12]. Verify iOS/wasm mapping in CMP 1.13 (web haptics tracked as CMP-7656 [S13]); if a type is a no-op on iOS, add expect/actual using `UIImpactFeedbackGenerator`/`UINotificationFeedbackGenerator`.
- Map: each committed move (tap, swipe or drag cell) → SegmentTick (do not fire per pointer pixel); invalid → Reject; undo → GestureThresholdActivate; win → Confirm; each star → Confirm; stuck/early exit → Reject; toggle settings → ToggleOn/Off.
- Settings toggle "Haptics" (default on) [S7].

## 12. SETTINGS SCREEN
Sound volume, Music volume, Haptics, Reduce motion (default = system: Android `Settings.Global.ANIMATOR_DURATION_SCALE==0` / iOS `UIAccessibility.isReduceMotionEnabled` / web `prefers-reduced-motion`), Show valid moves, Strand warning, High-contrast board, Left-handed controls, Language (future), Replay tutorial, Reset progress (confirm dialog, 2-step), Credits & licenses, Version.

## 13. ACCESSIBILITY (Game Accessibility Guidelines basic tier [S7] + mobile heuristics [S14])
- Touch: interactive UI ≥ 48dp; board cells may go to ~40dp on 8-wide levels at 360dp width → acceptable only because drag input tolerates it; add pinch-free "zoom board" toggle that hides HUD text to grow board, and landscape support.
- Color: never color-only. Exit = dome shape; stranded = outline + icon; locked = lock icon. Test with deuteranopia/protanopia/tritanopia simulation; foods differ by silhouette.
- Motion: reduce-motion mode: no squash/stretch, hops become 120ms slides, no confetti (static "Clear!" stamp), no idle food wobble, no screen shake (never use screen shake on board anyway). No flashing > 3/s.
- Screen readers: board as a semantics container; each plate node `contentDescription="Strawberry, row 2, column 3"` + state (eaten/next to you/dessert/locked); Nom node announces position + "N plates left". Custom accessibility actions on board: Move up/down/left/right, Undo, Hint. Live region announces results ("Ate strawberry. 6 left.", "Stuck. 3 plates stranded."). Verify TalkBack (Android) + VoiceOver (iOS CMP accessibility is supported; verify).
- Text: font scale up to 200% without clipping HUD (wrap/scale down titles). Contrast ≥ 4.5:1.
- Cognitive: one-line lessons; Help re-playable; unlimited undo always; no timers in main mode.
- Settings persisted [S7].

## 14. ENGAGEMENT & RETENTION (ethical, no dark patterns)

### 14.1 Daily Plate (daily puzzle)
- One generated level per local date, seeded by `yyyymmdd`. Needs a generator in commonMain (the v0.3.0 generator scripts were sandbox-only, not in repo → port: random open floor shape 6×6..8×8 with holes, pick S/E by parity, accept if `countSolutions(limit=2)==1` and size 30–50; deterministic RNG `kotlin.random.Random(seed)`; must finish < 300ms on low-end device — else precompute 365 seeds in CI into a resource file).
- Rewards: +1 hint, streak counter (streak freeze: 1 free miss per week), shareable result (§14.4). Daily/gameplay-linked rewards beat bare login gifts [S15][S16].
### 14.2 Pantry (collection)
Grid of 50 foods + 6 desserts; locked silhouettes; tap shows food card with fun one-liner and the level it came from. Completion % on map. Collection albums drive completionists [S16].
### 14.3 Cosmetics for Nom
Hats/bibs/sprout variants unlocked by star totals (e.g., every 15★) and world completions. Purely visual. Hat must not break silhouette readability.
### 14.4 Share card
Wordle-style text + optional image: "Last Footstep #Daily 342 🍓 Clean plate ★★★ no hints". Two Dots-style friendly share prompt at world completion only, never interstitial [S2].
### 14.5 Do NOT add
Energy/lives, timers, loot boxes, forced ads, push spam. Notification opt-in only after world 1, one daily reminder max, off by default.

## 15. COPY / VOICE
Short, warm, food puns sparingly. Status strings:
- Playing: "{n} plates left" · Won: "Clean plate!" · Stuck: "Stuck — {n} plates out of reach" · EarlyExit: "Dessert's for clean plates. {n} left." · Hint none: "No clean route from here. Undo a few bites."
Level names from `Levels.kt` stay; lessons shown as Nom's bubble.

## 16. ARCHITECTURE / FILE PLAN
```
shared/src/commonMain/kotlin/com/lastfootstep/
  game/            (unchanged) + Stars.kt, Progress.kt, HintWallet.kt, Strand.kt (reachability), Generator.kt (daily)
  data/            SaveV1.kt, Store.kt (expect), Settings.kt
  platform/        Sfx.kt (expect), Haptics.kt (wrapper), ReduceMotion.kt (expect), BackHandler.kt (expect if needed)
  ui/theme/        Tokens.kt, Typography.kt, WorldTheme.kt, Colors.kt
  ui/food/         FoodType.kt, Foods.kt (level→food/world), one file per world with ImageVector builders
  ui/character/    CharacterPose.kt, CharacterPainter.kt, CharacterController.kt
  ui/board/        BoardView.kt (single Canvas + semantics), PlatePainter.kt, ClochePainter.kt, Particles.kt, BoardInput.kt, Presentation.kt (state-diff → anim queue)
  ui/screens/      MapScreen.kt, GameScreen.kt, WinSheet.kt, FailSheet.kt, SettingsScreen.kt, PantryScreen.kt, DailyScreen.kt, HelpSheet.kt
  ui/App.kt        AppState + screen switch
  ui/Strings.kt
```
- Performance: board drawn in one `Canvas` using `drawWithCache` for static layers (tablecloth, plates); dynamic layer reads `Animatable` values in draw phase only. Particles: fixed pool (max 64), simulated in `withFrameNanos` loop only while alive. Target 60fps on mid Android, smooth on wasm. Pre-build `ImageVector`→`Painter` once per food per level.
- Presentation queue: compare old/new `Game.path` → events {Moved(to), Undone(from,to), Restarted, Won, Stuck, EarlyExit}; animator consumes.
- Dependencies to add (verify latest compatible with CMP 1.13 / Kotlin 2.5 before adding): compose resources (bundled with CMP plugin), kotlinx-serialization-json, multiplatform-settings (optional), navigation-compose CMP (optional).

## 17. PHASED DELIVERY (one PR each; CI green; bump version)
| Phase | Scope | Acceptance |
|---|---|---|
| P1 Foundation (0.4.0) | tokens/theme/font; AppState + Map screen (simple list/grid OK) with lock rules; persistence SaveV1; remove debug text (A3/A4); settings screen skeleton; stars logic + tests | progress survives restart on Android & web; locked levels not enterable; unit tests for Stars, unlock window, save round-trip |
| P2 Food board (0.5.0) | FoodType + 50 vectors + 6 desserts; plate/cloche painters; single-Canvas board; world tablecloths | `FoodsTest` (50 distinct, world ranges); silhouette sheet screenshot (desktop render) reviewed; no emoji glyphs used |
| P3 Nom + input (0.6.0) | character rig + all §3.3 states; drag path + drag-back undo; input buffer | manual test checklist; drag 8×8 level end-to-end on phone; no dropped inputs at 6 moves/s |
| P4 Juice (0.7.0) | particles, Sfx expect/actual + assets, pentatonic chomp, haptics map, win/fail sheets, map unlock animation | audio latency subjective < 50ms Android; mute works; reduce-motion path verified |
| P5 Onboarding + a11y (0.8.0) | §9 tutorial, help, hint wallet + rewind-to-good-step, strand warning, semantics + actions, high-contrast, left-handed | TalkBack can complete L1–L3 using custom actions only; GAG basic checklist ticked |
| P6 Retention (0.9.0) | Daily Plate generator, streak, Pantry, cosmetics, share card | generator deterministic per date (test), unique solution (test), < 300ms or precomputed |

Per PR: update README controls table; screenshots (desktop `ImageComposeScene` render or emulator) attached to PR; no change to `Levels.kt`/`LevelsTest.kt`.

## 18. OPEN RESEARCH (do before/while implementing; record findings in docs/)
1. Playtest metrics: privacy-light local analytics (level start/clear/fail counts, undo/hint per level, quit points) exported in debug builds; find difficulty spikes in 30–50 (21 generated open floors with 1 route each may be a difficulty wall — consider reordering by solver metrics).
2. Solver-derived difficulty score per level: branching factor along solution, number of dead-end traps (moves that make level unsolvable) at each step, earliest trap depth. Use to order levels and set ★3 undo allowance.
3. Character name + trademark/store search; test 3 name options with players.
4. Food silhouette legibility at 28–40dp across 50 items (5-second recognition test with 5 people).
5. Audio: latency per platform (SoundPool vs AudioTrack; iOS AVAudioEngine; wasm autoplay policy); find CC0 sources and verify each license.
6. CMP 1.13 specifics to verify: iOS haptic mapping for new HapticFeedbackType values; iOS/wasm accessibility semantics support; `BackHandler` availability; Compose Resources font loading on wasm (FOUT).
7. Tablet/foldable/desktop layouts and landscape; iPad split view.
8. Store readiness: icon featuring Nom, 5 store screenshots (map, eating, win, pantry, daily), short video of a level with chomp melody; Play Store "Families" policy if targeting kids.
9. Localization: string length expansion (German +30%), RTL mirroring of HUD (not board).
10. Monetization stance if ever: one-time "Supporter pack" (cosmetics + extra worlds) only; document decision.
11. Competitive scan to do with a device: One Line / one-stroke draw games, Flow Free (perfect-level rule: undo keeps perfect [S17]), Two Dots (worlds, no timer, friendly share [S2]), Monument Valley (diegetic, musical feedback [S11]), Royal Match (live-ops; skip — over-monetized for this scope [S16]). Capture: level transition timings, win-sheet layout, button sizes.
12. Energy/battery: idle animations must stop when app backgrounded; cap frame loop when nothing animates.

## 19. SOURCES
- S1 Atari v. North American Philips (1982): gobbler + ghosts protectable expression; maze-chase idea not — en.wikipedia.org/wiki/Atari,_Inc._v._North_American_Philips_Consumer_Electronics_Corp.
- S2 "Two Dots: too charming" — gamedeveloper.com/business/two-dots-too-charming (worlds tied to mechanics, no timer, friendly share, consistent retries, useful daily reward)
- S3 Jonasson & Purho, "Juice it or lose it", GDC Europe 2012; summary gamejuice.pages.dev/articles/juice-it-or-lose-it-lessons ; gameanalytics.com/blog/squeezing-more-juice-out-of-your-game-design
- S4 Jan Willem Nijman, "The art of screenshake" (Vlambeer, 2013) — note: avoid shake on board here
- S5 gdevelop.io/blog/improve-game-tutorials ; gamedeveloper.com/game-platforms/tutorial-design-in-puzzledorf-reflections
- S6 Apple, Onboarding for Games — developer.apple.com/app-store/onboarding-for-games/
- S7 Game Accessibility Guidelines (basic) — gameaccessibilityguidelines.com/basic/
- S8 Kenney Food Kit (CC0, 3D) — kenney.nl/assets/food-kit
- S9 Gummy Drop saga map critique — gamedeveloper.com/design/gummy-drop-rethinking-the-saga-map
- S10 Polishing a level select screen — gamedeveloper.com/art/polishing-a-level-select-screen-process-and-implementation
- S11 Monument Valley 3 sound — news.xbox.com/en-us/2025/07/18/how-monument-valley-3-uses-soundscapes-to-tell-its-story/
- S12 HapticFeedbackType — composables.com/jetpack-compose/androidx.compose.ui/ui/classes/HapticFeedbackType ; developer.android.com/reference/kotlin/androidx/compose/ui/hapticfeedback/HapticFeedbackType
- S13 kotlinlang Slack, CMP haptics / CMP-7656 web haptics — slack-chats.kotlinlang.org/t/30217842
- S14 Accessibility heuristics for mobile games — gamedeveloper.com/game-platforms/accessibility-heuristics-and-evaluation-criteria-for-mobile-games
- S15 Daily missions in puzzles — deconstructoroffun.com/blog/2024/9/23/daily-missions-in-puzzles-why-should-we-see-them-more-often
- S16 Live-ops trends in mobile puzzle — naavik.co/digest/live-ops-trends-powering-mobile-puzzle/
- S17 Flow Free perfect-level rules — speedrun.com/pl-PL/flow_free/guides/ht35q
- KMP audio libs surveyed: github.com/kkostov/gadulka ; github.com/kdroidfilter/composemediaplayer ; klibs.io/project/LexiLabs-App/basic-sound
