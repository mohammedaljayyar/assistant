plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.example.assistant"
    compileSdk = 34
    defaultConfig {
        applicationId = "com.example.assistant"
        minSdk = 21
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }
}
kotlin { jvmToolchain(17) }
