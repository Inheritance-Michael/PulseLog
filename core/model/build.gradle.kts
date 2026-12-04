plugins {
    kotlin("jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

dependencies {
    // Pure Kotlin domain models (Zero Android dependencies)
    implementation(libs.kotlinx.coroutines.core)
}
