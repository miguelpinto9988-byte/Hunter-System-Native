package com.huntersystem.app

import kotlin.math.sin

/** Geometry and timing of the approved V3 atmosphere. No Android dependencies. */
internal enum class HunterShardDepth(val count: Int, val radiusScale: Float, val speedScale: Float,
    val drift: Float, val lightOpacity: Float, val darkOpacity: Float) {
    REAR(28, .86f, .8f, .026f, .70f, .83f),
    MIDDLE(26, 1.12f, 1.4f, .042f, .48f, .54f),
    FRONT(18, 1.42f, 1.85f, .055f, .43f, .48f)
}

internal data class HunterShard(val x: Float, val y: Float, val radius: Float, val phase: Float,
    val speed: Float, val colorIndex: Int, val direction: Int, val depth: HunterShardDepth)

internal data class HunterShardPose(val x: Float, val y: Float, val radius: Float,
    val angleRadians: Float, val opacity: Float)

private fun wrapShard(value: Float): Float = ((value % 1f) + 1f) % 1f

/** Same deterministic seed and distribution as the approved visual preview. */
internal val hunterShards: List<HunterShard> = run {
    var seed = 9175L
    fun next(): Float {
        seed = (seed * 1664525L + 1013904223L) and 0xffffffffL
        return (seed / 4294967296.0).toFloat()
    }
    var index = 0
    HunterShardDepth.entries.flatMap { depth ->
        List(depth.count) {
            HunterShard(next(), next(), 1.35f + next() * 3.45f, next() * 6.28f,
                .018f + next() * .020f, index++ % 3, if (next() < .5f) -1 else 1, depth)
        }
    }
}

internal fun HunterShard.pose(seconds: Float, light: Boolean, wide: Boolean): HunterShardPose {
    val t = wrapShard(y - seconds * speed * depth.speedScale)
    val fade = minOf(1f, t * 9f, (1f - t) * 9f)
    val pulse = .70f + .3f * sin(seconds * .72f + phase)
    return HunterShardPose(
        wrapShard(x + sin(seconds * .42f + phase) * depth.drift),
        t,
        radius * depth.radiusScale * if (wide) 1.25f else 1f,
        phase + seconds * (.16f + depth.ordinal * .09f) * direction,
        (if (light) depth.lightOpacity else depth.darkOpacity) * fade * pulse
    )
}
