plugins {
    alias(libs.plugins.zyro.android.library)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro.core.database"
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.junit)
    testImplementation(libs.androidx.room.testing)
}
