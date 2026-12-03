plugins {
    alias(libs.plugins.satchel.android.application)
    alias(libs.plugins.satchel.android.compose)
    alias(libs.plugins.satchel.android.hilt)
    alias(libs.plugins.androidx.baselineprofile)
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

    androidResources {
        // Lists our translations for the Android 13+ per-app language setting
        // (src/main/res/resources.properties names the default locale). DESIGN.md §9.1.
        generateLocaleConfig = true
    }

    buildTypes {
        debug {
            // en-XA (accented, longer) and ar-XB (right-to-left) for layout checks before
            // real translations exist.
            isPseudoLocalesEnabled = true
        }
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
    // Installs the Baseline Profile on sideloads and closed-test installs too (ADR 0013).
    implementation(libs.androidx.profileinstaller)
    baselineProfile(projects.benchmarks)
}

baselineProfile {
    // Profiles are regenerated on purpose (performance workflow), not on every release build.
    // Output: src/release/generated/baselineProfiles/ (baseline-prof.txt and startup-prof.txt).
    automaticGenerationDuringBuild = false
}
