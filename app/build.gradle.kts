import org.codehaus.groovy.runtime.ArrayTypeUtils.dimension
import org.gradle.kotlin.dsl.implementation

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    kotlin("plugin.serialization")
    id("kotlin-parcelize")
}

android {
    namespace = "com.weatec.weatecportalv3"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.weatec.weatecportalv3"
        minSdk = 24
        targetSdk = 36
        versionCode = 29
        versionName = "1.0.29"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {

        }
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    // Specifies one flavor dimension.
    flavorDimensions("environment")
    productFlavors {
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            resValue(type ="string", "app_name", "Weatec Staging")
            buildConfigField(type = "String", name = "BASE_URL", value = "\"https://stagingv3.weatec.com/api/v1/\"" )
        }
        create("production") {
            dimension = "environment"
            resValue(type ="string", "app_name", "Weatec")
            buildConfigField(type = "String", name = "BASE_URL", value = "\"http://3.90.80.157:8080/api/v1/\"" )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        buildConfig = true
        compose = true
    }
}

dependencies {
    implementation(libs.itextg)
    implementation(libs.poi)
//    for min sdk 26
//    implementation(libs.poi.ooxml)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.ui.text.google.fonts) // use latest version
    implementation(libs.reorderable)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.hilt.android)
    implementation(libs.coil.compose)
    implementation(libs.converter.scalars)
    implementation(libs.richeditor.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    ksp(libs.hilt.android.compiler)
    implementation(libs.image.viewer)
    implementation(libs.sampling.decoder)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.gson)

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.coroutines.android)

    implementation(libs.okhttp.logging.interceptor)

    implementation(libs.datastore.preferences)
//    implementation(libs.security.crypto) // for encrypted store

    // Needed for converting data classes to dynamic maps using reflection
    // and reading @SerializedName annotations at runtime.
    implementation(libs.kotlin.reflect)

    implementation(libs.app.update)
    implementation(libs.app.update.ktx)
}