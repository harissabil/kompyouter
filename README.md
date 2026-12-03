# Kompyouter

A microgame collection where you play the parts of a computer: a router, a garbage collector, a scheduler, an interpreter. Each microgame lasts a few seconds, teaches one real computing concept through its mechanic, and gets faster as you go.

Runs on Android, Desktop (JVM) and Web (Kotlin/Wasm), built with Kotlin Multiplatform and Compose Multiplatform. Party mode runs on a Ktor server and is live at https://kompyouter.dev.

## Modules

- `core`: game rules as pure, seeded state machines. No UI, no platform code.
- `app/shared`: the shared Compose UI. Characters and scenes are drawn in code.
- `app/androidApp`, `app/desktopApp`, `app/webApp`: entry points for each platform.
- `server`: the Party mode server.

## Running

- Desktop: `./gradlew :app:desktopApp:run`
- Web: `./gradlew :app:webApp:wasmJsBrowserDevelopmentRun`
- Android: `./gradlew :app:androidApp:assembleDebug`
- Server: `./gradlew :server:run`

## Checks

- Core tests on every target: `./gradlew :core:allTests`
- Lint: `./gradlew ktlintCheck` (fix with `./gradlew ktlintFormat`)

## Credits

Kompyouter is an original game inspired by the microgame format of Nintendo's WarioWare series and by CS Unplugged; not affiliated with or endorsed by Nintendo.

Music and sound effects are synthesized in code; the game ships no audio files.

Fonts: Lilita One, Baloo 2, VT323 and EB Garamond, under the SIL Open Font License (licenses in `app/shared/src/commonMain/composeResources/files/licenses`).
