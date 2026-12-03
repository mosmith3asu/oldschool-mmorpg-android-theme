// The login-gate wallpaper (ADR 0003, ADR 0010): scene renderer, live wallpaper service,
// still lock-screen image and the gate's settings store. Pure scene code lives in `scene/`.
plugins {
    alias(libs.plugins.satchel.android.library)
    alias(libs.plugins.satchel.android.hilt)
}

dependencies {
    implementation(projects.core.designsystem)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.kotlinx.coroutines.test)
}
