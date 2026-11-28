plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.jetbrains.compose)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.sqldelight)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    listOf(iosX64(), iosArm64(), iosSimulatorArm64()).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.koin.core)
            implementation(libs.sqldelight.runtime)
            implementation(libs.supabase.auth)
            implementation(libs.supabase.postgrest)
        }

        androidMain.dependencies {
            implementation(libs.ktor.client.android)
            implementation(libs.koin.android)
            implementation(libs.sqldelight.android.driver)
            implementation(libs.androidx.security.crypto)
            implementation(libs.google.play.services.auth)
            implementation(libs.google.play.services.location)
            implementation(libs.play.billing.ktx)
            implementation(libs.koin.androidx.compose)
            implementation(libs.google.play.services.ads)
        }

        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
            implementation(libs.sqldelight.native.driver)
            implementation("app.cash.sqldelight:native-driver:2.0.2")
        }
    }
}

android {
    namespace = "com.selfguide.shared"
    compileSdk = 35

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "SUPABASE_URL", System.getenv("SUPABASE_URL")?.let { "\"$it\"" } ?: "\"https://pyfqdfyujlufzuxnzhve.supabase.co\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", System.getenv("SUPABASE_ANON_KEY")?.let { "\"$it\"" } ?: "\"your_anon_key\"")
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", System.getenv("GOOGLE_WEB_CLIENT_ID")?.let { "\"$it\"" } ?: "\"your_web_client_id\"")
        buildConfigField("String", "GOOGLE_PLACES_API_KEY", System.getenv("GOOGLE_PLACES_API_KEY")?.let { "\"$it\"" } ?: "\"your_places_api_key\"")
    }
}

sqldelight {
    databases {
        create("LocalDatabase") {
            packageName.set("com.selfguide.database")
            srcDirs.setFrom("src/commonMain/sqldelight")
            dialect("app.cash.sqldelight:sqlite-3-38-dialect:2.0.2")
        }
    }
}
