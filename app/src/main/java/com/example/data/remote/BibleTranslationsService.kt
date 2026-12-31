package com.example.data.remote

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.data.model.BibleCatalog
import com.example.data.model.RemoteTranslationSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Fetches open-license Bible translations from the Free Use Bible API (bible.helloao.org)
 * and persists every downloaded chapter and catalog listing in a local SQLite cache
 * so previously accessed chapters remain available offline.
 */
class BibleTranslationsService(private val context: Context) {

    private val dbFile = File(context.filesDir, CACHE_DB_NAME)
    private val mutex = Mutex()

    @Volatile
    private var cacheDb: SQLiteDatabase? = null

    private suspend fun getDb(): SQLiteDatabase = mutex.withLock {
        val existing = cacheDb
        if (existing != null && existing.isOpen) return existing
        return withContext(Dispatchers.IO) {
            val db = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS remote_verses (
                    tid TEXT NOT NULL,
                    b INTEGER NOT NULL,
                    c INTEGER NOT NULL,
                    v INTEGER NOT NULL,
                    text TEXT NOT NULL,
                    updated_at INTEGER NOT NULL,
                    PRIMARY KEY (tid, b, c, v)
                ) WITHOUT ROWID
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS meta_cache (
                    key TEXT PRIMARY KEY,
                    value TEXT NOT NULL,
                    updated_at INTEGER NOT NULL
                )
                """.trimIndent()
            )
            cacheDb = db
            db
        }
    }

    suspend fun getCachedChapter(
        translationId: String,
        bookOrder: Int,
        chapter: Int
    ): Map<Int, String> = withContext(Dispatchers.IO) {
        try {
            val db = getDb()
            val out = LinkedHashMap<Int, String>()
            db.rawQuery(
                "SELECT v, text FROM remote_verses WHERE tid = ? AND b = ? AND c = ? ORDER BY v ASC",
                arrayOf(translationId, bookOrder.toString(), chapter.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    out[cursor.getInt(0)] = cursor.getString(1)
                }
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun getCachedChaptersCountByTranslation(): Map<String, Int> = withContext(Dispatchers.IO) {
        try {
            val db = getDb()
            val out = LinkedHashMap<String, Int>()
            db.rawQuery(
                "SELECT tid, COUNT(DISTINCT (b || '_' || c)) FROM remote_verses GROUP BY tid",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    out[cursor.getString(0)] = cursor.getInt(1)
                }
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun fetchChapter(
        translationId: String,
        bookOrder: Int,
        chapter: Int,
        forceRefresh: Boolean = false
    ): Result<Map<Int, String>> = withContext(Dispatchers.IO) {
        if (!forceRefresh) {
            val cached = getCachedChapter(translationId, bookOrder, chapter)
            if (cached.isNotEmpty()) return@withContext Result.success(cached)
        }
        val book = BibleCatalog.getBook(bookOrder)
            ?: return@withContext Result.failure(IllegalArgumentException("Livro não encontrado."))
        val usfmCode = book.code.uppercase()
        val url = "$API_BASE/$translationId/$usfmCode/$chapter.json"
        try {
            val raw = httpGet(url)
            val verses = parseChapterJson(raw)
            if (verses.isEmpty()) {
                return@withContext Result.failure(
                    IllegalStateException("Capítulo indisponível nesta versão.")
                )
            }
            saveChapter(translationId, bookOrder, chapter, verses)
            Result.success(verses)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException("Sem conexão ou capítulo não disponível (${e.message ?: "erro"}).")
            )
        }
    }

    suspend fun fetchAvailableTranslations(forceRefresh: Boolean = false): Result<List<RemoteTranslationSummary>> =
        withContext(Dispatchers.IO) {
            val db = try {
                getDb()
            } catch (_: Exception) {
                null
            }

            if (!forceRefresh && db != null) {
                val cachedJson = readMeta(db, KEY_CATALOG_JSON)
                if (!cachedJson.isNullOrBlank()) {
                    val parsed = parseCatalogJson(cachedJson)
                    if (parsed.isNotEmpty()) return@withContext Result.success(parsed)
                }
            }

            try {
                val raw = httpGet("$API_BASE/available_translations.json")
                val parsed = parseCatalogJson(raw)
                if (parsed.isNotEmpty() && db != null) {
                    writeMeta(db, KEY_CATALOG_JSON, raw)
                }
                Result.success(parsed)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                val fallback = db?.let { readMeta(it, KEY_CATALOG_JSON) }?.let { parseCatalogJson(it) }
                if (!fallback.isNullOrEmpty()) {
                    Result.success(fallback)
                } else {
                    Result.failure(
                        IllegalStateException("Não foi possível carregar o catálogo online (verifique a conexão).")
                    )
                }
            }
        }

    private suspend fun saveChapter(
        translationId: String,
        bookOrder: Int,
        chapter: Int,
        verses: Map<Int, String>
    ) = withContext(Dispatchers.IO) {
        val db = getDb()
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            db.delete(
                "remote_verses",
                "tid = ? AND b = ? AND c = ?",
                arrayOf(translationId, bookOrder.toString(), chapter.toString())
            )
            verses.forEach { (vNum, text) ->
                val values = ContentValues().apply {
                    put("tid", translationId)
                    put("b", bookOrder)
                    put("c", chapter)
                    put("v", vNum)
                    put("text", text)
                    put("updated_at", now)
                }
                db.insertWithOnConflict("remote_verses", null, values, SQLiteDatabase.CONFLICT_REPLACE)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun readMeta(db: SQLiteDatabase, key: String): String? =
        db.rawQuery("SELECT value FROM meta_cache WHERE key = ? LIMIT 1", arrayOf(key)).use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }

    private fun writeMeta(db: SQLiteDatabase, key: String, value: String) {
        val cv = ContentValues().apply {
            put("key", key)
            put("value", value)
            put("updated_at", System.currentTimeMillis())
        }
        db.insertWithOnConflict("meta_cache", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "BibliaOriginalAndroid/1.0")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        private const val API_BASE = "https://bible.helloao.org/api"
        private const val CACHE_DB_NAME = "translations_cache.db"
        private const val KEY_CATALOG_JSON = "available_translations_v1"

        fun parseChapterJson(raw: String): Map<Int, String> {
            val root = JSONObject(raw)
            val chapterObj = root.optJSONObject("chapter") ?: return emptyMap()
            val content = chapterObj.optJSONArray("content") ?: return emptyMap()
            val out = LinkedHashMap<Int, String>()
            for (i in 0 until content.length()) {
                val item = content.optJSONObject(i) ?: continue
                if (item.optString("type") != "verse") continue
                val vNum = item.optInt("number", -1)
                if (vNum <= 0) continue
                val parts = item.optJSONArray("content") ?: continue
                val text = extractVerseText(parts)
                if (text.isNotBlank()) {
                    out[vNum] = text
                }
            }
            return out
        }

        private fun extractVerseText(parts: JSONArray): String {
            val sb = StringBuilder()
            for (i in 0 until parts.length()) {
                val elem = parts.opt(i)
                when (elem) {
                    is String -> {
                        if (elem.isNotBlank()) {
                            if (sb.isNotEmpty()) sb.append(' ')
                            sb.append(elem.trim())
                        }
                    }
                    is JSONObject -> {
                        if (elem.has("noteId") || elem.has("heading")) continue
                        val textField = (elem.opt("text") as? String)?.trim().orEmpty()
                        val poemField = (elem.opt("poem") as? String)?.trim().orEmpty()
                        val nested = textField.ifBlank { poemField }
                        if (nested.isNotBlank()) {
                            if (sb.isNotEmpty()) sb.append(' ')
                            sb.append(nested)
                        } else if (elem.optBoolean("lineBreak", false) && sb.isNotEmpty()) {
                            sb.append(' ')
                        }
                    }
                }
            }
            return sb.toString()
                .replace(Regex("\\s+"), " ")
                .replace(Regex("\\s+([,.;:!?])"), "$1")
                .trim()
        }

        fun parseCatalogJson(raw: String): List<RemoteTranslationSummary> {
            val root = JSONObject(raw)
            val arr = root.optJSONArray("translations") ?: return emptyList()
            val out = ArrayList<RemoteTranslationSummary>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isEmpty()) continue
                out.add(
                    RemoteTranslationSummary(
                        id = id,
                        shortName = obj.optString("shortName", id),
                        name = obj.optString("name", id),
                        englishName = obj.optString("englishName", obj.optString("name", id)),
                        languageCode = obj.optString("language", ""),
                        languageEnglishName = obj.optString("languageEnglishName", obj.optString("language", "")),
                        numberOfBooks = obj.optInt("numberOfBooks", 0),
                        licenseUrl = obj.optString("licenseUrl", "")
                    )
                )
            }
            return out
        }
    }
}
