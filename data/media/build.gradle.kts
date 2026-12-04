plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.data.media"
}

dependencies {
    implementation(projects.domain.media)
    implementation(projects.core.database)
    implementation(projects.core.media)
    implementation(projects.core.common)

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
