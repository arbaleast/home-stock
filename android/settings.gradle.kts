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

rootProject.name = "HomeStock"

include(":app")
include(":core:data")
include(":core:ui")
include(":feature:additem")
include(":feature:inventory")
include(":feature:forecast")
include(":feature:category")
include(":feature:scan")
include(":feature:shopping")
include(":feature:settings")
include(":feature:stats")
include(":feature:history")
