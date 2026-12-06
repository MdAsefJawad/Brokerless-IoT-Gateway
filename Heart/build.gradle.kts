// Top-level build file where you configure project-wide settings.

plugins {
    alias(libs.plugins.android.application) apply false // Use version catalogs for Android plugins
    id("com.google.gms.google-services") version "4.4.2" apply false // Google Services plugin

}

//buildscript {
//    repositories {
//        google()
//        mavenCentral()
//    }
//    dependencies {
//        // Gradle tools and additional plugins can go here, if needed
//    }
//}
//
//allprojects {
//    repositories {
//        google()
//        mavenCentral()
//    }
//}
