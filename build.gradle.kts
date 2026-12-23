// Top-level build file
plugins {
    id("com.android.application") version "8.5.2" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
    // Available to the app module; it is applied automatically only when
    // app/google-services.json is present (see app/build.gradle.kts).
    id("com.google.gms.google-services") version "4.4.2" apply false
}
