pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

includeBuild("build-logic")

rootProject.name = "Immersive Chinese"

include(":app")
include(":core:model")
include(":core:data")
include(":core:domain")
include(":core:common")
include(":core:designsystem")
include(":core:testing")
include(":feature:onboarding")
include(":feature:home")
include(":feature:lesson")
include(":feature:stories")
include(":feature:review")
include(":feature:profile")
