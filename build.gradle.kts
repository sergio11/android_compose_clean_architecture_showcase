import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension

// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.detekt) apply true
    alias(libs.plugins.roborazzi) apply false
    alias(libs.plugins.kover)
}

detekt {
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))

    reports {
        html.required.set(true)
        xml.required.set(true)
        txt.required.set(false)
        sarif.required.set(true)
        md.required.set(true)
    }
}

subprojects {
    plugins.withId("org.jetbrains.kotlinx.kover") {
        extensions.configure<KoverProjectExtension> {
            useJacoco(libs.versions.jacoco.get())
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
                    "com.dreamsoftware.simpsonsexplorer.core.ui.navigation.SimpsonsNavGraphKt"
                )
            }
        }
        total {
            verify {
                rule {
                    minBound(80)
                }
            }
        }
    }
}
