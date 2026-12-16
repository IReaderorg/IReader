# Build the standard Android debug APK by default, or pass explicit Gradle tasks.
$ErrorActionPreference = 'Stop'
# -Both also packages Desktop. -LowResource preserves a serial, single-use JVM.
$tasks = @($args | Where-Object { $_ -notin '-LowResource', '-Both' })
if ($args -contains '-Both') {
    $tasks = @(':android:assembleStandardDebug', ':desktop:packageUberJarForCurrentOS') + $tasks
} elseif (!$tasks.Count) {
    $tasks = ':android:assembleStandardDebug', '-PdevTarget=android'
}
$javaHome = $env:JAVA_HOME
$javaOptions = $env:JAVA_TOOL_OPTIONS
Push-Location (Split-Path -Parent $PSScriptRoot)
try {
    if (!$javaHome -or !(Test-Path -LiteralPath "$javaHome\lib\jvm.cfg")) {
        # Use the toolchain provisioned by Gradle when the shell has no working JDK.
        $gradleHome = if ($env:GRADLE_USER_HOME) { $env:GRADLE_USER_HOME } else { "$HOME\.gradle" }
        $java = Get-ChildItem "$gradleHome\jdks\eclipse_adoptium-21-*-windows.*\bin\java.exe" -File -ErrorAction SilentlyContinue |
            Select-Object -First 1
        if ($java) { $env:JAVA_HOME = $java.Directory.Parent.FullName }
    }
    if ($args -contains '-LowResource') {
        $env:JAVA_TOOL_OPTIONS = "$javaOptions -XX:ActiveProcessorCount=4".Trim()
        $tasks += @(
            '--no-daemon', '--max-workers=1', '--no-parallel', '--priority=low'
            '-Pkotlin.compiler.execution.strategy=in-process'
            '-Dorg.gradle.jvmargs=-Xmx5120m -XX:+UseG1GC -XX:MaxMetaspaceSize=1280m -XX:ActiveProcessorCount=4 -Dfile.encoding=UTF-8'
        )
    }
    & .\gradlew.bat @tasks
    $result = $LASTEXITCODE
} finally {
    $env:JAVA_HOME = $javaHome
    $env:JAVA_TOOL_OPTIONS = $javaOptions
    Pop-Location
}
exit $result
