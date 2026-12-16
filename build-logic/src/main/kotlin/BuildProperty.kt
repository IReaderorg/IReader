import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters
import java.util.Properties

// Track the selected value as a configuration input, even when the file or key is missing.
abstract class BuildProperty : ValueSource<String, BuildProperty.Parameters> {
    interface Parameters : ValueSourceParameters {
        val file: RegularFileProperty
        val key: Property<String>
    }

    override fun obtain(): String? {
        val file = parameters.file.asFile.get()
        if (!file.isFile) return null
        val properties = Properties()
        file.reader().use { properties.load(it) }
        return properties.getProperty(parameters.key.get())
    }
}

fun Project.rootFileProperty(fileName: String, key: String): String? {
    val file = isolated.rootProject.projectDirectory.file(fileName)
    return providers.of(BuildProperty::class.java) {
        parameters.file.set(file)
        parameters.key.set(key)
    }.orNull
}
