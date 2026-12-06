plugins {
    java
    eclipse
}

group = "net.meowsers.minecraft"
version = "rd-132211"

repositories {
    mavenCentral()
    maven {
        url = uri("https://libraries.minecraft.net")
        content { includeGroup("org.lwjgl.lwjgl") }
    }
}

java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

val natives by configurations.creating
val osName = System.getProperty("os.name").lowercase()
val nativePlatform = when {
    osName.contains("win") -> "windows"
    osName.contains("mac") -> "osx"
    else -> "linux"
}

// LWJGL 2 API is preserved; only Apple Silicon uses the compatible native rebuild.
val appleSilicon = osName.contains("mac") && System.getProperty("os.arch") in listOf("aarch64", "arm64")
val lwjglVersion = if (appleSilicon) "2.9.4-nightly-20150209" else "2.9.3"

dependencies {
    implementation("org.lwjgl.lwjgl:lwjgl:$lwjglVersion")
    implementation("org.lwjgl.lwjgl:lwjgl_util:$lwjglVersion")
    if (appleSilicon) {
        natives(files("libs/lwjgl-platform-2.9.4-nightly-20150209-natives-osx-arm64.jar"))
    } else {
        natives("org.lwjgl.lwjgl:lwjgl-platform:2.9.3:natives-$nativePlatform") {
            isTransitive = false
        }
    }
}

val nativeDirectory = layout.buildDirectory.dir("natives")
val extractNatives by tasks.registering(Sync::class) {
    from(provider { natives.map { zipTree(it) } })
    exclude("META-INF/**")
    into(nativeDirectory)
}

tasks.register<JavaExec>("run") {
    group = "application"
    description = "Run the original LWJGL 2 game with Java 21."
    javaLauncher.set(javaToolchains.launcherFor { languageVersion.set(JavaLanguageVersion.of(21)) })
    dependsOn(extractNatives, tasks.classes)
    mainClass.set("net.meowsers.minecraft.Minecraft")
    classpath = sourceSets.main.get().runtimeClasspath
    workingDir(layout.projectDirectory.dir("run"))
    systemProperty("org.lwjgl.librarypath", nativeDirectory.get().asFile.absolutePath)
    doFirst { workingDir.mkdirs() }
}

eclipse {
    project {
        name = "Minecraft"
        natures("org.eclipse.buildship.core.gradleprojectnature")
    }
    classpath {
        // Buildship resolves dependencies portably when importing the Gradle project.
        isDownloadSources = true
        containers("org.eclipse.buildship.core.gradleclasspathcontainer")
    }
}

tasks.wrapper {
    gradleVersion = "8.14.3"
    distributionType = Wrapper.DistributionType.BIN
    distributionSha256Sum = "bd71102213493060956ec229d946beee57158dbd89d0e62b91bca0fa2c5f3531"
}
