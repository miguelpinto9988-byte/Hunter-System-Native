package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test

class HunterShardFieldTest {
    @Test fun approvedDistributionAndDepth() {
        assertEquals(72, hunterShards.size)
        assertEquals(listOf(28,26,18), HunterShardDepth.entries.map { depth -> hunterShards.count { it.depth == depth } })
        val reference = hunterShards.first()
        val depths = HunterShardDepth.entries.map { reference.copy(depth = it).pose(0f, false, false) }
        assertTrue(depths[0].radius < depths[1].radius && depths[1].radius < depths[2].radius)
        for (depth in HunterShardDepth.entries) {
            val near = reference.copy(y = .6f, depth = depth)
            assertTrue(near.pose(1f, true, false).y < near.pose(0f, true, false).y)
        }
    }
    @Test fun wrapsAndFadesInBothThemesForLongSessions() {
        for (shard in hunterShards) for (light in listOf(true, false)) for (seconds in listOf(0f,.5f,10f,60f,600f,7200f,86400f)) {
            val frame = shard.pose(seconds, light, false)
            assertTrue(frame.x in 0f..1f && frame.y in 0f..1f)
            assertTrue(frame.radius > 0f && frame.angleRadians.isFinite())
            assertTrue(frame.opacity in 0f..(if(light) shard.depth.lightOpacity else shard.depth.darkOpacity))
            assertEquals(frame.radius * 1.25f, shard.pose(seconds, light, true).radius, .0001f)
        }
        val atEdge = hunterShards.first().copy(y=0f).pose(0f,true,false)
        assertEquals(0f, atEdge.opacity, .0001f)
    }
}
