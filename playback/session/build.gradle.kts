plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.playback.session"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.session)
    implementation(libs.androidx.media3.common)
}
