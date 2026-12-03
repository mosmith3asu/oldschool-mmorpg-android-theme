pluginManagement {
    includeBuild("build-logic")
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

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "satchel"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":app")
include(":wallpaper")

include(":core:model")
include(":core:data")
include(":core:database")
include(":core:datastore")
include(":core:designsystem")
include(":core:icons")
include(":core:testing")

include(":feature:inventory")
include(":feature:tabs")
include(":feature:panels")
include(":feature:iconpicker")
include(":feature:settings")
include(":feature:onboarding")
include(":feature:gate")

// Baseline Profile generator + Macrobenchmarks (Phase 5, ADR 0013).
include(":benchmarks")
