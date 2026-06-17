// app/build.gradle.kts

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id ("kotlin-parcelize")
    id("kotlin-kapt") // 🔥 WAJIB

}



android {
    namespace = "com.example.projec"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.projec"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
    }

    buildTypes {
        debug {
            // Menggunakan URL port 8000 sesuai petunjuk README_DELMI_SETUP.md karena Laravel dijalankan dengan php artisan serve
            buildConfigField("String", "API_BASE_URL", "\"http://10.0.2.2:8000/api/\"")
            buildConfigField("String", "PUBLIC_BASE_URL", "\"http://10.0.2.2:8000/\"")
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "true")
        }

        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("String", "API_BASE_URL", "\"https://delmi.example.com/api/\"")
            buildConfigField("String", "PUBLIC_BASE_URL", "\"https://delmi.example.com/\"")
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "false")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.6.0")
    implementation("androidx.appcompat:appcompat:1.3.1")
    implementation("com.google.android.material:material:1.4.0")
    implementation("androidx.activity:activity-ktx:1.3.1")
    implementation("androidx.constraintlayout:constraintlayout:2.0.4")
    implementation("androidx.navigation:navigation-fragment-ktx:2.3.5")
    implementation("androidx.navigation:navigation-ui-ktx:2.3.5")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    implementation("com.google.android.gms:play-services-cast-framework:20.0.0")

    // Glide (INI YANG KURANG ❗)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    kapt("com.github.bumptech.glide:compiler:4.16.0")

    // ZXing (Barcode Scanner)
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    implementation("com.google.zxing:core:3.4.1")


    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.google.code.gson:gson:2.11.0")

    implementation("com.squareup.okhttp3:logging-interceptor:4.10.0")
    
    // Shimmer (Skeleton Loading)
    implementation("com.facebook.shimmer:shimmer:0.5.0")
    
    configurations.all {
        resolutionStrategy {
            force("androidx.dynamicanimation:dynamicanimation:1.0.0")
        }
    }

}
