plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.core.media"
}

dependencies {
    implementation(projects.core.common)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.documentfile)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(projects.core.testing)
}
