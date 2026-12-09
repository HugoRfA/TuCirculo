plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.tucirculo"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.tucirculo"
        minSdk = 23
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)

    //imagen circular para contactos
    implementation("de.hdodenhof:circleimageview:3.1.0")
    //elementos escalables en pantallas
    implementation("com.intuit.sdp:sdp-android:1.0.6")
    implementation("com.intuit.ssp:ssp-android:1.0.6")
    //tareas programadas
    implementation("androidx.work:work-runtime:2.10.0")
}