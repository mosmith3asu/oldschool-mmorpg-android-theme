// Browse and assign item icons to apps (DESIGN.md §3.4), plus Settings → Item icons.
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
}
