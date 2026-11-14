# CI/CD - Simpsons Explorer

The project ships a self-contained, containerised CI/CD stack that mirrors the
local developer experience. There is no hosted CI: everything runs on the
Jenkins instance defined in `docker-compose.yml`.

```
Jenkins (8080) ──► Android builder image ──► Gradle quality gates ──► debug APK
      │                                            │
      ├── SonarQube (9000) ◄── kover/detekt XML ───┘
      ├── Registry (5000)  (builder images)
      └── QA Portal (8085) (published APKs)
```

## 1. Stack

| Service | Image | Purpose |
| --- | --- | --- |
| `jenkins` | built from `jenkins/Dockerfile` | Pipeline orchestration |
| `sonarqube` | `sonarqube:26.11.0.134175-community` | Static analysis dashboard |
| `postgres` | `postgres:17-alpine` | SonarQube persistence |
| `artifact-registry` | `registry:2` | Stores the Android builder image |
| `apk-server` | `nginx:alpine` | QA download portal for debug APKs |

Jenkins is configured through Configuration-as-Code (`jenkins/casc.yaml`):
admin user, matrix authorisation, GitHub credentials, the SonarQube server and
both the single-branch and multibranch pipeline jobs.

## 2. Bootstrap

```bash
cp .env.example .env          # fill in the secrets
rake ci:deploy                # build, start and health-check every service
```

`rake ci:deploy`:

1. verifies Docker/Podman is reachable,
2. creates `.env` from `.env.example` when missing,
3. starts the compose stack,
4. waits until Jenkins, SonarQube, the registry and the QA portal answer,
5. runs `rake dev:verify` (the same Gradle invocation CI uses),
6. prints the access URLs.

Generate the SonarQube analysis token once the server is up:

```bash
docker compose exec sonarqube /bin/sh /scripts/sonar-bootstrap.sh
# or, from the host:
SONAR_URL=http://localhost:9000 sh scripts/sonar-bootstrap.sh
```

Paste the printed token into `.env` as `SONAR_TOKEN` and restart Jenkins.

### `JENKINS_HOME` and Docker-out-of-Docker

The pipeline agent is a container started through the Podman socket. The
docker-workflow plugin bind-mounts the workspace by its **absolute path**, so
`JENKINS_HOME` must be the same path inside the controller and on the host.
Otherwise the agent gets an empty directory and every `sh` step sees no sources.

The Jenkins home therefore lives in the project (`.ci/jenkins_home`, git-ignored)
and `docker-compose.yml` mounts it at that **identical absolute path**. One
variable drives both sides:

| Variable | Meaning |
| --- | --- |
| `JENKINS_HOME_PATH` | Absolute path of `.ci/jenkins_home`, identical on the host and inside the controller |

`docker-compose.yml` cannot use a plain bind mount here: on Windows
podman-compose rewrites every bind source to `C:\...`, so `/mnt/c/...` would
become `/mnt/c/mnt/c/...`. It uses a bind-backed volume instead, whose
`driver_opts.device` is passed through untouched:

```yaml
volumes:
  jenkins_home:
    driver: local
    driver_opts:
      type: none
      o: bind
      device: ${JENKINS_HOME_PATH}
```

Set it to an absolute path **in the Podman machine's filesystem**:

```dotenv
# Podman for Windows (WSL2): the project lives under /mnt/c
JENKINS_HOME_PATH=/mnt/c/Users/you/test_simpson/.ci/jenkins_home
# Linux
JENKINS_HOME_PATH=/home/you/test_simpson/.ci/jenkins_home
```

Keep the Jenkins home on a native Linux filesystem when you can: on a Windows
`/mnt/c` share Gradle occasionally reports an unreadable output directory
(`Accessing unreadable inputs or outputs is not supported`) because drvfs
returns transient I/O errors under load. If that happens, move
`JENKINS_HOME_PATH` to a directory on the Podman VM disk, for example
`/var/lib/jenkins_home`, and mount it with the same path on both sides.

## 3. Pipeline

`Jenkinsfile` has two top-level stages:

### Infrastructure Warmup

Runs on the built-in node and ensures the builder image exists. If
`localhost:5000/vgdiscovery-android-builder:android-sdk-37` is missing it calls
`scripts/build-android-builder.sh`, which:

- starts from the pinned
  `mobiledevops/android-sdk-image:36.1.0@sha256:679b9b29…` base,
- accepts the SDK licences,
- installs `platforms;android-37.0` and `build-tools;37.0.0`,
- stamps a content hash label so an unchanged Dockerfile can be skipped.

### Android CI

Runs inside the builder image with the shared `gradle-cache` volume:

| Sub-stage | Command | Gate |
| --- | --- | --- |
| Preparation | `checkout`, `chmod +x gradlew`, write `local.properties` | - |
| Verify & Test | `detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug koverXmlReport koverHtmlReport koverLog` | any failure fails the build |
| Coverage gate | `koverVerify` | 80 % line coverage |
| SonarQube | `sonar` | quality gate on the server |
| Build APK | `:app:assembleDebug` | debug APK archived and published |

The coverage bound lives in exactly one place: `kover { reports { total { verify
{ rule("Minimum Line Coverage") } } } }` in the root `build.gradle.kts`. The
Jenkins table that prints per-module coverage is informational only.

Published APKs are copied to the `qa_downloads` volume as
`simpsons-explorer-build-<n>-<branch>.apk` and served by nginx on port 8085.

## 4. Local parity

Every CI command is available locally through the `Rakefile`:

