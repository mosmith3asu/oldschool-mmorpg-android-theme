plugins {
    alias(libs.plugins.satchel.android.application)
    alias(libs.plugins.satchel.android.compose)
    alias(libs.plugins.satchel.android.hilt)
}

android {
    namespace = "app.satchel"

    defaultConfig {
        // Placeholder. The package name is permanent once published, so it gets picked
        // with the store name in Phase 0 (docs/PLAN.md §6) before the first Play upload.
        applicationId = "app.satchel.launcher"
        versionCode = 2
        versionName = "0.2.0"
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.data)
    implementation(projects.feature.inventory)
    implementation(projects.feature.tabs)
    implementation(projects.feature.panels)
    implementation(projects.feature.settings)
    implementation(projects.feature.onboarding)
    implementation(projects.feature.iconpicker)
    implementation(projects.feature.gate)
    implementation(projects.wallpaper)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.hilt.navigation.compose)
}
