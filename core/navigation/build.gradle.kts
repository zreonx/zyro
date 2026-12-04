plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.core.navigation"
}

dependencies {
    api(libs.kotlinx.serialization.json)
}
