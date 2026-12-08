@file:OptIn(ExperimentalWasmDsl::class)

import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.compose.html.lowering) // optional, lower static parts at compile time for faster rendering
}

description = "Browser application hydrating the event feed rendered by the server and updating it with server-sent events"

kotlin {
    wasmJs {
        browser {
            commonWebpackConfig {
                outputFileName = "events.js"
            }
        }
        binaries.executable()
    }

    sourceSets {
        wasmJsMain.dependencies {
            implementation(project(":examples:sse-events:shared"))
            implementation(libs.compose.runtime)
            implementation(libs.compose.html.core)
            implementation(libs.kotlinx.browser.common.subset)
        }
    }
}

// Expose the browser bundle (events.js and Wasm binaries) so the server can serve it as static resources
val wasmJsBrowserDistribution = tasks.named("wasmJsBrowserDistribution")
val browserDistribution = configurations.consumable("browserDistribution")
artifacts {
    add(browserDistribution.name, layout.buildDirectory.dir("dist/wasmJs/productionExecutable")) {
        builtBy(wasmJsBrowserDistribution)
    }
}
