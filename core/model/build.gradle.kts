plugins {
    alias(libs.plugins.zyro.jvm.library)
    alias(libs.plugins.zyro.detekt)
}

dependencies {
    testImplementation(libs.junit)
}
