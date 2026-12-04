plugins {
    alias(libs.plugins.zyro.jvm.library)
    alias(libs.plugins.zyro.detekt)
}

dependencies {
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}