```bash
rake dev:verify              # detekt + ktlint + tests + screenshots + koverVerify
rake dev:test                # tests + coverage gate only
rake dev:record_screenshots  # regenerate Roborazzi goldens
rake dev:verify_screenshots  # compare against committed goldens
rake dev:assemble            # debug APK
rake ci:logs                 # tail the compose logs
rake ci:status               # compose ps
rake ci:undeploy             # stop and delete the volumes
```

`rake dev:verify` uses the exact same task list as the Jenkins *Verify & Test*
stage, so a green local run means a green pipeline (modulo the SonarQube server).

Without Ruby, the same commands work directly:

```bash
./gradlew detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug \
  koverXmlReport koverHtmlReport koverLog koverVerify
```

## 5. Quality configuration

| Tool | Version | Configuration |
| --- | --- | --- |
| Detekt | 1.23.8 | `config/detekt/detekt.yml` |
| Ktlint | 14.2.0 (engine 1.8.0) | `.editorconfig` |
| Kover | 0.9.11 (JaCoCo 0.8.16) | root `build.gradle.kts` |
| SonarQube Gradle | 7.5.0.8588 | root `build.gradle.kts` (`sonar {}`) |

Detekt and ktlint are applied from the root `subprojects {}` block, so a single
`./gradlew detekt` / `./gradlew ktlintCheck` covers every module.

Sonar consumes:

- `build/reports/kover/report.xml` (aggregated coverage),
- `<module>/build/reports/detekt/detekt.xml` (per-module findings).

## 6. Screenshot tests

Roborazzi renders the Compose UI through Robolectric with native graphics and
compares it against the PNGs committed under
`core/designsystem/src/test/screenshots/` and `core/ui/src/test/screenshots/`.

- Light and dark themes.
- Phone (`w360dp-h640dp-xhdpi`) and tablet (`w900dp-h1100dp-xhdpi`) qualifiers.
- Empty, loading, error and content states for every screen.

Goldens are recorded with `./gradlew recordRoborazziDebug` and verified in CI
with `verifyRoborazziDebug`. Failed comparisons are archived from
`build/outputs/roborazzi/`.

## 7. Screenshots of the running stack

These captures come from a real run on the local stack (Podman, single-branch
`simpsons-explorer-build` job, commit `ce8212f`). Build #1 is green: the five
stages pass, the 80 % Kover bound holds, the SonarQube quality gate reports
*Passed* and the debug APK lands in the QA portal.

![Jenkins Stage View after a green build](ci-cd/jenkins-pipeline.png)

The Stage View summarises the pipeline: `Infrastructure Warmup` (builder image
check), `Android CI` with the nested `Preparation`, `Verify & Test`,
`SonarQube` and `Build APK` stages, plus the declarative post actions. The
SonarQube quality gate badge and the archived `app-debug.apk` sit above it.

![Kover coverage report published by the pipeline](ci-cd/kover-coverage.png)

`publishHTML` copies the Kover report into the build, so it survives the
`cleanWs` in the post section. The report breaks coverage down per package and
per module, and `koverVerify` enforces the same 80 % line bound that the local
build uses.

![SonarQube dashboard with a passing quality gate](ci-cd/sonarqube-dashboard.png)

The analysis is submitted by the `SonarQube` stage with a
`GLOBAL_ANALYSIS_TOKEN` (it can upload analyses but cannot browse the UI, which
is the least-privilege choice for CI). The dashboard shows the aggregate
coverage, the issues by severity and the duplicated-lines ratio.

![QA download portal listing the published APK](ci-cd/apk-portal.png)

`Build APK` copies the debug artefact into the shared `qa_downloads` volume,
which the `apk-server` container serves as a plain directory listing on
`http://localhost:8085`.

## 8. Troubleshooting

| Symptom | Fix |
| --- | --- |
| `Invalid username or token` at checkout | The repository is **private**: `GITHUB_TOKEN` must hold a token with `repo` scope. JCasC renders it only at controller start, so recreate the container after changing it. |
| `make cli opts(): making volume mountpoint ... /var/jenkins_home: permission denied`, or the agent workspace is empty | `JENKINS_HOME` differs between host and controller. Set `JENKINS_HOME_PATH` to the absolute path of `.ci/jenkins_home` (see §2). |
| Jenkins cannot start the builder image | Confirm the registry is up (`curl localhost:5000/v2/`) and `PUSH_BUILDER_IMAGE=1 ./scripts/build-android-builder.sh` ran. |
| `koverVerify` fails | Read `build/reports/kover/html/index.html`; add tests rather than lowering the bound. |
| `verifyRoborazziDebug` fails | Inspect `build/outputs/roborazzi/*_compare.png`; re-record only when the UI change is intended. |
| SonarQube reports "Not authorized" | Regenerate the token with `scripts/sonar-bootstrap.sh` and update `.env`. |
| SonarQube container restarts | `SONAR_ES_BOOTSTRAP_CHECKS_DISABLE=true` is already set; check the Postgres volume. |
| Everything becomes unresponsive mid-build | The controller, SonarQube, Postgres and the Gradle agent share one Podman VM. On a small host (8 GB) run one build at a time, keep `disableConcurrentBuilds()` enabled and stop the multibranch job while demoing the single-branch pipeline. |
| `Cannot access output property ... Accessing unreadable inputs or outputs is not supported` / `Could not read directory path` | The workspace sits on a Windows `/mnt/c` share (drvfs). Move `JENKINS_HOME_PATH` to a directory on the Podman VM disk (see §2) or re-run; the error is a transient drvfs I/O failure. |
