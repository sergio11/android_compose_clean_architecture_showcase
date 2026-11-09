# Simpsons Explorer App

This is a modern Android application for exploring The Simpsons universe, built with Kotlin, Jetpack Compose, and Clean Architecture.

## Architecture
- **Clean Architecture**: Separation of concerns into Presentation, Domain, Data, and Infra layers.
- **Offline-First**: Multi-level caching (Memory, Room).
- **ROP**: Railway Oriented Programming for functional error handling.
- **Modularization**: Feature-based and layer-based modules.
- **SOLID / GRASP**: Single responsibility, dependency inversion, information expert, etc.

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
- **MockK**: 1.14.12 · **Detekt**: 1.23.8

## Requirements
- **No Android Studio / Android SDK needed on host.**
- Java 17+ (for the Gradle wrapper)
- [Podman](https://podman.io/) with the Android SDK 37 builder image (see **Build with Podman** below).

## Build with Podman

The host has no Android SDK. Builds run inside a Podman image that bundles JDK 21, the Android SDK, and Gradle.

The base image ships Android SDK 35/36. Because the current Compose/AndroidX stack requires **compileSdk 37**, a derived image with `platforms;android-37.0` and `build-tools;37.0.0` is used. Build it once:

```bash
# Create the SDK 37 builder image from the base image
podman run --name simpson-sdk37 \
  localhost:5000/vgdiscovery-android-builder:android-sdk-35 \
  sh -c "yes | /opt/android-sdk-linux/cmdline-tools/bin/sdkmanager \
    --sdk_root=/opt/android-sdk-linux \
    'platforms;android-37.0' 'build-tools;37.0.0'"

podman commit simpson-sdk37 \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37
podman rm simpson-sdk37
```

Then build the project:

```bash
# Build the debug APK inside the Android SDK container
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew :app:assembleDebug

# Run every unit test (domain, data, network and UI modules)
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew testDebugUnitTest

# Run static analysis (detekt)
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew detekt
```

> The image bundles JDK 21 and Android SDK 37.0. On Windows hosts the project is also
> copied to a container-local volume before building to avoid slow bind-mount I/O.

## Getting Started (with Android Studio)
1. Clone the repository.
2. Open in Android Studio (a version that supports AGP 9.5 / API 37).
3. Run `./gradlew assembleDebug`.

## Code Coverage
Coverage is measured with **Kover** using the **JaCoCo** engine and enforced across all modules
with a minimum of **80% line coverage**:

```bash
# Verify the 80% threshold (runs the unit tests first)
./gradlew koverVerify

# Generate the aggregated HTML and JaCoCo XML reports
./gradlew koverHtmlReport koverXmlReport
```

Reports are written to `build/reports/kover/`.

## Quality
- **Detekt**: Static analysis.
- **Kover + JaCoCo**: Coverage reports and 80% verification rule.
- **Ktlint**: Coding standards.
- **CI**: GitHub Actions.

## Testing Pyramid
- **Unit Tests**: JUnit + MockK (UseCases, mappers, domain logic)
- **Integration Tests**: Room, real repositories (Data layer)
- **UI Tests**: Compose UI Test (user flows)
- **Screenshot Tests**: Roborazzi (visual regressions)
