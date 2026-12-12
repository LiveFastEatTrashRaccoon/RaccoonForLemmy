Kotlin Multiplatform app for Lemmy targeting Android (stable) and iOS (experimental).

## Build setup

- **Toolchain & plugins**: Gradle `9.8.1`, AGP `9.4.1`, Kotlin `2.5.0`, Compose Multiplatform `1.13.0`,
  Java 21 JVM toolchain (avoid newer JDK APIs). Modules apply convention plugins from `build-logic`
  and use `libs.*` (version catalog) and `projects.*` (type-safe project accessors).
- **Android SDK properties** (`gradle.properties`): `compileSdk = 37` (minor `2`), `targetSdk = 37`,
  `minSdk = 28`.

Prefer module-scoped commands while iterating (e.g. `:core:persistence`):

- Format (Spotless): `./gradlew :core:persistence:spotlessApply`
- Build: `./gradlew :core:persistence:compileAndroidMain`
- Unit tests: `./gradlew :core:persistence:testAndroidHostTest`

For full verification, run:

- Format check: `./gradlew spotlessCheck`
- Unit tests: `./gradlew testAndroidHostTest`
- Android debug APK: `./gradlew :androidApp:assembleDebug`
- iOS simulator framework (macOS): `./gradlew :shared:linkDebugFrameworkIosSimulatorArm64`

## Project structure

- **Entry points**: `:androidApp` (`MainActivity`, `MainApplication`) and `iosApp` (Xcode project).
  Both depend on `:shared` (provides `App`, navigation host, iOS `main.ios.kt`, and the iOS umbrella
  framework).
- **Core (`:core:*`)**: infrastructure layer (API V3/V4 with Ktor, SQLDelight + SQLCipher persistence,
  appearance, architecture, common UI, navigation, notifications, preferences, resources, utils).
- **Domain (`:domain:*`)**: business logic and models (`identity`, `inbox`, `lemmy:data`,
  `lemmy:pagination`, `lemmy:repository`, `lemmy:usecase`).
- **Feature (`:feature:*`) & Unit (`:unit:*`)**: screens and `ViewModel`s organized by tab/feature
  and individual screen units.

## Architecture

- **MVI**: screens follow MVI (`MviModel` / `DefaultMviModel` in `:core:architecture`) with `StateFlow`
  UI state, `reduce(intent)`, and one-shot effects.
- **DI**: **Metro** (`@DependencyGraph`, `@ContributesBinding`, `metroViewModel` /
  `assistedMetroViewModel`, `UiDeps` / `LocalUiDeps`).
- **Navigation**: **Compose Navigation** (`NavHost` + `NavController` wrapped by
  `NavigationCoordinator`).
- **Resources & L10n**: unified `:core:resources` module exposing Compose Multiplatform Resources
  (`CoreRes`) and `L10nManager`.
- **Persistence**: **SQLDelight** + **SQLCipher** (Android encrypted DB).

## Testing & Code Conventions

- **Unit tests**: located in `androidHostTest` using `kotlin.test`, `kotlinx-coroutines-test`,
  Turbine, and MockK.
- **Style & linting**: Spotless enforces ktlint `1.8.0` + `ktlint-compose-rules` `0.6.10`
  (120-char max line length, trailing commas enabled, no wildcard imports per `.editorconfig`).
