package org.ireader.app

import android.content.Context
import android.content.ContextWrapper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ireader.core.prefs.PreferenceStoreFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreferenceStoreFactoryTest {
    private fun factory(directory: String = "preference-store-test"): PreferenceStoreFactory {
        val app = ApplicationProvider.getApplicationContext<Context>()
        return PreferenceStoreFactory(object : ContextWrapper(app) {
            override fun getFilesDir() = cacheDir.resolve(directory)
        })
    }

    @Test
    fun reloadingPluginKeepsItsPreferences() {
        val factory = factory()
        val name = "js_plugin_royalroad_test"
        val expected = System.nanoTime().toString()
        factory.create(name).getString("page").set(expected)

        assertEquals(expected, factory.create(name).getString("page").get())
    }

    @Test
    fun concurrentFactoriesShareOneStoreOnlyForTheSameFile() = runBlocking {
        val stores = List(12) { index ->
            async(Dispatchers.Default) {
                val factory = factory()
                if (index % 2 == 0) factory.create("js_plugin", "parallel_test")
                else factory.create("js_plugin_parallel_test")
            }
        }.awaitAll()

        stores.forEach { assertSame(stores.first(), it) }
        assertNotSame(stores.first(), factory().create("js_plugin_other_test"))
        assertNotSame(stores.first(), factory("other-test-directory").create("js_plugin_parallel_test"))
    }
}
