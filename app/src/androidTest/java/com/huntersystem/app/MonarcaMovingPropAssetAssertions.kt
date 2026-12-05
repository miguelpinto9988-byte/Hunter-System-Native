package com.huntersystem.app

import android.content.Context
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import kotlin.math.abs
import kotlin.math.sqrt
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

/** Reads the exact packed glTF, independently of the production renderer. */
internal object MonarcaMovingPropAssetAssertions {
    private data class Deadlift(
        val bodyTrack: String, val holdStart: Double?, val returnStart: Double, val returnEnd: Double,
    )

    fun assertBarbellDeadlift(
        context: Context, exerciseId: String, expectedSha: String, expectedTrackSha: String,
        expectedBodyTrack: String, top: Double, expectedDuration: Double,
        holdStart: Double?, returnStart: Double, returnEnd: Double,
    ) {
        require(exerciseId in setOf(
            "gym-dead-bb23", "gym-dead-bb23-pause23", "gym-dead-bb23-tempo23",
            "gym-sumo-bb23", "gym-sumo-bb23-pause23", "gym-sumo-bb23-tempo23",
        ))
        assertPackedContacts(context, exerciseId, expectedSha, expectedTrackSha, top, expectedDuration,
            Deadlift(expectedBodyTrack, holdStart, returnStart, returnEnd))
    }

    fun assertContacts(
        context: Context, exerciseId: String, expectedSha: String, expectedTrackSha: String,
        bottom: Double, expectedDuration: Double,
    ) = assertPackedContacts(context, exerciseId, expectedSha, expectedTrackSha, bottom, expectedDuration, null)

    private fun assertPackedContacts(
        context: Context, exerciseId: String, expectedSha: String, expectedTrackSha: String,
        bottom: Double, expectedDuration: Double, deadlift: Deadlift?,
    ) {
        val entry = checkNotNull(MonarcaDemoAssets.find(context, exerciseId))
        val descriptor = context.assets.open("monarca3d/models/${entry.file}").bufferedReader()
            .use { JSONObject(it.readText()) }
        val json = descriptor.getString("json")
        val rig = JSONObject(json)
        val body = ByteBuffer.allocate(descriptor.getInt("bytes")).order(ByteOrder.LITTLE_ENDIAN)
        val chunks = descriptor.getJSONArray("pack").objects { key: String ->
            context.assets.open("monarca3d/chunks/$key.bin").use { it.readBytes() }
        }
        descriptor.getJSONArray("parts").objects { piece: JSONArray ->
            body.position(piece.getInt(0))
            body.put(chunks[piece.getInt(1)], piece.getInt(2), piece.getInt(3))
        }
        val header = json.toByteArray(Charsets.UTF_8)
        val fullDigest = MessageDigest.getInstance("SHA-256")
        fullDigest.update(ByteBuffer.allocate(20).order(ByteOrder.LITTLE_ENDIAN)
            .put("glTF".toByteArray(Charsets.US_ASCII)).putInt(2).putInt(28 + header.size + body.capacity())
            .putInt(header.size).put("JSON".toByteArray(Charsets.US_ASCII)).array())
        fullDigest.update(header)
        fullDigest.update(ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN)
            .putInt(body.capacity()).put(byteArrayOf(66, 73, 78, 0)).array())
        assertEquals(exerciseId, expectedSha, hex(fullDigest.digest(body.array())))

