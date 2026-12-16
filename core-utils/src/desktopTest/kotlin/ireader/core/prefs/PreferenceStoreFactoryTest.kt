package ireader.core.prefs

import java.util.prefs.Preferences
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals

class PreferenceStoreFactoryTest {
    @Test
    fun reloadingPluginRetainsMigratedPreferences() {
        val home = createTempDirectory("ireader-prefs-").toFile()
        val name = home.name
        val legacy = Preferences.userRoot().node("org/ireader/$name")
        try {
            legacy.put("source", "Royal Road")
            val previous = System.setProperty("user.home", home.absolutePath)
            val factory = try {
                PreferenceStoreFactory()
            } finally {
                System.setProperty("user.home", previous)
            }

            val original = factory.create(name)
            assertEquals("Royal Road", original.getString("source").get())
            val reopened = factory.create(name)
            assertEquals("Royal Road", reopened.getString("source").get())
        } finally {
            legacy.removeNode()
            home.deleteRecursively()
        }
    }
}
