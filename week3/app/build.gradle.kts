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
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    jvmToolchain(21)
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
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
