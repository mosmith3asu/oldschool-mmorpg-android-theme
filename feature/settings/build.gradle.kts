// Options panel (DESIGN.md §5). Phase 2 covers layout, look and Home/wallpaper setup.
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
}
