plugins {
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
}

android {
    namespace = "com.selfguide.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.selfguide.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        
        buildConfigField("String", "SUPABASE_URL", System.getenv("SUPABASE_URL")?.let { "\"$it\"" } ?: "\"https://YOUR_PROJECT_REF.supabase.co\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", System.getenv("SUPABASE_ANON_KEY")?.let { "\"$it\"" } ?: "\"your_anon_key\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", System.getenv("GOOGLE_WEB_CLIENT_ID")?.let { "\"$it\"" } ?: "\"your_web_client_id\"")
        buildConfigField("String", "GOOGLE_PLACES_API_KEY", System.getenv("GOOGLE_PLACES_API_KEY")?.let { "\"$it\"" } ?: "\"your_places_api_key\"")
    }
    
    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
}

configurations.all {
    resolutionStrategy {
        force("androidx.browser:browser:1.8.0")
    }
}

dependencies {
    implementation(project(":shared"))
    implementation(libs.koin.core)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.browser:browser:1.8.0")
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.messaging)
    implementation(libs.google.play.services.ads)
    implementation(libs.play.billing.ktx)
}
