plugins {
    `java-library`
    alias(libs.plugins.kotlin.jvm)
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

dependencies {
    api(project(":core:model"))
    api(libs.kotlinx.coroutines.core)   // Flow appears in the public interfaces
    implementation(libs.javax.inject)   // @Inject on use cases, no Hilt plugin needed
}
