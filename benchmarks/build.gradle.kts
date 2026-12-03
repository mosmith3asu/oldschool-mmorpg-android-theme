plugins {
    alias(libs.plugins.satchel.android.test)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "app.satchel.benchmarks"

    // An emulator Gradle can start itself, so CI can generate the profile and run the
    // benchmarks without a physical phone (.github/workflows/performance.yml).
    testOptions.managedDevices.localDevices {
        create("pixel6Api33") {
            device = "Pixel 6"
            apiLevel = 33
            systemImageSource = "aosp"
            testedAbi = "x86_64"
        }
    }
}

baselineProfile {
    managedDevices.clear()
    managedDevices += "pixel6Api33"
    useConnectedDevices = false
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.uiautomator)
}
