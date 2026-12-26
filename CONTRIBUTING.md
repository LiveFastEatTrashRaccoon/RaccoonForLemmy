# CONTRIBUTING.md aka «the trash Panda's guide to the galaxy»

## 0. Introduction

### 0.1 Welcome

First of all, a word of welcoming to whomever has landed on this page. If you are here, that means
that somehow you have found a link to this project over the Internet, you are possibly interested in
it (either positively or negatively) and you are wondering whether you can contribute in any way.

This is great news, so thank you for your time and dedication. Whether you spend 1 minute or 1 hour
here, it is really highly appreciated.

### 0.2 ToC

With no further ado, here is a short list of what you'll find here. Keep in mind that, like the
project is under continuous development and evolution (hopefully), so is this guide. New sections
will be added and new answers will be provided as long as questions are submitted.

- [section 1](#1-project-overview) provides a general overview of the project and its contributors:
  who we are, what we are trying to achieve, why we are doing it, and how;
- [section 2](#2-community) illustrates the core values behind this project and the Code of Conduct;
- [section 3](#3-how-tos) is a collection of operative instructions for those who want to
  contribute, whether reporting bugs, requesting features, submitting feedback, contributing code,
  documentation, or translations;
- [section 4](#4-setup-the-development-environment) is dedicated to developers wanting to build and
  verify the project locally in order to submit pull requests;
- [section 5](#5-project-structure) illustrates the tech stack and how the project is broken down
  into discrete Gradle modules that interact with each other;
- [section 6](#6-conventions) covers the architectural patterns, coding rules, static analysis, and
  testing conventions you should follow when submitting PRs, because readability and consistency
  matter;
- [section 7](#7-release-checklist) contains the checklist for the tasks to perform at each release
  cycle.

## 1. Project overview

### 1.1 Purpose

Raccoon was designed with three goals in mind: on the one side, to experiment and stress-test Kotlin
Multiplatform (KMP) and Compose Multiplatform (CMP) on a real-world project, exploring what can be
achieved with multiplatform libraries while sharing as much code as possible in `commonMain`.
Raccoon targets Android as its primary stable platform while keeping iOS support as an experimental
target.

The second goal is to offer a feature-rich Lemmy client aimed at both regular and "pro" users, i.e.
users who are not content with just browsing feeds and posting comments. This is why Raccoon offers
features like:

- a full-fledged explore section supporting multiple result types;
- instance info, with the list of communities of foreign instances as well as the possibility to
  visit communities on foreign instances in guest mode;
- multi-community, i.e. community aggregation;
- moderation tools (for community moderators and instance admins) and access to the community
  moderation log.

Finally, the third goal is to offer a Lemmy experience where everyone can "feel at home" (see the
[Code of Conduct](#22-code-of-conduct) below). This implies keeping the interface lean by default
while letting users customize a wide range of aspects (theme, fonts, post layout, vote format,
default feed/sort type, swipe actions) and adopt their native language. As a consequence, leanness,
personalization, and localization are first-class citizens in this project.

### 1.2 About the name

Lemmy users used to refer to themselves as "lemmings" and the platform logo clearly recalls that
animal, so there was a tradition in the early days to use animal names for clients — or at least the
original developers of this app thought so (some examples being Lemmur, Jerboa, and Fennec). Since
they really liked raccoons, they chose that: raccoons are cunning animals that adapt to live in
harsh conditions, finding a way to survive even with what we consider "trash". They look like masked
criminals but do not harm anyone, they are lazy, chubby, and absolutely cute.

In this group, we often quote every raccoon's motto: «Live Fast, Eat Trash» (abbreviated L.F.E.T.).

## 2. Community

### 2.1 About us

This section is probably going to change over time; anyway, we are a small group of volunteers who
contribute to the project in their spare time.

### 2.2 Code of Conduct

When interacting with other members of the community, be them end-users, developers, supporters, or
anyone else, remember that we are raccoons, and we follow these principles:

|   | Principle         | Explanation                                                                                                                                       |
|:-:|-------------------|---------------------------------------------------------------------------------------------------------------------------------------------------|
| R | **Respect**       | We respect each other as people, remembering we are part of a group that goes beyond individual opinions, beliefs, preferences and habits.        |
| A | **Availability**  | We support each other with the skills and available time that we have, considering that we are volunteers and we operate on a best-effort basis.  |
| C | **Commitment**    | We are responsible for our choices and we agree that our choices are taken wisely, always considering the impact on other members of the group.   |
| C | **Cohesion**      | We remember that we are part of a community which is bigger than the individual members, so we do unto others as we would have them do unto us.   |
| O | **Objectivity**   | We are committed to telling the truth in the most objective way and, if we express subjective opinions, to do it in a clear and constructive way. |
| O | **Originality**   | We bring our own personal experience and ideas which are acceptable even if "different": everyone's voice matters and deserves to be listened.    |
| N | **Never give up** | We are tenacious and are not afraid by technical challenges, we embrace every difficult task as an opportunity to learn and acquire new skills.   |

## 3. HOW-TOs

### 3.1 General interactions

There are many ways you can interact with members of the community:

- use the [Lemmy community](https://lemmy.world/c/raccoonforlemmyapp) to receive updates about new
  releases, participate in public discussions, provide feedback, or share raccoon memes;
- join the [Matrix room](https://matrix.to/#/#raccoonforlemmyapp:matrix.org) for informal chat with
  other users and contributors;
- use the [GitHub issue tracker](https://github.com/LiveFastEatTrashRaccoon/RaccoonForLemmy/issues)
  to report bugs or request features;
- use the [GitHub discussions](https://github.com/LiveFastEatTrashRaccoon/RaccoonForLemmy/discussions)
  section for technical questions about the roadmap, internationalization, etc.;
- finally, if none of the above methods fits your needs, you can send an email to
  [livefast.eattrash.raccoon@gmail.com](mailto:livefast.eattrash.raccoon@gmail.com).

Always remember the principles in the [Code of Conduct](#22-code-of-conduct) and
[`CODE_OF_CONDUCT.md`](CODE_OF_CONDUCT.md) when interacting with others: our values apply to
interactions between contributors just as much as with end users.

### 3.2 Create bug reports

The preferred way to submit a bug report is the
[GitHub issue tracker](https://github.com/LiveFastEatTrashRaccoon/RaccoonForLemmy/issues).

- Use the "New issue" button and select the bug report template.
- Give a concise description in the title; if it affects a specific area of the app, you may add a
  prefix in square brackets, e.g. `[post list]` or `[post detail]`.
- In the description, provide:
  - the preconditions and steps to reproduce the issue (if deterministic);
  - the expected result vs. the actual result;
  - app version, device/OS info, and (optionally) screenshots or logs.
- Leave internal triage fields (assignee, milestone, etc.) blank for maintainers.

### 3.3 Request features

As with bug reports, use the
[GitHub issue tracker](https://github.com/LiveFastEatTrashRaccoon/RaccoonForLemmy/issues):

- select the feature request template;
- write a short, descriptive title (optionally prefixed with the affected area in square brackets);
- describe your idea in detail, including references or screenshots if helpful;
- leave internal triage fields blank and let maintainers triage the issue.

### 3.4 Add a new localization

> [!NOTE]
> This section explains how translations are wired in the codebase (resource files, locale registry,
> and language metadata). Translators are strongly encouraged to contribute directly on
> [Weblate](https://hosted.weblate.org/engage/raccoonforlemmy/) and leave the wiring work to project
> maintainers.

All strings, fonts, and drawables live in the unified `:core:resources` module using Compose
Multiplatform Resources (`CoreRes`). To add a new language:

1. Determine the locale code (`xx` or `xx_YY`, e.g. `pt` for Portuguese or `pt_BR` for Brazilian
   Portuguese) following IANA conventions.
2. Add the language endonym (its name in the language itself) to
   `core/resources/src/commonMain/composeResources/values/strings.xml`:

   ```xml
   <string name="language_xx_yy" translatable="false">XXXXXX</string>
   ```

3. Create `core/resources/src/commonMain/composeResources/values-xx-rYY/strings.xml` (or
   `values-xx/strings.xml` without a region) using `values/strings.xml` as a reference. Ensure the
   XML is valid and well-formed (e.g. escape `&` as `&amp;`).
4. Rebuild `:core:resources` (e.g. `./gradlew :core:resources:compileAndroidMain`) so Compose
   Multiplatform Resources generates `CoreRes.string.language_xx_yy`.
5. Register the locale code in
   [`Locales.kt`](core/resources/src/commonMain/kotlin/com/livefast/eattrash/raccoonforlemmy/core/resources/Locales.kt):

   ```kotlin
   object Locales {
       // ...
       const val XX_YY = "xx_YY"

       val ALL =
           listOf(
               // ...
               XX_YY,
           )
   }
   ```

6. Map the locale code to its `CoreRes.string` resource and flag emoji in `LANGUAGE_NAMES` and
   `LANGUAGE_FLAGS` inside
   [`Extensions.kt`](core/resources/src/commonMain/kotlin/com/livefast/eattrash/raccoonforlemmy/core/resources/Extensions.kt)
   (and update `toLanguageDirection()` if the language is right-to-left).

### 3.5 Submit a pull request

1. Fork the repository and create a branch from `master` named after the feature or fix you are
   working on.
2. Keep your history clean with atomic, logical commits written in English:
   - imperative subject line, max **50 characters**, no trailing period (Conventional Commits style
     like `fix(postlist): preserve scroll position` is recommended);
   - optional body separated by a blank line, wrapped at **75 characters** per line.
3. Run formatting, static analysis, and unit tests locally before pushing:

   ```bash
   ./gradlew spotlessCheck detekt testAndroidHostTest
   ```

4. Push your branch to your fork and open a Pull Request against `master`:
   - PRs are squash-merged onto `master`, so keep the **PR title** concise (~50 chars) in
     Conventional Commits format (`<type>(<scope>): <summary>`, where `<type>` is `feat`, `fix`,
     `enh`, `refactor`, or `chore`);
   - fill in the PR template (an opening motivation paragraph referencing related issues,
     `## Technical details` summarizing the impacted classes/files, and optional
     `## Additional notes`).

## 4. Setup the development environment

This project uses Gradle with a version catalog (`gradle/libs.versions.toml`), type-safe project
accessors (`projects.*`), and shared convention plugins in `build-logic`.

- **IDE**: Android Studio (latest stable) with Kotlin Multiplatform support. On macOS, Xcode is
  additionally required if you want to build or run the experimental `iosApp` target.
- **JDK**: **Java 21** JVM toolchain (avoid relying on newer JDK APIs).
- **Android SDK**: configured in `gradle.properties` (`compileSdk = 37`, `targetSdk = 37`,
  `minSdk = 28`).

### Useful Gradle commands

Prefer module-scoped commands while iterating (for example on `:core:persistence`):

```bash
# Auto-format Kotlin files (Spotless + ktlint)
./gradlew :core:persistence:spotlessApply

# Static analysis (Detekt)
./gradlew :core:persistence:detekt

# Compile a single module
./gradlew :core:persistence:compileAndroidMain

# Run unit tests for a single module
./gradlew :core:persistence:testAndroidHostTest
```

For full verification before opening a PR:

```bash
# Formatting & static analysis across all modules
./gradlew spotlessCheck detekt

# Full unit & Robolectric UI test suite
./gradlew testAndroidHostTest

# Android debug APK
./gradlew :androidApp:assembleDebug

# Android release APK (R8 enabled; add -PciBuild=true for ABI splits)
./gradlew :androidApp:assembleRelease

# iOS simulator framework (macOS only)
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

For additional setup notes, refer to the
[Technical manual](https://livefasteattrashraccoon.github.io/RaccoonForLemmy/tech_manual/).

## 5. Project structure

### 5.1 Tech stack

Key technologies used across the codebase:

- **UI**: [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform) + Material 3
  and [MaterialKolor](https://github.com/jordond/MaterialKolor) for dynamic/custom themes;
- **Dependency Injection**: [Metro](https://github.com/ZacSweers/metro) (compile-time DI compiler
  plugin);
- **Navigation**: [Jetpack Navigation 3](https://developer.android.com/guide/navigation/navigation-3)
  (`NavDisplay` + `NavBackStack<NavKey>` wrapped by `NavigationCoordinator` and `MainRouter`);
- **Networking**: [Ktor](https://ktor.io/) supporting Lemmy API V3 and V4;
- **Persistence & Preferences**: [SQLDelight](https://github.com/cashapp/sqldelight) +
  [SQLCipher](https://www.zetetic.net/sqlcipher/sqlcipher-for-android) (encrypted Android DB) and
  [Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings) with a custom
  cross-platform encryption layer;
- **Resources & L10n**: Compose Multiplatform Resources (`CoreRes`) + `L10nManager` in
  `:core:resources`;
- **Media, Markdown & Web**: [Coil 3](https://github.com/coil-kt/coil) for image loading,
  [Multiplatform Markdown Renderer](https://github.com/mikepenz/multiplatform-markdown-renderer),
  [Compose Multiplatform Media Player](https://github.com/Chaintech-Network/ComposeMultiplatformMediaPlayer),
  [Calf](https://github.com/MohamedRejeb/Calf) for WebView,
  [Reorderable](https://github.com/Calvin-LL/Reorderable), and
  [Compose ColorPicker](https://github.com/skydoves/colorpicker-compose);
- **Logging**: [Kermit](https://github.com/touchlab/Kermit).

See the [Tech stack](https://livefasteattrashraccoon.github.io/RaccoonForLemmy/tech_manual/#tech-stack)
section of the technical manual for historical context behind these choices.

### 5.2 Module hierarchy

The project is organized as a multi-module Gradle build grouped into five tiers:

- **Top-level & build modules**: `:androidApp` (`MainActivity`, `MainApplication`,
  `AndroidRootGraph`), `:shared` (`App`, `RootViewModel`, `RootGraph`, `IosRootGraph`, navigation
  host, and iOS umbrella framework), `iosApp` (Xcode project), and `build-logic` (Gradle convention
  plugins).
- **Feature modules (`:feature:*`)**: correspond to the main tabs of the application (`home`,
  `search`, `inbox`, `profile`, `settings`). Feature modules are included by `:shared` and can
  depend on `:domain`, `:unit`, and `:core` modules, but never on each other.
- **Domain modules (`:domain:*`)**: pure business logic and domain models (`identity`, `inbox`,
  `lemmy:data`, `lemmy:pagination`, `lemmy:repository`, `lemmy:usecase`). Domain modules only depend
  on `:core` modules (except `:domain:inbox`, which builds on `:domain:lemmy`).
- **Unit modules (`:unit:*`)**: reusable screens, bottom sheets, and dialogs with presentation
  logic, shared across one or more features. Unit modules can depend on `:domain`, `:core`, and in
  limited cases other `:unit` modules (never cyclically).
- **Core modules (`:core:*`)**: foundational infrastructure (`api`, `appearance`, `architecture`,
  `commonui:*`, `di:utils`, `markdown`, `navigation`, `notifications`, `persistence`, `preferences`,
  `resources`, `utils`). Core modules may depend on other core modules without cycles (for example,
  `:core:markdown` depends on `:core:commonui:components`).

For a module-by-module breakdown, refer to the
[Module structure](https://livefasteattrashraccoon.github.io/RaccoonForLemmy/tech_manual/#module-structure)
section of the technical manual.

## 6. Conventions

### 6.1 App architecture

#### 6.1.1 General principles

The project follows Clean Architecture principles organized along two axes: vertically into tiers
(top-level → feature → unit / domain → core) and horizontally by feature/domain slice.

- **Dependency Injection (Metro)**: bindings are declared directly on implementations using
  `@Inject`, `@SingleIn(AppScope::class)`, `@ContributesBinding`, `@ContributesIntoMap`, and
  `@AssistedInject`, and aggregated automatically at compile time into `RootGraph`. Composables
  obtain ViewModels via `metroViewModel` / `assistedMetroViewModel` and access shared UI
  dependencies through `LocalUiDeps` (`:core:di:utils`).
- **Navigation (Jetpack Navigation 3)**: screen transitions and bottom-bar tab switches are
  centralized through `NavigationCoordinator` and `MainRouter` (`:core:navigation`) on top of
  `NavDisplay` and `NavBackStack<NavKey>`.

#### 6.1.2 Model-View-Intent

Every screen with non-trivial user interaction follows the Model-View-Intent (MVI) pattern defined
in `:core:architecture`:

- **View (Composable)**: splits into a stateful `*Screen` composable (obtaining the `ViewModel`,
  collecting `uiState` via `collectAsStateWithLifecycle()`, and handling one-shot `effects`) and a
  stateless `*ScreenContent` composable (receiving state and callbacks for previews and UI tests).
- **ViewModel**: implements `Mvi<Intent, State, Effect>` by delegating to `MviDelegate` /
  `DefaultMviDelegate`, processes user actions in `reduce(intent)`, updates `uiState` (`StateFlow`),
  and emits volatile one-shot events via `effects` (`SharedFlow`).

App-level startup, theme/locale synchronization, and share/deep-link orchestration live in
`RootViewModel` (`:shared`). When events need to be broadcast across independent ViewModels, use
`NotificationCenter` from `:core:notifications`.

### 6.2 Coding rules

#### 6.2.1 General Kotlin rules

Follow the [official Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
and the rules enforced in `.editorconfig` (4-space indentation, **120-character** max line length,
trailing commas enabled, no wildcard imports).

In addition, the KMP convention plugin enables strict Kotlin compiler flags that all code must
satisfy:

- `-Xreturn-value-checker=check`: do not silently ignore non-`Unit` return values;
- `-Xname-based-destructuring=only-syntax`: use name-based destructuring syntax;
- `-Xexpect-actual-classes`: `expect`/`actual` classes are permitted for platform divergence.

Avoid using JDK APIs newer than **Java 21**.

#### 6.2.2 Compose rules

Follow Google's Compose guidelines:

- [Compose API guidelines](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/compose/docs/compose-api-guidelines.md)
- [Compose component API guidelines](https://android.googlesource.com/platform/frameworks/support/+/androidx-main/compose/docs/compose-component-api-guidelines.md)

Keep state hoisted cleanly so screen content composables remain stateless, reusable, and easy to
preview and test.

#### 6.2.3 Formatting and static analysis

Code formatting and static analysis are automated via Gradle and enforced in CI:

- **Spotless** enforces `ktlint` + `ktlint-compose-rules` (`./gradlew spotlessApply` to auto-format,
  `./gradlew spotlessCheck` to verify).
- **Detekt** enforces static analysis rules configured in `detekt/detekt.yml` (`./gradlew detekt`).

> [!WARNING]
> Never run `detektBaseline` to suppress new violations — fix the underlying issue instead and only
> update baselines when explicitly requested.

### 6.3 Test structure

#### 6.3.1 Unit tests (`commonTest`)

Unit tests live in `commonTest` (enabled via the `com.livefast.eattrash.test` convention plugin) in
the same package as the class under test, named `<ClassName>Test`.

- **Libraries**: `kotlin.test`, `kotlinx-coroutines-test` (`UnconfinedTestDispatcher`, `runTest`,
  `Dispatchers.setMain` / `Dispatchers.resetMain` in `@BeforeTest` / `@AfterTest`),
  [**Mokkery**](https://mokkery.dev/) for interface mocking (`mock<T>(MockMode.autoUnit)`,
  `every`, `verify`), and [**Turbine**](https://github.com/cashapp/turbine) for asserting on
  `Flow` / `StateFlow` / `SharedFlow` emissions.
- **Naming**: use backtick BDD style reflecting precondition, interaction, and expected outcome:
  `` `given ... when ... then ...` `` or `` `when ... then ...` ``.
- **Structure**: divide each test into setup (optional), interaction on the `sut`, and assertions /
  mock verifications, separated by blank lines.

Reference unit test (excerpt from `DefaultNavigationCoordinatorTest`):

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class DefaultNavigationCoordinatorTest {
    private val dispatcher = UnconfinedTestDispatcher()

    private val rootAdapter =
        mock<NavigationAdapter>(MockMode.autoUnit) {
            every { canPop } returns MutableStateFlow(false)
        }
    private val bottomAdapter =
        mock<BottomNavigationAdapter>(MockMode.autoUnit) {
            every { currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        }
    private val navigationAdapterFactory =
        mock<NavigationAdapterFactory> {
            every { create(any()) } returns rootAdapter
        }
    private val bottomNavigationAdapterFactory =
        mock<BottomNavigationAdapterFactory> {
            every { create(any()) } returns bottomAdapter
        }

    private val sut =
        DefaultNavigationCoordinator(
            navigationAdapterFactory = navigationAdapterFactory,
            bottomNavigationAdapterFactory = bottomNavigationAdapterFactory,
            dispatcher = dispatcher,
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `given navigator can pop when root navigator set then can pop is updated`() = runTest {
        val initial = sut.canPop.value
        assertFalse(initial)
        every { rootAdapter.canPop } returns MutableStateFlow(true)
        val backStack = NavBackStack<NavKey>(Destination.Main, Destination.Settings)

        sut.setupRootNavigationAdapter(backStack)

        val value = sut.canPop.value
        assertTrue(value)
    }

    @Test
    fun `when set bottom navigation section then value is updated`() = runTest {
        every { bottomAdapter.currentSection } returns MutableStateFlow(TabNavigationSection.Home)
        val backStack = NavBackStack<NavKey>(TabNavigationSection.Home)
        sut.setupBottomNavigationAdapter(backStack)

        sut.setBottomNavigationSection(TabNavigationSection.Profile)

        verify { bottomAdapter.navigate(TabNavigationSection.Profile) }
    }

    @Test
    fun `when submit deeplink then value is emitted`() = runTest {
        val url = "deeplink-url"
        sut.submitDeeplink(url)

        sut.deepLinkUrl.test {
            val value = awaitItem()
            assertEquals(url, value)
        }
    }
}
```

#### 6.3.2 Compose UI tests (`androidHostTest`)

Android-specific unit tests and Compose UI tests (`*ScreenContentTest`) live in `androidHostTest`
(enabled via the `com.livefast.eattrash.uiTest` convention plugin) and run on the JVM using
[Robolectric](https://robolectric.org/):

- Annotate the test class with `@RunWith(RobolectricTestRunner::class)` and `@Config(sdk = [36])`.
- Use `createComposeRule()` and wrap stateless screen content composables in
  `ProvideAppCompositionLocals(uiDeps = DummyUiDeps, ...)` (overriding only the required
  dependencies with Mokkery mocks).
- Use semantic assertions (`assertIsDisplayed`, `assertDoesNotExist`) and scroll scrollable
  containers before asserting off-screen nodes.

## 7. Release checklist

The project follows a **single stable release track** with **staged rollouts on Google Play**: no
separate `α.β.γ-betaδ` pre-release tags are published. Each release is cut from `master` as a stable
semantic version (`α.β.γ`, no `v` prefix), built as a signed AAB, distributed early to beta testers
on Google Play's open testing track, and gradually promoted to production once verified.

Symbols used in version numbers:

| Symbol | Meaning                                          |
|:------:|--------------------------------------------------|
|   α    | major version                                    |
|   β    | minor version                                    |
|   γ    | patch version                                    |
|   ε    | build number (monotonically incremented integer) |

### Preparation and local commit

- [ ] Checkout `master`, sync with `origin/master`, and make sure the working tree has no unrelated
  changes (never stage local-only files such as `androidApp/keystore.jks` or local scratch files).
- [ ] Run full pre-release verification:
  ```bash
  ./gradlew spotlessCheck detekt testAndroidHostTest
  ```
- [ ] Review all commits since the previous release tag (`git log <prev_tag>..HEAD --oneline`) and
  determine the next `versionName` (`α.β.γ`) and `buildNumber` (`ε = previous + 1`).
- [ ] Update `versionName` (`α.β.γ`) and `buildNumber` (`ε`) in `gradle.properties`.
- [ ] Update `res/changelog.txt` (used as the GitHub Release body) with a detailed change list:
  - keep the `## What's Changed` heading and include PR numbers, contributor handles (`@author`),
    and related issue references where applicable;
  - for Renovate PRs, use the explicit Markdown link `[renovate[bot]](https://github.com/apps/renovate)`
    rather than `@renovate`, and group repetitive Renovate / `@weblate` maintenance PRs into concise
    bullets;
  - update the `**Full Changelog**` comparison link to `<prev_version>...<new_version>`.
- [ ] Create `fastlane/metadata/android/en-US/changelogs/ε.txt` (used by Google Play, F-Droid, and
  IzzyOnDroid) with a plain bullet list mirroring `res/changelog.txt` (without the heading, author
  handles, PR numbers, or `**Full Changelog**` footer):
  - verify the exact character count is **≤ 500 characters** (e.g. `wc -m`).
- [ ] Stage **only** the release files (`gradle.properties`, `res/changelog.txt`,
  `fastlane/metadata/android/en-US/changelogs/ε.txt`) and create a local commit with the message
  `version α.β.γ`.

### Tagging, CI release, and store distribution

- [ ] Review the diff and changelogs (amend the local commit with `git commit --amend` if any
  wording tweaks are needed).
- [ ] Create the lightweight tag manually (`git tag α.β.γ`, no `v` prefix).
- [ ] Push the commit and tag to `origin` (`git push origin master && git push origin α.β.γ`).
- [ ] Wait for `.github/workflows/release.yml` to succeed and verify the GitHub Release (signed
  release APKs and release notes from `res/changelog.txt`).
- [ ] Build a signed release AAB (via Android Studio *Generate Signed App Bundle* or
  `./gradlew :androidApp:bundleRelease` with release signing configured).
- [ ] Upload the signed AAB to Google Play using the contents of
  `fastlane/metadata/android/en-US/changelogs/ε.txt` as the changelog:
  - distribute it early to beta testers (open testing track);
  - start / progress the staged rollout on the `production` track once verified.
- [ ] *(Optional)* Publish a release announcement in the
  [Lemmy community](https://lemmy.world/c/raccoonforlemmyapp).
