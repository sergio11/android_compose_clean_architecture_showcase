# Technical Standards - Simpsons Explorer App

## 1. Coding Style

### Kotlin Guidelines
- Follow the [Official Kotlin Style Guide](https://kotlinlang.org/docs/coding-conventions.html).
- Use **trailing commas** where applicable.
- Max line length: 120 characters.
- Formatting is owned by **ktlint** (`.editorconfig`, `ktlint_code_style = intellij_idea`).
  Run `./gradlew ktlintFormat` before committing; `ktlintCheck` is a CI gate.

### Jetpack Compose
- Use `PascalCase` for `@Composable` functions that return `Unit`.
- Use `camelCase` for `@Composable` functions that return a value.
- Prefer `Modifier` as the first optional parameter of a composable.
- All state should be hoisted; `*Screen` owns the ViewModel, `*ScreenContent` is stateless.
- Never hard-code colours, spacing or type: use `SimpsonsColors`, `Spacing`,
  `Radius`, `Motion` and `MaterialTheme.typography` from `:core:designsystem`.

## 2. Static Analysis Tools

### detekt
- Configuration: `config/detekt/detekt.yml`, applied to every module from the
  root `subprojects {}` block.
- `buildUponDefaultConfig = false`: the file is the single source of truth.
- Complexity thresholds: cyclomatic 18, cognitive 15, long method 60, long
  parameter list 6 (7 for constructors).
- `MagicNumber`, `LongMethod` and `LongParameterList` are excluded for
  `components/`, `theme/`, `*Screen.kt`, `*Content.kt` and tests: those files
  are declarative layout trees, not business logic.
- `coroutines.InjectDispatcher` is disabled because `DispatcherModule` is the
  single injection point by design.

### ktlint
- Version 14.2.0 with engine 1.8.0, `android = true`.
- Compose-aware function naming (`ktlint_function_naming_ignore_when_annotated_with = Composable`).
- Wildcard imports and the ktlint line-length rule are disabled (Compose
  convention and detekt ownership respectively).

### Kover
- Kover 0.9.11 with the JaCoCo engine (0.8.16).
- One aggregate report at the root; the 80% **line** coverage bound is declared
  once in the root `build.gradle.kts` and enforced by `koverVerify`.
- Generated Hilt/Room/Compose artefacts and `BuildConfig`/`R` are excluded.

### SonarQube
- Consumes `build/reports/kover/report.xml` and every
  `<module>/build/reports/detekt/detekt.xml`.
- Project key: `simpsons-explorer`.

## 3. Modularization Conventions

### Module Types
- `:app`: entry point, DI initialization.
- `:core:ui`: every screen (list, detail, search, favorites) plus their ViewModels.
- `:core:[name]`: design system, shared UI, navigation, domain.
- `:core:data`: repository implementations.
- `:infra:[name]`: networking, database, cache.
- `:core:domain`: use cases, models and repository interfaces (pure Kotlin).

### Dependency Rules
- `:core:domain` must not depend on any other module.
- `:core:data` depends on `:core:domain` and `:infra:*`.
- `:core:ui` depends on `:core:designsystem` and `:core:domain`; never the reverse.
- Screens are grouped by feature inside `:core:ui`, not in separate modules: the
  presentation layer is small enough that extra modules would only add build
  overhead.

## 4. Testing Standards

- Unit tests live next to the code in `src/test/java`.
- ViewModels are tested with `MainDispatcherRule` + MockK.
- Screenshot tests extend `ScreenshotTestBase` and call `capture("<name>")`.
- Goldens are committed; regenerate them only for intentional UI changes.

## 5. Git Strategy

### Gitflow
- `main` is always releasable; `develop` integrates features.
- Feature branches: `feature/<short-description>`.
- Fix branches: `fix/<short-description>`.
- Commit messages are imperative, English and compact (e.g.
  `Add cartoon design system tokens`).
- No `Co-authored-by` trailers.

## 6. CI/CD Pipeline

- **Runner**: Jenkins in `docker-compose.yml`, building inside the Android SDK 37
  builder image.
- **Stages**:
  1. `Infrastructure Warmup` - ensure the builder image exists.
  2. `Preparation` - checkout, `local.properties`, build metadata.
  3. `Verify & Test` - `detekt`, `ktlintCheck`, `testDebugUnitTest`,
     `verifyRoborazziDebug`, Kover reports.
  4. `koverVerify` - 80% line coverage gate.
  5. `SonarQube` - publish analysis.
  6. `Build APK` - archive and publish the debug APK to the QA portal.
- Details: [docs/ci-cd.md](ci-cd.md).
