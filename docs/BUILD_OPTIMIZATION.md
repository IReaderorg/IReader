# Faster local builds

Run the wrapper from the repository root with JDK 21. On Windows, replace `./gradlew` with `.\gradlew.bat`. Pick one command for the work you're doing and reuse it between edits.

| Goal | Command |
| --- | --- |
| Standard Android debug APK | `./gradlew :android:assembleStandardDebug -PdevTarget=android` |
| English Android resources on an ARM64 phone | `./gradlew :android:assembleDevDebug -PdevTarget=android -PdevAbi=arm64-v8a` |
| Check a reader change on Android | `./gradlew :feature:reader:compileAndroidMain -PdevTarget=android` |
| Compile the desktop app | `./gradlew :desktop:compileKotlin -PdevTarget=desktop` |
| Run the desktop app | `./gradlew :desktop:run -PdevTarget=desktop` |
| Build both distributable files | `./gradlew :android:assembleStandardDebug :desktop:packageUberJarForCurrentOS` |

The `dev` flavor limits Android resource locales to English. For an x86-64 emulator, use `-PdevAbi=x86_64`. Omit the ABI filter when sharing an APK. Omit `devTarget` for cross-platform checks, publishing, and IDE syncs that need both apps. It filters app projects only. Shared Kotlin Multiplatform libraries still define their targets.

## Windows launcher

```powershell
.\scripts\Build-IReader.ps1
.\scripts\Build-IReader.ps1 -Both
.\scripts\Build-IReader.ps1 -LowResource
.\scripts\Build-IReader.ps1 :desktop:compileKotlin -PdevTarget=desktop
```

The default builds the standard debug APK with Gradle's normal daemon and parallelism settings. `-Both` adds the desktop JAR. `-LowResource` trades speed for a single Gradle worker, low priority, and a single-use JVM with in-process Kotlin compilation. Combine the two switches to build both artifacts under those limits.

## Measure the change

1. Run the same tasks once to download dependencies and warm up the daemons. Keep the JDK, source revision, variant, machine settings and network mode consistent across comparisons.
2. Add `--profile` and repeat unchanged three times. Compare median elapsed time and check for configuration-cache reuse. Open the HTML in `build/reports/profile/` to see which tasks ran.
3. Change a method body between runs to measure incremental compilation. To investigate full recompilations in PowerShell, run `.\scripts\Build-IReader.ps1 :domain:compileAndroidMain '-Pkotlin.build.report.output=file'`. Quote the dotted option so PowerShell passes it as one argument. Reports appear in `build/reports/kotlin-build/`.
4. Measure forced work separately with `--rerun-tasks`. This bypasses up-to-date checks and leaves the dependency cache in place. Avoid routine `clean` calls during development.

Use [Android's profiling guide](https://developer.android.com/build/profile-your-build) for repeatable scenarios and [Kotlin build reports](https://kotlinlang.org/docs/gradle-compilation-and-caches.html#build-reports) to investigate compilation.

## Common Kotlin edits

IReader uses Kotlin 2.5's [experimental incremental compilation of common sources](https://kotlinlang.org/docs/whatsnew25.html#incremental-compilation-of-common-code-for-jvm-targets) for Android and JVM. Ordinary incremental compilation can still rebuild an entire module after a `commonMain` change (KT-62686). Changing this setting requires a first rebuild to initialize the compiler caches.

If an incremental build disagrees with a fresh build, compare the same tasks with `--rerun-tasks` and then with `'-Pkotlin.jvm.enableIncrementalCompilationOfCommonSources=false'`. The latter restores Kotlin's default behavior for that invocation.

## Adding new dependencies

Use the version catalogs in `gradle/`. Declare a direct `implementation` dependency in the module that uses a library. Use `api` when consumers need the types in public signatures. Check both app targets after narrowing an existing export. See [Gradle's dependency guidance](https://docs.gradle.org/current/userguide/java_library_plugin.html#sec:java_library_recognizing_dependencies).

## Troubleshooting

- If Gradle recalculates the task graph, check the reason at the start of the log. Different task requests have different [configuration cache keys](https://docs.gradle.org/current/userguide/configuration_cache.html). Fix problems reported in `build/reports/configuration-cache/` before relying on reuse.
- For a memory-constrained machine, try `--max-workers=2` before increasing heaps. Machine-wide overrides go in `GRADLE_USER_HOME/gradle.properties` (normally `~/.gradle/gradle.properties`). See the [example](../config/examples/gradle-user-home.properties.template) and [property precedence](https://docs.gradle.org/current/userguide/build_environment.html). Use `-P` flags for project-specific settings.
- If offline dependency resolution fails, repeat the same command online once to populate the cache.
- Keep translation resources enabled. The generated public `Res` class is required by the UI. Debug builds already use static version metadata.
