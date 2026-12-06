plugins {
    alias(libs.plugins.android.application) apply false
    // AGP 9 內建 Kotlin 支援；這行只用來指定 Kotlin Gradle Plugin 版本
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
}
