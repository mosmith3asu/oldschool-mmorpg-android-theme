// Repositories: apps (LauncherApps), layout (Room), settings (DataStore), icons. Phase 2.
plugins {
    alias(libs.plugins.satchel.android.library)
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)
}
