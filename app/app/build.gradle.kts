plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.secrets.gradle.plugin)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.waya.app"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.waya.app"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // Dirección del backend. Se usa localhost porque Android 17 bloquea a las apps
        // el acceso a la red local (10.0.2.2). Antes de abrir la app, en la terminal:
        //     adb reverse tcp:3000 tcp:3000
        // Así, localhost:3000 del emulador (o del celular por USB) llega a la computadora.
        buildConfigField("String", "API_URL", "\"http://localhost:3000/api/\"")
    }

    buildTypes {
        // La versión "release" (el APK que se descarga desde internet) usa el backend
        // publicado en Render, así funciona en cualquier celular sin la laptop.
        // La versión "debug" (Run en Android Studio) sigue usando localhost:3000.
        release {
            buildConfigField("String", "API_URL", "\"https://waya-api-emi6.onrender.com/api/\"")
            // Firmado con la clave de depuración: basta para instalarlo a mano (no para Play Store)
            signingConfig = signingConfigs.getByName("debug")
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

// Cada vez que se compila (por ejemplo, con Run en Android Studio) se ejecuta
// "adb reverse tcp:3000 tcp:3000". Android Studio reinicia adb o el emulador y eso
// borra la redirección; sin ella la app dice "sin conexión con el servidor".
// Si no hay ningún dispositivo conectado, el error se ignora y la compilación sigue.
val adbReverse = tasks.register<Exec>("adbReverse") {
    executable = androidComponents.sdkComponents.adb.get().asFile.absolutePath
    args("reverse", "tcp:3000", "tcp:3000")
    isIgnoreExitValue = true
}
tasks.named("preBuild") { dependsOn(adbReverse) }

// La key real va en local.properties (MAPS_API_KEY=...), que no se sube a GitHub.
// Si alguien no la tiene, se usa la de local.defaults.properties y la app compila igual
// (el mapa sale en gris hasta que pongan su key).
secrets {
    propertiesFileName = "local.properties"
    defaultPropertiesFileName = "local.defaults.properties"
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.core)

    // Retrofit: pide los lugares al backend (Paso 9b)
    implementation(libs.squareup.retrofit)
    implementation(libs.squareup.retrofit.converter.gson)

    // Hilt: inyección de dependencias (PDF §9), igual que los ejemplos del ingeniero
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.viewmodel.compose)

    // DataStore: guarda la sesión para no pedir login cada vez (Paso 10b)
    implementation(libs.androidx.datastore.preferences)

    // Google Maps (Paso 8, RF-05)
    implementation(libs.google.maps.compose)
    implementation(libs.google.play.services.maps)
    implementation(libs.osmdroid.android)           // OpenStreetMap: mapa sin key (respaldo)
    implementation(libs.google.android.maps.utils)   // PolyUtil: decodifica la línea de la ruta
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}