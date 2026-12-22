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

| # | Name | Teaches | Steps to win | Winning routes |
| --- | --- | --- | --- | --- |
| 1 | Corridor | Every step removes the way back. | 5 | 1 |
| 2 | Bend | The same rule holds through turns. | 7 | 1 |
| 3 | Loop | The exit is right there. Reaching it early is not winning. | 6 | 1 |
| 4 | Square room | Open rooms give you choices. Sweep every tile. | 9 | 2 |
| 5 | Long room | Some sweeps strand a corner. Find the one that doesn't. | 12 | 1 |
| 6 | Pillar | Walk around the gap without cutting off a side. | 15 | 1 |
| 7 | Courtyard | Start in the middle. Plan from the exit backward. | 19 | 1 |
| 8 | Doorstep | The exit is one step away again. Take the whole room first. | 24 | 2 |
| 9 | Bridge | Clear everything behind you before you cross. | 22 | 2 |
| 10 | Two rooms | Clear the first room completely before you cross. | 13 | 1 |
| 11 | Hook | A bridge is one-way. Leave nothing behind it. | 15 | 1 |
| 12 | Three rooms | Cross each bridge only once the room behind you is empty. | 16 | 1 |
| 13 | Offset | The bridge is off-centre. Sweep toward it. | 18 | 2 |
| 14 | Corner rooms | Two rooms, one long hallway between them. | 18 | 2 |
| 15 | Chain | Three rooms in a row. Plan where you enter each one. | 18 | 1 |
| 16 | Twin halls | The exit is close, across the bridge. Come back for it last. | 25 | 1 |
| 17 | First course | Eat the numbered plates in order: 1, then 2. | 14 | 1 |
| 18 | Second course | The number you skip is locked until its turn. | 15 | 1 |
| 19 | Three courses | Three numbers, three short walks. | 18 | 1 |
| 20 | Set menu | Finish the area by each number before you move on. | 16 | 1 |
| 21 | Side order | Numbers tell you the order, not the way. | 19 | 1 |
| 22 | Four courses | Clear the corners between numbers. | 26 | 1 |
| 23 | Tasting menu | Small table, strict order. | 19 | 1 |
| 24 | Chef's choice | Look at where the last number sits, then plan back. | 26 | 1 |
| 25 | Pantry shelf | Plan back from dessert. | 25 | 1 |
| 26 | Ladder | A long hall with one bridge. | 31 | 1 |
| 27 | Twin rooms | Clear one room before you cross. | 26 | 1 |
| 28 | Round table | The hole in the middle splits the way. | 27 | 1 |
| 29 | Dining hall | More room, more ways to go wrong. | 35 | 1 |
| 30 | One way | Leave an arrow plate only the way it points. | 21 | 1 |
| 31 | Turnstile | You can step onto an arrow from any other side. | 28 | 1 |
| 32 | Kitchen door | Arrows close off routes you might want. | 26 | 1 |
| 33 | Side street | Look where each arrow lets you out. | 26 | 1 |
| 34 | Traffic | An arrow pointing at a gone plate is a dead end. | 35 | 1 |
| 35 | Roundabout | Use the arrows to find the only order. | 34 | 1 |
| 36 | Market lane | Follow the arrows backward. | 32 | 1 |
| 37 | Crossroads | Reach each arrow before the plate it points to is gone. | 39 | 1 |
| 38 | Rush hour | Every arrow is a chance to go wrong. | 43 | 1 |
| 39 | Detour | The arrows already hold most of the answer. | 36 | 1 |
| 40 | Open floor | Dessert sits mid-table. Save the plates around it for last. | 37 | 1 |
| 41 | Tall room | Dessert starts close by. The long way round is the only way. | 38 | 1 |
| 42 | Stepping out | Dessert sits mid-table. Save the plates around it for last. | 42 | 1 |
| 43 | Side table | A breather. Sweep it clean. | 37 | 1 |
| 44 | Cracked hall | Pockets and corners must be walked in and out in one go. | 34 | 1 |
| 45 | Corner start | Dessert sits mid-table. Save the plates around it for last. | 45 | 1 |
| 46 | Low plates | If a plate has one way left, go there now. | 44 | 1 |
| 47 | Tea break | A calmer table before the next one. | 42 | 1 |
| 48 | Neighbours | Dessert sits mid-table. Save the plates around it for last. | 41 | 1 |
| 49 | Long way round | Pockets and corners must be walked in and out in one go. | 59 | 1 |
| 50 | Long buffet | Edges are easy to strand. Run them early. | 56 | 1 |
| 51 | First frost | Ice is slippery: Nom slides straight on until something is in the way. | 21 | 1 |
| 52 | Skating | A gone plate stops a slide. | 27 | 1 |
| 53 | Cold plate | Plan where each slide ends. | 37 | 1 |
| 54 | Slush | Short slides, sharp turns. | 26 | 1 |
| 55 | Frozen peas | Save a gap to stop against. | 35 | 1 |
| 56 | Ice rink | Turn only where something blocks you. | 44 | 1 |
| 57 | Popsicle | Mostly ice. Mostly thinking. | 30 | 1 |
| 58 | Snow day | Eat the stopping place last and you'll slide past. | 37 | 1 |
| 59 | Glacier | Long slides, one way through. | 45 | 1 |
| 60 | Deep freeze | Let the ice do the walking. | 40 | 1 |
| 61 | Scattered stools | Dessert starts close by. The long way round is the only way. | 38 | 1 |
| 62 | Two pillars | Dessert sits mid-table. Save the plates around it for last. | 57 | 1 |
| 63 | Food carts | Pockets and corners must be walked in and out in one go. | 57 | 1 |
| 64 | Corner cafe | Four numbers on a wide table. | 40 | 1 |
| 65 | Far corners | Narrow gaps split the table. Clear one side before you cross. | 43 | 1 |
| 66 | Night shift | Dessert sits mid-table. Save the plates around it for last. | 57 | 1 |
| 67 | Skewers | Narrow gaps split the table. Clear one side before you cross. | 60 | 1 |
| 68 | Night menu | Five numbers, one route. | 40 | 1 |
| 69 | Lanterns | If a plate has one way left, go there now. | 57 | 1 |
| 70 | Last stall | Pockets and corners must be walked in and out in one go. | 52 | 1 |
| 71 | Seconds | A double plate has two servings. Visit it twice. | 20 | 2 |
| 72 | Round trip | Leave the double plate, loop around, come back. | 26 | 2 |
| 73 | Refill | Use the double plate as a crossing. | 36 | 1 |
| 74 | Two cups | Numbers and arrows decide which loop comes first. | 28 | 1 |
| 75 | Pour again | Each double plate starts and ends a loop. | 40 | 1 |
| 76 | Tea trolley | Plan both visits before the first. | 38 | 1 |
| 77 | Biscuit break | Small table, two loops. | 32 | 1 |
| 78 | Top up | Three doubles, three loops. | 42 | 1 |
| 79 | Teapot | Which loop goes first? | 42 | 1 |
| 80 | High tea | Don't use up a double plate too soon. | 39 | 1 |
| 81 | Pond | Dessert starts close by. The long way round is the only way. | 62 | 1 |
| 82 | Sunset | Pockets and corners must be walked in and out in one go. | 57 | 1 |
| 83 | Orchard rows | Dessert sits mid-table. Save the plates around it for last. | 58 | 1 |
| 84 | Hay cart | Follow the arrows. A breather. | 40 | 1 |
| 85 | Barn | Pockets and corners must be walked in and out in one go. | 58 | 1 |
| 86 | Long furrow | Dessert starts close by. The long way round is the only way. | 58 | 1 |
| 87 | Scarecrow | Dessert sits mid-table. Save the plates around it for last. | 59 | 1 |
| 88 | First snow | Ice again, just for a moment. | 35 | 1 |
| 89 | Haystack | If a plate has one way left, go there now. | 62 | 1 |
| 90 | Last sheaf | Pockets and corners must be walked in and out in one go. | 65 | 1 |
| 91 | Mixed grill | A bit of everything. Tap ? to see what each plate does. | 42 | 1 |
| 92 | Smorgasbord | Numbers first, then the rest. | 47 | 1 |
| 93 | Buffet | Slides, loops and arrows. | 45 | 1 |
| 94 | Appetizer | A smaller mix before the big ones. | 44 | 1 |
| 95 | Main course | Find the plates with only one way out. | 50 | 1 |
| 96 | Long table | Work back from the last number. | 53 | 1 |
| 97 | Palate cleanser | A lighter mix. | 52 | 1 |
| 98 | Full spread | Every kind of plate, all at once. | 57 | 1 |
| 99 | Last orders | One more before the finale. | 55 | 1 |
| 100 | Clean plate | One route only. Trust it. | 76 | 1 |

