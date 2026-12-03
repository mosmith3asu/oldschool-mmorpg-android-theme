// Icon catalog loader (assets/icons/catalog.json) and suggestion engine (ADR 0005). Phase 3.
plugins {
    alias(libs.plugins.satchel.android.library)
}

dependencies {
    implementation(projects.core.model)
}
