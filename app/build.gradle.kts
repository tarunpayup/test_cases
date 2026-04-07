import javax.xml.parsers.DocumentBuilderFactory


plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.user_play"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.user_play"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    testImplementation(libs.robolectric)
}


tasks.withType<Test>().configureEach {
    finalizedBy("generateJsonReport")
}

tasks.register("generateJsonReport") {
    doLast {
        val resultsDir = layout.buildDirectory.dir("test-results/testDebugUnitTest").get().asFile
        val outputFile = layout.buildDirectory.file("test-results/results.json").get().asFile

        val testCases = mutableListOf<Map<String, String>>()

        resultsDir.listFiles()?.forEach { file ->
            if (file.name.endsWith(".xml")) {
                val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                val nodes = doc.getElementsByTagName("testcase")

                for (i in 0 until nodes.length) {
                    val node = nodes.item(i)
                    val name = node.attributes.getNamedItem("name").nodeValue

                    val failed = node.childNodes.let { children ->
                        (0 until children.length).any {
                            children.item(it).nodeName == "failure"
                        }
                    }

                    testCases.add(
                        mapOf(
                            "name" to name,
                            "status" to if (failed) "failed" else "passed"
                        )
                    )
                }
            }
        }

        val json = buildString {
            append("{\n  \"tests\": ${testCases.size},\n  \"testCases\": [\n")
            append(testCases.joinToString(",\n") {
                "    { \"name\": \"${it["name"]}\", \"status\": \"${it["status"]}\" }"
            })
            append("\n  ]\n}")
        }

        outputFile.writeText(json)
        println("✅ JSON report generated at: ${outputFile.absolutePath}")
    }
}