Levels are text grids in `shared/src/commonMain/kotlin/com/lastfootstep/game/Levels.kt`:
`#` tile, `S` start, `E` exit, `.` water, `1`-`9` numbered plate (eaten in order), `^` `v` `<` `>` one-way plate,
`~` ice (Nom slides straight on while the plate ahead is open), `D` double plate (two visits).

## Specials

Ten picture-shaped plates (key, heart, teapot and more) live in `shared/src/commonMain/kotlin/com/lastfootstep/game/Specials.kt` and open from the Specials card on the map. Same rule, same solver checks; `SpecialsTest` pins their route counts.

## Daily, endless and friend boards

`Boards.kt` generates boards with special plates from a seed, always around a walk that already works. Daily plates follow a weekly rhythm from 2026-12-28 (`Daily.firstRhythmDay`); earlier ones keep the old generator so the archive doesn't change. Friend codes (`FriendBoards.kt`) hold a seed and the sender's result, so both phones build the same board offline. Changing the generator changes future dailies and breaks codes already sent.

## Android widget

`DailyWidget.kt` shows Nom, the daily streak and whether today's plate is done. It redraws when progress is saved and just after midnight. iOS has no widget yet.

## Solver

`Solver.kt` treats each level as a Hamiltonian path problem on a grid graph.

- **Parity check.** A grid is a checkerboard and every step changes colour. With an even step count, start and exit must be on different colours and the colours must be balanced. With an odd count, both must be on the majority colour, which has one extra tile. Failing this proves a level impossible.
- **Brute force.** Depth-first search with a connectivity prune finds a route or counts all of them.

`LevelsTest` runs on every CI build and fails if any level breaks parity, has no solution, or its route count changes.

## Layout

```
shared/       game rules, levels, solver, Compose UI (commonMain) and tests (commonTest)
androidApp/   Android launcher activity
desktopApp/   desktop window
iosApp/       SwiftUI host + XcodeGen spec
```
