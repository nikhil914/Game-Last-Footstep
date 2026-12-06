# Last Footstep

The route disappears behind you.

Walk between orthogonally adjacent tiles. Every tile disappears the moment you leave it.
Visit every tile and finish on the exit. Reaching the exit with tiles left is a loss.

Prototype built with Kotlin Multiplatform and Compose Multiplatform: one shared codebase for Android, iOS and desktop.

## Play

- **Android:** download `last-footstep-vX.Y.Z.apk` from the latest release on the Releases page and install it. Or open the latest run of the **Build** workflow under the Actions tab and download the `last-footstep-debug-apk` artifact. Unzip it and install the APK on your phone (allow installs from unknown sources).
- **Browser:** `./gradlew :shared:wasmJsBrowserDevelopmentRun` opens it in your browser. CI also uploads a ready-to-host build as the `last-footstep-web` artifact.
- **Desktop (Windows, macOS, Linux):** `./gradlew :desktopApp:run` (on Windows: `gradlew.bat :desktopApp:run`). Quickest way to try it with a keyboard.
- **Android Studio:** open the folder and run the `androidApp` configuration.
- **iOS (needs a Mac with Xcode):**
  ```sh
  brew install xcodegen
  cd iosApp && xcodegen
  open iosApp.xcodeproj
  ```
  Then pick a simulator or your phone and press Run. The Kotlin framework builds automatically.

## Releasing

Every push to `main` builds the release APK and the Play Store bundle (`.aab`) and attaches them to the GitHub Release named after `versionName` in `androidApp/build.gradle.kts` (for example `v0.1.0`). Bump `versionName` (and `versionCode`) to start a new release.

