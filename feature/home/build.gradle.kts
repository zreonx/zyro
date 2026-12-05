plugins {
    alias(libs.plugins.zyro.android.feature)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.feature.home"
}

dependencies {
    implementation(projects.domain.media)
    implementation(projects.domain.settings)
    implementation(projects.playback.api)

    testImplementation(projects.core.testing)
}
