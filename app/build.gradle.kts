plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.google.gms.google.services)
}

android {
    namespace = "com.example.anilib"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.anilib"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.firebase.auth)
    implementation(libs.credentials)
    implementation(libs.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.firebase.firestore)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Material + UI
    implementation (libs.recyclerview)
    implementation (libs.swiperefreshlayout)

    implementation (platform(libs.firebase.bom))
    // Navigation
    implementation (libs.navigation.fragment)
    implementation (libs.navigation.ui)

    // Network
    implementation (libs.retrofit)
    implementation (libs.retrofit2.converter.gson)
    implementation (libs.logging.interceptor)

    // Images
    implementation (libs.glide)
    annotationProcessor (libs.glide.compiler)

    // Lifecycle
    implementation (libs.lifecycle.viewmodel)
    implementation (libs.androidx.lifecycle.livedata)

    implementation (libs.androidx.paging.runtime)

    // Room
    implementation (libs.androidx.room.runtime)
    annotationProcessor (libs.androidx.room.compiler)
    implementation (libs.androidx.room.paging)

    implementation (libs.androidx.paging.rxjava3)
    implementation (libs.rxjava)
    implementation ("io.reactivex.rxjava3:rxandroid:3.0.2")

    // Для конвертации Flowable -> LiveData
    implementation (libs.androidx.lifecycle.reactivestreams)

    implementation (libs.conscrypt.android)

}