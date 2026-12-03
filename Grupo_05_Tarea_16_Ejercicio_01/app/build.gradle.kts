plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.grupo_05_tarea_16_ejercicio_01"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.grupo_05_tarea_16_ejercicio_01"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // Base de datos local (Room / SQLite)
    implementation(libs.room.runtime)
    annotationProcessor(libs.room.compiler)

    // WebService REST + JSON (Retrofit / Gson / OkHttp)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp.logging)
    implementation(libs.gson)

    // Listados y observación de datos
    implementation(libs.recyclerview)
    implementation(libs.lifecycle.livedata)

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
