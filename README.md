<div align="center">

# 🍩 Simpsons Explorer — Offline-First Android POC with a Comic Design System

[![Kotlin 2.3](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-BOM_2026.09-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Android](https://img.shields.io/badge/Android-compileSdk_37_%7C_minSdk_29-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/)
[![AGP 9.5](https://img.shields.io/badge/AGP-9.5.1-02303A?style=for-the-badge&logo=gradle&logoColor=white)](https://developer.android.com/build)
[![Hilt 2.60](https://img.shields.io/badge/Hilt-2.60.1-FF6F00?style=for-the-badge)](https://dagger.dev/hilt/)
[![Room 2.8](https://img.shields.io/badge/Room-2.8.5-003B57?style=for-the-badge&logo=sqlite&logoColor=white)](https://developer.android.com/training/data-storage/room)
[![Kover 80%](https://img.shields.io/badge/Kover_line_coverage-%E2%89%A5_80%25-FFD90F?style=for-the-badge&logoColor=black)](https://github.com/Kotlin/kotlinx-kover)
[![Detekt + Ktlint](https://img.shields.io/badge/Detekt_%2B_Ktlint-static_analysis-1B1B1B?style=for-the-badge&logo=kotlin&logoColor=white)](https://detekt.dev/)
[![Roborazzi](https://img.shields.io/badge/Roborazzi-23_goldens-7B1FA2?style=for-the-badge)](https://github.com/takahirom/roborazzi)
[![Jenkins](https://img.shields.io/badge/Jenkins-pipeline-D24939?style=for-the-badge&logo=jenkins&logoColor=white)](https://www.jenkins.io/)
[![SonarQube](https://img.shields.io/badge/SonarQube-quality_gate-4E9BCD?style=for-the-badge&logo=sonarqube&logoColor=white)](https://www.sonarsource.com/products/sonarqube/)
[![MobSF](https://img.shields.io/badge/MobSF-APK_security_gate-FF6C37?style=for-the-badge)](https://mobsf.github.io/)
[![Podman](https://img.shields.io/badge/Podman-no_local_SDK-892CA0?style=for-the-badge&logo=podman&logoColor=white)](https://podman.io/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](#-license)

### Clean Architecture + MVI, a two-level offline cache, screenshot goldens for every screen state, and a Jenkins + SonarQube pipeline that builds the APK without an Android SDK on the host

Simpsons Explorer is a local Proof of Concept for a **production-shaped Android app**: the UI is a custom comic design system, the domain is pure Kotlin, the data layer is cache-first, and the whole quality gate — static analysis, tests, coverage and visual regression — runs in containers.

> **In one paragraph:** Compose screens emit MVI intents to ViewModels that only depend on use cases. Use cases speak a `Result`-based domain and know nothing about Android. Repositories answer from an in-memory cache, then Room, then the public Simpsons API, so a cold start with no network still renders the last known Springfield. Kover enforces 80 % line coverage, Roborazzi compares 23 goldens (light/dark, phone/tablet, empty/loading/error/content), detekt and ktlint gate the code style, SonarQube aggregates the analysis, Jenkins builds the debug and release APKs inside an SDK 37 image, MobSF scans the release artefact for security regressions, and the QA portal serves the result.

---

[⚠️ Disclaimer](#-disclaimer) · [🎯 Project goal](#-project-goal) · [✨ Key highlights](#-key-highlights) · [🏗️ Architecture](#-architecture) · [🎨 Design system](#-design-system) · [🧰 Tech stack](#-tech-stack) · [🧪 Testing](#-testing-strategy) · [📊 Quality gates](#-quality-gates) · [🔄 CI/CD](#-cicd) · [🚀 Getting started](#-getting-started) · [📸 Screens](#-screens) · [📄 License](#-license)

</div>

---

## ⚠️ Disclaimer

This repository is an engineering experiment meant to be read and run locally. It is a POC, not a published product: there is no Play Store release, no analytics, no crash reporting, no remote feature flags and no production signing. The Jenkins/SonarQube stack is a demo environment pinned to a single Podman VM, not a hardened CI platform.

> **Unofficial fan project — portfolio only.** This app is not affiliated with, endorsed by, or connected to Disney, 20th Century Fox, or the creators of *The Simpsons*. No official logos, images, or assets from the franchise are used; all artwork is original code-drawn primitives. The name and theme are used solely as a demo context for an Android portfolio POC. Do not redistribute as official merchandise or publish to app stores under this branding.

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
- 🔐 **APK security gate** — MobSF scans the built artefact and fails on new high-severity findings.
- 🧹 **Detekt + Ktlint** with a single root configuration for every module.
- 🎨 **Springfield Cartoon Pop** — a design system with ink borders, offset shadows, Bangers + Nunito and a yellow-led palette.
- 🏗️ **Zero local SDK** — Gradle runs in a pinned Android SDK 37 builder image under Podman.
- 🔄 **Six-stage Jenkins pipeline** — warmup, prepare, verify & test, SonarQube, APK, MobSF; the artefact lands in a QA portal.

## 🏗️ Architecture

Clean Architecture with four concentric layers. Each layer has a Gradle module, so the compiler enforces the dependency rule: nothing points inwards except through an interface.

```mermaid
flowchart TD
    UI[Presentation: Compose + MVI] --> UC[Domain: use cases]
    UC --> IM[Data: repositories]
    IM --> MEM[Infra: memory cache]
    IM --> ROOM[Infra: Room]
    IM --> API[Infra: Simpsons API]
```

### 🧩 Module graph

```mermaid
flowchart LR
    app[":app"] --> ui[":core:ui"]
    app --> data[":core:data"]
    ui --> ds[":core:designsystem"]
    ui --> nav[":core:navigation"]
    ui --> domain[":core:domain"]
    data --> domain
    data --> infra[":infra:*"]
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
    participant UI as Compose
    participant VM as ViewModel
    participant R as Repository
    participant S as Sources
    UI->>VM: UiEvent
    VM->>R: use case
    R->>S: memory, Room, API
    S-->>R: page
    R-->>VM: Result
    VM-->>UI: UiState
```

The repository is the only component that knows the order of the sources. A screen never decides whether it is online; it renders a state.

### 🧠 MVI, in one loop

```mermaid
flowchart LR
    E[UiEvent] --> VM[ViewModel]
    VM --> S[UiState]
    S --> U[Compose UI]
    U --> E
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

**Data sources.** `RemoteDataSource` (Retrofit), `LocalDataSource` (Room, reactive `Flow`s) and `MemoryDataSource` (LRU) are contracts owned by `:core:data`; Hilt binds the implementations, so a repository never names a concrete source. Lists emit memory first, then Room, then refresh from the API; details walk memory → Room → API and write the result back down the chain.

**Error mapping.** Transport, database and parsing failures collapse into one domain vocabulary: `IOException → NetworkUnavailable`, `401 → Unauthorized`, `404 → NotFound`, `5xx → ServerError`, anything else → `Unknown`. Screens never see a `Throwable`.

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
| Platform | compileSdk / targetSdk / minSdk | 37.0 / 36 / 29 |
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
├── config/mobsf/             # allowlist for the APK security gate
├── docs/                     # CI/CD screenshots and font licences
├── jenkins/                  # JCasC controller configuration
├── scripts/                  # builder image, Sonar bootstrap, APK portal, MobSF scan
├── docker-compose.yml        # Jenkins + SonarQube + MobSF + Postgres + registry + portal
├── Jenkinsfile               # six-stage declarative pipeline
└── Rakefile                  # one-command CI and dev workflows
```

## 🧪 Testing strategy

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
| Line coverage (Kover) | **90.4 %** |
| Line coverage (SonarQube) | 77.2 % |
| Branch coverage | 56.6 % |
| Coverage gate | **80 %** lines, enforced by `koverVerify` |
| Roborazzi goldens | **23** PNGs |
| Lines of Kotlin | 5 079 (ncloc) |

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
| Dependency verification | Gradle + `gradle/verification-metadata.xml` | every resolution | ✅ |
| Aggregated analysis | SonarQube | quality gate on the project | ✅ |
| APK security | MobSF + `scripts/mobsf-report.py` | `Security Scan (MobSF)` stage | ✅ |

The coverage bound is declared **once**, in `build.gradle.kts`; the Rake tasks, the pipeline and the code all reference that single number.

### 🧪 SonarQube: from four findings to zero

The first analysis flagged four vulnerabilities. All of them were fixed in code, not silenced:

| Rule | Finding | Fix |
|---|---|---|
| `kotlin:S6474` | Dependencies are not verified | `gradle/verification-metadata.xml` pins the SHA-256 of every artefact |
| `kotlin:S7204` | Release build is not obfuscated | `isMinifyEnabled` + `isShrinkResources` + `app/proguard-rules.pro` |
| `xml:S6358` | Application data can be backed up | `android:allowBackup="false"` |
| `xml:S5332` | Clear-text traffic is implicitly allowed | `android:usesCleartextTraffic="false"` (there is no `http://` URL in the code) |

The latest analysis reports **0 open issues**, `Security A`, `Reliability A`, `Maintainability A` and a passing quality gate.

### 🧭 Conventions

| Area | Rule |
|---|---|
| Kotlin | Official style guide, trailing commas, 120-column limit; ktlint owns formatting (`.editorconfig`) |
| Compose | `PascalCase` for `Unit` composables, `Modifier` as first optional parameter, state hoisted (`*Screen` owns the ViewModel, `*ScreenContent` is stateless) |
| Design values | Never hard-coded: `SimpsonsColors`, `Spacing`, `Radius`, `Motion` and `MaterialTheme.typography` only |
| detekt | `config/detekt/detekt.yml` is the single source of truth (`buildUponDefaultConfig = false`); cyclomatic 18, cognitive 15, long method 60 |
| Dependencies | `gradle/verification-metadata.xml` pins the SHA-256 of every artefact; refresh it with `./gradlew --write-verification-metadata sha256 <tasks>` |
| Declarative files | `MagicNumber`, `LongMethod` and `LongParameterList` are excluded for `components/`, `theme/`, `*Screen.kt` and tests |
| Tests | Live in `src/test/java` next to the code; ViewModels use `MainDispatcherRule` + MockK; goldens are regenerated only for intended UI changes |
| Branches | `main` releasable, `develop` integrates, `feature/<short>` and `fix/<short>` for work in progress |
| Commits | Imperative, English, compact (`Add cartoon design system tokens`); no `Co-authored-by` trailers |

## 🔄 CI/CD

```mermaid
flowchart LR
    P[push] --> V[Verify and Test]
    V --> K[Kover 80%]
    K --> S[SonarQube]
    S --> A[Build APK]
    A --> M[MobSF scan]
    M --> Q[QA portal]
```

| Stage | What it does | Last green build |
|---|---|---|
| Infrastructure Warmup | Verifies the pinned builder image | 10 s |
| Android CI | Provisions the Gradle agent container (SDK 37 image) | 10 s |
| Preparation | Checks out, writes `local.properties`, captures the commit metadata | 33 s |
| Verify & Test | detekt, ktlint, tests, Roborazzi, Kover reports | 23 min 35 s |
| SonarQube | `./gradlew sonar` + quality gate | 10 min 8 s |
| Build APK | `assembleDebug` + `assembleRelease`, publishes the debug APK to the QA portal | 8 min 35 s |
| Security Scan (MobSF) | Static analysis of the release APK; fails on new high findings | 27 s (cached; ~2 min 30 s for a new APK) |

### 🔐 APK security scan (MobSF)

The last stage uploads the **release** APK to [MobSF](https://mobsf.github.io/) and runs its static analysis. The release artefact is the one that would ship, it is small enough for a bounded scan (the 68 MB multi-dex debug APK makes jadx thrash on a 6 GiB VM), and it carries no debug flags, so the verdict is meaningful. `scripts/mobsf-report.py` flattens the app-security, manifest and code checks into one severity table:

| Level | Fails the build |
|---|---|
| Critical / High | Yes, unless the title matches `config/mobsf/allowlist.txt` |
| Medium (warnings, hotspots) | No, reported only |
| Low / Info | No, reported only |

The allowlist has exactly one entry for this artefact: `Missing Code Signing certificate`. The POC ships no production signing key (see the disclaimer), so the APK is unsigned by design; a signed build removes the entry and nothing else is accepted. The two debug titles stay in the list so the script can also be run by hand against a debug APK. Everything else the scan reports is library-level and medium or below: `ProfileInstallReceiver` exported with a `DUMP` permission, hardcoded-looking hashes inside bundled libraries, and logging calls in Compose internals. The scan is bounded (`MOBSF_JADX_TIMEOUT`/`MOBSF_SAST_TIMEOUT`, 10 min each). The JSON, the PDF and the generated HTML are archived as artefacts and the HTML is published as **MobSF Security Report** next to the Kover report.

![Jenkins Stage View after a green build](docs/screenshots/jenkins-pipeline.png)

The pipeline runs in a **single-branch job** with `disableConcurrentBuilds()`, because the controller, SonarQube, Postgres and the Gradle agent share one Podman VM (6 GiB). The stack is declared in [`docker-compose.yml`](docker-compose.yml):

| Service | Image | Port | Role |
|---|---|---|---|
| `jenkins` | `jenkins/Dockerfile` | 8080 | Controller, JCasC bootstrap, pipeline |
| `sonarqube` | `sonarqube:26.11-community` | 9000 | Analysis and quality gate |
| `postgres` | `postgres:17-alpine` | — | SonarQube database |
| `artifact-registry` | `registry:2` | 5000 | Local registry for the builder image |
| `apk-server` | `nginx:alpine` | 8085 | QA download portal |
| `mobsf` | `opensecurity/mobile-security-framework-mobsf` | 8000 | Static security analysis of the APK |

Jenkins is configured through Configuration-as-Code (`jenkins/casc.yaml`): admin user, matrix authorisation, GitHub credentials, the SonarQube server and the pipeline job.

### 🧾 Bootstrap

```bash
cp .env.example .env
rake ci:deploy
```

`rake ci:deploy` checks that Podman is reachable, creates `.env` when missing, starts the stack, waits until every service answers, runs the same Gradle gate as CI and prints the access URLs. Generate the analysis token once the server is up:

```bash
docker compose exec sonarqube /bin/sh /scripts/sonar-bootstrap.sh
```

Paste the printed value into `.env` as `SONAR_TOKEN` and restart Jenkins.

### 🗂️ `JENKINS_HOME` and the agent workspace

The pipeline agent is a container started through the Podman socket, and the docker-workflow plugin bind-mounts the workspace by its **absolute path**. `JENKINS_HOME` must therefore be the same path on the host and inside the controller, or the agent sees an empty workspace and every `sh` step fails.

The Jenkins home lives in the project (`.ci/jenkins_home`, git-ignored) and a single variable drives both sides:

| Variable | Meaning |
|---|---|
| `JENKINS_HOME_PATH` | Absolute path of `.ci/jenkins_home`, identical on host and controller |

On Windows, podman-compose rewrites plain bind sources (`/mnt/c/...` becomes `/mnt/c/mnt/c/...`), so `docker-compose.yml` uses a bind-backed volume whose `driver_opts.device` is passed through untouched. Prefer a native Linux filesystem: on a `/mnt/c` share Gradle occasionally reports an unreadable output directory, because drvfs returns transient I/O errors under load.

### 🩺 Troubleshooting

| Symptom | Fix |
|---|---|
| `Invalid username or token` at checkout | The repository is private: `GITHUB_TOKEN` needs `repo` scope. JCasC renders it only at controller start, so recreate the container after changing it. |
| Agent workspace is empty, or `permission denied` on `/var/jenkins_home` | `JENKINS_HOME` differs between host and controller. Point `JENKINS_HOME_PATH` at the absolute path of `.ci/jenkins_home`. |
| Jenkins cannot start the builder image | Check the registry (`curl localhost:5000/v2/`) and run `PUSH_BUILDER_IMAGE=1 ./scripts/build-android-builder.sh`. |
| `koverVerify` fails | Read `build/reports/kover/html/index.html`; add tests instead of lowering the bound. |
| `verifyRoborazziDebug` fails | Inspect `build/outputs/roborazzi/*_compare.png`; re-record only when the UI change is intended. |
| SonarQube reports "Not authorized" | Regenerate the token with `scripts/sonar-bootstrap.sh` and update `.env`. |
| MobSF stage: `MOBSF_API_KEY is required` | JCasC renders the credential at controller start: set `MOBSF_API_KEY` in `.env` and recreate the Jenkins container. |
| MobSF stage times out on upload | MobSF is still running its first-start migrations; the script waits up to five minutes. Check `podman logs simpsons-mobsf`. |
| The whole VM dies during the MobSF stage | jadx sizes its heap from the RAM it can see (~4 GB of the 6 GiB VM). `JAVA_OPTS=-Xmx1200m` in the `mobsf` service keeps it inside its share; `wsl --shutdown` then `podman machine start` recovers the machine. |
| Everything unresponsive mid-build | Controller, SonarQube, MobSF, Postgres and the agent share one VM: run one build at a time and keep `disableConcurrentBuilds()`. |
| `Accessing unreadable inputs or outputs is not supported` | Workspace on a Windows `/mnt/c` share (drvfs). Move `JENKINS_HOME_PATH` to the VM disk or re-run; it is a transient I/O failure. |

### 📸 Evidence

![SonarQube dashboard with a passing quality gate](docs/screenshots/sonarqube-dashboard.png)

The analysis is submitted with a `GLOBAL_ANALYSIS_TOKEN`: it can upload analyses but cannot browse the UI, which is the least-privilege choice for CI. The Kover report is archived with `publishHTML`, so it survives the workspace cleanup:

![Kover coverage report published by the pipeline](docs/screenshots/kover-coverage.png)

The MobSF stage publishes its own report next to the Kover one, with the verdict, the severity counts and every finding the static analysis produced:

![MobSF security report published by the pipeline](docs/screenshots/mobsf-report.png)

![QA download portal listing the published APK](docs/screenshots/apk-portal.png)

`Build APK` copies the debug artefact into the shared `qa_downloads` volume, which `apk-server` serves as a plain directory listing on `http://localhost:8085`.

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

Real device captures showcasing the Springfield Cartoon Pop design system, splash screen, and smooth edge-to-edge layout:

| Splash Screen | Home / Characters | Character Detail |
|---|---|---|
| <img src="docs/screenshots/splash_screen.png" width="240"> | <img src="docs/screenshots/home_list_screen.png" width="240"> | <img src="docs/screenshots/character_detail_screen.png" width="240"> |
| **Episodes** | **Episode Detail** | **Favorites** |
| <img src="docs/screenshots/episode_list_screen.png" width="240"> | <img src="docs/screenshots/episode_detail_screen.png" width="240"> | <img src="docs/screenshots/favorite_list_screen.png" width="240"> |
| **Search Results** | **Search Empty** | |
| <img src="docs/screenshots/search_results_list_screen.png" width="240"> | <img src="docs/screenshots/search_empty_screen_.png" width="240"> | |

## 🚧 Scope and non-goals

- **No production backend.** The app reads the public [The Simpsons API](https://thesimpsonsapi.com/); there is no server component in this repository.
- **No authentication, no user accounts.** Favorites are local.
- **No signed release.** The pipeline assembles a minified release APK and scans it with MobSF, but there is no signing key, no Play Store delivery and no store-track automation.
- **No instrumentation tests on a device.** UI flows run through Robolectric + Compose test. `app/src/androidTest` contains a navigation smoke test, but the pipeline has no emulator, so it is not part of the gate.
- **One branch, one job.** The demo runs the single-branch pipeline to fit the 6 GiB VM; the multibranch job is declared in JCasC but not built during the demo.
- **Not benchmarked.** Startup time, frame timing and memory are not measured.

## 📚 Assets

Everything a reader needs lives in this README. The repository keeps only assets under `docs/`: the CI/CD captures and real-device app screenshots in `docs/screenshots/`, and the bundled font licences (OFL) in `docs/licenses/`. The application Roborazzi goldens stay next to their tests.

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
