import org.gradle.api.DefaultTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Copy
import org.gradle.api.tasks.Exec
import org.gradle.api.tasks.InputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.bundling.Jar
import org.gradle.api.tasks.bundling.Zip
import org.gradle.internal.os.OperatingSystem
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Extracts desktop distribution/packaging helpers (Windows launcher, native library verification,
 * AppImage & zsync delta updates, ZIP64 setup) out of `desktop/build.gradle.kts`.
 */
class IReaderDesktopPackagingConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        val packageTasksWithWindowsLauncher = setOf(
            "packageDeb",
            "packageDmg",
            "packageExe",
            "packageMsi",
            "packageRpm",
            "packageDistributionForCurrentOS",
            "packageUberJarForCurrentOS",
            "packageReleaseDeb",
            "packageReleaseDmg",
            "packageReleaseExe",
            "packageReleaseMsi",
            "packageReleaseRpm",
            "packageReleaseDistributionForCurrentOS",
            "packageReleaseUberJarForCurrentOS",
        )
        tasks.matching { it.name in packageTasksWithWindowsLauncher }.configureEach {
            dependsOn("createWindowsLauncher")
        }

        tasks.register<Copy>("createWindowsLauncher") {
            group = "build"
            description = "Creates a Windows batch file to check Java installation and launch the app"

            val buildDir = layout.buildDirectory
            from(layout.projectDirectory.file("src/main/resources/launch_template.bat"))
            into(buildDir.dir("compose/binaries/main"))
            rename { "IReader_launcher.bat" }

            val content = """
@echo off
echo Checking Java installation...
java -version 2>NUL
if %ERRORLEVEL% NEQ 0 (
    echo Java is not installed or not in the PATH.
    echo Please install Java 17 or later from https://adoptium.net/
    echo or use the standalone version of IReader with packaged JRE.
    pause
    exit /b 1
)

echo Starting IReader...
start javaw -Xmx2G -noverify -jar IReader.jar
exit /b 0
""".trimStart()

            doFirst {
                val outDir = buildDir.get().asFile.resolve("compose/binaries/main")
                outDir.mkdirs()
                outDir.resolve("IReader_launcher.bat").writeText(content)
            }
        }

        tasks.register<VerifyNativeLibrariesTask>("verifyNativeLibraries") {
            group = "verification"
            description = "Verifies that Piper TTS native libraries are present in resources"
            nativeDir.set(layout.projectDirectory.dir("src/main/resources/native"))
        }

        tasks.matching { it.name.startsWith("package") || it.name.startsWith("createDistributable") }.configureEach {
            dependsOn("verifyNativeLibraries")
        }

        tasks.withType<Jar>().configureEach {
            isZip64 = true
            if (name.endsWith("UberJarForCurrentOS")) {
                exclude("META-INF/*.SF", "META-INF/*.RSA", "META-INF/*.DSA", "META-INF/*.EC")
            }
        }

        tasks.withType<Zip>().configureEach {
            isZip64 = true
        }

        tasks.register<Exec>("buildAppImage") {
            group = "distribution"
            description = "Builds AppImage with embedded update information for delta updates"
            dependsOn("packageUberJarForCurrentOS")

            onlyIf { OperatingSystem.current().isLinux }

            val buildDir = layout.buildDirectory
            val projectDir = layout.projectDirectory
            val versionName = ProjectConfig.versionName
            val appImageDir = buildDir.get().asFile.resolve("appimage")
            val appDir = appImageDir.resolve("IReader.AppDir")
            val outputAppImage = buildDir.get().asFile.resolve("compose/binaries/main/IReader-x86_64.AppImage")
            val updateChannel = providers.gradleProperty("appimage.update.channel").orElse("latest").get()
            val updateInfo = "gh-releases-zsync|IReaderorg|IReader|$updateChannel|IReader-x86_64.AppImage.zsync"

            environment("ARCH", "x86_64")

            doFirst {
                outputAppImage.parentFile.mkdirs()
                val appimagetoolPath = "/usr/local/bin/appimagetool"
                val appimagetoolExtracted = buildDir.get().asFile.resolve("appimagetool-extracted/AppRun")

                if (!File(appimagetoolPath).exists() && !appimagetoolExtracted.exists()) {
                    val appimagetoolAppImage = buildDir.get().asFile.resolve("appimagetool.AppImage")
                    ProcessBuilder(
                        "wget", "-O", appimagetoolAppImage.absolutePath,
                        "https://github.com/AppImage/AppImageKit/releases/download/continuous/appimagetool-x86_64.AppImage",
                    ).inheritIO().start().waitFor()
                    appimagetoolAppImage.setExecutable(true)
                    ProcessBuilder(appimagetoolAppImage.absolutePath, "--appimage-extract")
                        .directory(buildDir.get().asFile)
                        .inheritIO()
                        .start()
                        .waitFor()
                    buildDir.get().asFile.resolve("squashfs-root")
                        .renameTo(buildDir.get().asFile.resolve("appimagetool-extracted"))
                }

                val appimagetoolCmd = when {
                    appimagetoolExtracted.exists() -> appimagetoolExtracted.absolutePath
                    File("/opt/appimagetool/AppRun").exists() -> "/opt/appimagetool/AppRun"
                    File(appimagetoolPath).exists() -> {
                        val file = File(appimagetoolPath)
                        if (file.canonicalPath.contains("/opt/appimagetool")) {
                            file.absolutePath
                        } else {
                            ProcessBuilder(file.absolutePath, "--appimage-extract")
                                .directory(buildDir.get().asFile)
                                .inheritIO()
                                .start()
                                .waitFor()
                            buildDir.get().asFile.resolve("squashfs-root")
                                .renameTo(buildDir.get().asFile.resolve("appimagetool-extracted"))
                            appimagetoolExtracted.absolutePath
                        }
                    }
                    else -> "appimagetool"
                }

                commandLine = listOf(
                    appimagetoolCmd,
                    "--no-appstream",
                    "--updateinformation", updateInfo,
                    appDir.absolutePath,
                    outputAppImage.absolutePath,
                )

                appDir.mkdirs()
                appDir.resolve("usr/bin").mkdirs()
                appDir.resolve("usr/share/applications").mkdirs()
                appDir.resolve("usr/share/icons/hicolor/256x256/apps").mkdirs()

                val jarFile = buildDir.get().asFile.resolve("compose/jars/IReader-linux-x64-$versionName.jar")
                if (jarFile.exists()) {
                    jarFile.copyTo(appDir.resolve("usr/bin/IReader.jar"), overwrite = true)
                }

                val appRun = appDir.resolve("AppRun")
                appRun.writeText(
                    """
                    #!/bin/sh
                    SELF=${'$'}(readlink -f "${'$'}0")
                    HERE=${'$'}{SELF%/*}
                    export PATH="${'$'}HERE/usr/bin:${'$'}PATH"
                    export LD_LIBRARY_PATH="${'$'}HERE/usr/lib:${'$'}LD_LIBRARY_PATH"
                    cd "${'$'}HERE/usr/bin"
                    exec java -Xmx2G -noverify -jar "${'$'}HERE/usr/bin/IReader.jar" "${'$'}@"
                    """.trimIndent(),
                )
                appRun.setExecutable(true)

                appDir.resolve("ireader.desktop").writeText(
                    """
                    [Desktop Entry]
                    Name=IReader
                    Comment=A novel reader application with TTS support
                    Exec=ireader
                    Icon=ireader
                    Type=Application
                    Categories=Office;
                    MimeType=application/epub+zip;application/x-mobipocket-ebook;application/pdf;text/plain;
                    Terminal=false
                    X-AppImage-Version=$versionName
                    """.trimIndent(),
                )

                val iconSource = projectDir.asFile.resolve("src/main/resources/icon.png")
                if (iconSource.exists()) {
                    iconSource.copyTo(appDir.resolve("usr/share/icons/hicolor/256x256/apps/ireader.png"), overwrite = true)
                    iconSource.copyTo(appDir.resolve("ireader.png"), overwrite = true)
                }

                val dirIcon = appDir.resolve(".DirIcon")
                if (!dirIcon.exists()) {
                    Files.createSymbolicLink(dirIcon.toPath(), Paths.get("ireader.png"))
                }
            }
        }

        tasks.register<Exec>("buildAppImageWithZsync") {
            group = "distribution"
            description = "Builds AppImage and generates .zsync file for delta updates"
            dependsOn("buildAppImage")
            onlyIf { OperatingSystem.current().isLinux }

            val outputAppImage = layout.buildDirectory.map { it.asFile.resolve("compose/binaries/main/IReader-x86_64.AppImage") }
            val zsyncFile = outputAppImage.map { File("${it.absolutePath}.zsync") }

            commandLine(
                "zsyncmake",
                "-u", outputAppImage.get().name,
                "-o", zsyncFile.get().absolutePath,
                outputAppImage.get().absolutePath,
            )
        }

        tasks.register<Exec>("verifyAppImageUpdateInfo") {
            group = "verification"
            description = "Verifies that AppImage has update information embedded"
            val outputAppImage = layout.buildDirectory.map { it.asFile.resolve("compose/binaries/main/IReader-x86_64.AppImage") }
            onlyIf { OperatingSystem.current().isLinux && outputAppImage.get().exists() }
            doFirst {
                commandLine("appimageupdatetool", "--check-for-update", outputAppImage.get().absolutePath)
            }
        }

        tasks.register("testAppImageDeltaUpdate") {
            group = "verification"
            description = "Tests AppImage delta update mechanism"
            dependsOn("buildAppImageWithZsync")
            val buildDir = layout.buildDirectory
            doLast {
                val outputAppImage = buildDir.get().asFile.resolve("compose/binaries/main/IReader-x86_64.AppImage")
                val zsyncFile = File("${outputAppImage.absolutePath}.zsync")
                if (outputAppImage.exists() && zsyncFile.exists()) {
                    logger.lifecycle("AppImage size: ${outputAppImage.length() / 1024 / 1024} MB, Zsync: ${zsyncFile.length() / 1024} KB")
                } else {
                    logger.warn("AppImage or zsync file not found. Run './gradlew buildAppImageWithZsync' first.")
                }
            }
        }

        val appImageDistributionTasks = setOf("packageDistributionForCurrentOS", "packageReleaseDistributionForCurrentOS")
        tasks.matching { it.name in appImageDistributionTasks }.configureEach {
            finalizedBy("buildAppImageWithZsync")
        }
    }
}

abstract class VerifyNativeLibrariesTask : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val nativeDir: DirectoryProperty

    @TaskAction
    fun verify() {
        val nativeDirFile = nativeDir.get().asFile
        val platforms = listOf("windows-x64", "macos-x64", "macos-arm64", "linux-x64")
        val requiredLibs = mapOf(
            "windows-x64" to listOf("piper_jni.dll", "onnxruntime.dll"),
            "macos-x64" to listOf("libpiper_jni.dylib", "libonnxruntime.dylib"),
            "macos-arm64" to listOf("libpiper_jni.dylib", "libonnxruntime.dylib"),
            "linux-x64" to listOf("libpiper_jni.so", "libonnxruntime.so"),
        )
        var allPresent = true
        platforms.forEach { platform ->
            val platformDir = nativeDirFile.resolve(platform)
            requiredLibs[platform]?.forEach { lib ->
                val libFile = platformDir.resolve(lib)
                if (!libFile.exists()) allPresent = false
            }
        }
        if (!allPresent) {
            logger.warn("Some Piper TTS native libraries are missing; Piper TTS will fall back to simulation mode.")
        } else {
            logger.lifecycle("All native libraries are present")
        }
    }
}
