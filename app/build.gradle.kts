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
        versionCode = 1
        versionName = "0.0.1"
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
    implementation(projects.wallpaper)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
}
