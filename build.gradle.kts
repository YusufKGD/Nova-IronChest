import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

group = "kgd.ironchest"
version = "1.0.1"

plugins {
    alias(libs.plugins.kotlin)
    alias(libs.plugins.nova)
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.xenondevs.xyz/releases")
}

dependencies {
    implementation(libs.nova)
}

addon {
    name = "IronChest"
    version = project.version.toString()
    main = "kgd.ironchest.IronChest"
    authors = listOf("YusufKGD")
    description = "Scrollable, animated Iron Chests progression addon for Nova"
    prefix = "IronChest"

    val outDir = project.findProperty("outDir")
    if (outDir is String)
        destination.set(File(outDir))
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        optIn.addAll(
            "xyz.xenondevs.invui.ExperimentalReactiveApi",
            "xyz.xenondevs.invui.dsl.ExperimentalDslApi"
        )
    }
}

tasks {
    withType<KotlinCompile> {
        compilerOptions {
            jvmTarget = JvmTarget.JVM_25
        }
    }

    named<ProcessResources>("processResources") {
        into("META-INF") {
            from(rootProject.file("LICENSE"), rootProject.file("THIRD_PARTY_LICENSES.md"))
        }
    }
}

afterEvaluate {
    tasks.getByName<Jar>("jar") {
        archiveClassifier = ""
    }
}
