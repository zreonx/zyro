plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.core.common"
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
}
