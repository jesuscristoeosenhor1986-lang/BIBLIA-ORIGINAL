package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BibleWordCounter
import com.example.data.local.FullBibleStore
import com.example.data.model.SearchLanguageScope
import com.example.data.model.Testament
import com.example.data.model.WordMatchMode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BibleWordCounterTest {

    @Test
    fun normalize_stripsAccentsAndLowercases() {
        assertEquals("fe", BibleWordCounter.normalize("Fé"))
        assertEquals("coracao", BibleWordCounter.normalize("Coração"))
        assertEquals("graca e paz", BibleWordCounter.normalize("GRAÇA e Páz"))
    }

    @Test
    fun exactVsContains_distinguishesWholeWordAndSubstrings() {
        val text = "A fé move montanhas; que homem feliz é quem tem fé!"
        val norm = BibleWordCounter.normalize(text)

        assertEquals(2, BibleWordCounter.countOccurrencesInNormalized(norm, "fe", wholeWord = true))
        assertEquals(3, BibleWordCounter.countOccurrencesInNormalized(norm, "fe", wholeWord = false))

        val amorText = "O amor é paciente; amores terrenos passam, mas o amor permanece."
        val normAmor = BibleWordCounter.normalize(amorText)
        assertEquals(2, BibleWordCounter.countOccurrencesInNormalized(normAmor, "amor", wholeWord = true))
        assertEquals(3, BibleWordCounter.countOccurrencesInNormalized(normAmor, "amor", wholeWord = false))
    }

    @Test
    fun findRanges_handlesAccentedPortugueseAndMultipleHits() {
        val text = "A fé vem pelo ouvir, e a Fé permanece."
        val ranges = BibleWordCounter.findRanges(text, "fe", wholeWord = true)

        assertEquals(2, ranges.size)
        assertEquals("fé", text.substring(ranges[0].start, ranges[0].endExclusive))
        assertEquals("Fé", text.substring(ranges[1].start, ranges[1].endExclusive))
    }

    @Test
    fun findRanges_handlesCedentAndTilde() {
        val text = "Guarda o teu coração, pois do coração procedem as fontes da vida."
        val ranges = BibleWordCounter.findRanges(text, "coracao", wholeWord = true)
        assertEquals(2, ranges.size)
        assertEquals("coração", text.substring(ranges[0].start, ranges[0].endExclusive))
        assertEquals("coração", text.substring(ranges[1].start, ranges[1].endExclusive))
    }

    @Test
    fun matchStrongInTaggedVerse_countsMultipleAndExtractsCleanSurfaceForms() {
        val tagged = "שָׁלוֹם<S>7965</S> שָׁלוֹם<S>7965</S> לְרָחוֹק<S>7350</S>"
        val (count, words) = BibleWordCounter.matchStrongInTaggedVerse(tagged, "7965")

        assertEquals(2, count)
        assertTrue(words.isNotEmpty())
        assertTrue(words.none { it.contains("<S>") })
        assertEquals(0, BibleWordCounter.matchStrongInTaggedVerse(tagged, "796").first)
    }

    @Test
    fun fullBibleStore_searchWithCounts_portugueseExactWordIsConsistent() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        val ready = store.ensureReady()
        assertTrue("Expected full Bible DB to load", ready)

        val exact = store.searchWithCounts(
            query = "amor",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 50
        )
        val exactSummary = exact.summary
        assertNotNull(exactSummary)
        exactSummary!!

        assertTrue(exactSummary.totalOccurrences > 0)
        assertTrue(exactSummary.totalVerses > 0)
        assertTrue(exactSummary.totalOccurrences >= exactSummary.totalVerses)
        assertEquals(
            exactSummary.totalOccurrences,
            exactSummary.otOccurrences + exactSummary.ntOccurrences + exactSummary.apocryphaOccurrences
        )
        assertEquals(
            exactSummary.totalVerses,
            exactSummary.otVerses + exactSummary.ntVerses + exactSummary.apocryphaVerses
        )
        assertEquals(
            exactSummary.totalOccurrences,
            exactSummary.bookCounts.sumOf { it.occurrences }
        )
        assertEquals(
            exactSummary.bookCounts.sortedByDescending { it.occurrences }.map { it.bookOrder },
            exactSummary.bookCounts.map { it.bookOrder }
        )

        val contains = store.searchWithCounts(
            query = "amor",
            matchMode = WordMatchMode.CONTAINS,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 50
        )
        val containsSummary = contains.summary!!
        assertTrue(containsSummary.totalOccurrences >= exactSummary.totalOccurrences)
    }

    @Test
    fun fullBibleStore_searchWithCounts_strongHebrewAndGreekScopedByTestament() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        assertTrue(store.ensureReady())

        val shalom = store.searchWithCounts(
            query = "H7965",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20
        )
        val shalomSummary = shalom.summary!!
        assertTrue(shalomSummary.isStrongQuery)
        assertTrue(shalomSummary.otOccurrences > 100)
        assertEquals(0, shalomSummary.ntOccurrences)
        assertTrue(shalomSummary.bookCounts.all { it.testament == Testament.OLD })
        assertTrue(shalom.hits.isNotEmpty())
        assertTrue(shalom.hits.any { it.highlightedOriginalTerms.isNotEmpty() })

        val agape = store.searchWithCounts(
            query = "G26",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20
        )
        val agapeSummary = agape.summary!!
        assertTrue(agapeSummary.isStrongQuery)
        assertEquals(0, agapeSummary.otOccurrences)
        assertTrue(agapeSummary.ntOccurrences > 50)
        assertTrue(agapeSummary.bookCounts.all { it.testament == Testament.NEW })
        assertTrue(agape.hits.isNotEmpty())
    }

    @Test
    fun normalize_foldsGreekFinalSigmaAndAccents() {
        val polytonic = BibleWordCounter.normalize("λόγος")
        val plainSigma = BibleWordCounter.normalize("λογος")
        val medialSigma = BibleWordCounter.normalize("λογοσ")
        assertEquals(polytonic, plainSigma)
        assertEquals(polytonic, medialSigma)
        assertEquals(BibleWordCounter.normalize("ἀγάπη"), BibleWordCounter.normalize("αγαπη"))
        assertTrue(BibleWordCounter.isGreekScriptText("λόγος"))
    }

    @Test
    fun fullBibleStore_greekUnicodeAndTranslitSearch_findsNtBooksAndHighlights() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        assertTrue(store.ensureReady())

        val unicodeRes = store.searchWithCounts(
            query = "λόγος",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.GREEK_NT
        )
        val unicodeSummary = unicodeRes.summary!!
        assertTrue(unicodeSummary.isOriginalScriptQuery)
        assertTrue(unicodeSummary.totalOccurrences > 0)
        assertEquals(0, unicodeSummary.otOccurrences)
        assertEquals(unicodeSummary.totalOccurrences, unicodeSummary.ntOccurrences)
        assertTrue(unicodeSummary.bookCounts.all { it.testament == Testament.NEW })
        assertTrue(unicodeRes.hits.any { it.highlightedOriginalTerms.isNotEmpty() })

        val translitRes = store.searchWithCounts(
            query = "logos",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.GREEK_NT
        )
        val translitSummary = translitRes.summary!!
        assertTrue(translitSummary.isOriginalScriptQuery)
        assertTrue(translitSummary.totalOccurrences > 0)
        assertEquals(0, translitSummary.otOccurrences)
        assertTrue(translitRes.hits.any { it.highlightedOriginalTerms.isNotEmpty() })

        val autoRes = store.searchWithCounts(
            query = "agape",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.AUTO
        )
        val autoSummary = autoRes.summary!!
        assertTrue(autoSummary.ntOccurrences > 0)
        assertEquals(0, autoSummary.otOccurrences)
        assertTrue(autoRes.hits.any { it.matchReason.startsWith("Grego") })
    }

    @Test
    fun normalize_foldsHebrewNiqqudAndSofitLetters() {
        val pointed = BibleWordCounter.normalize("שָׁלוֹם")
        val unpointed = BibleWordCounter.normalize("שלום")
        val medialMem = BibleWordCounter.normalize("שלומ")
        assertEquals(pointed, unpointed)
        assertEquals(pointed, medialMem)
        assertTrue(BibleWordCounter.isHebrewScriptText("שָׁלוֹם"))
        assertEquals(
            BibleWordCounter.normalizeHebrewTranslit("torah"),
            BibleWordCounter.normalizeHebrewTranslit("tora")
        )
        assertEquals(
            BibleWordCounter.normalizeHebrewTranslit("kadosh"),
            BibleWordCounter.normalizeHebrewTranslit("qadosh")
        )
        assertEquals(
            "ruach",
            BibleWordCounter.normalizeHebrewTranslit(
                com.example.data.local.ScriptTransliterator.transliterateHebrew("רוּחַ")
            )
        )
    }

    @Test
    fun fullBibleStore_hebrewUnicodeAndTranslitSearch_findsOtBooksAndHighlights() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        assertTrue(store.ensureReady())

        val unicodeRes = store.searchWithCounts(
            query = "שלום",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.HEBREW_OT
        )
        val unicodeSummary = unicodeRes.summary!!
        assertTrue(unicodeSummary.isOriginalScriptQuery)
        assertTrue(unicodeSummary.totalOccurrences > 0)
        assertEquals(0, unicodeSummary.ntOccurrences)
        assertEquals(unicodeSummary.totalOccurrences, unicodeSummary.otOccurrences)
        assertTrue(unicodeSummary.bookCounts.all { it.testament == Testament.OLD })
        assertTrue(unicodeRes.hits.any { it.highlightedOriginalTerms.isNotEmpty() })

        val translitRes = store.searchWithCounts(
            query = "shalom",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.HEBREW_OT
        )
        val translitSummary = translitRes.summary!!
        assertTrue(translitSummary.isOriginalScriptQuery)
        assertTrue(translitSummary.totalOccurrences > 0)
        assertEquals(0, translitSummary.ntOccurrences)
        assertTrue(translitRes.hits.any { it.highlightedOriginalTerms.isNotEmpty() })

        val ruachRes = store.searchWithCounts(
            query = "ruach",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.HEBREW_OT
        )
        assertTrue(ruachRes.summary!!.otOccurrences > 0)

        val autoRes = store.searchWithCounts(
            query = "chesed",
            matchMode = WordMatchMode.EXACT_WORD,
            testamentFilter = null,
            bookOrderFilter = null,
            curatedByRef = emptyMap(),
            limit = 20,
            languageScope = SearchLanguageScope.AUTO
        )
        val autoSummary = autoRes.summary!!
        assertTrue(autoSummary.otOccurrences > 0)
        assertEquals(0, autoSummary.ntOccurrences)
        assertTrue(autoRes.hits.any { it.matchReason.startsWith("Hebraico") })
    }
}
