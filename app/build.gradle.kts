plugins {
    alias(libs.plugins.zyro.android.application)
    alias(libs.plugins.zyro.android.compose)
    alias(libs.plugins.zyro.android.hilt)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.zyro.detekt)
}

android {
    namespace = "com.zyro"

    defaultConfig {
        applicationId = "com.zyro"
        versionCode = 7
        versionName = "2.1.0"

        testInstrumentationRunner = "com.zyro.ZyroTestRunner"
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(projects.core.model)
    implementation(projects.core.common)
    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.designsystem)
    implementation(projects.core.media)
    implementation(projects.core.navigation)
    implementation(projects.domain.settings)
    implementation(projects.domain.media)
    implementation(projects.data.settings)
    implementation(projects.data.media)
    implementation(projects.playback.api)
    implementation(projects.playback.session)
    implementation(projects.playback.implementation)
    implementation(projects.feature.home)
    implementation(projects.feature.folders)
    implementation(projects.feature.playlists)
    implementation(projects.feature.settings)
    implementation(projects.feature.player)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.hilt.navigation.compose)

    testImplementation(projects.core.testing)

    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
}
