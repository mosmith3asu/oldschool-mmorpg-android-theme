plugins {
    `kotlin-dsl`
}

group = "app.satchel.buildlogic"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
    compileOnly(libs.ksp.gradlePlugin)
    compileOnly(libs.roborazzi.gradlePlugin)
    compileOnly(libs.room.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "satchel.android.application"
            implementationClass = "AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "satchel.android.library"
            implementationClass = "AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "satchel.android.compose"
            implementationClass = "AndroidComposeConventionPlugin"
        }
        register("androidFeature") {
            id = "satchel.android.feature"
            implementationClass = "AndroidFeatureConventionPlugin"
        }
        register("androidHilt") {
            id = "satchel.android.hilt"
            implementationClass = "AndroidHiltConventionPlugin"
        }
        register("androidTest") {
            id = "satchel.android.test"
            implementationClass = "AndroidTestConventionPlugin"
        }
        register("androidRoom") {
            id = "satchel.android.room"
            implementationClass = "AndroidRoomConventionPlugin"
        }
        register("designTokens") {
            id = "satchel.design.tokens"
            implementationClass = "DesignTokensConventionPlugin"
        }
        register("iconAssets") {
            id = "satchel.icon.assets"
            implementationClass = "IconAssetsConventionPlugin"
        }
        register("jvmLibrary") {
            id = "satchel.jvm.library"
            implementationClass = "JvmLibraryConventionPlugin"
        }
        register("screenshot") {
            id = "satchel.screenshot"
            implementationClass = "ScreenshotConventionPlugin"
        }
    }
}
