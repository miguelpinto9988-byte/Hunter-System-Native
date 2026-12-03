package com.huntersystem.app

import android.content.Context
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

/** Replacement must be real and the old download omitted. Vector analysis remains source-only. */
internal class RetiredDemoAudit(private val context: Context) {
    private val retired by lazy {
        val text = context.assets.open("monarca3d/retired.json").bufferedReader().use { it.readText() }
        val parsed = MonarcaDemoPosters.parse(text)
        assertEquals("Malformed retirement entries must not be ignored", JSONObject(text).length(), parsed.size)
        assertTrue("Expected both rollout pilots", parsed.keys.containsAll(setOf("new46-cableer90", "singletricep")))
        parsed
    }

    fun isRetired(id: String) = id in retired

    fun retiredVectorSource(exercise: Exercise): ExerciseMotion {
        val id = exercise.id
        val posters = retired.getValue(id)
        val replacement = checkNotNull(MonarcaDemoAssets.find(context, id)) { "$id missing exact 3D mapping" }
        val model = context.assets.open("monarca3d/models/${replacement.file}").bufferedReader().use { JSONObject(it.readText()) }
        val gltf = JSONObject(model.getString("json"))
        val animations = gltf.getJSONArray("animations")
        val exact = (0 until animations.length()).map(animations::getJSONObject)
            .singleOrNull { it.optString("name") == replacement.clip }
        assertTrue("$id mapped 3D animation has no channels", exact != null && exact.getJSONArray("channels").length() > 0)
        val parts = model.getJSONArray("parts")
        assertTrue("$id has no geometry/animation payload", parts.length() > 0 && model.getInt("bytes") > 0)
        val packs = model.getJSONArray("pack")
        assertEquals("$id must contain the two local pack references", 2, packs.length())
        val names = context.assets.list("monarca3d/chunks").orEmpty().toSet()
        for (i in 0 until packs.length()) {
            assertTrue("$id pack is not present offline", "${packs.getString(i)}.bin" in names)
        }
        val webps = posters.map { file ->
            context.assets.open("monarca3d/posters/$file").use { it.readBytes() }.also { data ->
                assertTrue("$id incomplete WebP poster $file", data.size > 64 &&
                    data.copyOfRange(0, 4).decodeToString() == "RIFF" &&
                    data.copyOfRange(8, 12).decodeToString() == "WEBP")
                val size = (4..7).sumOf { (data[it].toInt() and 255) shl ((it - 4) * 8) }
                assertEquals("$id truncated WebP poster $file", data.size, size + 8)
            }
        }
        assertTrue("$id storyboard positions must be distinct", !webps[0].contentEquals(webps[1]))
        assertNull("$id old vector demo still resolves from APK", ExerciseMotions.load(context, id))
        assertTrue("$id old motion is still packaged",
            context.assets.list("demos30").orEmpty().none { it == "$id.json" })
        // Keep the authored reference in the repository only, for the same technique tests.
        val path = "src/main/assets/demos30/$id.json"
        val source = checkNotNull(listOf(File(path), File("app", path)).firstOrNull(File::isFile)) {
            "$id has no source-only vector for the technique audit"
        }
        val legacy = ExerciseMotions.parse(JSONObject(source.readText()), "original", id)
        return legacy.copy(apparatus = ExerciseEquipmentPlan.forExercise(exercise, legacy))
    }
}
