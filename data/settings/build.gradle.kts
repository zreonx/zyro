plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.data.settings"
}

dependencies {
    implementation(projects.domain.settings)
    implementation(projects.core.datastore)
    implementation(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
