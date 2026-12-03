// Lock screen: the login-gate setup screen (Align Play Now, presets, flames, apply live or
// still). DESIGN.md §3.5, ADR 0010. The scene and store come from :wallpaper.
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.wallpaper)
    implementation(libs.androidx.activity.compose)
    testImplementation(libs.kotlinx.coroutines.test)
}
