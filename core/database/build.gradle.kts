// Room database for the home layout and tabs (ADR 0004).
plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.android.hilt)
    alias(libs.plugins.satchel.android.room)
}

dependencies {
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
