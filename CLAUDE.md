# CLAUDE.md — AI পথ (AI Path) Android app

## Read first
- The full product and build spec is in `BUILD_SPEC.md`. Read it before any work, and follow it.
- Build milestone by milestone (BUILD_SPEC.md section 12). Do not start a new milestone until the current one builds, its tests pass, and the user has confirmed.
- Design reference: the screen descriptions in BUILD_SPEC.md section 4, plus the exact design source in `docs/design/*.dc.html` (one HTML file per screen; read `docs/design/README.md` for the screen list). Match colours, sizes, spacing, radius and Bangla copy from those files. They are reference only, not part of the build.

## Talking to the user
- The user is Md Moin Uddin. Reply to him in Bengali (বাংলা). Code, comments, commit messages and file names stay in English.
- At the end of each step, tell him in plain Bengali what changed and what to test on the phone.

## Tech rules
- Kotlin + Jetpack Compose + Material 3, Hilt, Navigation Compose, kotlinx.serialization, DataStore, Room, WorkManager. Gradle Kotlin DSL with `gradle/libs.versions.toml`.
- Do not add libraries outside BUILD_SPEC.md section 7.1 without asking first.
- Demo v0.1 is fully offline: no network calls, no backend, no API keys, no analytics SDKs.
- All colours, type and shapes come from `ui/theme` tokens (BUILD_SPEC.md section 5). No hard-coded colours in screens.
- All user-facing text goes in `res/values/strings.xml` (Bangla, default) and `res/values-en/strings.xml` (English). No hard-coded UI strings.
- Lesson and prompt content lives only in `app/src/main/assets/content/` as JSON (BUILD_SPEC.md section 6). Never put lesson text in Kotlin code.
- Show Bangla digits in the `bn` locale using `util/BanglaNumbers`.
- Never commit keystores, passwords or `local.properties`. Keep `.gitignore` up to date.

## Before finishing any task
1. `./gradlew testDebugUnitTest` passes (includes the content validator).
2. `./gradlew assembleDebug` succeeds.
3. Commit with a clear message, e.g. `M4: lesson player with free/paid toggle`.

## Writing lesson content
- Use the 12-part template and JSON shape in BUILD_SPEC.md section 6; `earn.basics.04` in section 15 is the reference example.
- Write `bn` first, then `en` with the same ids.
- Keep it honest: no income promises, no specific prices for tools, mark invented examples with `"isIllustrative": true`, end with honesty notes.
