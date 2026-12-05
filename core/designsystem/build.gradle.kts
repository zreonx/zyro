plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.compose)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.core.designsystem"
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.androidx.core.ktx)
    api(libs.androidx.compose.foundation)
    testImplementation(libs.junit)
}
