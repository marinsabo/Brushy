import com.android.build.gradle.tasks.ProcessApplicationManifest
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

plugins {
    jacoco
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.roborazzi)
}

abstract class VerifyReleasePermissions : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val manifest: RegularFileProperty

    @TaskAction
    fun verify() {
        val allowed = setOf(
            "android.permission.VIBRATE",
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.RECEIVE_BOOT_COMPLETED",
            "hr.brushy.app.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
            "android.permission.HIDE_OVERLAY_WINDOWS",
        )
        val permissions = DocumentBuilderFactory.newInstance()
            .apply {
                isNamespaceAware = true
                setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)
            }
            .newDocumentBuilder()
            .parse(manifest.get().asFile)
            .documentElement.getElementsByTagName("*")
        val unexpected = (0 until permissions.length)
            .map { permissions.item(it) as Element }
            .filter { it.tagName == "uses-permission" || it.tagName.startsWith("uses-permission-sdk-") }
            .map { it.getAttributeNS("http://schemas.android.com/apk/res/android", "name") }
            .toSortedSet() - allowed
        check(unexpected.isEmpty()) { "Unexpected release permissions: $unexpected" }
    }
}

val verifyReleasePermissions by tasks.registering(VerifyReleasePermissions::class) {
    manifest.set(tasks.named<ProcessApplicationManifest>("processReleaseMainManifest").flatMap {
        it.mergedManifest
    })
}

tasks.matching { it.name == "assembleRelease" || it.name == "bundleRelease" }.configureEach {
    dependsOn(verifyReleasePermissions)
}

android {
    namespace = "hr.brushy.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "hr.brushy.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "1.0.4"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The upload key lives outside the repo: set these in ~/.gradle/gradle.properties or the
    // environment. Without them the release build is left unsigned.
    val uploadStoreFile = providers.gradleProperty("brushyUploadStoreFile")
        .orElse(providers.environmentVariable("BRUSHY_UPLOAD_STORE_FILE")).orNull
    signingConfigs {
        if (uploadStoreFile != null) {
            create("upload") {
                storeFile = file(uploadStoreFile)
                storePassword = providers.gradleProperty("brushyUploadStorePassword")
                    .orElse(providers.environmentVariable("BRUSHY_UPLOAD_STORE_PASSWORD")).get()
                keyAlias = providers.gradleProperty("brushyUploadKeyAlias")
                    .orElse(providers.environmentVariable("BRUSHY_UPLOAD_KEY_ALIAS")).get()
                keyPassword = providers.gradleProperty("brushyUploadKeyPassword")
                    .orElse(providers.environmentVariable("BRUSHY_UPLOAD_KEY_PASSWORD")).get()
            }
        }
    }

    buildTypes {
        release {
            signingConfigs.findByName("upload")?.let { signingConfig = it }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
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
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            all { it.systemProperty("robolectric.graphicsMode", "NATIVE") }
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

roborazzi {
    outputDir.set(file("build/outputs/roborazzi"))
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
}

val debugUnitTests = tasks.withType<Test>().matching { it.name == "testDebugUnitTest" }
debugUnitTests.configureEach {
    extensions.configure<JacocoTaskExtension> {
        // Robolectric loads instrumented classes through its own class loader.
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

tasks.register<JacocoReport>("jacocoDebugUnitTestReport") {
    dependsOn(debugUnitTests)
    executionData(layout.buildDirectory.file("outputs/unit_test_code_coverage/debugUnitTest/testDebugUnitTest.exec"))
    classDirectories.from(
        fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
            exclude(
                "**/*_Impl*.class", "**/*\$\$serializer.class",
                "**/ComposableSingletons*.class", "**/R.class", "**/R\$*.class",
                "**/BuildConfig.class",
            )
        },
    )
    sourceDirectories.from("src/main/java")
    reports {
        html.required.set(true)
        html.outputLocation.set(layout.buildDirectory.dir("reports/jacoco/html"))
        xml.required.set(true)
        xml.outputLocation.set(layout.buildDirectory.file("reports/jacoco/report.xml"))
    }
}
