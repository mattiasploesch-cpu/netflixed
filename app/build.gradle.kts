import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.isFile) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}
val hasReleaseKeystore = keystorePropertiesFile.isFile &&
    keystoreProperties.getProperty("storeFile")?.let { rootProject.file(it).isFile } == true

// Base version plus an optional suffix for nightly builds, e.g.
// -Pnetflixed.versionNameSuffix=-nightly.20261114. Nightly builds keep the same
// versionCode as the stable release so a later stable build can upgrade them.
val appVersionName = "1.0.0"
val appVersionCode = 10000
val versionNameSuffix: String =
    (project.findProperty("netflixed.versionNameSuffix") as String?)
        ?: (project.findProperty("app.versionNameSuffix") as String?)
        ?: System.getenv("NETFLIXED_VERSION_NAME_SUFFIX")
        ?: System.getenv("APP_VERSION_NAME_SUFFIX")
        ?: ""

// CI computes these from Conventional Commits (scripts/next-version.py) and
// passes them as Gradle properties. Local builds keep the checked-in base.
val effectiveVersionName: String =
    (project.findProperty("netflixed.versionName") as String?)
        ?: (project.findProperty("app.versionName") as String?)
        ?: appVersionName
val effectiveVersionCode: Int =
    ((project.findProperty("netflixed.versionCode") as String?)
        ?: (project.findProperty("app.versionCode") as String?))?.toIntOrNull() ?: appVersionCode

android {
    namespace = "at.libmatti.netflixed"
    compileSdk = 36

    defaultConfig {
        applicationId = "at.libmatti.netflixed"
        minSdk = 28
        targetSdk = 36
        versionCode = effectiveVersionCode
        versionName = effectiveVersionName + versionNameSuffix

        buildConfigField("String", "GITHUB_REPO", "\"mattiasploesch-cpu/netflixed\"")
        buildConfigField("String", "DEFAULT_UPDATE_CHANNEL", "\"stable\"")
        buildConfigField("String", "SOURCE_URL", "\"https://github.com/mattiasploesch-cpu/netflixed\"")
        buildConfigField("boolean", "PLAY_BUILD", "false")
    }

    signingConfigs {
        if (hasReleaseKeystore) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ""
            isMinifyEnabled = false
            isDebuggable = true
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
        create("playstore") {
            initWith(getByName("release"))
            isMinifyEnabled = true
            isShrinkResources = true
            isCrunchPngs = true
            isDebuggable = false
            matchingFallbacks += listOf("release")
            buildConfigField("boolean", "PLAY_BUILD", "true")
            ndk {
                debugSymbolLevel = "NONE"
            }
            signingConfig = if (hasReleaseKeystore) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    bundle {
        language {
            enableSplit = true
        }
        abi {
            enableSplit = true
        }
        density {
            enableSplit = true
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/AL2.0",
                "META-INF/LGPL2.1",
                "META-INF/DEPENDENCIES",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)

    debugImplementation(libs.androidx.ui.tooling)
}
