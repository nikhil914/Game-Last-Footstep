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

Every push to `main` builds the release APK and attaches it to the GitHub Release named after `versionName` in `androidApp/build.gradle.kts` (for example `v0.1.0`). Bump `versionName` (and `versionCode`) to start a new release.

Without signing secrets, the release APK is signed with the debug key: fine for testing, not for the Play Store.
For a real key, add these repository secrets: `RELEASE_KEYSTORE_BASE64` (the .jks file, base64), `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`.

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
| 9 | Bridge | Clearing one side before crossing (preview of levels 8–12) | 22 | 2 |

Levels are text grids in `shared/src/commonMain/kotlin/com/lastfootstep/game/Levels.kt`:
`#` tile, `S` start, `E` exit, `.` water.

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
