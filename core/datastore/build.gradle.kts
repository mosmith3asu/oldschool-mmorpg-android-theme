// Preferences DataStore for launcher settings and first-run flags.
plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.android.hilt)
}

dependencies {
    api(projects.core.model)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.kotlinx.coroutines.test)
}
