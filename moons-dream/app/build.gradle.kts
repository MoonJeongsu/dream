plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    namespace = "com.moons.dream"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.moons.dream"
        minSdk = 24
        targetSdk = 36
        versionCode = 7
        versionName = "1.0.6"
        buildConfigField("String", "CAULY_APP_CODE", "\"vfuITBDs\"")
        buildConfigField("String", "PANGLE_APP_ID", "\"8896840\"")
        buildConfigField("String", "PANGLE_INTERSTITIAL_SLOT_ID", "\"983641125\"")
        buildConfigField("String", "UNITY_GAME_ID", "\"800374062\"")
        buildConfigField("String", "UNITY_INTERSTITIAL_PLACEMENT_ID", "\"BP_Interstitial_Android\"")
    }

    buildTypes {
        release {
            // Play Console: obfuscation / shrinking / optimization ≥ 25%
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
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
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    // Play Console 권장: 전이 의존성으로 끌려오던 구버전 fragment 상향
    implementation("androidx.fragment:fragment-ktx:1.8.6")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    val roomVersion = "2.6.1"
    implementation("androidx.room:room-runtime:$roomVersion")
    implementation("androidx.room:room-ktx:$roomVersion")
    ksp("androidx.room:room-compiler:$roomVersion")

    implementation(platform("com.google.firebase:firebase-bom:33.12.0"))
    implementation("com.google.firebase:firebase-messaging-ktx")

    implementation("com.google.android.gms:play-services-ads-identifier:17.0.0")
    implementation("com.google.android.gms:play-services-appset:16.0.0")
    implementation("com.fsn.cauly:cauly-sdk:3.5.46")
    implementation("com.pangle.global:pag-sdk:7.9.0.9")
    implementation("com.unity3d.ads:unity-ads:4.16.6")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
