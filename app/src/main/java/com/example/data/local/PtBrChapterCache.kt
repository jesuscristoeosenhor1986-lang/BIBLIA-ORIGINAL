package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/**
 * Persistent on-device cache storing PT-BR translations of apocryphal chapters
 * so each translated chapter works 100% offline on future visits.
 */
class PtBrChapterCache(context: Context) {
    private val cacheDir = File(context.applicationContext.filesDir, "apoc_ptbr_cache").apply {
        mkdirs()
    }

    private fun fileFor(bookOrder: Int, chapter: Int): File =
        File(cacheDir, "${bookOrder}_${chapter}.json")

    fun hasCachedChapter(bookOrder: Int, chapter: Int): Boolean {
        val f = fileFor(bookOrder, chapter)
        return f.exists() && f.length() > 4L
    }

    suspend fun load(bookOrder: Int, chapter: Int): Map<Int, String> = withContext(Dispatchers.IO) {
        val file = fileFor(bookOrder, chapter)
        if (!file.exists()) return@withContext emptyMap()
        try {
            val obj = JSONObject(file.readText(Charsets.UTF_8))
            buildMap {
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val vNum = key.toIntOrNull() ?: continue
                    val value = obj.optString(key, "").trim()
                    if (value.isNotEmpty()) put(vNum, value)
                }
            }
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun save(bookOrder: Int, chapter: Int, versesPtBr: Map<Int, String>) =
        withContext(Dispatchers.IO) {
            if (versesPtBr.isEmpty()) return@withContext
            val obj = JSONObject()
            versesPtBr.entries.sortedBy { it.key }.forEach { (vNum, text) ->
                if (text.isNotBlank()) obj.put(vNum.toString(), text.trim())
            }
            val target = fileFor(bookOrder, chapter)
            val tmp = File(cacheDir, "${bookOrder}_${chapter}.json.tmp")
            tmp.writeText(obj.toString(), Charsets.UTF_8)
            tmp.renameTo(target)
        }
}