Without signing secrets, the release APK is signed with the debug key: fine for testing, not for the Play Store.
For a real key, add these repository secrets: `RELEASE_KEYSTORE_BASE64` (the .jks file, base64), `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

Google Play listing, privacy policy and release steps: [docs/play-store](docs/play-store/README.md).

## Controls

| Action | Touch | Keyboard |
| --- | --- | --- |
| Move | Swipe, or tap a tile next to you | Arrow keys or WASD |
| Undo | Undo button | Z, U or Backspace |
| Restart | Restart button | R |
| Hint | Hint button | H |
| Next level after a win | Next level button | Enter or N |

The hint asks the solver for a route from where you stand. If none exists, it tells you to undo.

## Levels

| # | Name | Teaches | Tiles | Winning routes |
| --- | --- | --- | --- | --- |
| 1 | Corridor | Movement removes the way back | 5 | 1 |
| 2 | Bend | The rule holds through turns | 7 | 1 |
| 3 | Loop | Reaching the exit early is not winning | 6 | 1 |
| 4 | Square room | Sweeping an open room | 9 | 2 |
| 5 | Long room | Some sweeps strand a corner | 12 | 1 |
| 6 | Pillar | Walking around a gap | 15 | 1 |
| 7 | Courtyard | Starting mid-room, planning from the exit | 19 | 1 |
| 8 | Doorstep | Exit next to the start, inside a room | 24 | 2 |
| 9 | Bridge | Clearing one side before crossing | 22 | 2 |
| 10 | Two rooms | Clear the first room completely before you cross. | 13 | 1 |
| 11 | Hook | A bridge is one-way. Leave nothing behind it. | 15 | 1 |
| 12 | Three rooms | Cross each bridge only once the room behind you is empty. | 16 | 1 |
| 13 | Offset | The bridge is off-centre. Sweep toward it. | 18 | 2 |
| 14 | Corner rooms | Two rooms, one long hallway between them. | 18 | 2 |
| 15 | Chain | Three rooms in a row. Plan where you enter each one. | 18 | 1 |
| 16 | Twin halls | The exit is close, across the bridge. Come back for it last. | 25 | 1 |
| 17 | Ring | A loop has two ways round. Pick one and commit. | 14 | 1 |
| 18 | Figure eight | Two loops share a middle. Cross it once. | 17 | 1 |
| 19 | Loop and tail | Run the tail before the loop closes on you. | 17 | 1 |
| 20 | Twin loops | Enter each loop where you can also leave it. | 19 | 1 |
| 21 | Spiral | Follow the curl without cutting it short. | 22 | 1 |
| 22 | Ladder | Every rung is a shortcut. Most of them are traps. | 21 | 1 |
| 23 | Donut | The inside ring and the outside ring meet in one place. | 25 | 1 |
| 24 | Gallery | Rooms within rooms. Think from the exit backward. | 25 | 1 |
| 25 | Two halls | A wide crossing tempts you early. Wait. | 29 | 1 |
| 26 | Lake | Walk the shore all the way around. | 29 | 1 |
| 27 | Keep | Walls inside walls. Find the order of the rings. | 33 | 1 |
| 28 | Long hall | Pillars make shortcuts everywhere. Take none of them early. | 34 | 1 |
| 29 | Finale | Everything at once. Start from where you must finish. | 37 | 1 |
| 30 | Open floor | A big open floor. The exit sits in the middle of it. | 34 | 1 |
| 31 | Tall room | Tall rooms reward sweeping across, not down. | 37 | 1 |
| 32 | Broken wall | Every gap in the floor changes which sweeps work. | 38 | 1 |
| 33 | Stepping out | Start on the edge, end in the corner pocket. | 39 | 1 |
| 34 | Notch | A notch in the floor is a turn you must take. | 39 | 1 |
| 35 | Cracked hall | The cracks split the room into lanes. | 42 | 1 |
| 36 | Corner start | Start in a corner pocket. Keep a way back to the exit. | 43 | 1 |
| 37 | Scattered stones | Holes make dead ends. Visit them on the way past. | 44 | 1 |
| 38 | Low tide | The exit hides by the shore. Approach it last. | 44 | 1 |
| 39 | Two pillars | Pass between the pillars only once. | 44 | 1 |
| 40 | Neighbours | Start and exit almost touch. Go the long way. | 45 | 1 |
| 41 | Fault line | The floor splits along a crack. Clear one side first. | 45 | 1 |
| 42 | Narrows | Narrow necks between wide floors. | 48 | 1 |
| 43 | Long way round | Start in a cut-off corner. The only way is the long way. | 49 | 1 |
| 44 | Deep water | Holes cluster in the middle. Circle them. | 51 | 1 |
| 45 | Islands | One route only. Plan from the exit. | 51 | 1 |
| 46 | Crossroads | The exit is on the edge, the start deep inside. | 52 | 1 |
| 47 | Drift | Holes drift across the floor. Follow the gaps. | 52 | 1 |
| 48 | Far corners | Start and exit share a row. Everything else lies between. | 52 | 1 |
| 49 | Tide pools | The biggest search yet. Trust the backward plan. | 52 | 1 |
| 50 | Last footstep | Leave nothing behind. | 56 | 1 |
| 51 | Blanket | Find the tiles with only two ways in. They decide the route. | 56 | 1 |
| 52 | Basket | Corners first, open floor later. | 56 | 1 |
| 53 | Lemonade | Plan the last ten steps from the exit. | 56 | 1 |
| 54 | Sandwich | A hole beside a wall makes a forced turn. | 56 | 1 |
| 55 | Ants | Sweep in rows until a gap breaks the pattern. | 56 | 1 |
| 56 | Shade tree | Save the exit's neighbours for the very end. | 56 | 1 |
| 57 | Kite | If a tile has one way left, go there now. | 57 | 1 |
| 58 | Pond | Edges are easy to strand. Run them early. | 57 | 1 |
| 59 | Hamper | Big floors forgive nothing late. Think early. | 57 | 1 |
| 60 | Sunset | One route only. Trust it. | 57 | 1 |
| 61 | Lanterns | Find the tiles with only two ways in. They decide the route. | 57 | 1 |
| 62 | Skewers | Corners first, open floor later. | 57 | 1 |
| 63 | Noodle stall | Plan the last ten steps from the exit. | 57 | 1 |
| 64 | Dumplings | A hole beside a wall makes a forced turn. | 57 | 1 |
| 65 | Crowd | Sweep in rows until a gap breaks the pattern. | 57 | 1 |
| 66 | Neon | Save the exit's neighbours for the very end. | 57 | 1 |
| 67 | Back alley | If a tile has one way left, go there now. | 57 | 1 |
| 68 | Bao | Edges are easy to strand. Run them early. | 58 | 1 |
| 69 | Tea cart | Big floors forgive nothing late. Think early. | 58 | 1 |
| 70 | Last stall | One route only. Trust it. | 58 | 1 |
| 71 | Doilies | Find the tiles with only two ways in. They decide the route. | 58 | 1 |
| 72 | Scones | Corners first, open floor later. | 58 | 1 |
| 73 | Teacups | Plan the last ten steps from the exit. | 58 | 1 |
| 74 | Sugar tongs | A hole beside a wall makes a forced turn. | 58 | 1 |
| 75 | Cake stand | Sweep in rows until a gap breaks the pattern. | 58 | 1 |
| 76 | Clotted cream | Save the exit's neighbours for the very end. | 58 | 1 |
| 77 | Jam jar | If a tile has one way left, go there now. | 58 | 1 |
| 78 | Tea leaves | Edges are easy to strand. Run them early. | 58 | 1 |
| 79 | Saucers | Big floors forgive nothing late. Think early. | 59 | 1 |
| 80 | High tea | One route only. Trust it. | 59 | 1 |
| 81 | Wheat | Find the tiles with only two ways in. They decide the route. | 59 | 1 |
| 82 | Barn | Corners first, open floor later. | 59 | 1 |
| 83 | Pumpkins | Plan the last ten steps from the exit. | 59 | 1 |
| 84 | Orchard rows | A hole beside a wall makes a forced turn. | 59 | 1 |
| 85 | Hay bales | Sweep in rows until a gap breaks the pattern. | 59 | 1 |
| 86 | Cornfield | Save the exit's neighbours for the very end. | 59 | 1 |
| 87 | Grain store | If a tile has one way left, go there now. | 60 | 1 |
| 88 | Mill | Edges are easy to strand. Run them early. | 62 | 1 |
| 89 | Cider press | Big floors forgive nothing late. Think early. | 62 | 1 |
| 90 | Harvest moon | One route only. Trust it. | 63 | 1 |
| 91 | Long table | Find the tiles with only two ways in. They decide the route. | 63 | 1 |
| 92 | Candelabra | Corners first, open floor later. | 63 | 1 |
| 93 | Silverware | Plan the last ten steps from the exit. | 64 | 1 |
| 94 | Toast | A hole beside a wall makes a forced turn. | 65 | 1 |
| 95 | Second course | Sweep in rows until a gap breaks the pattern. | 65 | 1 |
| 96 | Cheese board | Save the exit's neighbours for the very end. | 66 | 1 |
| 97 | Carving | If a tile has one way left, go there now. | 66 | 1 |
| 98 | Grand dessert | Edges are easy to strand. Run them early. | 66 | 1 |
| 99 | Encore | Big floors forgive nothing late. Think early. | 68 | 1 |
| 100 | Clean plate | One route only. Trust it. | 70 | 1 |

Levels are text grids in `shared/src/commonMain/kotlin/com/lastfootstep/game/Levels.kt`:
`#` tile, `S` start, `E` exit, `.` water.

## Specials

Ten picture-shaped plates (key, heart, teapot and more) live in `shared/src/commonMain/kotlin/com/lastfootstep/game/Specials.kt` and open from the Specials card on the map. Same rule, same solver checks; `SpecialsTest` pins their route counts.

## Solver

`Solver.kt` treats each level as a Hamiltonian path problem on a grid graph.

- **Parity check.** A grid is a checkerboard and every step changes colour. With an even tile count, start and exit must be on different colours and the colours must be balanced. With an odd count, both must be on the majority colour, which has one extra tile. Failing this proves a level impossible.
- **Brute force.** Depth-first search with a connectivity prune finds a route or counts all of them.

`LevelsTest` runs on every CI build and fails if any level breaks parity, has no solution, or its route count changes.

## Layout

```
shared/       game rules, levels, solver, Compose UI (commonMain) and tests (commonTest)
androidApp/   Android launcher activity
desktopApp/   desktop window
iosApp/       SwiftUI host + XcodeGen spec
```
