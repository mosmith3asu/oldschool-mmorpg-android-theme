// Built-in panels: Spellbook (A-Z app drawer + search) now; Stats, Companions, Music, Quests in Phase 3.
plugins {
    alias(libs.plugins.satchel.android.feature)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    implementation(projects.core.data)
    implementation(libs.androidx.activity.compose)
}
