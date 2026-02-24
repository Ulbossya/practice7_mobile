// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    // Version catalog арқылы плагиндерді қолдану, apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

buildscript {
    repositories {
        google()
        mavenCentral()
    }
}
