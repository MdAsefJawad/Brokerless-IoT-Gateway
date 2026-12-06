pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*") // Android plugins
                includeGroupByRegex("com\\.google.*") // Google plugins
                includeGroupByRegex("androidx.*")    // AndroidX libraries
            }
        }
        mavenCentral()         // General dependencies
        gradlePluginPortal()   // Gradle plugins
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS) // Enforce repository management here
    repositories {
        google()              // Android and Google dependencies
        mavenCentral()        // General dependencies
    }
}

rootProject.name = "Heart"
include(":app")
