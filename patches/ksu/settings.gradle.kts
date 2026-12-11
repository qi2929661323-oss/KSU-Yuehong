@file:Suppress("UnstableApiUsage")

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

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

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
    versionCatalogs {
        create("managerLibs") { from(files("yuehong-src/manager/manager.versions.toml")) }
        create("apiLibs") { from(files("yuehong-src/api/api.versions.toml")) }
        create("serverLibs") { from(files("yuehong-src/server/server.versions.toml")) }
    }
}

rootProject.name = "KernelSU"

include(":app")

// ---- 月虹提权助手 ----
include(":yuehong-manager")
project(":yuehong-manager").projectDir = file("yuehong-src/manager")
include(":assistant")
project(":assistant").projectDir = file("yuehong-src/assistant")
include(":server")
project(":server").projectDir = file("yuehong-src/server")
include(":aidl")
project(":aidl").projectDir = file("yuehong-src/api/aidl")
include(":shared")
project(":shared").projectDir = file("yuehong-src/api/shared")
include(":api")
project(":api").projectDir = file("yuehong-src/api/api")
include(":provider")
project(":provider").projectDir = file("yuehong-src/api/provider")
include(":userservice")
project(":userservice").projectDir = file("yuehong-src/api/userservice")
include(":shizuku-aidl")
project(":shizuku-aidl").projectDir = file("yuehong-src/shizuku/aidl")
include(":shizuku-api")
project(":shizuku-api").projectDir = file("yuehong-src/shizuku/api")
include(":ghostlock-app")
project(":ghostlock-app").projectDir = file("yuehong-src/third_party/ghostlock/app")
include(":ghostkey-app")
project(":ghostkey-app").projectDir = file("yuehong-src/third_party/ghostkey/app")
include(":profile-core")
project(":profile-core").projectDir = file("yuehong-src/third_party/ghostlock/profile-core")
