plugins {
    id("java")
}

group = "io.github.bric3.daemon"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("net.bytebuddy:byte-buddy:1.18.1")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        // The bug starts reproducing when compiled from JDK 21 (JDK 20 passes)
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

val oracle8Launcher = javaToolchains.launcherFor {
    languageVersion = JavaLanguageVersion.of(8)
    vendor = JvmVendorSpec.ORACLE
}
val corretto8Launcher = javaToolchains.launcherFor {
    languageVersion = JavaLanguageVersion.of(8)
    vendor = JvmVendorSpec.AMAZON
}
val zulu8Launcher = javaToolchains.launcherFor {
    languageVersion = JavaLanguageVersion.of(8)
    vendor = JvmVendorSpec.AZUL
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(8)
//        sourceCompatibility = "8"
//        targetCompatibility = "8"
        // workaround for JDK-8170063 JDK-8058322, maybe JDK-8341145 in Oracle 8
//        options.compilerArgs.add("-parameters")
    }

    test {
        enabled = false
    }
    withType<Test>().configureEach {
        useJUnitPlatform()
    }
    val oracle8Tests by registering(Test::class) {
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        javaLauncher = oracle8Launcher
    }
    val corretto8Tests by registering(Test::class) {
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        javaLauncher = corretto8Launcher
    }
    val zulu8Tests by registering(Test::class) {
        testClassesDirs = sourceSets.test.get().output.classesDirs
        classpath = sourceSets.test.get().runtimeClasspath
        javaLauncher = zulu8Launcher
    }
    check {
        dependsOn(
            corretto8Tests,
            zulu8Tests,
            oracle8Tests,
        )
    }
}