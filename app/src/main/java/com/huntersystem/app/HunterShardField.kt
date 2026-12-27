package com.huntersystem.app

import kotlin.math.sin

/** Approved V6: one background-only field, evenly seeded across each surface. */
internal data class HunterShard(
    val x: Float, val y: Float, val radius: Float, val phase: Float,
    val speed: Float, val colorIndex: Int, val direction: Int
)

internal data class HunterShardPose(
    val x: Float, val y: Float, val radius: Float, val angleRadians: Float, val opacity: Float
)

private fun wrapShard(value: Float): Float = ((value % 1f) + 1f) % 1f

internal fun hunterShardField(seedValue: Long, columns: Int, rows: Int): List<HunterShard> {
    var seed = seedValue
    fun next(): Float {
        seed = (seed * 1664525L + 1013904223L) and 0xffffffffL
        return (seed / 4294967296.0).toFloat()
    }
    return List(columns * rows) { index ->
        HunterShard(
            ((index % columns) + .13f + next() * .74f) / columns,
            ((index / columns) + .13f + next() * .74f) / rows,
            1.65f + next() * 3.55f, next() * 6.28f, .011f + next() * .012f,
            index % 3, if (next() < .5f) -1 else 1
        )
    }
}

internal val hunterShards = hunterShardField(9175L, 12, 12)
internal val hunterWindowShards = hunterShardField(4019L, 10, 11)

internal fun HunterShard.pose(seconds: Float, light: Boolean, wide: Boolean): HunterShardPose {
    val t = wrapShard(y - seconds * speed)
    val fade = minOf(1f, t * 8f, (1f - t) * 8f)
    val pulse = .76f + .24f * sin(seconds * .50f + phase)
    return HunterShardPose(
        wrapShard(x + sin(seconds * .22f + phase) * .022f),
        t,
        radius * (if (wide) 1.18f else 1f) * (if (light) 1.10f else 1f),
        phase + seconds * .09f * direction,
        (if (light) .46f else .39f) * fade * pulse
    )
}
