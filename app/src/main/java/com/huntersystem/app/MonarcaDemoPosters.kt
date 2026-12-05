package com.huntersystem.app

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.util.WeakHashMap

internal object MonarcaDemoPosters {
    private const val DIR = "monarca3d/posters/"
    private const val MAX_SOURCE_SIDE = 4096
    private const val MAX_DECODED_SIDE = 720
    private val safeName = Regex("[A-Za-z0-9_-]{1,120}\\.webp")
    private val index = WeakHashMap<Context, Map<String, List<String>>>()
    private val checked = WeakHashMap<Context, MutableMap<String, List<String>?>>()

    fun parse(text: String): Map<String, List<String>> {
        val rows = JSONObject(text)
        return rows.keys().asSequence().mapNotNull { id ->
            val entry = rows.optJSONArray(id) ?: return@mapNotNull null
            if (id.isBlank() || entry.length() != 2) return@mapNotNull null
            val files = listOf(entry.optString(0), entry.optString(1))
            if (files.distinct().size == 2 && files.all(safeName::matches)) id to files else null
        }.toMap()
    }

    private fun bounds(context: Context, name: String): BitmapFactory.Options? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.assets.open(DIR + name).use { BitmapFactory.decodeStream(it, null, bounds) }
        bounds.takeIf {
            it.outMimeType == "image/webp" &&
                it.outWidth in 16..MAX_SOURCE_SIDE && it.outHeight in 16..MAX_SOURCE_SIDE
        }
    }.getOrNull()

    @Synchronized
    fun find(context: Context, id: String): List<String>? {
        val app = context.applicationContext
        val files = index.getOrPut(app) {
            fun manifest(name: String) = runCatching {
                app.assets.open("monarca3d/$name").bufferedReader().use { parse(it.readText()) }
            }.getOrDefault(emptyMap())
            // Extra static frames do not authorize retirement of a motion asset.
            // Keep individually reviewed historical poster pairs authoritative.
            manifest("posters-index.json") + manifest("retired.json")
        }[id] ?: return null
        val results = checked.getOrPut(app) { HashMap() }
        if (id !in results) results[id] = files.takeIf { it.all { name -> bounds(app, name) != null } }
        return results[id]
    }

    fun load(context: Context, files: List<String>): List<ImageBitmap>? {
        return runCatching {
            files.map { name ->
                check(safeName.matches(name))
                val bounds = checkNotNull(bounds(context, name))
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > MAX_DECODED_SIDE) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                checkNotNull(context.assets.open(DIR + name).use { BitmapFactory.decodeStream(it, null, options) })
                    .asImageBitmap()
            }
        }.getOrNull()
    }
}

@Composable
internal fun MonarcaDemoStoryboard(
    files: List<String>, exerciseName: String, mirror: Boolean, thumbnail: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val frames by produceState<List<ImageBitmap>?>(null, context, files) {
        value = withContext(Dispatchers.IO) { MonarcaDemoPosters.load(context, files) }
    }
    val images = frames ?: return
    Row(modifier.fillMaxSize().paddingForPosters(thumbnail), horizontalArrangement = Arrangement.spacedBy(if (thumbnail) 1.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        images.forEachIndexed { index, image ->
            val label = if (index == 0) "Inicio" else "Punto de control"
            Column(Modifier.weight(1f).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Image(image, contentDescription = "Demostración estática: $exerciseName. $label.",
                    modifier = Modifier.weight(1f, fill = false).fillMaxWidth().graphicsLayer {
                        scaleX = if (mirror) -1f else 1f
                    }, contentScale = ContentScale.Fit)
                if (!thumbnail) HText(label, size = 13, color = LocalHunter.current.muted)
            }
        }
    }
}

private fun Modifier.paddingForPosters(thumbnail: Boolean): Modifier = if (thumbnail) this else
    this.then(Modifier.padding(8.dp))
