<div align="center">

# 🍩 Simpsons Explorer — Offline-First Android POC with a Comic Design System

[![Kotlin 2.3](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2026.09-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-compileSdk_37_%7C_minSdk_24-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![AGP 9.5](https://img.shields.io/badge/AGP-9.5.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://developer.android.com/build)
[![Hilt 2.60](https://img.shields.io/badge/Hilt-2.60.1-FF6F00?style=for-the-badge)](https://dagger.dev/hilt/)
[![Room 2.8](https://img.shields.io/badge/Room-2.8.5-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Kover 80%](https://img.shields.io/badge/Kover_line_coverage-%E2%89%A5_80%25-FFD90F?style=for-the-badge&logoColor=black)](https://github.com/Kotlin/kotlinx-kover)
[![Detekt + Ktlint](https://img.shields.io/badge/Detekt_%2B_Ktlint-static_analysis-1B1B1B?style=for-the-badge&logo=kotlin&logoColor=white)](https://detekt.dev/)
[![Roborazzi](https://img.shields.io/badge/Roborazzi-23_goldens-7B1FA2?style=for-the-badge)](https://github.com/takahirom/roborazzi)
[![Jenkins](https://img.shields.io/badge/Jenkins-pipeline-D24939?style=for-the-badge&logo=jenkins&logoColor=white)](https://www.jenkins.io/)
[![SonarQube](https://img.shields.io/badge/SonarQube-quality_gate-4E9BCD?style=for-the-badge&logo=sonarqube&logoColor=white)](https://www.sonarsource.com/products/sonarqube/)
[![Podman](https://img.shields.io/badge/Podman-no_local_SDK-892CA0?style=for-the-badge&logo=podman&logoColor=white)](https://podman.io/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](#-license)

### Clean Architecture + MVI, a two-level offline cache, screenshot goldens for every screen state, and a Jenkins + SonarQube pipeline that builds the APK without an Android SDK on the host

Simpsons Explorer is a local Proof of Concept for a **production-shaped Android app**: the UI is a custom comic design system, the domain is pure Kotlin, the data layer is cache-first, and the whole quality gate — static analysis, tests, coverage and visual regression — runs in containers.

> **In one paragraph:** Compose screens emit MVI intents to ViewModels that only depend on use cases. Use cases speak a `Result`-based domain and know nothing about Android. Repositories answer from an in-memory cache, then Room, then the public Simpsons API, so a cold start with no network still renders the last known Springfield. Kover enforces 80 % line coverage, Roborazzi compares 23 goldens (light/dark, phone/tablet, empty/loading/error/content), detekt and ktlint gate the code style, SonarQube aggregates the analysis, and Jenkins builds the debug APK inside an SDK 37 image and publishes it to a QA portal.

---

[⚠️ Disclaimer](#-disclaimer) · [🎯 Project goal](#-project-goal) · [✨ Key highlights](#-key-highlights) · [🏗️ Architecture](#-architecture) · [🎨 Design system](#-design-system) · [🧰 Tech stack](#-tech-stack) · [🧪 Testing](#-testing-strategy) · [📊 Quality gates](#-quality-gates) · [🔄 CI/CD](#-cicd) · [🚀 Getting started](#-getting-started) · [📸 Screens](#-screens) · [📄 License](#-license)

</div>

---

## ⚠️ Disclaimer

This repository is an engineering experiment meant to be read and run locally. It is a POC, not a published product: there is no Play Store release, no analytics, no crash reporting, no remote feature flags and no production signing. The Jenkins/SonarQube stack is a demo environment pinned to a single Podman VM, not a hardened CI platform.

## 🎯 Project goal

The goal is to make the *whole* Android delivery path visible: from a Compose screen to the API call that feeds it, and from a commit to an APK that a QA portal serves. The interesting parts are the boundaries that are easy to get wrong in an Android codebase:

- keeping the domain free of Android and of framework types,
- making offline-first explicit instead of accidental,
- modelling errors as values instead of exceptions,
- keeping UI state single-sourced and effects one-shot,
- enforcing coverage and visual regressions instead of trusting a green unit-test run,
- and building without an Android SDK on the developer machine.

> **The hard part is not the Simpsons API. It is that every layer keeps its promises when the network, the database and the renderer are all replaceable.**

The POC proves the machinery and leaves business rules as an explicit extension point: `:core:domain` is where they belong, and the tests already pin the contracts.

## ✨ Key highlights

- 🧅 **Clean Architecture** — presentation, domain, data and infra are separate Gradle modules with one-way dependencies.
- 🔁 **MVI per screen** — one immutable `UiState`, typed `UiEvent`s, one-shot `UiEffect`s; no mutable state leaks into Compose.
- 📴 **Offline-first by design** — memory → Room → network, with a documented freshness policy instead of ad-hoc caching.
- 🛤️ **Railway Oriented Programming** — use cases return `Result<Success, Failure>`; failures are values, never thrown across layers.
- 🧪 **231 unit tests** across domain, data, cache, database and ViewModels.
- 🖼️ **23 Roborazzi goldens** — light/dark, phone/tablet, and empty/loading/error/content states.
- 📏 **80 % line coverage gate** enforced by `koverVerify`, aggregated by Kover and reported by SonarQube.
- 🧹 **Detekt + Ktlint** with a single root configuration for every module.
- 🎨 **Springfield Cartoon Pop** — a design system with ink borders, offset shadows, Bangers + Nunito and a yellow-led palette.
- 🏗️ **Zero local SDK** — Gradle runs in a pinned Android SDK 37 builder image under Podman.
- 🔄 **Five-stage Jenkins pipeline** — warmup, prepare, verify & test, SonarQube, APK; the artefact lands in a QA portal.

## 🏗️ Architecture

Clean Architecture with four concentric layers. Each layer has a Gradle module, so the compiler enforces the dependency rule: nothing points inwards except through an interface.

```mermaid
flowchart TB
    subgraph PRESENTATION["🎨 Presentation"]
        UI["Compose screens<br/>list · detail · search · episodes · favorites"]
        VM["ViewModels<br/>MVI state / event / effect"]
        DS["Design system<br/>tokens · primitives"]
    end

    subgraph DOMAIN["🧠 Domain — pure Kotlin"]
        UC["Use cases<br/>GetCharacters · Search · ToggleFavorite …"]
        MODEL["Models + repository contracts"]
        ROP["Result / ROP"]
    end

    subgraph DATA["🗃️ Data"]
        REPO["Repository implementations"]
        POLICY["Cache-first policy"]
    end

    subgraph INFRA["🔌 Infra"]
        NET[":infra:network<br/>Retrofit + kotlinx.serialization"]
        DB[":infra:database<br/>Room + DAOs"]
        MEM[":infra:cache<br/>in-memory store"]
    end

    UI --> VM
    DS --> UI
    VM --> UC
    UC --> MODEL
    UC --> ROP
    UC --> REPO
    REPO --> POLICY
    POLICY --> MEM
    POLICY --> DB
    POLICY --> NET
```

### 🧩 Module graph

```mermaid
graph TD
    APP[":app<br/>entry point · Hilt root"]
    UI[":core:ui<br/>screens + ViewModels"]
    DS[":core:designsystem<br/>tokens + primitives"]
    NAV[":core:navigation<br/>routes + destinations"]
    DOMAIN[":core:domain<br/>use cases + contracts"]
    DATA[":core:data<br/>repository implementations"]
    NET[":infra:network<br/>The Simpsons API"]
    DB[":infra:database<br/>Room"]
    MEM[":infra:cache<br/>memory cache"]

    APP --> UI
    APP --> NAV
    APP --> DATA
    APP --> DS
    UI --> DS
    UI --> NAV
    UI --> DOMAIN
    DATA --> DOMAIN
    DATA --> NET
    DATA --> DB
    DATA --> MEM
    NET --> DOMAIN
    DB --> DOMAIN
    MEM --> DOMAIN
```

**Dependency rules.**

| Rule | Why |
|---|---|
| `:core:domain` depends on nothing | Use cases stay testable on the JVM, no Android, no IO |
| `:core:data` depends on `:core:domain` + `:infra:*` | The repository is the only place that knows how data is fetched |
| `:core:ui` depends on `:core:designsystem` + `:core:domain` | Screens never touch Retrofit, Room or DAOs |
| `:infra:*` depends on `:core:domain` only | Each source implements a contract, not another source |
| `:app` is a thin composition root | Only Hilt wiring, the activity and the navigation host |

### 🔄 What happens when a screen loads

```mermaid
sequenceDiagram
    autonumber
    participant UI as Compose screen
    participant VM as ViewModel
    participant UC as Use case
    participant R as Repository
    participant M as Memory cache
    participant D as Room
    participant N as Simpsons API

    UI->>VM: UiEvent.Load(page)
    VM->>UC: invoke(page)
    UC->>R: getCharacters(page)
    R->>M: read(page)
    alt memory hit
        M-->>R: entries
    else memory miss
        R->>D: query(page)
        alt Room hit and fresh
            D-->>R: entities
        else empty or stale
            R->>N: GET /characters?page=
            N-->>R: DTOs
            R->>D: upsert(entities)
            R->>M: put(entities)
        end
    end
    R-->>UC: Result of CharacterPage
    UC-->>VM: Success / Failure
    VM-->>UI: UiState.Content / UiState.Error
```

The repository is the only component that knows the order of the sources. A screen never decides whether it is online; it renders a state.

### 🧠 MVI, in one loop

```mermaid
flowchart LR
    EVENT["UiEvent<br/>user intent"] --> VM["ViewModel<br/>reduce"]
    VM --> STATE["UiState<br/>immutable snapshot"]
    VM -.->|"one-shot"| EFFECT["UiEffect<br/>navigate · snackbar"]
    STATE --> COMPOSE["Compose UI"]
    EFFECT --> COMPOSE
    COMPOSE --> EVENT
```

- `UiState` is a sealed hierarchy with `Loading`, `Content`, `Empty` and `Error` variants, so the compiler refuses a half-rendered screen.
- `UiEvent` is the only way in; ViewModels expose `StateFlow<UiState>` and `Flow<UiEffect>`.
- `UiEffect` is consumed once (navigation, snackbar), which keeps recomposition free of side effects.

### 📴 Offline-first, explicitly

| Level | Store | Lifetime | Role |
|---|---|---|---|
| 1 | `:infra:cache` | Process | Absorbs tab switches and repeated paging |
| 2 | `:infra:database` (Room) | Persistent | Survives restarts; renders with no network |
| 3 | `:infra:network` | Remote | Source of truth when reachable |

- A read walks **memory → Room → network** and writes back on the way in.
- A failed refresh does not destroy what is already on screen: the UI keeps the cached page and surfaces the failure.
- Favorites are local-first, so toggling one never waits for the network.

### 🛤️ Errors are values

```kotlin
sealed interface Failure {
    data object Network : Failure
    data object NotFound : Failure
    data class Unexpected(val cause: String) : Failure
}

suspend fun getCharacters(page: Int): Result<CharacterPage, Failure>
```

`Result` is a domain type, not `kotlin.Result`: use cases map transport, database and parsing errors into the same vocabulary, and the presentation layer only decides *how* to render a failure.

## 🎨 Design system

`:core:designsystem` owns every visual decision, so screens compose primitives instead of inventing styles.

![Design system gallery in the light theme](core/designsystem/src/test/screenshots/design_system_light.png)

| Token | Value | Used for |
|---|---|---|
| `SimpsonsColors.yellow` | `#FFD90F` | Primary surfaces, highlights |
| `SimpsonsColors.sky` | `#5AB0E8` | Secondary actions |
| `SimpsonsColors.donut` | `#F48FB1` | Accents, favorites |
| `SimpsonsColors.mint` | `#5FBF7F` | Success states |
| `SimpsonsColors.tomato` | `#E4572E` | Errors, destructive actions |
| `SimpsonsColors.ink` | `#2B1B12` | Borders, text, shadows |
| `SimpsonsColors.cream` | `#FFF8E1` | Light background |
| `SimpsonsColors.backgroundDark` | `#14213D` | Dark background |

- **Type** — Bangers for display/headline, Nunito 400/600/700/800 for body and UI. Both are bundled as OFL fonts under `core/designsystem/src/main/res/font/` (licences in [`docs/licenses`](docs/licenses)).
- **Shape** — 20/28 dp corners, 2 dp ink borders and 4 dp offset shadows give the comic look without images.
- **Spacing** — a 4 dp grid (`Spacing.xs` … `Spacing.xxl`) with `Radius` and `Motion` scales next to the palette.
- **Primitives** — `CartoonCard`, `ComicButton`, `StatusChip`, `StateScreen`, `DonutIllustration`; screen composites live in `core/ui/.../components/`.

The design system is itself covered by goldens, so a token change that shifts every screen fails the build.

## 🧰 Tech stack

| Area | Choice | Version |
|---|---|---|
| Language | Kotlin (built-in Kotlin support from AGP 9) | 2.3.21 |
| Build | Android Gradle Plugin / Gradle | 9.5.1 / 9.9.0 |
| Platform | compileSdk / targetSdk / minSdk | 37.0 / 36 / 24 |
| UI | Jetpack Compose BOM (Material 3) | 2026.09.00 |
| DI | Hilt + KSP | 2.60.1 / 2.3.12 |
| Async | kotlinx.coroutines | 1.11.0 |
| HTTP | Retrofit + OkHttp + kotlinx.serialization | 3.0.0 / 5.5.1 / 1.12.0 |
| Persistence | Room (KSP) | 2.8.5 |
| Navigation | Navigation Compose | 2.10.2 |
| Images | Coil | 3.6.3 |
| Unit tests | JUnit4 + MockK + kotlinx-coroutines-test | 4.13.2 / 1.14.12 / 1.11.0 |
| Screenshots | Roborazzi + Robolectric | 1.78.0 / 4.17 |
| Coverage | Kover with the JaCoCo engine | 0.9.11 / 0.8.16 |
| Static analysis | Detekt / Ktlint | 1.23.8 / 1.8.0 engine |
| Quality platform | SonarQube Gradle plugin | 7.5.0.8588 |
| CI runtime | Jenkins LTS + Podman | 2.541.3 / 5.8.9 |

**Why these choices.** Compose keeps the design system in Kotlin instead of XML, so tokens are typed and goldens are cheap. Hilt removes manual graph wiring from the composition root. Room is the offline store because the data is relational and paging is a query. Retrofit + kotlinx.serialization keeps DTO parsing compile-time safe. Kover is the coverage tool because it understands Kotlin and Compose-generated code, and Roborazzi renders Compose through Robolectric, so visual tests need no emulator.

## 🗂️ Project structure

```text
.
├── app/                      # entry point, Hilt root, MainActivity, navigation host
├── core/
│   ├── designsystem/         # tokens, fonts, cartoon primitives (+ goldens)
│   ├── ui/                   # screens, ViewModels, MVI contracts (+ goldens)
│   ├── navigation/           # routes and destinations
│   ├── domain/               # use cases, models, repository contracts, Result
│   └── data/                 # repository implementations and cache policy
├── infra/
│   ├── network/              # Retrofit service, DTOs, mappers
│   ├── database/             # Room database, DAOs, entities
│   └── cache/                # in-memory data source
├── config/detekt/            # detekt rules
├── docs/                     # standards, CI/CD, data layer, licences, screenshots
├── jenkins/                  # JCasC controller configuration
├── scripts/                  # builder image, Sonar bootstrap, APK portal
├── docker-compose.yml        # Jenkins + SonarQube + Postgres + registry + portal
├── Jenkinsfile               # five-stage declarative pipeline
└── Rakefile                  # one-command CI and dev workflows
```

## 🧪 Testing strategy

```mermaid
flowchart TB
    subgraph PYRAMID["Testing pyramid"]
        E2E["🔺 UI / Compose flows<br/>few, slow"]
        INT["🔸 Integration<br/>Room · repositories · converters"]
        UNIT["🔹 Unit<br/>use cases · mappers · ViewModels"]
        GOLD["🖼️ Goldens<br/>Roborazzi · every screen state"]
    end
    UNIT --> INT --> E2E
    INT --> GOLD
```

| Layer | Tooling | What it pins |
|---|---|---|
| Domain | JUnit + MockK | Use-case outcomes, `Result` mapping, no Android |
| Data | JUnit + MockK + fakes | Cache-first order, fallbacks, DTO → domain mapping |
| Infra | Room in-memory, MockWebServer | DAO queries, migrations, serialization |
| Presentation | JUnit + coroutine test | State transitions per event, effect emission |
| Visual | Roborazzi + Robolectric | Pixel-level regressions, light/dark, phone/tablet |

**Current numbers** (last analysed build):

| Metric | Value |
|---|---|
| Unit tests | **231** (0 failures, 0 skipped) |
| Line coverage (SonarQube) | **83.7 %** |
| Branch coverage | 56.6 % |
| Coverage gate | **80 %** lines, enforced by `koverVerify` |
| Roborazzi goldens | **23** PNGs |
| Lines of Kotlin | 5 078 (ncloc) |

```bash
# Everything the pipeline runs
./gradlew detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug \
  koverXmlReport koverHtmlReport koverLog koverVerify

# Visual regressions
./gradlew recordRoborazziDebug    # re-record after an intended UI change
./gradlew verifyRoborazziDebug    # what CI runs
```

Goldens live in `core/designsystem/src/test/screenshots/` and `core/ui/src/test/screenshots/`. A failing comparison is archived from `build/outputs/roborazzi/`.

## 📊 Quality gates

| Gate | Tool | Enforced by | Fails the build |
|---|---|---|---|
| Structural analysis | detekt (`config/detekt/detekt.yml`) | `./gradlew detekt` | ✅ |
| Formatting | ktlint (`.editorconfig`) | `./gradlew ktlintCheck` | ✅ |
| Line coverage | Kover 0.9.11 + JaCoCo 0.8.16 | `./gradlew koverVerify` (80 %) | ✅ |
| Visual regression | Roborazzi | `./gradlew verifyRoborazziDebug` | ✅ |
| Unit tests | JUnit + MockK | `testDebugUnitTest` | ✅ |
| Aggregated analysis | SonarQube | quality gate on the project | ✅ (reported in the pipeline) |

The coverage bound is declared **once**, in `build.gradle.kts`; the Rake tasks, the pipeline and the docs all reference that single number.

## 🔄 CI/CD

```mermaid
flowchart LR
    DEV["💻 git push"] --> GH["GitHub<br/>sergio11/simpsons_explorer_poc"]
    GH --> J["Jenkins controller<br/>:8080 · JCasC"]
    J --> AG["Builder agent<br/>AGP 9.5 · SDK 37"]
    AG --> SA["detekt + ktlint"]
    SA --> T["231 tests + 23 goldens"]
    T --> K["koverVerify ≥ 80 %"]
    K --> SQ["SonarQube<br/>:9000 · quality gate"]
    SQ --> APK["app-debug.apk"]
    APK --> PORTAL["QA portal<br/>:8085"]
    J -.-> REG["Registry :5000<br/>builder image"]
    REG -.-> AG
```

| Stage | What it does | Cold-cache time (build #1) |
|---|---|---|
| Infrastructure Warmup | Verifies the pinned builder image | 15 s |
| Preparation | Checks out, resolves the SDK, warms Gradle | 24 s |
| Verify & Test | detekt, ktlint, tests, Roborazzi, Kover reports | 29 min 22 s |
| SonarQube | `./gradlew sonar` + quality gate | 10 min 21 s |
| Build APK | `assembleDebug`, publishes to the QA portal | 8 min 50 s |

![Jenkins Stage View after a green build](docs/ci-cd/jenkins-pipeline.png)

The pipeline runs in a **single-branch job** with `disableConcurrentBuilds()`, because the controller, SonarQube, Postgres and the Gradle agent share one Podman VM (6 GiB). The whole stack is declared in [`docker-compose.yml`](docker-compose.yml):

| Service | Port | Role |
|---|---|---|
| `jenkins` | 8080 | Controller, JCasC bootstrap, pipeline |
| `sonarqube` | 9000 | Analysis and quality gate |
| `postgres` | — | SonarQube database |
| `artifact-registry` | 5000 | Local image registry for the builder |
| `apk-server` | 8085 | Nginx directory listing for QA downloads |

![SonarQube dashboard with a passing quality gate](docs/ci-cd/sonarqube-dashboard.png)

The analysis is submitted with a `GLOBAL_ANALYSIS_TOKEN`, which can upload analyses but cannot browse the UI — least privilege for CI. The Kover report is archived with `publishHTML`, so it survives the workspace cleanup:

![Kover coverage report published by the pipeline](docs/ci-cd/kover-coverage.png)

![QA download portal listing the published APK](docs/ci-cd/apk-portal.png)

See [docs/ci-cd.md](docs/ci-cd.md) for the bootstrap, the `JENKINS_HOME` rationale and the troubleshooting table.

## 🚀 Getting started

### 🐳 With Podman (no Android SDK on the host)

```bash
# 1. Build the pinned Android SDK 37 builder image
./scripts/build-android-builder.sh
#    -> localhost:5000/vgdiscovery-android-builder:android-sdk-37

# 2. Debug APK
podman run --rm -it \
  -v "$(pwd):/app:z" -v simpson-gradle-cache:/root/.gradle \
  -w /app -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew :app:assembleDebug

# 3. The exact quality gate the pipeline runs
podman run --rm -it \
  -v "$(pwd):/app:z" -v simpson-gradle-cache:/root/.gradle \
  -w /app -e ANDROID_HOME=/opt/android-sdk-linux \
  localhost:5000/vgdiscovery-android-builder:android-sdk-37 \
  sh ./gradlew detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug \
    koverXmlReport koverHtmlReport koverLog koverVerify
```

### 🧰 With Rake (one command)

```bash
cp .env.example .env
rake ci:deploy      # build, start and health-check Jenkins + SonarQube + registry + portal
rake dev:verify     # identical Gradle invocation and coverage gate as CI
```

| Task | Purpose |
|---|---|
| `rake ci:deploy` | Build, start and health-check the whole CI/CD stack |
| `rake ci:up` / `ci:down` | Start or stop the containers, keeping volumes |
| `rake ci:status` / `ci:logs` | Container status and aggregated logs |
| `rake ci:reset` | Recreate the stack and wipe its volumes |
| `rake dev:verify` | Full gate: detekt, ktlint, tests, goldens, coverage |
| `rake dev:test` | Tests plus the coverage gate, no static analysis |
| `rake dev:record` / `dev:screenshots` | Record or verify the Roborazzi goldens |
| `rake dev:build` | Assemble the debug APK |

### 🧑‍💻 With Android Studio

Clone the repository and open it with a Studio version that supports AGP 9.5 / API 37, then run `./gradlew assembleDebug`. The Podman path stays available for machines without an SDK.

## 📸 Screens

All images below are **the committed Roborazzi goldens**, so they are regenerated by the test suite and cannot drift from the code.

| Characters | Detail | Episodes |
|---|---|---|
| <img src="core/ui/src/test/screenshots/character_list_success.png" width="240"> | <img src="core/ui/src/test/screenshots/character_detail.png" width="240"> | <img src="core/ui/src/test/screenshots/episode_list.png" width="240"> |
| **Search** | **Favorites** | **Dark theme** |
| <img src="core/ui/src/test/screenshots/search_results.png" width="240"> | <img src="core/ui/src/test/screenshots/favorites.png" width="240"> | <img src="core/ui/src/test/screenshots/character_list_dark.png" width="240"> |
| **Empty state** | **Error state** | **Tablet** |
| <img src="core/ui/src/test/screenshots/character_list_empty.png" width="240"> | <img src="core/ui/src/test/screenshots/character_list_error.png" width="240"> | <img src="core/ui/src/test/screenshots/character_list_tablet.png" width="240"> |

## 🚧 Scope and non-goals

- **No production backend.** The app reads the public [The Simpsons API](https://thesimpsonsapi.com/); there is no server component in this repository.
- **No authentication, no user accounts.** Favorites are local.
- **No release pipeline.** The pipeline publishes a debug APK; signing, Play Store delivery and ProGuard/R8 release validation are out of scope.
- **No instrumentation tests on a device.** UI flows run through Robolectric + Compose test. `app/src/androidTest` contains a navigation smoke test, but the pipeline has no emulator, so it is not part of the gate.
- **One branch, one job.** The demo runs a single-branch pipeline to fit the 6 GiB VM; the multibranch job is removed while demoing.
- **Not benchmarked.** Startup time, frame timing and memory are not measured.

## 📚 Documentation

- [Technical standards](docs/standards.md) — module types, dependency rules, Gitflow, commit conventions.
- [CI/CD](docs/ci-cd.md) — bootstrap, pipeline stages, `JENKINS_HOME`, troubleshooting.
- [Data layer](docs/FASE3_DATA_LAYER.md) — cache-first design notes.
- [Software requirements](SRS.txt) — original SRS (Spanish).
- [Font licences](docs/licenses) — OFL for Bangers and Nunito.

## 📄 License

MIT — see [`LICENSE`](LICENSE).

```text
MIT License

Copyright (c) 2026 Sergio Sanchez

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

---

<div align="center">

**🍩 "Don't have a cow, man."** — built as a POC, documented as a product.

</div>
