pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "TestApp"

// Include your SDK as a module
include(":app")
include(":ad_integration_sdk")

// Point to your SDK location (relative path)
project(":ad_integration_sdk").projectDir = file("../ad_platform_java_sdk/ad_integration_sdk")
