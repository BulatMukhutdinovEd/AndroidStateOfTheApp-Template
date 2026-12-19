import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // JSON into Kotlin classes: @Serializable
    alias(libs.plugins.kotlin.serialization)
}

// Your key of Google Books: the line googleBooksKey=… in the file local.properties of the project.
// local.properties is not in git, so your key does not go to the repository.
val localProperties = Properties()
val localFile = rootProject.file("local.properties")
if (localFile.isFile) {
    localFile.inputStream().use { localProperties.load(it) }
}
val booksKey = localProperties.getProperty("googleBooksKey", "")

android {
    namespace = "com.stateoftheapp.shelf"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.stateoftheapp.shelf"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        // The key in our code: BuildConfig.BOOKS_API_KEY
        buildConfigField("String", "BOOKS_API_KEY", "\"$booksKey\"")
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.ui.text.google.fonts)
    // ViewModel in Compose: the function viewModel()
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    // A flow in Compose: collectAsStateWithLifecycle()
    implementation(libs.androidx.lifecycle.runtime.compose)
    // The web service of Google Books: Retrofit with a converter of JSON
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.kotlinx.serialization)
    implementation(libs.kotlinx.serialization.json)
    // The connection under Retrofit, and its log of each request in Logcat
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging.interceptor)
    // Images from the internet: AsyncImage
    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
