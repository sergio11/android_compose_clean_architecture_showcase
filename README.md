# Simpsons Explorer App

This is a modern Android application for exploring The Simpsons universe, built with Kotlin, Jetpack Compose, and Clean Architecture.

## Architecture
- **Clean Architecture**: Separation of concerns into Presentation, Domain, Data, and Infra layers.
- **Offline-First**: Multi-level caching (Memory, Room).
- **ROP**: Railway Oriented Programming for functional error handling.
- **Modularization**: Feature-based and layer-based modules.
- **SOLID / GRASP**: Single responsibility, dependency inversion, information expert, etc.

## Tech Stack
- **Kotlin**: 100%
- **Jetpack Compose**: UI
- **Hilt**: Dependency Injection
- **Retrofit**: Networking
- **Room**: Local Persistence
- **Navigation Compose 2.8**: Navigation
- **Roborazzi**: Screenshot Testing

## Requirements
- **No Android Studio / Android SDK needed on host.**
- Java 17+ (for Gradle wrapper)
- [Podman](https://podman.io/) with an Android SDK image (see **Build with Podman** below).

## Build with Podman

The host has no Android SDK. Use the provided Podman image that bundles the Android SDK + Gradle.

```bash
# Build the debug APK inside the Android SDK container
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-35 \
  sh ./gradlew :app:assembleDebug

# Run every unit test (domain, data, network and UI modules)
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-35 \
  sh ./gradlew testDebugUnitTest

# Run static analysis (detekt)
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -v simpson-gradle-cache:/root/.gradle \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk-linux \
  -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-35 \
  sh ./gradlew detekt
```

> The image bundles JDK 21 and Android SDK 35. On Windows hosts the project is also
> copied to a container-local volume before building to avoid slow bind-mount I/O.

## Getting Started (with Android Studio)
1. Clone the repository.
2. Open in Android Studio.
3. Run `./gradlew assembleDebug`.

## Quality
- **Detekt**: Static analysis.
- **Ktlint**: Coding standards.
- **CI**: GitHub Actions.

## Testing Pyramid
- **Unit Tests**: JUnit + MockK (UseCases, mappers, domain logic)
- **Integration Tests**: Room, real repositories (Data layer)
- **UI Tests**: Compose UI Test (user flows)
- **Screenshot Tests**: Roborazzi (visual regressions)
