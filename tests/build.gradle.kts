plugins {
    kotlin("jvm") version "2.0.21"
}

repositories {
    mavenCentral()
}

sourceSets {
    main {
        kotlin.srcDir("../src/main/kotlin")
        kotlin.include("design/yuai/target/compose/YuaiBridgeClient.kt")
    }
}

dependencies {
    implementation("org.json:json:20240303")
    testImplementation(kotlin("test"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

tasks.test {
    useJUnitPlatform()
}
