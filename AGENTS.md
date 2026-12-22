Kotlin Multiplatform app for Lemmy targeting Android (stable) and iOS (experimental).

## Build setup

- **Toolchain & plugins**: Gradle `9.8.1`, AGP `9.4.1`, Kotlin `2.5.0`, Compose Multiplatform `1.13.0`,
  Java 21 JVM toolchain (avoid newer JDK APIs). Modules apply convention plugins from `build-logic`
  and use `libs.*` (version catalog) and `projects.*` (type-safe project accessors).
- **Android SDK properties** (`gradle.properties`): `compileSdk = 37` (minor `2`), `targetSdk = 37`,
  `minSdk = 28`.
- **Strict Kotlin compiler flags** (enabled by the KMP convention plugin):
  - `-Xreturn-value-checker=check`: do not ignore non-`Unit` return values;
  - `-Xname-based-destructuring=only-syntax`: use name-based destructuring syntax;
  - `-Xexpect-actual-classes`: `expect`/`actual` classes are allowed for platform divergence.

Prefer module-scoped commands while iterating (e.g. `:core:persistence`):

- Format (Spotless): `./gradlew :core:persistence:spotlessApply`
- Static analysis (Detekt): `./gradlew :core:persistence:detekt`
- Build: `./gradlew :core:persistence:compileAndroidMain`
- Unit tests: `./gradlew :core:persistence:testAndroidHostTest`

For full verification, run:

- Format & static analysis: `./gradlew spotlessCheck detekt`
- Unit tests: `./gradlew testAndroidHostTest`
- Android debug APK: `./gradlew :androidApp:assembleDebug`
- Android release APK (R8 enabled): `./gradlew :androidApp:assembleRelease` (add `-PciBuild=true` for ABI splits)
- iOS simulator framework (macOS): `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`

> [!WARNING]
> Never run `detektBaseline` to hide new issues; fix violations instead and only update baselines
> when explicitly requested.

## Project structure

- **Entry points**: `:androidApp` (`MainActivity`, `MainApplication`) and `iosApp` (Xcode project).
  Both depend on `:shared` (provides `App`, `RootViewModel`, navigation host, iOS `main.ios.kt`, and
  the iOS umbrella framework).
- **Core (`:core:*`)**: infrastructure layer (API V3/V4 with Ktor, SQLDelight + SQLCipher persistence,
  appearance, architecture, common UI, navigation, notifications, preferences, resources, utils).
- **Domain (`:domain:*`)**: business logic and models (`identity`, `inbox`, `lemmy:data`,
  `lemmy:pagination`, `lemmy:repository`, `lemmy:usecase`).
- **Feature (`:feature:*`) & Unit (`:unit:*`)**: screens and `ViewModel`s organized by tab/feature
  and individual screen units.

## Architecture

- **MVI**: screens follow MVI (`Mvi` / `MviDelegate` / `DefaultMviDelegate` in `:core:architecture`) with `StateFlow`
  UI state collected via `collectAsStateWithLifecycle()`, `reduce(intent)`, and one-shot effects.
  App-level startup, theme/locale sync, and share/deep-link orchestration live in `RootViewModel` (`:shared`).
- **DI**: **Metro** (`@DependencyGraph`, `@ContributesBinding`, `metroViewModel` /
  `assistedMetroViewModel`, `UiDeps` / `LocalUiDeps`).
- **Navigation**: **Jetpack Navigation 3** (`NavDisplay` + `NavBackStack<NavKey>` wrapped by
  `NavigationCoordinator` and `MainRouter` in `:core:navigation`).
- **Resources & L10n**: unified `:core:resources` module exposing Compose Multiplatform Resources
  (`CoreRes`) and `L10nManager`.
- **Persistence & Preferences**: **SQLDelight** + **SQLCipher** (Android encrypted DB), paired with
  custom cross-platform encrypted preferences (`EncryptionHelper`, `EncryptingSharedPreferencesSettings`,
  `EncryptingSettings` in `:core:preferences`).

## Testing & Code Conventions

- **Unit tests**: located in `commonTest` (`com.livefast.eattrash.test`) using `kotlin.test`,
  `kotlinx-coroutines-test`, Turbine, and Mokkery (`3.7.0`). Android-specific host tests (e.g.,
  locale/preferences) and Compose UI tests (`com.livefast.eattrash.uiTest`, Robolectric `4.18.1` +
  `ProvideAppCompositionLocals(uiDeps = DummyUiDeps, ...)`) live in `androidHostTest`.
- **Style & linting**: Spotless enforces ktlint `1.8.0` + `ktlint-compose-rules` `0.6.10`
  (120-char max line length, trailing commas enabled, no wildcard imports per `.editorconfig`).
  Detekt 2 rules live in `detekt/detekt.yml`.
