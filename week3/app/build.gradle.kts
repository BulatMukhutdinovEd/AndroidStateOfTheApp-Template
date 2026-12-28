import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // The keys of the screens are saved with the back stack: @Serializable
    alias(libs.plugins.kotlin.serialization)
    // Room writes a part of its code for us: KSP runs this at each build
    alias(libs.plugins.ksp)
    // Room keeps a file for each version of the database in the folder schemas
    alias(libs.plugins.androidx.room3)
    // Firebase reads google-services.json: it says which project of Firebase is ours
    alias(libs.plugins.google.services)
    // Crashlytics: a report about each crash of the app comes to Firebase
    alias(libs.plugins.firebase.crashlytics)
}

// Your token of PostHog: the line posthogKey=… in the file local.properties of the project.
// local.properties is not in git, so your token does not go to the repository.
val localProperties = Properties()
val localFile = rootProject.file("local.properties")
if (localFile.isFile) {
    localFile.inputStream().use { localProperties.load(it) }
}
val posthogKey = localProperties.getProperty("posthogKey", "")
// Your project is in the US region of PostHog.
// For the EU region, add to local.properties: posthogHost=https://eu.i.posthog.com
val posthogHost = localProperties.getProperty("posthogHost", "https://us.i.posthog.com")

android {
    namespace = "com.stateoftheapp.soibite"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.stateoftheapp.soibite"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // The token and the address in our code: BuildConfig.POSTHOG_KEY, BuildConfig.POSTHOG_HOST
        buildConfigField("String", "POSTHOG_KEY", "\"$posthogKey\"")
        buildConfigField("String", "POSTHOG_HOST", "\"$posthogHost\"")
        // This class runs the tests that need a phone: the folder androidTest
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The dishes and the fakes of the folder sharedTest: both kinds of tests see them
    sourceSets {
        getByName("test").kotlin.directories.add("src/sharedTest/kotlin")
        getByName("androidTest").kotlin.directories.add("src/sharedTest/kotlin")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    jvmToolchain(25)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3.soibite)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)
    implementation(libs.androidx.datastore.preferences)
    // Analytics: the library of PostHog
    implementation(libs.posthog.android)
    // The scanner: the camera, and ML Kit, which finds a code in its pictures
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.compose)
    implementation(libs.androidx.camera.mlkit.vision)
    implementation(libs.mlkit.barcode.scanning)
    // The scanner of Google: a ready screen of Google Play services
    implementation(libs.play.services.code.scanner)
    // Work that waits, also when the app is closed: the notification of an order
    implementation(libs.androidx.work.runtime)
    // Push messages: Firebase brings them from the server to the phone
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    // Reports about crashes
    implementation(libs.firebase.crashlytics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // The local tests, in the folder test: they run on the computer
    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)

    // The tests of the screens, in the folder androidTest: they run on the phone
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.kotlin.test.junit)
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
