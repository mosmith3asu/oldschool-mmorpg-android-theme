// Top/bottom tab bars (DESIGN.md §3.2) and tab customization (Phase 3).
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.core.icons)
}
