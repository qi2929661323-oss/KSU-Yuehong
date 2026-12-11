plugins {
    alias(libs.plugins.agp.app) apply false
    alias(libs.plugins.kotlin) apply false
    alias(libs.plugins.compose.compiler) apply false
}

extra["androidMinSdkVersion"] = 31
extra["androidTargetSdkVersion"] = 37
extra["androidCompileSdkVersion"] = 37
extra["androidCompileSdkVersionMinor"] = 2
extra["androidBuildToolsVersion"] = "37.0.0"
extra["androidCompileNdkVersion"] = libs.versions.ndk.get()
extra["androidSourceCompatibility"] = JavaVersion.VERSION_21
extra["androidTargetCompatibility"] = JavaVersion.VERSION_21
extra["managerVersionCode"] = getVersionCode()
extra["managerVersionName"] = getVersionName()

fun getGitCommitCount(): Int = runCatching {
    val process = Runtime.getRuntime().exec(arrayOf("git", "rev-list", "--count", "HEAD"))
    process.inputStream.bufferedReader().use { it.readText().trim().toInt() }
}.getOrDefault(0)

fun getGitDescribe(): String = runCatching {
    val process = Runtime.getRuntime().exec(arrayOf("git", "describe", "--tags", "--always"))
    process.inputStream.bufferedReader().use { it.readText().trim() }
}.getOrDefault("merged")

fun getVersionCode(): Int {
    val commitCount = getGitCommitCount()
    return 30000 + commitCount
}

fun getVersionName(): String {
    return getGitDescribe()
}


// ==================== 月虹提权助手 ====================
// 月虹各模块自身带完整 android{} 配置，这里补齐它根 build.gradle / api/manifest.gradle 声明的变量。
extra["yuehongVersionCode"] = 174
extra["yuehongVersionName"] = "v1.7.4"

// 来自 yuehong 根 build.gradle 的 ext {}
extra["versionCode"] = 100190
extra["versionName"] = "1.0.19"

// 来自 yuehong api/manifest.gradle 的 ext {}
extra["api_version_major"] = 1
extra["api_version_minor"] = 0
extra["api_version_patch"] = 3
extra["api_version_name"] = "1.0.3"
extra["api_version_code"] = 1 * 100 + 0 * 10 + 3
