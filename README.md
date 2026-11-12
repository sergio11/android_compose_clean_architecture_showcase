# Simpsons Explorer App

A modern Android app for exploring The Simpsons universe, built with Kotlin,
Jetpack Compose and Clean Architecture. The UI follows the **Springfield
Cartoon Pop** design language: comic outlines, offset shadows, a yellow-led
palette and the Bangers + Nunito type pairing.

## Architecture
- **Clean Architecture**: Presentation, Domain, Data and Infra layers.
- **Offline-First**: Multi-level caching (memory + Room).
- **ROP**: Railway Oriented Programming for functional error handling.
- **Modularization**: Feature-based and layer-based modules.
- **MVI**: Unidirectional state, events and one-shot effects per screen.
- **SOLID / GRASP**: Single responsibility, dependency inversion, information expert.

```
:app
 ├── :feature:characters :feature:episodes :feature:favorites
 ├── :core:ui :core:designsystem :core:navigation :core:domain
 └── :core:data
      ├── :infra:network :infra:database :infra:cache
```

## Tech Stack
- **Kotlin**: 2.3.21 (built-in Kotlin support from AGP 9)
- **Android Gradle Plugin**: 9.5.1
- **Gradle**: 9.9.0
- **Compile SDK**: 37 (API 37.0) · **Target SDK**: 36 · **Min SDK**: 24
- **Jetpack Compose**: BOM 2026.09.00 (Material 3)
- **Hilt**: 2.60.1 (KSP)
- **Retrofit**: 3.0.0 + kotlinx.serialization converter
- **Room**: 2.8.5 (KSP)
- **Navigation Compose**: 2.10.2
- **Coil**: 3.6.3
- **KSP**: 2.3.12
- **Roborazzi**: 1.78.0 · **Robolectric**: 4.17
- **MockK**: 1.14.12
- **Detekt**: 1.23.8 · **Ktlint**: 14.2.0 (engine 1.8.0)
- **Kover**: 0.9.11 (JaCoCo 0.8.16) · **SonarQube Gradle**: 7.5.0.8588

## Design System

The `:core:designsystem` module owns every visual decision:

| Token | Value |
| --- | --- |
| `SimpsonsColors.yellow` | `#FFD90F` |
| `SimpsonsColors.sky` | `#5AB0E8` |
| `SimpsonsColors.donut` | `#F48FB1` |
| `SimpsonsColors.mint` | `#5FBF7F` |
| `SimpsonsColors.tomato` | `#E4572E` |
| `SimpsonsColors.ink` | `#2B1B12` |
| `SimpsonsColors.cream` | `#FFF8E1` |
| `SimpsonsColors.backgroundDark` | `#14213D` |

- **Type**: Bangers (display/headline) and Nunito 400/600/700/800 (body/UI),
  bundled as OFL fonts under `core/designsystem/src/main/res/font/`.
- **Shape**: 20/28 dp rounded corners, 2 dp ink borders and 4 dp offset shadows.
- **Spacing**: 4 dp grid (`Spacing.xs` … `Spacing.xxl`), `Radius` and `Motion`
  scales live next to the palette.

Reusable cartoon primitives (`CartoonCard`, `ComicButton`, `StatusChip`,
`StateScreen`, `DonutIllustration`, …) are in
`core/designsystem/.../components/`; screen-level composites are in
`core/ui/.../components/`.

## Requirements
- **No Android Studio / Android SDK needed on host.**
- Java 17+ (for the Gradle wrapper)
- [Podman](https://podman.io/) (or Docker) with the Android SDK 37 builder image
  (see **Build with Podman** below).

## Build with Podman

Builds run inside an image that bundles the Android SDK, JDK and Gradle. The
builder image is reproducible:

```bash
./scripts/build-android-builder.sh
# -> localhost:5000/vgdiscovery-android-builder:android-sdk-37
```

It starts from the pinned `mobiledevops/android-sdk-image:36.1.0` digest and
installs `platforms;android-37.0` plus `build-tools;37.0.0`.

Then run any task:

```bash
# Debug APK
podman run --rm -it \
  -v "$(pwd):/app:z" -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew :app:assembleDebug

# Full quality gate (same invocation as CI)
podman run --rm -it \
  -v "$(pwd):/app:z" -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug \
    koverXmlReport koverHtmlReport koverLog koverVerify
```

> On Windows hosts the project is copied to a container-local volume before
> building to avoid slow bind-mount I/O.

## Getting Started (with Android Studio)
1. Clone the repository.
2. Open in Android Studio (a version that supports AGP 9.5 / API 37).
3. Run `./gradlew assembleDebug`.

## Testing Pyramid
- **Unit Tests**: JUnit + MockK (use cases, mappers, view models).
- **Integration Tests**: Room, repositories, Retrofit converters.
- **UI Tests**: Compose UI Test (user flows).
- **Screenshot Tests**: Roborazzi goldens for light/dark, phone/tablet and every
  screen state.

```bash
# Record / verify visual regressions
./gradlew recordRoborazziDebug
./gradlew verifyRoborazziDebug
```

Goldens are committed under `core/designsystem/src/test/screenshots/` and
`core/ui/src/test/screenshots/`.

## Code Coverage
Coverage is measured with **Kover** using the **JaCoCo** engine and enforced
across all modules with a minimum of **80% line coverage**:

```bash
# Verify the 80% threshold (runs the unit tests first)
./gradlew koverVerify

# Generate the aggregated HTML and JaCoCo XML reports
./gradlew koverHtmlReport koverXmlReport
```

Reports are written to `build/reports/kover/`.

## Quality
- **Detekt**: Static analysis, configured in `config/detekt/detekt.yml`.
- **Ktlint**: Formatting, configured in `.editorconfig` (`./gradlew ktlintFormat`).
- **Kover + JaCoCo**: Coverage reports and the 80% verification rule.
- **SonarQube**: Consumes the Kover XML and per-module detekt XML.
- **Roborazzi**: Visual regression goldens.
- **CI**: Jenkins (see [docs/ci-cd.md](docs/ci-cd.md)).

## CI/CD

A complete Jenkins + SonarQube + registry + QA portal stack lives in
`docker-compose.yml`. See [docs/ci-cd.md](docs/ci-cd.md) for the bootstrap,
pipeline stages and troubleshooting.

```bash
cp .env.example .env
rake ci:deploy        # build, start and health-check the whole stack
rake dev:verify       # exact same Gradle invocation as the pipeline
```

## Documentation
- [Technical standards](docs/standards.md)
- [CI/CD](docs/ci-cd.md)
- [Data layer](docs/FASE3_DATA_LAYER.md)
