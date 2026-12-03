// Repositories: apps (LauncherApps), layout + tabs + icon choices (Room), settings (DataStore), themed icons.
plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.android.hilt)
}

dependencies {
    api(projects.core.model)
    api(projects.core.datastore)
    api(projects.core.icons)
    implementation(projects.core.database)
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(projects.core.testing)
}
