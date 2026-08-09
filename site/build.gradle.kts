import com.varabyte.kobweb.gradle.application.util.configAsKobwebApplication

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kobweb.application)
}

group = "com.example.bookshelf"
version = "1.0-SNAPSHOT"

kobweb {
    app {
        index {
            description.set("Interactive 3D Bookshelf — Kobweb + Compose + Three.js demo")
        }
    }
}

kotlin {
    // No server needed — purely client-side static site
    configAsKobwebApplication("bookshelf", includeServer = false)

    sourceSets {
        jsMain.dependencies {
            implementation(libs.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kobweb.core)
            implementation(libs.kobweb.silk)

            // Three.js via npm — the bridge between Kotlin/JS and WebGL
            implementation(npm("three", "0.172.0"))
        }
    }
}
