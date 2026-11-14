import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.sonarqube) apply true
    alias(libs.plugins.kover)
}

sonar {
    properties {
        property("sonar.projectKey", "simpsons-explorer")
        property("sonar.projectName", "Simpsons Explorer")
        property(
            "sonar.token",
            providers.environmentVariable("SONAR_TOKEN")
                .orElse(providers.environmentVariable("SONAR_AUTH_TOKEN"))
                .orElse(providers.gradleProperty("sonar.token"))
                .getOrElse(""),
        )
        property(
            "sonar.coverage.jacoco.xmlReportPaths",
            layout.buildDirectory.file("reports/kover/report.xml").get().asFile.absolutePath,
        )
        property(
            "sonar.kotlin.detekt.reportPaths",
            // Only modules with sources produce a detekt report; empty scaffolding
            // modules would otherwise make Sonar warn about missing files.
            subprojects
                .filter { it.file("src").exists() }
                .joinToString(",") {
                    it.layout.buildDirectory.file("reports/detekt/detekt.xml").get().asFile.absolutePath
                },
        )
        property("sonar.exclusions", "**/build/**,**/.gradle/**,**/src/test/**,**/src/androidTest/**")
    }
}

val detektVersion = libs.versions.detekt.get()
val ktlintEngineVersion = libs.versions.ktlintEngine.get()

subprojects {
    // Coverage: one aggregate report is produced by the root project.
    plugins.withId("org.jetbrains.kotlinx.kover") {
        extensions.configure<KoverProjectExtension> {
            useJacoco(libs.versions.jacoco.get())
            reports {
                filters {
                    excludes {
                        classes(
                            "*_Factory",
                            "*_Factory\$*",
                            "*_HiltModules*",
                            "*_HiltComponents*",
                            "*Hilt_*",
                            "dagger.hilt.*",
                            "hilt_aggregated_deps.*",
                            "*.di.*",
                            "*.BuildConfig",
                            "*.R",
                            "*.R\$*",
                            "*.ComposableSingletons*",
                            "*_Preview*",
                        )
                    }
                }
            }
        }
    }

    // Static analysis: detekt is applied to every module so `./gradlew detekt`
    // analyses the whole graph with a single configuration.
    apply(plugin = "io.gitlab.arturbosch.detekt")
    extensions.configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
        toolVersion = detektVersion
        buildUponDefaultConfig = false
        allRules = false
        config.setFrom(rootProject.files("config/detekt/detekt.yml"))
    }
    tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
        jvmTarget = "17"
        reports {
            html.required.set(true)
            xml.required.set(true)
            txt.required.set(false)
            sarif.required.set(false)
            md.required.set(false)
        }
    }

    // Formatting: ktlint owns whitespace/imports, detekt owns structural rules.
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    extensions.configure<org.jlleitschuh.gradle.ktlint.KtlintExtension> {
        version.set(ktlintEngineVersion)
        android.set(true)
        outputToConsole.set(true)
        ignoreFailures.set(false)
        reporters {
            reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.PLAIN)
            reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.CHECKSTYLE)
        }
    }
}

dependencies {
    kover(project(":app"))
    kover(project(":core:domain"))
    kover(project(":core:data"))
    kover(project(":core:ui"))
    kover(project(":core:designsystem"))
    kover(project(":core:navigation"))
    kover(project(":feature:characters"))
    kover(project(":feature:episodes"))
    kover(project(":feature:favorites"))
    kover(project(":infra:network"))
    kover(project(":infra:database"))
    kover(project(":infra:cache"))
}

kover {
    useJacoco(libs.versions.jacoco.get())
    reports {
        filters {
            excludes {
                classes(
                    "*.BuildConfig",
                    "*.R",
                    "*.R\$*",
                    "*_Factory",
                    "*_Factory\$*",
                    "*_HiltModules*",
                    "*_HiltComponents*",
                    "*Hilt_*",
                    "dagger.hilt.*",
                    "hilt_aggregated_deps.*",
                    "*.di.*",
                    "*.ComposableSingletons*",
                    "*_Preview*",
                    "com.dreamsoftware.simpsonsexplorer.infra.database.*_Impl*",
                    "com.dreamsoftware.simpsonsexplorer.MainActivity",
                    "com.dreamsoftware.simpsonsexplorer.SimpsonsApp",
                    "com.dreamsoftware.simpsonsexplorer.core.ui.navigation.MainNavigationKt",
                    "com.dreamsoftware.simpsonsexplorer.core.ui.navigation.SimpsonsNavGraphKt",
                )
            }
        }
        total {
            html {
                onCheck = true
            }
            xml {
                onCheck = true
            }
            log {
                onCheck = true
                header = "--- Aggregate Coverage Summary ---"
                format = "<entity>: <value>"
            }
            verify {
                onCheck = true
                rule("Minimum line coverage") {
                    minBound(80)
                }
            }
        }
    }
}
