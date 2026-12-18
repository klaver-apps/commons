import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

/*
 * :credits — the "Credits and licenses" screen of every Klaver app, and the Ardoise Compose foundation it is drawn
 * with (tokens, colors, typography, list rows, selection controls). Compose + Material 3 only, so that apps which
 * don't use the full Commons (Weather, Purr) can show the same screen. :commons exposes it with api(): commons apps
 * and Notes use the same code, there is one implementation. See docs/credits.md.
 */
plugins {
    alias(libs.plugins.library)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.compose.compiler)
    `maven-publish`
}

group = "com.klaver"
version = findProperty("VERSION")?.toString() ?: System.getenv("VERSION") ?: "1.0.0"

android {
    namespace = "com.klaver.credits"
    compileSdk = libs.versions.app.build.compileSDKVersion.get().toInt()

    defaultConfig {
        // Lower than Commons (app-build-minimumSDK): the apps without Commons that use this module go lower
        // (Weather: 24, Purr: 30), and the manifest merger refuses a library with a higher minSdk than the app.
        // Lint (NewApi) checks the code against it.
        minSdk = 24
    }

    publishing {
        singleVariant("release") {}
    }

    buildFeatures {
        compose = true
    }

    compileOptions {
        val javaVersion = JavaVersion.valueOf(libs.versions.app.build.javaVersion.get())
        sourceCompatibility = javaVersion
        targetCompatibility = javaVersion
    }

    tasks.withType<KotlinCompile> {
        compilerOptions.jvmTarget.set(JvmTarget.fromTarget(project.libs.versions.app.build.kotlinJVMTarget.get()))
        compilerOptions.freeCompilerArgs.set(
            listOf(
                "-opt-in=kotlin.RequiresOptIn",
                "-opt-in=androidx.compose.material3.ExperimentalMaterial3Api",
            )
        )
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = true
        warningsAsErrors = false
        lintConfig = rootProject.file("lint.xml")
    }

    sourceSets {
        getByName("main").java.directories.add("src/main/kotlin")
        getByName("test").java.directories.add("src/test/kotlin")
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
        unitTests.all { it.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED") }
    }
}

publishing.publications {
    create<MavenPublication>("release") {
        afterEvaluate {
            from(components["release"])
        }
    }
}

// Only libraries Commons already ships: adding this module adds no Maven module to the apps using Commons.
dependencies {
    implementation(libs.kotlinx.serialization.json)
    api(libs.compose.runtime)
    api(libs.compose.ui)
    api(libs.compose.foundation)
    api(libs.compose.material3)
    api(libs.compose.activity)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
}
