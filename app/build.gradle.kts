plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val appVersion = providers.gradleProperty("versionName").get()

android {
    namespace = "com.clawmes"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.clawmes"
        minSdk = 34
        targetSdk = 35
        versionName = appVersion
        versionCode = appVersion.split('.').fold(0) { code, part -> code * 100 + part.toInt() }
    }

    buildTypes {
        release {
            signingConfig = providers.environmentVariable("SIGNING_KEYSTORE").orNull?.let { keystore ->
                signingConfigs.create("release") {
                    storeFile = file(keystore)
                    storePassword = providers.environmentVariable("SIGNING_PASSWORD").get()
                    keyAlias = "clawmes"
                    keyPassword = storePassword
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.play.services.ads.identifier)
    implementation(libs.play.billing)
    implementation(libs.play.services.appset)
}
