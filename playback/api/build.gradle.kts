plugins {
    alias(libs.plugins.zyro.jvm.library)
    alias(libs.plugins.zyro.detekt)
}

dependencies {
    api(projects.core.model)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
}
