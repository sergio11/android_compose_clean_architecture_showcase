pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "SimpsonsExplorer"

include(":app")
include(":core:domain")
include(":core:data")
include(":core:ui")
include(":core:designsystem")
include(":core:navigation")
include(":feature:characters")
include(":feature:episodes")
include(":feature:favorites")
include(":infra:network")
include(":infra:database")
include(":infra:cache")
