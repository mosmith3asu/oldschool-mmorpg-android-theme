// 4x7 grid, drag and drop, widgets, pages, long-press menu (DESIGN.md §3.1, §3.3, §4).
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
    implementation(libs.androidx.activity.compose)
}
