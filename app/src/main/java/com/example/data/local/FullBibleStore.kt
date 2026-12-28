package com.example.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.data.model.BibleCatalog
import com.example.data.model.BookOccurrenceCount
import com.example.data.model.Passage
import com.example.data.model.SearchHit
import com.example.data.model.Testament
import com.example.data.model.Verse
import com.example.data.model.WordCountSummary
import com.example.data.model.WordMatchMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.GZIPInputStream
import org.json.JSONArray

data class FullSearchResult(
    val hits: List<SearchHit>,
    val totalMatches: Int,
    val summary: WordCountSummary? = null
)

class FullBibleStore(private val context: Context) {
    private val dbFile = File(context.filesDir, DB_FILE_NAME)
    private val versionFile = File(context.filesDir, VERSION_FILE_NAME)
    private val mutex = Mutex()

    @Volatile
    private var database: SQLiteDatabase? = null

    @Volatile
    var lastError: String? = null
        private set

    suspend fun ensureReady(): Boolean = mutex.withLock {
        if (database?.isOpen == true) return true
        return withContext(Dispatchers.IO) {
            try {
                val expectedVersion = DB_VERSION
                val currentVersion = if (versionFile.exists()) versionFile.readText().trim() else ""
                if (!dbFile.exists() || dbFile.length() < 1_000_000L || currentVersion != expectedVersion) {
                    val tempFile = File(context.filesDir, "$DB_FILE_NAME.tmp")
                    if (tempFile.exists()) tempFile.delete()

                    // Android AAPT2 strips the ".gz" extension from assets/bible_full.db.gz
                    // and may either keep gzipped bytes or auto-decompress the stream.
                    val rawStream = openBibleAssetStream()
                    rawStream.use { assetStream ->
                        val buffered = java.io.BufferedInputStream(assetStream, 65536)
                        buffered.mark(2)
                        val b0 = buffered.read()
                        val b1 = buffered.read()
                        buffered.reset()
                        val isGzip = (b0 == 0x1F && b1 == 0x8B)
                        val source = if (isGzip) GZIPInputStream(buffered, 65536) else buffered
                        source.use { input ->
                            FileOutputStream(tempFile).use { out ->
                                val buffer = ByteArray(65536)
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read <= 0) break
                                    out.write(buffer, 0, read)
                                }
                                out.flush()
                            }
                        }
                    }

                    if (!tempFile.exists() || tempFile.length() < 1_000_000L) {
                        throw IllegalStateException("Extracted Bible database is incomplete (${tempFile.length()} bytes)")
                    }
                    if (dbFile.exists()) dbFile.delete()
                    if (!tempFile.renameTo(dbFile)) {
                        tempFile.copyTo(dbFile, overwrite = true)
                        tempFile.delete()
                    }
                    versionFile.writeText(expectedVersion)
                }
                database = SQLiteDatabase.openDatabase(
                    dbFile.absolutePath,
                    null,
                    SQLiteDatabase.OPEN_READONLY or SQLiteDatabase.NO_LOCALIZED_COLLATORS
                )
                lastError = null
                true
            } catch (e: Exception) {
                lastError = "${e::class.java.simpleName}: ${e.message}"
                android.util.Log.e("FullBibleStore", "Failed to initialize Bible DB", e)
                false
            }
        }
    }

    private fun openBibleAssetStream(): java.io.InputStream {
        val candidates = listOf(ASSET_FILE_NAME, ASSET_STRIPPED_NAME)
        var lastException: Exception? = null
        for (name in candidates) {
            try {
                return context.assets.open(name)
            } catch (e: Exception) {
                lastException = e
            }
        }
        throw lastException ?: java.io.FileNotFoundException("Bible asset not found ($candidates)")
    }

    suspend fun loadChapter(
        bookOrder: Int,
        chapter: Int,
        curatedByRef: Map<Triple<Int, Int, Int>, Verse>,
        curatedTitle: String? = null,
        curatedSubtitle: String? = null
    ): Passage? {
        if (!ensureReady()) return null
        val book = BibleCatalog.getBook(bookOrder) ?: return null
        val passageId = BibleCatalog.chapterId(bookOrder, chapter)
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext null
            val verses = mutableListOf<Verse>()
            db.rawQuery(
                "SELECT v, pt, orig FROM verses WHERE b = ? AND c = ? ORDER BY v ASC",
                arrayOf(bookOrder.toString(), chapter.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    val vNum = cursor.getInt(0)
                    val ptRaw = cursor.getString(1)
                    val origTagged = cursor.getString(2)
                    val curated = curatedByRef[Triple(bookOrder, chapter, vNum)]
                    if (curated != null) {
                        verses.add(
                            curated.copy(
                                passageId = passageId
                            )
                        )
                    } else {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val translit = if (cleanOrig.isNotEmpty()) {
                            ScriptTransliterator.transliterate(origTagged, book.testament)
                        } else {
                            ""
                        }
                        val words = if (origTagged.isNotEmpty()) {
                            ScriptTransliterator.parseInterlinearWords(origTagged, book.testament)
                        } else {
                            emptyList()
                        }
                        verses.add(
                            Verse(
                                id = fullVerseId(bookOrder, chapter, vNum),
                                passageId = passageId,
                                number = vNum,
                                originalText = cleanOrig,
                                transliteration = translit,
                                ptBrText = ptRaw.ifBlank { "—" },
                                studyNote = "",
                                words = words
                            )
                        )
                    }
                }
            }
            if (verses.isEmpty()) return@withContext null
            Passage(
                id = passageId,
                testament = book.testament,
                bookNamePt = book.namePt,
                bookNameOriginal = book.nameOriginal,
                bookTranslit = book.translit,
                chapter = chapter,
                title = curatedTitle ?: "${book.namePt} $chapter",
                subtitle = curatedSubtitle
                    ?: if (book.testament == Testament.OLD) {
                        "Westminster Leningrad Codex · Bíblia Livre (CC BY 3.0 BR)"
                    } else {
                        "Tischendorf 8ª Ed. · Bíblia Livre (CC BY 3.0 BR)"
                    },
                verseRangeLabel = if (verses.size == 1) "1" else "1–${verses.last().number}",
                verses = verses,
                bookOrder = book.order,
                section = book.section
            )
        }
    }

    suspend fun loadVerse(
        bookOrder: Int,
        chapter: Int,
        verseNumber: Int,
        curatedByRef: Map<Triple<Int, Int, Int>, Verse>
    ): Pair<Passage, Verse>? {
        if (!ensureReady()) return null
        val book = BibleCatalog.getBook(bookOrder) ?: return null
        val passageId = BibleCatalog.chapterId(bookOrder, chapter)
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext null
            db.rawQuery(
                "SELECT v, pt, orig FROM verses WHERE b = ? AND c = ? AND v = ? LIMIT 1",
                arrayOf(bookOrder.toString(), chapter.toString(), verseNumber.toString())
            ).use { cursor ->
                if (!cursor.moveToFirst()) return@withContext null
                val vNum = cursor.getInt(0)
                val ptRaw = cursor.getString(1)
                val origTagged = cursor.getString(2)
                val curated = curatedByRef[Triple(bookOrder, chapter, vNum)]
                val verse = curated?.copy(passageId = passageId) ?: Verse(
                    id = fullVerseId(bookOrder, chapter, vNum),
                    passageId = passageId,
                    number = vNum,
                    originalText = ScriptTransliterator.stripTags(origTagged),
                    transliteration = if (origTagged.isNotEmpty()) {
                        ScriptTransliterator.transliterate(origTagged, book.testament)
                    } else "",
                    ptBrText = ptRaw.ifBlank { "—" },
                    studyNote = "",
                    words = emptyList()
                )
                val passage = Passage(
                    id = passageId,
                    testament = book.testament,
                    bookNamePt = book.namePt,
                    bookNameOriginal = book.nameOriginal,
                    bookTranslit = book.translit,
                    chapter = chapter,
                    title = "${book.namePt} $chapter",
                    subtitle = book.section.label,
                    verseRangeLabel = "$vNum",
                    verses = listOf(verse),
                    bookOrder = book.order,
                    section = book.section
                )
                passage to verse
            }
        }
    }

    suspend fun search(
        query: String,
        curatedByRef: Map<Triple<Int, Int, Int>, Verse>,
        limit: Int = 100
    ): FullSearchResult = searchWithCounts(
        query = query,
        matchMode = WordMatchMode.CONTAINS,
        testamentFilter = null,
        bookOrderFilter = null,
        curatedByRef = curatedByRef,
        limit = limit
    )

    suspend fun searchWithCounts(
        query: String,
        matchMode: WordMatchMode,
        testamentFilter: Testament?,
        bookOrderFilter: Int?,
        curatedByRef: Map<Triple<Int, Int, Int>, Verse>,
        limit: Int = 150
    ): FullSearchResult {
        val trimmed = query.trim()
        if (trimmed.length < 2) return FullSearchResult(emptyList(), 0, null)
        if (!ensureReady()) return FullSearchResult(emptyList(), 0, null)

        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext FullSearchResult(emptyList(), 0, null)
            val strongParsed = BibleWordCounter.parseStrongQuery(trimmed)
            val isStrong = strongParsed != null
            val isOriginalScript = !isStrong && BibleWordCounter.isOriginalScriptText(trimmed)
            val wholeWord = matchMode == WordMatchMode.EXACT_WORD
            val normQuery = BibleWordCounter.normalize(trimmed)
            val strongCodeNormalized = strongParsed?.let { (isHeb, num) ->
                (if (isHeb) "H" else "G") + num
            }

            if (!isStrong && normQuery.isEmpty()) {
                return@withContext FullSearchResult(emptyList(), 0, null)
            }

            val sql: String
            val args: Array<String>?
            if (strongParsed != null) {
                val (isHeb, num) = strongParsed
                val bRange = if (isHeb) "b BETWEEN 1 AND 39" else "b BETWEEN 40 AND 66"
                sql = "SELECT b, c, v, pt, orig FROM verses WHERE $bRange AND orig LIKE ? ORDER BY b ASC, c ASC, v ASC"
                args = arrayOf("%<S>$num</S>%")
            } else if (isOriginalScript) {
                sql = "SELECT b, c, v, pt, orig FROM verses ORDER BY b ASC, c ASC, v ASC"
                args = null
            } else {
                sql = "SELECT b, c, v, pt, orig FROM verses ORDER BY b ASC, c ASC, v ASC"
                args = null
            }

            var totalOccurrences = 0
            var totalVerses = 0
            var otOccurrences = 0
            var otVerses = 0
            var ntOccurrences = 0
            var ntVerses = 0
            var filteredVerseCount = 0

            val bookOccurrences = IntArray(67)
            val bookVerses = IntArray(67)
            val hits = ArrayList<SearchHit>(minOf(limit, 64))

            db.rawQuery(sql, args).use { cursor ->
                while (cursor.moveToNext()) {
                    val b = cursor.getInt(0)
                    if (b !in 1..66) continue
                    val ptRaw = cursor.getString(3) ?: ""
                    val origTagged = cursor.getString(4) ?: ""

                    val occurrencesInVerse: Int
                    val matchedOrigTerms: Set<String>
                    val matchReason: String

                    if (strongParsed != null) {
                        val (count, terms) = BibleWordCounter.matchStrongInTaggedVerse(
                            taggedOriginal = origTagged,
                            strongNum = strongParsed.second
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = terms
                        matchReason = "Strong $strongCodeNormalized"
                    } else if (isOriginalScript) {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val normOrig = BibleWordCounter.normalize(cleanOrig)
                        val count = BibleWordCounter.countOccurrencesInNormalized(
                            normalizedText = normOrig,
                            normalizedQuery = normQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = emptySet()
                        matchReason = if (b <= 39) "Hebraico original" else "Grego original"
                    } else {
                        val normPt = BibleWordCounter.normalize(ptRaw)
                        val count = BibleWordCounter.countOccurrencesInNormalized(
                            normalizedText = normPt,
                            normalizedQuery = normQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = emptySet()
                        matchReason = "Português (BR)"
                    }

                    // Aggregate Bible-wide summary counts
                    totalOccurrences += occurrencesInVerse
                    totalVerses++
                    bookOccurrences[b] += occurrencesInVerse
                    bookVerses[b]++
                    if (b <= 39) {
                        otOccurrences += occurrencesInVerse
                        otVerses++
                    } else {
                        ntOccurrences += occurrencesInVerse
                        ntVerses++
                    }

                    // Check active UI filters before building SearchHit
                    val verseTestament = if (b <= 39) Testament.OLD else Testament.NEW
                    val matchesTestament = testamentFilter == null || testamentFilter == verseTestament
                    val matchesBook = bookOrderFilter == null || bookOrderFilter == b
                    if (!matchesTestament || !matchesBook) continue

                    filteredVerseCount++
                    if (hits.size < limit) {
                        val ch = cursor.getInt(1)
                        val vNum = cursor.getInt(2)
                        val book = BibleCatalog.getBook(b) ?: continue
                        val passageId = BibleCatalog.chapterId(b, ch)
                        val curated = curatedByRef[Triple(b, ch, vNum)]
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val verse = curated?.copy(passageId = passageId) ?: Verse(
                            id = fullVerseId(b, ch, vNum),
                            passageId = passageId,
                            number = vNum,
                            originalText = cleanOrig,
                            transliteration = if (cleanOrig.isNotEmpty()) {
                                ScriptTransliterator.transliterate(origTagged, book.testament)
                            } else "",
                            ptBrText = ptRaw.ifBlank { "—" },
                            studyNote = "",
                            words = emptyList()
                        )
                        val passage = Passage(
                            id = passageId,
                            testament = book.testament,
                            bookNamePt = book.namePt,
                            bookNameOriginal = book.nameOriginal,
                            bookTranslit = book.translit,
                            chapter = ch,
                            title = "${book.namePt} $ch",
                            subtitle = book.section.label,
                            verseRangeLabel = "$vNum",
                            verses = listOf(verse),
                            bookOrder = book.order,
                            section = book.section
                        )
                        hits.add(
                            SearchHit(
                                passage = passage,
                                verse = verse,
                                matchReason = matchReason,
                                matchCount = occurrencesInVerse,
                                highlightedOriginalTerms = matchedOrigTerms
                            )
                        )
                    }
                }
            }

            val bookCounts = buildList {
                for (b in 1..66) {
                    val occ = bookOccurrences[b]
                    if (occ > 0) {
                        val book = BibleCatalog.getBook(b) ?: continue
                        add(
                            BookOccurrenceCount(
                                bookOrder = b,
                                bookNamePt = book.namePt,
                                testament = book.testament,
                                occurrences = occ,
                                verses = bookVerses[b]
                            )
                        )
                    }
                }
            }.sortedWith(compareByDescending<BookOccurrenceCount> { it.occurrences }.thenBy { it.bookOrder })

            val summary = WordCountSummary(
                query = trimmed,
                normalizedQuery = normQuery,
                matchMode = matchMode,
                isStrongQuery = isStrong,
                strongCodeNormalized = strongCodeNormalized,
                isOriginalScriptQuery = isOriginalScript,
                totalOccurrences = totalOccurrences,
                totalVerses = totalVerses,
                otOccurrences = otOccurrences,
                otVerses = otVerses,
                ntOccurrences = ntOccurrences,
                ntVerses = ntVerses,
                bookCounts = bookCounts
            )

            FullSearchResult(
                hits = hits,
                totalMatches = filteredVerseCount,
                summary = summary
            )
        }
    }

    suspend fun getTotalVersesCount(): Int {
        if (!ensureReady()) return 31279
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext 31279
            db.rawQuery("SELECT COUNT(*) FROM verses", null).use { c ->
                if (c.moveToFirst()) c.getInt(0) else 31279
            }
        }
    }

    suspend fun fetchOnlineStrongDefinition(strongCode: String): String? = withContext(Dispatchers.IO) {
        val clean = strongCode.trim().uppercase()
        if (!Regex("^[HG]\\d{1,4}$").matches(clean)) return@withContext null
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://bolls.life/dictionary-definition/BDBT/$clean/")
            conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 6000
                readTimeout = 6000
                requestMethod = "GET"
            }
            if (conn.responseCode != 200) return@withContext null
            val body = conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val arr = JSONArray(body)
            if (arr.length() == 0) return@withContext null
            val obj = arr.getJSONObject(0)
            val defHtml = obj.optString("definition", "")
            val lexeme = obj.optString("lexeme", "")
            val shortDef = obj.optString("short_definition", "")
            val cleanDef = defHtml
                .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("</?(li|p|div)>", RegexOption.IGNORE_CASE), "\n")
                .replace(Regex("<[^>]+>"), "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace(Regex("\n{3,}"), "\n\n")
                .trim()
            buildString {
                if (lexeme.isNotBlank()) append("Lema: $lexeme\n")
                if (shortDef.isNotBlank()) append("Resumo: $shortDef\n\n")
                append(cleanDef.take(1200))
            }.trim().ifBlank { null }
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private const val ASSET_FILE_NAME = "bible_full.db.gz"
        private const val ASSET_STRIPPED_NAME = "bible_full.db"
        private const val DB_FILE_NAME = "bible_full.db"
        private const val VERSION_FILE_NAME = "bible_full.ver"
        private const val DB_VERSION = "v2_66b_1189c"

        fun fullVerseId(bookOrder: Int, chapter: Int, verseNumber: Int): String =
            "full_${bookOrder}_${chapter}_${verseNumber}"

        fun parseFullVerseId(verseId: String): Triple<Int, Int, Int>? {
            if (!verseId.startsWith("full_")) return null
            val parts = verseId.split("_")
            if (parts.size != 4) return null
            val b = parts[1].toIntOrNull() ?: return null
            val c = parts[2].toIntOrNull() ?: return null
            val v = parts[3].toIntOrNull() ?: return null
            return Triple(b, c, v)
        }
    }
}
