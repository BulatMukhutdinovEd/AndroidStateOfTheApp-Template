pluginManagement {
    repositories {
        google()
        gradlePluginPortal()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "state-of-the-app"

include(":week1:app")
include(":week1:domain")
include(":week1:practice")
include(":week2:app")
include(":week2:practice")
include(":week3:app")
