import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Renders the static icon pack (PNGs + appfilter) into app/src/main, and contact sheets into docs/.
// Run after touching glyphs or the app map:  ./gradlew :generator:run
plugins {
    application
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
    implementation(project(":iconkit"))
}

application {
    mainClass = "it.triplette.polygenicons.generator.GenerateKt"
}

tasks.named<JavaExec>("run") {
    args(rootDir.absolutePath)
    jvmArgs("-Djava.awt.headless=true")
}
