// Top/bottom tab bars (DESIGN.md §3.2). Customization arrives in Phase 3.
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.icons)
}
