package com.example.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.data.model.BibleCatalog
import com.example.data.model.BookOccurrenceCount
import com.example.data.model.KetivQereVerseRef
import com.example.data.model.MasoreticBookSummary
import com.example.data.model.MasoreticVerseData
import com.example.data.model.Passage
import com.example.data.model.SearchHit
import com.example.data.model.SearchLanguageScope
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
                                ptBrText = ptRaw.ifBlank {
                                    if (book.testament == Testament.APOCRYPHA && origTagged.isNotEmpty()) {
                                        "(Texto original grego — sem tradução PT-BR em domínio público)"
                                    } else {
                                        "—"
                                    }
                                },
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
                subtitle = curatedSubtitle ?: defaultSubtitleForBook(book.order, book.testament),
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
                    ptBrText = ptRaw.ifBlank {
                        if (book.testament == Testament.APOCRYPHA && origTagged.isNotEmpty()) {
                            "(Texto original grego — sem tradução PT-BR em domínio público)"
                        } else {
                            "—"
                        }
                    },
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

    suspend fun getVerseNumbers(bookOrder: Int, chapter: Int): List<Int> {
        if (!ensureReady()) return emptyList()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyList()
            val out = ArrayList<Int>()
            try {
                db.rawQuery(
                    "SELECT v FROM verses WHERE b = ? AND c = ? ORDER BY v ASC",
                    arrayOf(bookOrder.toString(), chapter.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        out.add(cursor.getInt(0))
                    }
                }
            } catch (_: Exception) {
                return@withContext emptyList()
            }
            out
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
        limit: Int = 150,
        languageScope: SearchLanguageScope = SearchLanguageScope.AUTO
    ): FullSearchResult {
        val trimmed = query.trim()
        if (trimmed.length < 2) return FullSearchResult(emptyList(), 0, null)
        if (!ensureReady()) return FullSearchResult(emptyList(), 0, null)

        val result = executeSearchPass(
            trimmed = trimmed,
            matchMode = matchMode,
            testamentFilter = testamentFilter,
            bookOrderFilter = bookOrderFilter,
            curatedByRef = curatedByRef,
            limit = limit,
            languageScope = languageScope,
            forceGreekTranslit = false,
            forceHebrewTranslit = false
        )

        // When user types a Greek or Hebrew transliteration (e.g., "logos", "agape", "shalom", "chesed")
        // in AUTO mode and PT-BR returns zero matches, automatically check the original-language corpus.
        val isStrong = BibleWordCounter.parseStrongQuery(trimmed) != null
        val isOriginalScript = BibleWordCounter.isOriginalScriptText(trimmed)
        val isTranslitCandidate = trimmed.all {
            it.isLetter() || it == '-' || it == '\'' || it == '’' ||
                it == 'ē' || it == 'ō' || it == 'ā' || it == 'ī' || it == 'ū'
        }
        val canonicalPtMatches = (result.summary?.otOccurrences ?: 0) + (result.summary?.ntOccurrences ?: 0)
        if (languageScope == SearchLanguageScope.AUTO &&
            testamentFilter != Testament.APOCRYPHA &&
            !isStrong &&
            !isOriginalScript &&
            canonicalPtMatches == 0 &&
            isTranslitCandidate
        ) {
            if (testamentFilter != Testament.OLD) {
                val greekFallback = executeSearchPass(
                    trimmed = trimmed,
                    matchMode = matchMode,
                    testamentFilter = Testament.NEW,
                    bookOrderFilter = bookOrderFilter,
                    curatedByRef = curatedByRef,
                    limit = limit,
                    languageScope = SearchLanguageScope.GREEK_NT,
                    forceGreekTranslit = true,
                    forceHebrewTranslit = false
                )
                if ((greekFallback.summary?.totalVerses ?: 0) > 0) {
                    return greekFallback
                }
            }
            if (testamentFilter != Testament.NEW) {
                val hebrewFallback = executeSearchPass(
                    trimmed = trimmed,
                    matchMode = matchMode,
                    testamentFilter = Testament.OLD,
                    bookOrderFilter = bookOrderFilter,
                    curatedByRef = curatedByRef,
                    limit = limit,
                    languageScope = SearchLanguageScope.HEBREW_OT,
                    forceGreekTranslit = false,
                    forceHebrewTranslit = true
                )
                if ((hebrewFallback.summary?.totalVerses ?: 0) > 0) {
                    return hebrewFallback
                }
            }
        }
        return result
    }

    private suspend fun executeSearchPass(
        trimmed: String,
        matchMode: WordMatchMode,
        testamentFilter: Testament?,
        bookOrderFilter: Int?,
        curatedByRef: Map<Triple<Int, Int, Int>, Verse>,
        limit: Int,
        languageScope: SearchLanguageScope,
        forceGreekTranslit: Boolean,
        forceHebrewTranslit: Boolean
    ): FullSearchResult = withContext(Dispatchers.IO) {
            val db = database ?: return@withContext FullSearchResult(emptyList(), 0, null)
            val strongParsed = BibleWordCounter.parseStrongQuery(trimmed)
            val isStrong = strongParsed != null
            val isGreekScript = !isStrong && BibleWordCounter.isGreekScriptText(trimmed)
            val isHebrewScript = !isStrong && !isGreekScript && BibleWordCounter.isHebrewScriptText(trimmed)
            val isOriginalScript = !isStrong && BibleWordCounter.isOriginalScriptText(trimmed)
            val isGreekTranslitMode = !isStrong && !isOriginalScript &&
                (forceGreekTranslit || languageScope == SearchLanguageScope.GREEK_NT)
            val isHebrewTranslitMode = !isStrong && !isOriginalScript && !isGreekTranslitMode &&
                (forceHebrewTranslit || languageScope == SearchLanguageScope.HEBREW_OT)
            val wholeWord = matchMode == WordMatchMode.EXACT_WORD
            val normQuery = BibleWordCounter.normalize(trimmed)
            val normHebrewTranslitQuery = if (isHebrewTranslitMode) {
                BibleWordCounter.normalizeHebrewTranslit(trimmed)
            } else {
                ""
            }
            val strongCodeNormalized = strongParsed?.let { (isHeb, num) ->
                (if (isHeb) "H" else "G") + num
            }

            if (!isStrong && normQuery.isEmpty()) {
                return@withContext FullSearchResult(emptyList(), 0, null)
            }
            if (isHebrewTranslitMode && normHebrewTranslitQuery.isEmpty()) {
                return@withContext FullSearchResult(emptyList(), 0, null)
            }

            val sql: String
            val args: Array<String>?
            if (strongParsed != null) {
                val (isHeb, num) = strongParsed
                val bRange = if (isHeb) "b BETWEEN 1 AND 39" else "b BETWEEN 40 AND 66"
                sql = "SELECT b, c, v, pt, orig FROM verses WHERE $bRange AND orig LIKE ? ORDER BY b ASC, c ASC, v ASC"
                args = arrayOf("%<S>$num</S>%")
            } else if (isGreekScript || isGreekTranslitMode) {
                sql = "SELECT b, c, v, pt, orig FROM verses WHERE b BETWEEN 40 AND 66 ORDER BY b ASC, c ASC, v ASC"
                args = null
            } else if (isHebrewScript || isHebrewTranslitMode || isOriginalScript) {
                sql = "SELECT b, c, v, pt, orig FROM verses WHERE b BETWEEN 1 AND 39 ORDER BY b ASC, c ASC, v ASC"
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
            var apocryphaOccurrences = 0
            var apocryphaVerses = 0
            var filteredVerseCount = 0

            val maxBook = BibleCatalog.TOTAL_BOOKS
            val bookOccurrences = IntArray(maxBook + 1)
            val bookVerses = IntArray(maxBook + 1)
            val hits = ArrayList<SearchHit>(minOf(limit, 64))

            db.rawQuery(sql, args).use { cursor ->
                while (cursor.moveToNext()) {
                    val b = cursor.getInt(0)
                    if (b !in 1..maxBook) continue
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
                    } else if (isGreekScript) {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val (count, terms) = BibleWordCounter.matchGreekUnicodeInVerse(
                            cleanOriginal = cleanOrig,
                            normalizedQuery = normQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = terms
                        matchReason = "Grego original"
                    } else if (isHebrewScript) {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val (count, terms) = BibleWordCounter.matchHebrewUnicodeInVerse(
                            cleanOriginal = cleanOrig,
                            normalizedQuery = normQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = terms
                        matchReason = "Hebraico original"
                    } else if (isGreekTranslitMode) {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val (count, terms) = BibleWordCounter.matchGreekTranslitInVerse(
                            cleanOriginal = cleanOrig,
                            normalizedQuery = normQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = terms
                        matchReason = "Grego (translit.)"
                    } else if (isHebrewTranslitMode) {
                        val cleanOrig = ScriptTransliterator.stripTags(origTagged)
                        val (count, terms) = BibleWordCounter.matchHebrewTranslitInVerse(
                            cleanOriginal = cleanOrig,
                            normalizedHebrewQuery = normHebrewTranslitQuery,
                            wholeWord = wholeWord
                        )
                        if (count <= 0) continue
                        occurrencesInVerse = count
                        matchedOrigTerms = terms
                        matchReason = "Hebraico (translit.)"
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
                    when {
                        b <= 39 -> {
                            otOccurrences += occurrencesInVerse
                            otVerses++
                        }
                        b <= 66 -> {
                            ntOccurrences += occurrencesInVerse
                            ntVerses++
                        }
                        else -> {
                            apocryphaOccurrences += occurrencesInVerse
                            apocryphaVerses++
                        }
                    }

                    // Check active UI filters before building SearchHit
                    val verseTestament = when {
                        b <= 39 -> Testament.OLD
                        b <= 66 -> Testament.NEW
                        else -> Testament.APOCRYPHA
                    }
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
                            ptBrText = ptRaw.ifBlank {
                                if (book.testament == Testament.APOCRYPHA && cleanOrig.isNotEmpty()) {
                                    "(Texto original grego — sem tradução PT-BR em domínio público)"
                                } else {
                                    "—"
                                }
                            },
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
                for (b in 1..maxBook) {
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
                isOriginalScriptQuery = isOriginalScript || isGreekTranslitMode || isHebrewTranslitMode,
                totalOccurrences = totalOccurrences,
                totalVerses = totalVerses,
                otOccurrences = otOccurrences,
                otVerses = otVerses,
                ntOccurrences = ntOccurrences,
                ntVerses = ntVerses,
                bookCounts = bookCounts,
                apocryphaOccurrences = apocryphaOccurrences,
                apocryphaVerses = apocryphaVerses
            )

            FullSearchResult(
                hits = hits,
                totalMatches = filteredVerseCount,
                summary = summary
            )
        }

    suspend fun getTotalVersesCount(): Int {
        if (!ensureReady()) return 56051
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext 56051
            db.rawQuery("SELECT COUNT(*) FROM verses", null).use { c ->
                if (c.moveToFirst()) c.getInt(0) else 56051
            }
        }
    }

    suspend fun loadMasoreticChapter(bookOrder: Int, chapter: Int): Map<Int, MasoreticVerseData> {
        if (bookOrder !in 1..39) return emptyMap()
        if (!ensureReady()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyMap()
            val result = mutableMapOf<Int, MasoreticVerseData>()
            try {
                db.rawQuery(
                    """
                    SELECT m.v, m.wlc_full, m.kq_json, l.greek
                    FROM masoretic_ot m
                    LEFT JOIN lxx_ot l ON m.b = l.b AND m.c = l.c AND m.v = l.v
                    WHERE m.b = ? AND m.c = ?
                    ORDER BY m.v ASC
                    """.trimIndent(),
                    arrayOf(bookOrder.toString(), chapter.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val vNum = cursor.getInt(0)
                        val wlcFull = cursor.getString(1) ?: ""
                        val kqJson = cursor.getString(2) ?: ""
                        val lxxGreek = if (cursor.isNull(3)) null else cursor.getString(3)
                        if (wlcFull.isNotBlank()) {
                            result[vNum] = MasoreticProcessor.buildVerseData(
                                wlcFull = wlcFull,
                                kqJson = kqJson,
                                lxxGreek = lxxGreek,
                                bookOrder = bookOrder
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading Masoretic data for $bookOrder:$chapter", e)
            }
            result
        }
    }

    suspend fun loadMasoreticPreview(bookOrder: Int, chapter: Int, verseNumber: Int): MasoreticVerseData? {
        if (bookOrder !in 1..39) return null
        if (!ensureReady()) return null
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext null
            try {
                db.rawQuery(
                    """
                    SELECT m.wlc_full, m.kq_json, l.greek
                    FROM masoretic_ot m
                    LEFT JOIN lxx_ot l ON m.b = l.b AND m.c = l.c AND m.v = l.v
                    WHERE m.b = ? AND m.c = ? AND m.v = ?
                    LIMIT 1
                    """.trimIndent(),
                    arrayOf(bookOrder.toString(), chapter.toString(), verseNumber.toString())
                ).use { cursor ->
                    if (!cursor.moveToFirst()) return@withContext null
                    val wlcFull = cursor.getString(0) ?: return@withContext null
                    val kqJson = cursor.getString(1) ?: ""
                    val lxxGreek = if (cursor.isNull(2)) null else cursor.getString(2)
                    MasoreticProcessor.buildVerseData(wlcFull, kqJson, lxxGreek, bookOrder)
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun loadMasoreticBookSummaries(): List<MasoreticBookSummary> {
        if (!ensureReady()) return emptyList()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyList()
            val verseCounts = IntArray(40)
            val variantCounts = IntArray(40)
            try {
                db.rawQuery(
                    "SELECT b, kq_json FROM masoretic_ot WHERE kq_json != ''",
                    null
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val b = cursor.getInt(0)
                        if (b !in 1..39) continue
                        val kqJson = cursor.getString(1) ?: ""
                        val parsed = MasoreticProcessor.parseKetivQereJson(kqJson)
                        if (parsed.isNotEmpty()) {
                            verseCounts[b]++
                            variantCounts[b] += parsed.size
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading Masoretic summaries", e)
            }
            BibleCatalog.books.filter { it.testament == Testament.OLD }.map { book ->
                MasoreticBookSummary(
                    bookOrder = book.order,
                    bookNamePt = book.namePt,
                    nameOriginal = book.nameOriginal,
                    sectionLabel = book.section.label,
                    chaptersCount = book.chapterCount,
                    kqVersesCount = verseCounts[book.order],
                    kqVariantsCount = variantCounts[book.order]
                )
            }
        }
    }

    suspend fun loadKetivQereVerses(bookOrder: Int? = null, limit: Int = 120): List<KetivQereVerseRef> {
        if (!ensureReady()) return emptyList()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyList()
            val sql = if (bookOrder != null && bookOrder in 1..39) {
                """
                SELECT m.b, m.c, m.v, m.wlc_full, m.kq_json, COALESCE(v.pt, '')
                FROM masoretic_ot m
                LEFT JOIN verses v ON m.b = v.b AND m.c = v.c AND m.v = v.v
                WHERE m.b = ? AND m.kq_json != ''
                ORDER BY m.b ASC, m.c ASC, m.v ASC
                LIMIT ?
                """.trimIndent()
            } else {
                """
                SELECT m.b, m.c, m.v, m.wlc_full, m.kq_json, COALESCE(v.pt, '')
                FROM masoretic_ot m
                LEFT JOIN verses v ON m.b = v.b AND m.c = v.c AND m.v = v.v
                WHERE m.kq_json != ''
                ORDER BY m.b ASC, m.c ASC, m.v ASC
                LIMIT ?
                """.trimIndent()
            }
            val args = if (bookOrder != null && bookOrder in 1..39) {
                arrayOf(bookOrder.toString(), limit.toString())
            } else {
                arrayOf(limit.toString())
            }
            val out = mutableListOf<KetivQereVerseRef>()
            try {
                db.rawQuery(sql, args).use { cursor ->
                    while (cursor.moveToNext()) {
                        val b = cursor.getInt(0)
                        val c = cursor.getInt(1)
                        val v = cursor.getInt(2)
                        val wlc = cursor.getString(3) ?: continue
                        val kqJson = cursor.getString(4) ?: continue
                        val pt = cursor.getString(5) ?: ""
                        val variants = MasoreticProcessor.parseKetivQereJson(kqJson)
                        if (variants.isEmpty()) continue
                        val book = BibleCatalog.getBook(b) ?: continue
                        out.add(
                            KetivQereVerseRef(
                                bookOrder = b,
                                bookNamePt = book.namePt,
                                chapter = c,
                                verse = v,
                                wlcFull = wlc,
                                ptBrText = pt,
                                variants = variants
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading K/Q verses", e)
            }
            out
        }
    }

    suspend fun loadPtTranslationChapter(
        translationId: String,
        bookOrder: Int,
        chapter: Int
    ): Map<Int, String> {
        if (translationId == "por_blj") return emptyMap()
        if (!ensureReady()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyMap()
            val out = LinkedHashMap<Int, String>()
            try {
                db.rawQuery(
                    "SELECT v, text FROM pt_translations WHERE tid = ? AND b = ? AND c = ? ORDER BY v ASC",
                    arrayOf(translationId, bookOrder.toString(), chapter.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        out[cursor.getInt(0)] = cursor.getString(1)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading PT translation $translationId", e)
            }
            out
        }
    }

    suspend fun loadPtTranslationsForVerse(
        bookOrder: Int,
        chapter: Int,
        verseNumber: Int
    ): Map<String, String> {
        if (!ensureReady()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyMap()
            val out = LinkedHashMap<String, String>()
            try {
                db.rawQuery(
                    "SELECT pt FROM verses WHERE b = ? AND c = ? AND v = ? LIMIT 1",
                    arrayOf(bookOrder.toString(), chapter.toString(), verseNumber.toString())
                ).use { cursor ->
                    if (cursor.moveToFirst()) {
                        val primary = cursor.getString(0)
                        if (!primary.isNullOrBlank()) {
                            out["por_blj"] = primary
                        }
                    }
                }
                db.rawQuery(
                    "SELECT tid, text FROM pt_translations WHERE b = ? AND c = ? AND v = ? ORDER BY tid ASC",
                    arrayOf(bookOrder.toString(), chapter.toString(), verseNumber.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        out[cursor.getString(0)] = cursor.getString(1)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading verse translations", e)
            }
            out
        }
    }

    suspend fun getPtTranslationVerseCounts(): Map<String, Int> {
        if (!ensureReady()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyMap()
            val out = LinkedHashMap<String, Int>()
            try {
                db.rawQuery("SELECT COUNT(*) FROM verses WHERE b BETWEEN 1 AND 66", null).use { c ->
                    if (c.moveToFirst()) out["por_blj"] = c.getInt(0)
                }
                db.rawQuery("SELECT tid, COUNT(*) FROM pt_translations GROUP BY tid", null).use { c ->
                    while (c.moveToNext()) {
                        out[c.getString(0)] = c.getInt(1)
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed counting PT translations", e)
            }
            out
        }
    }

    suspend fun loadCrossRefsForChapter(
        bookOrder: Int,
        chapter: Int
    ): Map<Int, List<ParallelReference>> {
        if (bookOrder !in 1..66) return emptyMap()
        if (!ensureReady()) return emptyMap()
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext emptyMap()
            val out = LinkedHashMap<Int, List<ParallelReference>>()
            try {
                db.rawQuery(
                    "SELECT v, refs FROM cross_refs WHERE b = ? AND c = ? ORDER BY v ASC",
                    arrayOf(bookOrder.toString(), chapter.toString())
                ).use { cursor ->
                    while (cursor.moveToNext()) {
                        val vNum = cursor.getInt(0)
                        val raw = cursor.getString(1) ?: continue
                        val parsed = ParentheticalNotesExtractor.parseCrossRefs(raw)
                        if (parsed.isNotEmpty()) {
                            out[vNum] = parsed
                        }
                    }
                }
            } catch (e: Exception) {
                android.util.Log.w("FullBibleStore", "Failed loading cross_refs for $bookOrder:$chapter", e)
            }
            out
        }
    }

    suspend fun loadParallelVersesWithText(
        refs: List<ParallelReference>,
        preferredTranslationId: String = "por_blj"
    ): List<ParallelReference> {
        if (refs.isEmpty()) return emptyList()
        if (!ensureReady()) return refs
        return withContext(Dispatchers.IO) {
            val db = database ?: return@withContext refs
            refs.map { ref ->
                var preview = ""
                try {
                    if (preferredTranslationId != "por_blj") {
                        db.rawQuery(
                            "SELECT text FROM pt_translations WHERE tid = ? AND b = ? AND c = ? AND v = ? LIMIT 1",
                            arrayOf(
                                preferredTranslationId,
                                ref.bookOrder.toString(),
                                ref.startChapter.toString(),
                                ref.startVerse.toString()
                            )
                        ).use { cursor ->
                            if (cursor.moveToFirst()) {
                                preview = cursor.getString(0).orEmpty()
                            }
                        }
                    }
                    if (preview.isBlank()) {
                        db.rawQuery(
                            "SELECT pt FROM verses WHERE b = ? AND c = ? AND v = ? LIMIT 1",
                            arrayOf(
                                ref.bookOrder.toString(),
                                ref.startChapter.toString(),
                                ref.startVerse.toString()
                            )
                        ).use { cursor ->
                            if (cursor.moveToFirst()) {
                                preview = cursor.getString(0).orEmpty()
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Keep empty preview if lookup fails
                }
                ref.copy(textPreview = preview.trim())
            }
        }
    }

    suspend fun loadParentheticalsForVerse(
        bookOrder: Int,
        chapter: Int,
        verseNumber: Int,
        activeText: String
    ): List<ParentheticalNote> {
        val translations = loadPtTranslationsForVerse(bookOrder, chapter, verseNumber)
        return ParentheticalNotesExtractor.extractNotes(activeText, translations)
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
        private const val DB_VERSION = "v7_wlc_lxx_pt_xrefs"

        /**
         * Returns true for apocryphal books whose bundled source text is English or Greek-only
         * (no CC0/PD Portuguese dataset exists), so ReaderScreen automatically offers/applies
         * cached PT-BR translation via Gemini.
         */
        fun needsPtBrTranslation(bookOrder: Int): Boolean =
            bookOrder in 78..BibleCatalog.TOTAL_BOOKS && bookOrder != 83

        fun defaultSubtitleForBook(bookOrder: Int, testament: Testament): String = when {
            testament == Testament.OLD -> "WLC · LXX Swete 1930 · Bíblia Livre"
            testament == Testament.NEW -> "Tischendorf 8ª Ed. · Bíblia Livre (CC BY 3.0 BR)"
            bookOrder in 67..76 -> "Deuterocanônico · Pe. Matos Soares (CC0) · Septuaginta Swete 1930"
            bookOrder == 77 -> "Deuterocanônico · Pe. Matos Soares (CC0, Est 11–16)"
            bookOrder == 83 -> "Deuterocanônico · PT-BR (pt.wikisource.org) · Septuaginta Swete 1930"
            bookOrder == 79 -> "Apócrifo · Fonte EN: WEB (Domínio Público) · Tradução PT-BR disponível"
            bookOrder == 84 -> "Septuaginta Swete 1930 · Fonte EN: Brenton · Tradução PT-BR disponível"
            bookOrder in listOf(78, 80, 81, 82) -> "Septuaginta Swete 1930 · Fonte EN: WEB · Tradução PT-BR disponível"
            bookOrder in listOf(85, 87) -> "Septuaginta Swete 1930 + EN (Domínio Público) · Tradução PT-BR disponível"
            bookOrder == 86 -> "Septuaginta Swete 1930 (Grego original) · Tradução PT-BR disponível"
            bookOrder in 88..116 -> "Pseudoepígrafo / Qumran · Domínio Público · Tradução PT-BR disponível"
            bookOrder in 117..134 -> "Testamento Patriarcal · Domínio Público · Tradução PT-BR disponível"
            bookOrder in 135..140 -> "Apócrifo / Pai Apostólico · Domínio Público · Tradução PT-BR disponível"
            bookOrder in 141..149 -> "Evangelho Apócrifo (Domínio Público) · Tradução PT-BR disponível"
            else -> "Pai Apostólico (CCEL ANF · Domínio Público) · Tradução PT-BR disponível"
        }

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
