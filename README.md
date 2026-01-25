# Simpsons Explorer App

This is a modern Android application for exploring The Simpsons universe, built with Kotlin, Jetpack Compose, and Clean Architecture.

## Architecture
- **Clean Architecture**: Separation of concerns into Presentation, Domain, Data, and Infra layers.
- **Offline-First**: Multi-level caching (Memory, Room).
- **ROP**: Railway Oriented Programming for functional error handling.
- **Modularization**: Feature-based and layer-based modules.

## Tech Stack
- **Kotlin**: 100%
- **Jetpack Compose**: UI
- **Hilt**: Dependency Injection
- **Retrofit**: Networking
- **Room**: Local Persistence
- **Navigation 3**: Navigation
- **Roborazzi**: Screenshot Testing

## Getting Started
1. Clone the repository.
2. Open in Android Studio.
3. Run `./gradlew assembleDebug`.

## Quality
- **Detekt**: Static analysis.
- **Ktlint**: Coding standards.
- **CI**: GitHub Actions.
