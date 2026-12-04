plugins {
    alias(libs.plugins.zyro.android.feature)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.feature.player"
}

dependencies {
    implementation(projects.playback.api)
    implementation(projects.domain.settings)
    implementation(projects.domain.media)

    testImplementation(projects.core.testing)
}
