plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.design.tokens)
    alias(libs.plugins.satchel.android.compose)
    alias(libs.plugins.satchel.screenshot)
}

dependencies {
    api(platform(libs.androidx.compose.bom))
    api(libs.androidx.compose.foundation)
    api(libs.androidx.compose.ui)
}