        val nodes = rig.getJSONArray("nodes").objects { n: JSONObject -> n }
        val byName = nodes.mapIndexed { i, n -> n.getString("name") to i }.toMap()
        val parent = mutableMapOf<Int, Int>()
        nodes.forEachIndexed { i, n ->
            n.optJSONArray("children")?.objects { child: Int -> parent[child] = i }
        }
        val overhead = exerciseId == "new46-overheadsquat"
        val sumo = exerciseId.startsWith("gym-sumo-bb23")
        val prop = byName.getValue(when {
            deadlift != null -> if (sumo) "sumo_deadlift_bar" else "deadlift_bar"
            overhead -> "ohs_bar"
            else -> "dbsumo_load"
        })
        assertEquals("independent skeleton branch", parent[byName.getValue("root")], parent[prop])
        val gear = nodes.filter { node ->
            val name = node.getString("name")
            if (deadlift == null) name.startsWith(if (overhead) "Barra " else "Carga Sumo")
            else listOf("Barra eje", "Aro disco jade", "Aro seguro", "Disco visible").any(name::startsWith)
        }
        assertEquals(exerciseId, if (deadlift != null) 7 else if (overhead) 9 else 4, gear.size)
        for (it in gear) {
            assertTrue(it.has("mesh"))
            val skin = rig.getJSONArray("skins").getJSONObject(it.getInt("skin"))
            assertTrue(skin.getJSONArray("joints").objects { i: Int -> i }.contains(prop))
        }
        val clip = rig.getJSONArray("animations").objects { a: JSONObject -> a }
            .single { it.getString("name") == entry.clip }
        val samplers = clip.getJSONArray("samplers")
        val tracks = clip.getJSONArray("channels").objects { channel: JSONObject ->
            val target = channel.getJSONObject("target")
            (target.getInt("node") to target.getString("path")) to samplers.getJSONObject(channel.getInt("sampler"))
        }.toMap()
        assertEquals(setOf("translation", "rotation", "scale"), tracks.keys.filter { it.first == prop }.map { it.second }.toSet())
        val accessors = rig.getJSONArray("accessors")
        val views = rig.getJSONArray("bufferViews")
        fun values(index: Int): Values {
            val a = accessors.getJSONObject(index)
            assertEquals(5126, a.getInt("componentType"))
            val size = when (a.getString("type")) { "SCALAR" -> 1; "VEC3" -> 3; "VEC4" -> 4; else -> error("unexpected accessor") }
            val v = views.getJSONObject(a.getInt("bufferView"))
            return Values(body, a.getInt("count"), size, a.optInt("byteOffset") + v.optInt("byteOffset"),
                v.optInt("byteStride", size * 4))
        }
        val translation = checkNotNull(tracks[prop to "translation"])
        assertEquals("LINEAR", translation.optString("interpolation", "LINEAR"))
        val timeKeys = values(translation.getInt("input"))
        val propKeys = values(translation.getInt("output"))
        assertEquals(timeKeys.count, propKeys.count)
        assertTrue(timeKeys.count >= 120)
        assertEquals(expectedDuration, timeKeys.at(timeKeys.count - 1, 0).toDouble(), .04)
        fun digest(keys: Values): String {
            val trackDigest = MessageDigest.getInstance("SHA-256")
            for (index in 0 until keys.count) for (axis in 0..2) {
                val bits = keys.at(index, axis).toRawBits()
                for (shift in 0..24 step 8) trackDigest.update((bits ushr shift).toByte())
            }
            return hex(trackDigest.digest())
        }
        assertEquals(expectedTrackSha, digest(propKeys))
        if (deadlift != null) {
            val bodyTrack = checkNotNull(tracks[byName.getValue("root") to "translation"])
            assertEquals("independently authored torso path", deadlift.bodyTrack, digest(values(bodyTrack.getInt("output"))))
            assertTrue("bar track is distinct from torso path", expectedTrackSha != deadlift.bodyTrack)
        }
        fun nodeAt(node: Int, path: String, time: Double, fallback: DoubleArray): DoubleArray {
            val track = tracks[node to path]
            if (track == null) {
                return nodes[node].optJSONArray(path)?.let { a -> DoubleArray(a.length()) { a.getDouble(it) } } ?: fallback
            }
            val t = values(track.getInt("input"))
            val x = values(track.getInt("output"))
            val upper = (0 until t.count).firstOrNull { t.at(it, 0) > time } ?: t.count
            if (upper == 0) return x.row(0)
            if (upper == t.count || track.optString("interpolation") == "STEP") return x.row(upper - 1)
            val frac = (time - t.at(upper - 1, 0).toDouble()) / (t.at(upper, 0) - t.at(upper - 1, 0))
            val a = x.row(upper - 1)
            val b = x.row(upper)
            val sign = if (path == "rotation" && a.indices.sumOf { a[it] * b[it] } < 0.0) -1.0 else 1.0
            val ret = DoubleArray(a.size) { a[it] * (1 - frac) + b[it] * frac * sign }
            return if (path == "rotation") norm(ret) else ret
        }
        fun pose(time: Double): Map<Int, DoubleArray> {
            val cache = mutableMapOf<Int, DoubleArray>()
            fun matrix(i: Int): DoubleArray = cache.getOrPut(i) {
                val t = nodeAt(i, "translation", time, doubleArrayOf(0.0, 0.0, 0.0))
                val q = norm(nodeAt(i, "rotation", time, doubleArrayOf(0.0, 0.0, 0.0, 1.0)))
                val s = nodeAt(i, "scale", time, doubleArrayOf(1.0, 1.0, 1.0))
                val (x, y, z, w) = q
                val m = doubleArrayOf(
                    (1-2*(y*y+z*z))*s[0], (2*(x*y-z*w))*s[1], (2*(x*z+y*w))*s[2], t[0],
                    (2*(x*y+z*w))*s[0], (1-2*(x*x+z*z))*s[1], (2*(y*z-x*w))*s[2], t[1],
                    (2*(x*z-y*w))*s[0], (2*(y*z+x*w))*s[1], (1-2*(x*x+y*y))*s[2], t[2],
                    0.0, 0.0, 0.0, 1.0,
                )
                parent[i]?.let { par ->
                    val a = matrix(par)
                    DoubleArray(16) { j -> (0..3).sumOf { k -> a[j / 4 * 4 + k] * m[k * 4 + j % 4] } }
                } ?: m
            }
            listOf(prop, byName.getValue("finger3-2.L"), byName.getValue("finger3-2.R"),
                byName.getValue("foot.L"), byName.getValue("foot.R")).forEach { matrix(it) }
            return cache
        }
        fun center(mat: DoubleArray) = doubleArrayOf(mat[3], mat[7], mat[11])
        val hi = pose(0.0)
        val low = pose(bottom)
        val end = pose(expectedDuration)
        val hiProp = hi.getValue(prop)
        val lowProp = low.getValue(prop)
        val travel = if (deadlift != null) center(lowProp)[1] - center(hiProp)[1]
            else center(hiProp)[1] - center(lowProp)[1]
        assertEquals(if (deadlift != null) (if (sumo) .626 else .681) else if (overhead) .34094 else .36881, travel, .003)
        assertTrue("equipment returns to its original physical position", distance(center(hiProp), center(end.getValue(prop))) < .003)
        for (name in listOf("foot.L", "foot.R")) {
            val i = byName.getValue(name)
            assertTrue("stable anchored support ankle for $exerciseId / $name", distance(center(hi.getValue(i)), center(low.getValue(i))) < .006)
        }
        val shaftColumn = if (overhead || deadlift != null) 0 else 1
        fun contact(frame: Map<Int, DoubleArray>, guide: String): Pair<Double, Double> {
            val shape = frame.getValue(prop)
            val vector = center(frame.getValue(byName.getValue(guide))).zip(center(shape)) { a,b -> a-b }
            val unit = norm(doubleArrayOf(shape[shaftColumn], shape[4+shaftColumn], shape[8+shaftColumn]))
            val along = vector.indices.sumOf { vector[it] * unit[it] }
            val radial = sqrt(vector.indices.sumOf { i -> (vector[i] - unit[i] * along).let { it * it } })
            return along to radial
        }
        for (guide in listOf("finger3-2.L", "finger3-2.R")) {
            val a = contact(hi, guide)
            val b = contact(low, guide)
            assertTrue("continuous radial hand contact for $exerciseId / $guide", maxOf(a.second, b.second) < .065)
            assertEquals("grip keeps its place on shaft", a.first, b.first, .008)
            assertEquals("hands do not drift off shaft", a.second, b.second, .008)
        }
        if (deadlift != null) {
            val plates = gear.filter { it.getString("name").startsWith("Disco visible") }
            assertEquals("both rigid plates", 2, plates.size)
            val meshes = rig.getJSONArray("meshes")
            fun plateMinY(frame: Map<Int, DoubleArray>): Double {
                val bar = frame.getValue(prop)
                // Exact source SHA pins a rigid plate bind pose around the level bar bone.
                return plates.minOf { plate ->
                    meshes.getJSONObject(plate.getInt("mesh")).getJSONArray("primitives").objects { primitive: JSONObject ->
                        val vertices = values(primitive.getJSONObject("attributes").getInt("POSITION"))
                        (0 until vertices.count).minOf { j ->
                            bar[4]*vertices.at(j,0) + bar[5]*vertices.at(j,1) + bar[6]*vertices.at(j,2) + bar[7]
                        }
                    }.min()
                }
            }
            for (frame in listOf(hi, low, end)) {
                assertEquals("level shaft throughout the deadlift", 0.0, frame.getValue(prop)[4], .025)
                val spacing = abs(contact(frame, "finger3-2.L").first - contact(frame, "finger3-2.R").first)
                assertEquals("outside versus inside grip", if (sumo) .24319 else .52919, spacing, .009)
            }
            assertEquals("plate floor contact at start", .0009, plateMinY(hi), .003)
            assertEquals("plate clear at the top", .0009 + travel, plateMinY(low), .003)
            assertEquals("plate floor contact on return", .0009, plateMinY(end), .003)
            val feet = distance(center(hi.getValue(byName.getValue("foot.L"))), center(hi.getValue(byName.getValue("foot.R"))))
            assertEquals("distinct stance", if (sumo) .74559 else .36159, feet, .008)
            deadlift.holdStart?.let { start ->
                val hold = listOf(start + .15, start + .9, start + 1.85).map { center(pose(it).getValue(prop))[1] }
                assertTrue("two-second plate plateau", hold.max() - hold.min() < .004)
                assertEquals("plate holds at full extension", center(lowProp)[1], hold[1], .004)
            }
            val toTop = center(pose(deadlift.returnStart).getValue(prop))[1]
            val toFloor = center(pose(deadlift.returnEnd).getValue(prop))[1]
            val halfway = center(pose((deadlift.returnStart + deadlift.returnEnd)/2).getValue(prop))[1]
            assertTrue("ordered descending trajectory", halfway < toTop-.03 && halfway > toFloor+.03)
            assertEquals("returns to calibrated floor height", center(hiProp)[1], toFloor, .005)
        }
        if (overhead) for (frame in listOf(hi, low)) {
            val spacing = abs(contact(frame, "finger3-2.L").first - contact(frame, "finger3-2.R").first)
            assertEquals("the wide bilateral grip remains in frame", .82319, spacing, .008)
            assertEquals("level overhead shaft", 0.0, frame.getValue(prop)[4], .03)
        }
    }

    private class Values(val body: ByteBuffer, val count: Int, val size: Int, val start: Int, val stride: Int) {
        fun at(i: Int, j: Int): Float = body.getFloat(start + i * stride + j * 4)
        fun row(i: Int) = DoubleArray(size) { j -> at(i, j).toDouble() }
    }

    private fun norm(a: DoubleArray): DoubleArray {
        val length = sqrt(a.sumOf { it * it })
        require(length > 0.0)
        return a.map { it / length }.toDoubleArray()
    }

    private fun distance(a: DoubleArray, b: DoubleArray) = sqrt(a.indices.sumOf { (a[it] - b[it]).let { x -> x * x } })
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it.toInt() and 255) }
    private inline fun <reified T, R> JSONArray.objects(crossinline transform: (T) -> R): List<R> =
        List(length()) { i -> transform(get(i) as T) }
}
