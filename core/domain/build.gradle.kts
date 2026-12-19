plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
    }
}

dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core) // Flow appears in the public interfaces
    implementation(libs.javax.inject)   // @Inject on use cases, no Hilt plugin needed
    implementation(libs.kotlinx.serialization.json)
}
