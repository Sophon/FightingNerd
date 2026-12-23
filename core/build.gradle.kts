import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.androidLint)
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    jvm()

    android {
        namespace = "io.github.sophon.core"
        compileSdk = 36
        minSdk = 30

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }

        withHostTest {
        }

        withDeviceTest {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }
    val xcfName = "coreKit"

    iosX64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    iosSimulatorArm64 {
        binaries.framework {
            baseName = xcfName
        }
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.bundles.ktor)
                implementation(libs.ktor.cio)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.kotlin.date.time)

                api(libs.kotlin.logging)

                api(libs.koin.core)

                implementation(libs.sqldelight.coroutines)
            }
        }

        androidMain {
            dependencies {
                implementation(libs.ktor.android)
                implementation(libs.slf4j.api)
            }
        }

        iosMain {
            dependencies {
                implementation(libs.ktor.ios)
            }
        }

        jvmMain {
            dependencies {
                implementation(libs.ktor.cio)
                implementation(libs.ktor.okhttp)
                implementation(libs.slf4j.api)
            }
        }

        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.test.assertk)
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.mock)
        }

        jvmTest.dependencies {
            implementation(libs.junit)
            implementation(libs.kotlin.testJunit)
        }
    }
}
