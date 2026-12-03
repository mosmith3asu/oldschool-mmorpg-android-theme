plugins {
    alias(libs.plugins.satchel.android.library)
}

dependencies {
    api(libs.junit)
    api(libs.truth)
    api(libs.turbine)
    api(libs.kotlinx.coroutines.test)
}
