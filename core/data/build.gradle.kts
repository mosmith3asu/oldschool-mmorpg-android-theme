// Repositories: apps (LauncherApps), layout + tabs (Room), settings (DataStore).
plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.android.hilt)
}

dependencies {
    api(projects.core.model)
    api(projects.core.datastore)
    implementation(projects.core.database)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(projects.core.testing)
}
