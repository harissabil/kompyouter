<p align="center">
  <img src=".github/assets/logo.png" alt="Kompyouter" width="520">
</p>

<p align="center">
  <b>You play the parts of a computer.</b><br>
  Microgames about how computers really work.
</p>

<p align="center">
  <a href="https://kompyouter.dev"><b>Play in your browser</b></a>
  &nbsp;·&nbsp;
  <a href="https://github.com/harissabil/kompyouter/releases/latest"><b>Download for Android, Windows, macOS and Linux</b></a>
  &nbsp;·&nbsp;
  <a href="https://youtu.be/qpvcTNeaU1U"><b>Watch the trailer</b></a>
  &nbsp;·&nbsp;
  <a href="https://youtu.be/pdGg7YXBqi0"><b>Watch the 4-minute tour</b></a>
</p>

https://github.com/user-attachments/assets/6644decf-01c7-4b0d-8861-a63cc42a944b


## What's inside

- **Story.** Glitch stole YOU from Kompy's screen. Fix each district of the city inside the computer, beat its boss, then take on the Kernel.
- **Party.** One big screen and up to 8 phones. Everyone plays the same game at the same time.
- **Arcade and Remix.** Arcade replays any game you have met for a best score. Remix mixes every district, with Glitch adding twists.
- **Kompydex.** A card for every concept and character you meet. Concept cards explain the real computer in two sentences.

## Screenshots

<table>
  <tr>
    <td><img src=".github/assets/microgame.png" alt="Infinite Loop: fix the loop so it prints two stars"></td>
    <td><img src=".github/assets/map.png" alt="The city map with three districts back online"></td>
  </tr>
  <tr>
    <td><img src=".github/assets/new-card.png" alt="A district back online, with a new Kompydex card about network congestion"></td>
    <td><img src=".github/assets/party.png" alt="Party lobby with four phones ready"></td>
  </tr>
</table>

## Play with friends

1. On a big screen, open [kompyouter.dev](https://kompyouter.dev), tap **Party**, then **Big screen**. A 4-character code appears.
2. On each phone, open the same site, tap **Party**, then **Join with a code**. Type the code and a name.
3. Everyone taps **Ready** and the big screen taps **Start**. Play on your phone and watch the scores on the big screen.

## Built with Kotlin Multiplatform

<picture>
  <source media="(prefers-color-scheme: dark)" srcset=".github/assets/architecture-dark.png">
  <img src=".github/assets/architecture.png" alt="Architecture: Android, Desktop and Web use the Compose UI in app/shared, which uses core. All three apps reach kompyouter.dev on Cloudflare DNS for Party, and the web app loads from it. Caddy on a VPS serves the web files and proxies to the Ktor server. The server uses the same core. GitHub Actions pushes a Docker image to GHCR, and the VPS pulls it.">
</picture>

| Module | Targets | Role |
| --- | --- | --- |
| `core` | Android, JVM, Wasm | Game rules, the Kotlin-subset interpreter, story text, saves and the Party protocol. Pure Kotlin with no UI. |
| `app/shared` | Android, JVM, Wasm | The Compose UI. Characters, scenes and microgames are drawn in code. Music and sound are synthesized here. |
| `app/androidApp` | Android | Android entry point. |
| `app/desktopApp` | JVM | Desktop entry point and packaging. |
| `app/webApp` | Wasm | Web entry point and `index.html`. |
| `server` | JVM | Ktor server for Party rooms. It also serves the web build. |

97.7% of the app's Kotlin is shared. 30,769 of 31,482 lines live in `core/src/commonMain` and `app/shared/src/commonMain`. The other 713 lines are platform code: saving, audio output, vibration, input details, reduce motion and the three entry points. Counted as Kotlin code lines only (no blanks, comments or tests).

Highlights:

- **One set of Party rules.** Room codes, scoring, places and round flow live in `core`. The server runs that same code, so it only moves messages and keeps time.
- **Seeded microgames.** Every microgame is a pure state machine built from a seed. The server sends each round's seed, so every phone in a Party plays the identical round.
- **Audio written in code.** The music and every sound effect are synthesized at runtime. The game ships no audio files.
- **Code from syntax trees.** Each Code Library question is a syntax tree. The game prints it as the code you read and runs it in the interpreter for the answer, so the two always agree.

## Run it yourself

Requires JDK 17 or newer. On Windows, use `gradlew.bat` instead of `./gradlew`.

| What | Command |
| --- | --- |
| Android | `./gradlew :app:androidApp:assembleDebug` (APK in `app/androidApp/build/outputs/apk/debug/`) |
| Desktop | `./gradlew :app:desktopApp:run` |
| Web | `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`, then open `http://localhost:8080` |
| Server | `./gradlew :server:run` (set `PORT`, and `WEB_ROOT` to serve a web build) |
| Tests | `./gradlew :core:allTests :app:shared:jvmTest :server:test` |
| Lint | `./gradlew ktlintCheck` (fix with `./gradlew ktlintFormat`) |

The apps connect to the Party server at kompyouter.dev.

### Jump to a story moment

Development builds can start at any point in the story, so you can try a boss or the ending without playing up to it.

| Start | What it plays |
| --- | --- |
| `prologue` | The prologue and tutorial, then the map |
| `tutorial` | The tutorial, then the map |
| `<district>:intro` | The host's intro card and cutscene, then the stage |
| `<district>:boss` | The stage at its boss |
| `<district>:outro` | The outro cutscene, then the map |
| `kernel` | The Kernel cutscenes, then the final boss from its first phase |
| `kernel:1` to `kernel:6` | The final boss at that phase |
| `ending` | The ending, then the credits |
| `credits` | The credits |
| `remix` | The Remix intro, then Remix |

Districts are `silicon`, `diner`, `docks`, `memory` and `code`.

- Desktop: `./gradlew :app:desktopApp:run -Pstart=docks:boss`
- Web: run the web app, then open `http://localhost:8080/?start=docks:boss`
- Android (debug APK): `adb shell am start -n id.harissabil.kompyouter/.MainActivity -e kompyouter.start docks:boss`

Release builds ignore these options.

## Project structure

```
core/          game rules, interpreter, story text, saves, Party protocol
app/shared/    Compose UI shared by every platform
app/androidApp Android entry point
app/desktopApp Desktop entry point and packaging
app/webApp     Web entry point
server/        Ktor Party server
deploy/        Docker Compose and Caddy configuration for the VPS
icons/         app icons for every platform
```

## Credits and license

Kompyouter is an original game inspired by the microgame format of Nintendo's WarioWare series and by CS Unplugged.

Fonts: Lilita One, Baloo 2, VT323 and EB Garamond, under the SIL Open Font License. The licenses are in `app/shared/src/commonMain/composeResources/files/licenses`.

Music and sound effects are synthesized in code.

The code is released under the [MIT License](LICENSE).
