import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Pure-Kotlin icon model: glyphs, faces and the app map. The Android app draws it on a Canvas,
// the generator draws the same marks with Java2D for the static launcher icon pack.
plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions { jvmTarget = JvmTarget.JVM_17 }
}

dependencies {
    testImplementation(libs.junit)
}
