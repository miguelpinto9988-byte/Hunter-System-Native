package com.huntersystem.app

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RetiredTrainerFeedTest {
    private val root = File("src/main")
    private fun source(name: String) = File(root, "java/com/huntersystem/app/$name.kt").readText()

    @Test fun retiredFeedHasNoVisibleRouteServiceOrScheduler() {
        val displayFiles = listOf("MonarchRoutinesV42", "Profile", "Supplement", "Overlays")
        for (name in displayFiles) {
            val content = source(name)
            for (retired in listOf("Entrenadores de referencia", "Fuentes y publicaciones",
                "\"creator\"", "\"creator-refresh\"", "CreatorFeedNative", "CreatorSyncJob")) {
                assertFalse("$name still contains $retired", retired in content)
            }
        }
        val manifest = File(root, "AndroidManifest.xml").readText()
        assertFalse("CreatorSyncJob" in manifest)
        assertFalse("CreatorSyncJob" in source("SystemServices"))
        assertTrue("cancelLegacyCreatorFeed(this)" in source("MainActivity"))
        assertTrue("ACTION_MY_PACKAGE_REPLACED" in source("HunterAlarms"))
        assertTrue("cancelLegacyCreatorFeed(context)" in source("HunterAlarms"))
        val defaults = JSONObject(File(root, "assets/default-state.json").readText())
        for (key in listOf("creatorData", "creatorAuto", "creatorSync", "creatorRoutines"))
            assertFalse("Seed retains $key", defaults.has(key))
        val editorial = JSONObject(File(root, "assets/editorial.json").readText())
        // Educational guide citations must survive removal of the publication feed.
        assertTrue((editorial.optJSONArray("guides")?.length() ?: 0) > 0)
        assertTrue((editorial.optJSONObject("sources")?.length() ?: 0) > 0)
        assertFalse(editorial.has("creators"))
        assertFalse(Regex("\"sources\"\\s*->").containsMatchIn(source("Overlays")))
    }

    @Test fun cancelOnlyOldPublicationJob() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scheduler = context.getSystemService(JobScheduler::class.java)
        val component = ComponentName(context, "com.huntersystem.app.CreatorSyncJob")
        for (id in listOf(2195, 2196))
            assertEquals(JobScheduler.RESULT_SUCCESS,
                scheduler.schedule(JobInfo.Builder(id, component).setMinimumLatency(1000).build()))
        cancelLegacyCreatorFeed(context)
        assertNull(scheduler.getPendingJob(2195))
        assertNotNull(scheduler.getPendingJob(2196))
        scheduler.cancel(2196)
    }
}
