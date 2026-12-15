package com.huntersystem.app

import java.util.Locale
import java.io.InputStream
import java.util.zip.ZipInputStream
import org.json.JSONObject

/** Read-only local evidence. Search retrieves passages, not training instructions
 * to execute. Only explicitly reviewed, bounded actions can influence ranking. */
internal class RoutineEvidenceBank(private val load: (String) -> String,
                                   private val openBinary: ((String)->InputStream?)? = null) {
    data class Hit(val id: String, val title: String, val topic: String, val passage: String,
                   val actions: Set<String>)
    private data class Document(val id:String,val title:String,val topic:String,
                                val terms:List<String>,val actions:Set<String>,val format:String,val scope:String)
    private val documents by lazy {
        runCatching { JSONObject(load("training_evidence/index.json")).a("documents").objects()
            .filter { it.s("id").matches(Regex("(PMC[0-9]+|BOOK_[A-Z0-9]+|THESIS_[A-Z0-9]+)")) && it.s("license") in setOf("CC BY 4.0","CC BY-SA 4.0") }
            .map { Document(it.s("id"),it.s("title"),it.s("topic"),it.a("terms").strings(),it.a("actions").strings().toSet(),it.s("format"),it.s("scope","general")) }
        }.getOrDefault(emptyList())
    }
    private val epubPage = Regex("EPUB/p[0-9]{4}\\.xhtml")
    private val paragraphBoundary = Regex("\\n[ \\t]*\\n")
    private val whitespace = Regex("\\s+")
    private val paragraphs = mutableMapOf<String,List<Pair<String,String>>>()
    @Synchronized fun search(topics:Set<String>,terms:Set<String> = emptySet(),limit:Int=4,scopes:Set<String>?=null):List<Hit> {
        val query=terms.map { it.lowercase(Locale.ROOT) }.filter{it.length>2}.distinct()
        return documents.filter{ d -> (scopes==null || d.scope in scopes) &&
            (d.topic in topics || query.isNotEmpty() && d.terms.any{q->q in query}) }
            .sortedByDescending{d->if(d.topic in topics) 10 + d.terms.count{it in query} else d.terms.count{it in query}}
            .take(limit.coerceIn(0,10)).mapNotNull { doc ->
                val lines=paragraphs.getOrPut(doc.id) {
                    runCatching {
                        val lines=if(doc.format=="epub")epubPassages(doc.id).asSequence()
                            else load("training_evidence/text/${doc.id}.txt").lineSequence()
                        lines
                        .filter{it.length>=80}.map{it to it.lowercase(Locale.ROOT)}.toList() }.getOrDefault(emptyList())
                }
                val words=(doc.terms+query).distinct()
                val match=lines.maxByOrNull{(_,lower)->words.count{it in lower}} ?:return@mapNotNull null
                Hit(doc.id,doc.title,doc.topic,match.first,doc.actions)
            }
    }
    private fun epubPassages(id:String):List<String> {
        val stream=openBinary?.invoke("training_evidence/epub/$id.epub")?:return emptyList()
        val output=mutableListOf<String>()
        var total=0
        ZipInputStream(stream).use { zip ->
            while(true) {
                val entry=zip.nextEntry?:break
                if(entry.isDirectory || !epubPage.matches(entry.name))continue
                val buffer=java.io.ByteArrayOutputStream()
                val chunk=ByteArray(4096)
                while(buffer.size()<=128*1024) {
                    val n=zip.read(chunk)
                    if(n<0)break
                    if(n==0)continue
                    buffer.write(chunk,0,n)
                }
                val bytes=buffer.toByteArray()
                total+=bytes.size
                if(bytes.size>128*1024 || total>4*1024*1024)return emptyList()
                val page=bytes.toString(Charsets.UTF_8)
                    .substringAfter("<pre", "").substringAfter(">","").substringBefore("</pre>")
                    .replace("&lt;","<").replace("&gt;",">").replace("&quot;","\"")
                    .replace("&#x27;","'").replace("&amp;","&")
                output+=page.split(paragraphBoundary).map{it.trim().replace(whitespace," ")}
            }
        }
        return output
    }
    // The bundled evidence and ranking queries are fixed. Cache the eight query
    // combinations, never a person's data or a routine recommendation.
    private val routineHits = mutableMapOf<Triple<Boolean,Boolean,Boolean>,List<Hit>>()

    @Synchronized fun forRoutine(age:Int,goal:String,rounds:Boolean):List<Hit> {
        if(age<18)return emptyList()
        val hypertrophy=goal=="muscle"||goal=="hypertrophy"
        val older=age>=65
        return routineHits.getOrPut(Triple(hypertrophy,older,rounds)) {
            val goalTerms=if(hypertrophy)setOf("hypertrophy") else setOf("strength")
            val topics=linkedSetOf("programacion","variantes","descanso","tiempo","ejemplos")
            topics += if(hypertrophy)"volumen" else "carga"
            if(rounds)topics += "organizacion"
            search(topics,goalTerms,if(rounds)7 else 6,
                if(older)setOf("general","older") else setOf("general"))
        }
    }
}
