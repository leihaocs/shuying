import java.util.Properties
import java.io.FileInputStream

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // The Flutter Gradle Plugin must be applied after the Android and Kotlin Gradle plugins.
    id("dev.flutter.flutter-gradle-plugin")
}

// 读取签名配置（key.properties 不入库，keystore 存于工程外）
val keystoreProperties = Properties()
val keystorePropertiesFile = rootProject.file("key.properties")
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

android {
    namespace = "com.shuying.app.shuying"
    compileSdk = flutter.compileSdkVersion
    ndkVersion = flutter.ndkVersion

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures { buildConfig = true }

    defaultConfig {
        val playKey = (project.findProperty("PLAY_LICENSE_KEY") as? String ?: "")
            .replace("\\", "\\\\").replace("\"", "\\\"")
        buildConfigField("String", "PLAY_LICENSE_KEY", "\"$playKey\"")
        // TODO: Specify your own unique Application ID (https://developer.android.com/studio/build/application-id.html).
        applicationId = "com.bookmovie.revisit.app"
        // You can update the following values to match your application needs.
        // For more information, see: https://flutter.dev/to/review-gradle-config.
        minSdk = flutter.minSdkVersion
        targetSdk = flutter.targetSdkVersion
        // Uses the version code from pubspec.yaml. When using split APKs, 1000 * ABI_VERSION
        // is added automatically by Flutter. (https://developer.android.com/studio/build/configure-apk-splits#configure-APK-versions)
        // You can force using the value of versionCode by specifying the `-P force-version-code-ignoring-abi=true`
        // flag during build.
        versionCode = flutter.versionCode
        versionName = flutter.versionName
    }

    flavorDimensions += "store"
    productFlavors {
        create("direct") { dimension = "store" }
        create("play") { dimension = "store" }
        create("huawei") {
            proguardFile("src/huawei/hms-r8.pro")
            dimension = "store"
            val iapKey = (project.findProperty("HUAWEI_IAP_PUBLIC_KEY") as? String
                ?: file("src/huawei/iap-public-key.txt").readText().trim())
                .replace("\\", "\\\\").replace("\"", "\\\"")
            buildConfigField("String", "HUAWEI_IAP_PUBLIC_KEY", "\"$iapKey\"")
            // 先完成沙盒交易验收；正式收费必须显式选择生产构建。
            buildConfigField("boolean", "HUAWEI_IAP_SANDBOX_ONLY",
                (project.findProperty("HUAWEI_IAP_SANDBOX_ONLY") as? String ?: "true").also {
                    require(it == "true" || it == "false")
                })
        }
    }

    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
            }
            // minSdk 24 起 v1（JAR 签名）由 AGP 自动关闭；显式开启 v3 以支持签名密钥轮换。
            enableV1Signing = true
            enableV2Signing = true
            enableV3Signing = true
        }
    }

    buildTypes {
        release {
            // 缺少发布密钥时让签名校验失败，禁止静默生成 debug 签名的发布包。
            signingConfig = signingConfigs.getByName("release")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17
    }
}

flutter {
    source = "../.."
}

// Google Play 渠道需要控制台 RSA 公钥；无公钥时禁用购买，不伪造权益。
dependencies {
    add("playImplementation", "com.android.billingclient:billing:8.3.0")
    add("huaweiImplementation", "com.huawei.hms:appservice:6.16.2.300")
    add("huaweiImplementation", "com.huawei.hms:iap:6.16.6.306")
    add("testImplementation", "junit:junit:4.13.2")
    add("testImplementation", "org.json:json:20240303")
}
