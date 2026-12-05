package com.huntersystem.app

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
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

internal object GuidedNextIllustrations {
    private const val root = "monarca3d/up-next/"
    private val safeId = Regex("[A-Za-z0-9_-]{1,100}")
    private val indexes = WeakHashMap<Context, Set<String>>()

    fun parse(text: String): Set<String> {
        val json = JSONObject(text)
        return json.keys().asSequence().filter { id ->
            safeId.matches(id) && json.opt(id) == "$id.webp"
        }.toSet()
    }

    @Synchronized
    private fun includes(context: Context, id: String): Boolean {
        val app = context.applicationContext
        return id in indexes.getOrPut(app) {
            runCatching { app.assets.open(root + "index.json").bufferedReader().use { parse(it.readText()) } }
                .getOrDefault(emptySet())
        }
    }

    fun decode(context: Context, id: String): ImageBitmap? {
        if (!safeId.matches(id) || !includes(context, id)) return null
        return runCatching {
            context.assets.open(root + "$id.webp").use { BitmapFactory.decodeStream(it) }
                ?.takeIf { it.width == 384 && it.height == 256 }?.asImageBitmap()
        }.getOrNull()
    }
}

private sealed interface UpcomingImage {
    data object Loading : UpcomingImage
    data object Missing : UpcomingImage
    data class Ready(val image: ImageBitmap) : UpcomingImage
}

@Composable
internal fun GuidedNextIllustration(exercise: Exercise, mirror: Boolean, fallback: @Composable () -> Unit) {
    val context = LocalContext.current
    key(exercise.id) {
        val state by produceState<UpcomingImage>(UpcomingImage.Loading, context, exercise.id) {
            value = withContext(Dispatchers.IO) {
                GuidedNextIllustrations.decode(context, exercise.id)?.let { UpcomingImage.Ready(it) }
                    ?: UpcomingImage.Missing
            }
        }
        when (val current = state) {
            UpcomingImage.Loading -> Box(Modifier.fillMaxWidth().height(78.dp))
            UpcomingImage.Missing -> fallback()
            is UpcomingImage.Ready -> Image(
                bitmap = current.image,
                contentDescription = "Ilustración: ${exercise.name}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(78.dp).graphicsLayer { scaleX = if (mirror) -1f else 1f }
            )
        }
    }
}
