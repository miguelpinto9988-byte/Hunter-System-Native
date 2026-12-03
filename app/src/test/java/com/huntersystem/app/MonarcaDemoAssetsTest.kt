package com.huntersystem.app

import android.net.Uri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MonarcaDemoAssetsTest {
    @Test fun usesOnlyExactCatalogIdAndClip() {
        val m = MonarcaDemoAssets.parse("""
            {"push":{"file":"pushups.json","clip":"Flexión normal"},
             "push-diamond":{"file":"pushups.json","clip":"Flexión diamante"}}
        """.trimIndent())
        assertEquals(MonarcaDemoEntry("pushups.json", "Flexión diamante"), m["push-diamond"])
        assertNull(m["push-diamond-extra"])
        assertNull(m["pushups"])
    }

    @Test fun rejectsMalformedAssetEntries() {
        val m = MonarcaDemoAssets.parse("""
            {"ok":{"file":"press-5.json","clip":"Press bilateral"},
             "missing":{"file":"press.json"},"traversal":{"file":"../press.json","clip":"X"},
             "path":{"file":"sub/press.json","clip":"X"},
             "header":{"file":"https://example.net/press.json","clip":"X"}}
        """.trimIndent())
        assertEquals(setOf("ok"), m.keys)
    }

    @Test fun allowsOnlyLocalViewerAndExactAssetPatterns() {
        fun asset(s: String) = MonarcaDemoAssets.asset(Uri.parse(s))
        val o = "https://monarca3d.local"
        assertEquals("monarca3d/viewer.html", asset("$o/viewer.html?file=press.json"))
        assertEquals("monarca3d/viewer.js", asset("$o/viewer.js"))
        assertEquals("monarca3d/models/press.json", asset("$o/models/press.json"))
        val hash = "a".repeat(64)
        assertEquals("monarca3d/chunks/$hash.bin", asset("$o/chunks/$hash.bin"))
        for (bad in listOf(
            "http://monarca3d.local/viewer.html", "file:///android_asset/monarca3d/viewer.html",
            "https://monarca3d.local:443/viewer.html", "https://monarca3d.local@outside.test/viewer.html",
            "https://outside.test@monarca3d.local/viewer.html", "https://outside.test/viewer.html",
            "$o/models/../index.json", "$o/models/%2e%2e/index.json", "$o/index.json",
            "$o/viewer.js?try=unsafe", "$o/viewer.js#fragment", "$o/chunks/short.bin"
        )) assertNull(bad, asset(bad))
    }

    @Test fun posterIndexRequiresTwoDistinctLocalWebPFilesAndExactExerciseId() {
        val parsed = MonarcaDemoPosters.parse("""
            {"a":["a-0.webp","a-1.webp"],
             "duplicate":["a-0.webp","a-0.webp"],
             "badPath":["../b-0.webp","b-1.webp"],
             "single":["c-0.webp"],
             "three":["d-0.webp","d-1.webp","d-2.webp"]}
        """.trimIndent())
        assertEquals(mapOf("a" to listOf("a-0.webp", "a-1.webp")), parsed)
        assertNull(parsed["a-variant"])
    }

    @Test fun parametersAreEncodedByUriBuilder() {
        val e = MonarcaDemoEntry("a.json", "Estiramiento & carga")
        val u = MonarcaDemoAssets.entryUri(e, playing = false, mirror = true)
        assertEquals(MonarcaDemoAssets.HOST, u.host)
        assertEquals("Estiramiento & carga", u.getQueryParameter("clip"))
        assertEquals("false", u.getQueryParameter("playing"))
        assertEquals("true", u.getQueryParameter("mirror"))
    }
}
