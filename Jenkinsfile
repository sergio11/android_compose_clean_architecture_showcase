pipeline {
    agent none

    environment {
        SONAR_HOST_URL = 'http://sonarqube:9000'
        MOBSF_URL = 'http://mobsf:8000'
        MOBSF_FAIL_ON = 'high'
        ANDROID_HOME = '/opt/android-sdk-linux'
        GRADLE_OPTS = "-Xmx1536m -Dorg.gradle.jvmargs='-Xmx1536m' -Dorg.gradle.daemon=false -Dorg.gradle.parallel=false -Dorg.gradle.workers.max=2 -Dorg.gradle.configuration-cache=false"

        BUILDER_IMAGE = 'localhost:5000/vgdiscovery-android-builder:android-sdk-37'
        BUILDER_BASE_IMAGE = 'mobiledevops/android-sdk-image:36.1.0@sha256:679b9b29374719ec1160515911d674292d5b00bbb47408eb623a5cbbde57ceb2'

        RELEASE_BRANCHES = 'main,develop'

        MIN_LINE_COVERAGE_PERCENT = '80'
    }

    options {
        buildDiscarder(logRotator(numToKeepStr: '10', artifactNumToKeepStr: '5'))
        // Shared gradle-cache volume: never run two builds at once.
        disableConcurrentBuilds()
        timeout(time: 3, unit: 'HOURS')
        timestamps()
        ansiColor('xterm')
        skipDefaultCheckout()
    }

    stages {
        stage('Infrastructure Warmup') {
            agent { node { label 'built-in' } }
            steps {
                script {
                    def present = sh(
                        script: "docker image inspect ${env.BUILDER_IMAGE} >/dev/null 2>&1 && echo yes || echo no",
                        returnStdout: true,
                    ).trim()
                    if (present == 'yes') {
                        echo "Builder image ${env.BUILDER_IMAGE} already present - skipping bake."
                    } else {
                        echo "Builder image ${env.BUILDER_IMAGE} missing - building it from ${env.BUILDER_BASE_IMAGE}..."
                        sh 'bash ./scripts/build-android-builder.sh'
                    }
                }
            }
        }

        stage('Android CI') {
            agent {
                docker {
                    image "${env.BUILDER_IMAGE}"
                    args '-v gradle-cache:/root/.gradle -v qa_downloads:/var/jenkins_home/qa_downloads --network ci-network'
                }
            }
            stages {
                stage('Preparation') {
                    steps {
                        script {
                            echo 'Preparation...'
                            checkout scm
                            sh 'chmod +x gradlew'

                            def releaseBranches = (env.RELEASE_BRANCHES ?: '')
                                .split(',').collect { it.trim() }.findAll { it }
                            def branchName = env.BRANCH_NAME ?: ''
                            env.IS_RELEASE_BRANCH = releaseBranches.contains(branchName) ? 'true' : 'false'
                            echo "Branch '${branchName}' -> release build: ${env.IS_RELEASE_BRANCH}"

                            writeFile file: 'local.properties', text: "sdk.dir=${env.ANDROID_HOME ?: '/opt/android-sdk-linux'}\n"

                            env.GIT_COMMIT_SHORT = sh(script: 'git rev-parse --short HEAD', returnStdout: true).trim()
                            env.GIT_AUTHOR = sh(script: 'git log -1 --pretty=%an', returnStdout: true).trim()
                            env.BUILD_TIMESTAMP = sh(script: "date '+%Y%m%d-%H%M%S'", returnStdout: true).trim()
                        }
                    }
                }

                stage('Verify & Test') {
                    steps {
                        echo 'Verifying project (Detekt + KtLint + Screenshots + Coverage)...'
                        sh "./gradlew detekt ktlintCheck testDebugUnitTest verifyRoborazziDebug koverXmlReport koverHtmlReport koverLog --no-daemon"

                        echo "Enforcing coverage gate (./gradlew koverVerify, ${env.MIN_LINE_COVERAGE_PERCENT}% line coverage bound declared in build.gradle.kts)..."
                        sh './gradlew koverVerify --no-daemon'

                        script {
                            def reportPaths = sh(
                                script: "find . -type f -path '*/build/reports/kover/report.xml' | sort || true",
                                returnStdout: true,
                            ).trim().split('\n').collect { it.trim() }.findAll { it }

                            echo '--- Per-Module Line Coverage (informational only) ---'
                            echo String.format(' %-45s  %-10s ', 'Module', 'Coverage')
                            echo ''

                            def threshold = env.MIN_LINE_COVERAGE_PERCENT.toDouble()
                            // The root report duplicates every module, so the aggregate
                            // is the sum of the per-module counters.
                            def aggregateCovered = 0
                            def aggregateMissed = 0
                            reportPaths.each { path ->
                                def moduleName = path
                                    .replace('./', '')
                                    .replace('/build/reports/kover/report.xml', '')
                                    .replace('build/reports/kover/report.xml', '')
                                if (moduleName.isEmpty() || moduleName == '/') {
                                    moduleName = 'root'
                                }

                                def counter = sh(
                                    script: "grep 'type=\"LINE\"' \"${path}\" | tail -n 1 || true",
                                    returnStdout: true,
                                ).trim()

                                def covered = 0
                                def missed = 0
                                if (counter) {
                                    def c = counter =~ /covered="(\d+)"/
                                    if (c.find()) { covered = c.group(1).toInteger() }
                                    def m = counter =~ /missed="(\d+)"/
                                    if (m.find()) { missed = m.group(1).toInteger() }
                                }

                                def total = covered + missed
                                def pct = total > 0 ? (covered * 100.0d / total) : null
                                def pctText = (pct == null) ? 'n/a' : String.format('%.1f%%', pct)
                                def meetsBound = (pct != null) && (pct >= threshold)

                                echo String.format(' %-45s  %-10s  %s', moduleName, pctText, meetsBound ? 'OK' : 'LOW')

                                if (moduleName != 'root') {
                                    aggregateCovered += covered
                                    aggregateMissed += missed
                                }
                            }

                            def aggregateTotal = aggregateCovered + aggregateMissed
                            if (aggregateTotal > 0) {
                                def aggregatePct = String.format('%.1f', aggregateCovered * 100.0d / aggregateTotal)
                                currentBuild.description = "${aggregatePct}%"
                                echo ''
                                echo "Aggregate line coverage: ${aggregatePct}% (gate: ${env.MIN_LINE_COVERAGE_PERCENT}%)"
                            }

                            echo ''
                            echo " The table above is INFORMATIONAL. The enforced gate is koverVerify; its ${env.MIN_LINE_COVERAGE_PERCENT}% line-coverage bound is declared once, in build.gradle.kts."
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: '**/build/test-results/**/*.xml'

                            publishHTML(target: [
                                allowMissing: false,
                                alwaysLinkToLastBuild: true,
                                keepAll: true,
                                reportDir: 'build/reports/kover/html',
                                reportFiles: 'index.html',
                                reportName: 'Kover Coverage Report',
                                reportTitles: 'Kover Coverage Report'
                            ])
                        }
                        failure {
                            echo 'Capturing visual regression failures...'
                            archiveArtifacts artifacts: '**/build/outputs/roborazzi/**', allowEmptyArchive: true
                        }
                    }
                }

                stage('SonarQube') {
                    steps {
                        withSonarQubeEnv('SonarQube') {
                            withCredentials([string(credentialsId: 'sonarqube-token', variable: 'SONAR_TOKEN')]) {
                                sh './gradlew sonar --no-daemon'
                            }
                        }
                    }
                }

                stage('Build APK') {
                    steps {
                        sh './gradlew :app:assembleDebug :app:assembleRelease --no-daemon'
                    }
                    post {
                        success {
                            archiveArtifacts artifacts: 'app/build/outputs/apk/**/*.apk', fingerprint: true
                            script {
                                def apk = sh(
                                    script: "find app/build/outputs/apk/debug -type f -name '*.apk' | head -n 1 || true",
                                    returnStdout: true,
                                ).trim()
                                if (!apk) {
                                    error('assembleDebug succeeded but no debug APK was found under app/build/outputs/apk/debug/.')
                                }

                                def rawBranch = env.BRANCH_NAME ?: (env.CHANGE_ID ? "pr-${env.CHANGE_ID}" : 'unknown')
                                def safeBranch = rawBranch.replaceAll(/[^A-Za-z0-9._-]/, '-').replaceAll(/^-+|-+$/, '')
                                if (!safeBranch) {
                                    safeBranch = 'branch'
                                }
                                def publishedName = "simpsons-explorer-build-${env.BUILD_NUMBER}-${safeBranch}.apk"
                                def publishedPath = "/var/jenkins_home/qa_downloads/${publishedName}"

                                echo 'Publishing debug APK to QA Download Portal...'
                                sh 'mkdir -p /var/jenkins_home/qa_downloads'
                                sh "cp '${apk}' '${publishedPath}'"
                                def sha256 = sh(
                                    script: "sha256sum '${publishedPath}' | cut -d' ' -f1",
                                    returnStdout: true,
                                ).trim()
                                echo "Published: ${publishedName} (sha256: ${sha256})"
                            }
                        }
                    }
                }

                stage('Security Scan (MobSF)') {
                    steps {
                        script {
                            // The gate scans the release artefact: it is the one that
                            // would ship, and it is small enough for a bounded scan.
                            def apk = sh(
                                script: "find app/build/outputs/apk/release -type f -name '*.apk' | head -n 1 || true",
                                returnStdout: true,
                            ).trim()
                            if (!apk) {
                                error('No release APK to scan: the Build APK stage did not produce one.')
                            }

                            echo "Scanning ${apk} with MobSF (${env.MOBSF_URL}, fail on ${env.MOBSF_FAIL_ON})..."
                            // A docker agent does not forward withCredentials variables to the
                            // container, so the key is passed on the command line; Jenkins masks
                            // it in the console output.
                            withCredentials([string(credentialsId: 'mobsf-api-key', variable: 'MOBSF_API_KEY')]) {
                                sh "MOBSF_URL='${env.MOBSF_URL}' MOBSF_FAIL_ON='${env.MOBSF_FAIL_ON}' MOBSF_API_KEY='${MOBSF_API_KEY}' bash ./scripts/mobsf-scan.sh '${apk}' build/reports/mobsf"
                            }
                        }
                    }
                    post {
                        always {
                            archiveArtifacts artifacts: 'build/reports/mobsf/**', allowEmptyArchive: true
                            publishHTML(target: [
                                allowMissing: true,
                                alwaysLinkToLastBuild: true,
                                keepAll: true,
                                reportDir: 'build/reports/mobsf',
                                reportFiles: 'index.html',
                                reportName: 'MobSF Security Report',
                                reportTitles: 'MobSF Security Report'
                            ])
                        }
                    }
                }
            }
        }
    }

    post {
        always {
            node('built-in') {
                script {
                    echo 'Final Build Summary'
                    echo ''
                    echo "Build: #${env.BUILD_NUMBER}"
                    echo "Status: ${currentBuild.result}"
                    echo "Commit: ${env.GIT_COMMIT_SHORT ?: 'N/A'}"
                    echo "Coverage: ${currentBuild.description ?: 'N/A'}"
                    echo ''
                    cleanWs(deleteDirs: true)
                }
            }
        }
    }
}
