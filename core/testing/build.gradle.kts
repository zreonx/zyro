plugins {
    alias(libs.plugins.zyro.jvm.library)
    alias(libs.plugins.zyro.detekt)
}

dependencies {
    api(libs.junit)
    api(libs.kotlinx.coroutines.test)
    api(libs.mockk)
}
