package com.huntersystem.app

import org.junit.Assert.*
import org.junit.Test

class HunterShardFieldTest {
    @Test fun approvedUniformDistributionAndMotion() {
        assertEquals(144,hunterShards.size)
        assertEquals(110,hunterWindowShards.size)
        for ((field,cols,rows) in listOf(Triple(hunterShards,12,12),Triple(hunterWindowShards,10,11))) {
            assertEquals(cols*rows,field.map { (it.x*cols).toInt() to (it.y*rows).toInt() }.toSet().size)
            val shard=field.first().copy(y=.6f)
            assertTrue(shard.pose(1f,true,false).y<shard.pose(0f,true,false).y)
        }
    }
    @Test fun wrapsAndFadesInBothThemesForLongSessions() {
        for (shard in hunterShards+hunterWindowShards) for (light in listOf(true,false))
            for (seconds in listOf(0f,.5f,10f,60f,600f,7200f,86400f)) {
                val frame=shard.pose(seconds,light,false)
                assertTrue(frame.x in 0f..1f && frame.y in 0f..1f)
                assertTrue(frame.radius>0f && frame.angleRadians.isFinite())
                assertTrue(frame.opacity in 0f..(if(light).46f else .39f))
                assertEquals(frame.radius*1.18f,shard.pose(seconds,light,true).radius,.0001f)
            }
        assertEquals(0f,hunterShards.first().copy(y=0f).pose(0f,true,false).opacity,.0001f)
    }
}
