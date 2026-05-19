// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}

/** Install both debug apps (use when only one device is connected, or set ANDROID_SERIAL). */
tasks.register("installDebugAll") {
    group = "watchpet"
    description = "Install mobile and wear debug APKs"
    dependsOn(":mobile:installDebug", ":app:installDebug")
}