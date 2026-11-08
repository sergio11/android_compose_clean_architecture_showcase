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
- **Navigation 3**: Navigation
- **Roborazzi**: Screenshot Testing

## Requirements
- **No Android Studio / Android SDK needed on host.**
- Java 17+ (for Gradle wrapper)
- [Podman](https://podman.io/) with an Android SDK image (see **Build with Podman** below).

## Build with Podman

The host has no Android SDK. Use the provided Podman image that bundles the Android SDK + Gradle.

```bash
# From the project root, run the build inside a Podman container
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk \
  docker.io/androidsdk/android:latest \
  ./gradlew assembleDebug

# Run unit tests
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk \
  docker.io/androidsdk/android:latest \
  ./gradlew test

# Run static analysis (detekt)
podman run --rm -it \
  -v "$(pwd):/app:z" \
  -w /app \
  -e ANDROID_SDK_ROOT=/opt/android-sdk \
  docker.io/androidsdk/android:latest \
  ./gradlew detekt
```

> Replace `docker.io/androidsdk/android:latest` with the Android SDK image you have available in your Podman registry.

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
