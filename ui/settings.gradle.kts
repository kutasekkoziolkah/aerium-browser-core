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

// This directory itself is the Android library project. `gradle -p ui ...`
// therefore builds this module without needing a wrapper or a parent build.
rootProject.name = "aerium-amoled-ui"
