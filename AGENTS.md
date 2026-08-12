# AGENTS.md

Offline Android app (Kotlin + Compose) for learning HSK Chinese. Single Gradle build,
Now-in-Android-style multi-module. App package: `com.antinormies.immersivechinese`.
Content ships as JSON assets and is seeded into Room on first launch.

## Running Gradle (you will get this wrong by default)

There is **no `java` on `PATH`**. `./gradlew` fails immediately unless you set:

```bash
export JAVA_HOME=/home/dani/opt/android-studio/jbr   # Java 25.0.2
```

`gradle/gradle-daemon-jvm.properties` pins the daemon to **Java 25** (foojay
auto-provision). The Studio JBR matches it exactly; using
`~/.gradle/jdks/eclipse_adoptium-21-amd64-linux.2` also works but makes Gradle
fetch/reuse a separate Java 25 daemon.

Toolchain: Gradle 9.5.0, AGP 9.2.1, Kotlin 2.3.20, KSP, Hilt, Room, compileSdk 36, minSdk 24.
Android SDK at `~/Android/Sdk` (`local.properties`, untracked). `adb` is **not** on `PATH`
(`~/Android/Sdk/platform-tools/adb`).

## Verification

- **There are no tests.** No `src/test` or `src/androidTest` exists in any module, so
  `./gradlew test` proves nothing. `:core:testing` holds two fakes in `src/main` that
  nothing references.
- Real verification is compilation: `./gradlew :app:assembleDebug`, or per module
  `./gradlew :core:data:assembleDebug` / `:core:model:compileKotlin`.
- `.gitignore` only covers `/build` and `app/build/`. Gradle runs leave **untracked**
  `build/` dirs under `build-logic/`, `core/*`, `feature/*`. Delete them; never commit them.

## Build status (branch `refactor/modular-architecture`)

The build now configures and `./gradlew :app:assembleDebug` produces an APK. The
modularization landed broken; the configuration blockers below were resolved:
`build-logic` needed the `libs` catalog + Kotlin-serialization plugin dep; AGP 9
rejects `org.jetbrains.kotlin.android` (removed from the convention plugins); the
`androidx.room` Gradle plugin (without `schemaDirectory`) was dropped in favor of KSP
`room-compiler`; `:core:testing` and the missing `core/designsystem` + six `feature/*`
build files were added; `:core:model` jvmTarget was pinned to 11 to match `compileJava`;
`:core:domain` and `:core:data` use `api(...)` so use-case constructors that wrap
`SettingsRepository`/`ProgressRepository` resolve in feature modules.

Outstanding runtime issue (not a build error): `OfflineContentRepository.ensureSeeded()`
loops `1..HskLevel.MAX` (5) over `assets/content/hsk$level.json`, but the refactor
**deleted `hsk2..hsk5.json`** (only `hsk1.json` exists). Seeding throws on first launch.
Recover with `git show a4373c9:app/src/main/assets/content/hsk2.json` (and hsk3..5).

Source bugs the moved feature files carried (now fixed): feature `state.currentExercise`
/ `s.currentExercise` must use the ViewModel `currentExercise` property; cross-module
`word.example` smart-cast needs a captured local; `Row(horizontalAlignment = ...)` is
invalid (`verticalAlignment`); `hiltViewModel` now lives in
`androidx.hilt.lifecycle.viewmodel.compose`; Profile VM setters named like their use-case
properties recursed into themselves (renamed properties to `*UseCase`).

## Module boundaries

Dependencies point inward: `feature -> domain -> data -> model`.

- `:core:model` — pure Kotlin JVM (`immersion.kotlin.library`), **no Android APIs**.
  Models plus `LessonGenerator` and `ReviewScheduler` (these live here, not in `:core:domain`).
- `:core:data` — Room entities/DAOs/`AppDatabase`, `EntityMappers`, kotlinx-serialization
  asset DTOs in `data/model/ContentModels.kt`, DataStore `SettingsRepository`, repository
  interfaces + `Offline*` impls, and the Hilt `DataModule` (`@Binds` iface -> impl,
  `@Provides` for the DB/DAOs).
- `:core:domain` — `@Inject`-constructed use cases with `suspend operator fun invoke(...)`.
  ViewModels inject use cases, never repositories or DAOs.
- `:core:common` — `PinyinUtils`, `SpeechGrader`, `SpeechValidator`, `TtsEngine`.
- Feature modules must not import `com.antinormies.immersivechinese.core.data`.
  This currently holds; keep it.
- `:core:domain` `api`s `:core:data`, and `:core:data` `api`s `androidx.datastore`.
  Use-case constructors wrap `SettingsRepository`/`ProgressRepository`, whose types must be
  visible to feature modules that reference the use cases, so those boundaries are `api`.
  Every other dependency is `implementation`; using a transitive type elsewhere requires
  adding its `implementation(project(...))`.
- Convention plugins derive `namespace` from the project path; `:app` keeps
  `com.antinormies.immersivechinese`.

## Navigation

All navigation lives in `:app` only — `app/src/main/java/.../navigation/AppNavHost.kt`
defines the `@Serializable` routes (`SplashRoute`, `OnboardingRoute`, `MainRoute`,
`LessonRoute(level, index)`, `StoryRoute`, `ConversationRoute`) and the bottom-tab
`MainScaffold` (tab switching is local state, not navigation). Feature screens are plain
composables taking primitives + callbacks; they own no `NavController` and expose no route
types. Keep it that way unless deliberately changing the design.

## Conventions

- **Zero comments.** The Kotlin sources contain no `//` or `/* */` at all, deliberately.
  Do not add explanatory comments.
- New dependencies go through `gradle/libs.versions.toml` only.
- `docs/` and `.commandcode/` are gitignored, so they are absent from fresh clones.
  `docs/ARCHITECTURE_REVAMP.md` is the local design spec for the in-flight refactor and is
  the best statement of intent — read it before continuing the migration. Treat it as intent,
  not fact: several parts (feature build files, `OfflineProgressRepository` layout,
  per-feature routes) diverge from what actually landed.
  `.commandcode/taste/taste.md` is empty.

## Device / manual smoke testing

`tools/*.py` drive the installed app over adb against a WayDroid device hardcoded as
`192.168.240.112:5555`:

- `ui_drive.py` — dump text nodes, tap by text/coords, screenshot.
- `lesson_drive.py` — auto-plays HSK1 lesson 1; exit 0 = completed, 2 = out of hearts, 3 = stalled.
- `validate_content.py` — curriculum JSON sanity checks.

All three still point at the pre-refactor asset path `app/src/main/assets/content/`, and
`validate_content.py` loops levels 1..5; both are stale (see blocker 7). Fix paths before
trusting output. The app requires `RECORD_AUDIO` for speech exercises.
