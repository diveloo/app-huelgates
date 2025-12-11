plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    //Aplicar el plugin
    id("com.google.gms.google-services")
}

android {
    namespace = "uva.smov.huelgates"
    compileSdk = 36

    defaultConfig {
        applicationId = "uva.smov.huelgates"
        minSdk = 24
        targetSdk = 36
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.lifecycle.livedata.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.fragment.ktx)
    implementation(libs.androidx.navigation.ui.ktx)
    implementation(libs.androidx.legacy.support.v4)
    implementation(libs.androidx.fragment.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("androidx.preference:preference-ktx:1.2.1")

    // 1. Firebase BOM (Maneja versiones automáticamente)
    implementation(platform("com.google.firebase:firebase-bom:32.7.0")) // Verifica la última versión estable

    // 2. Firebase Authentication (Para la tabla Users)
    implementation("com.google.firebase:firebase-auth-ktx")

    // 3. Cloud Firestore (Para Templates, Problems, Game)
    implementation("com.google.firebase:firebase-firestore-ktx")

    // 4. Firebase Storage
    implementation("com.google.firebase:firebase-storage-ktx")

    // 5. Google Play Services (Para el proveedor de seguridad y APIs base)
    implementation("com.google.android.gms:play-services-base:18.5.0")

    // 6. Glide (Para cargar imágenes desde URL)
    implementation("com.github.bumptech.glide:glide:4.12.0")

    // 7. PhotoView (Para hacer zoom en imágenes)
    implementation("com.github.chrisbanes:PhotoView:2.3.0")

    // Si necesitas también Analytics (opcional)
    // implementation("com.google.firebase:firebase-analytics-ktx")
}
