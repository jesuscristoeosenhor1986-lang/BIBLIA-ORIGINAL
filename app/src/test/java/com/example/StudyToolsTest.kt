package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.corpus.ThematicConcordanceData
import com.example.data.corpus.TranslationCatalog
import com.example.data.local.FullBibleStore
import com.example.data.local.ParentheticalNotesExtractor
import com.example.data.model.BibleCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class StudyToolsTest {

    @Test
    fun `topBarCommercialVersions includes NVI, NVT, and A21 with valid official URLs`() {
        val codes = TranslationCatalog.topBarCommercialVersions.map { it.shortCode }
        assertEquals(listOf("NVI", "NVT", "A21"), codes)

        TranslationCatalog.topBarCommercialVersions.forEach { entry ->
            assertFalse("${entry.shortCode} must not be marked open in app", entry.isOpenInApp)
            val url = TranslationCatalog.buildOfficialChapterUrl(entry, "JHN", 3)
            assertNotNull("${entry.shortCode} must produce a chapter URL", url)
            assertTrue("${entry.shortCode} URL must use HTTPS", url!!.startsWith("https://"))
            assertTrue("${entry.shortCode} URL must reference JHN.3", url.contains("JHN.3"))
            assertNotNull(
                "${entry.shortCode} must point to a valid open equivalent",
                TranslationCatalog.findById(entry.equivalentOpenId)
            )
        }
    }

    @Test
    fun `thematic concordance entries and classic parallels reference valid BibleCatalog books and chapters`() {
        assertTrue(ThematicConcordanceData.entries.size >= 18)
        assertTrue(ThematicConcordanceData.classicParallels.size >= 7)

        val allRefs = ThematicConcordanceData.entries.flatMap { it.references } +
            ThematicConcordanceData.classicParallels.flatMap { it.refs }

        allRefs.forEach { ref ->
            val book = BibleCatalog.getBook(ref.bookOrder)
            assertNotNull("Missing book order ${ref.bookOrder} for ${ref.label}", book)
            assertTrue(
                "Chapter ${ref.chapter} out of range for ${book!!.namePt} (${ref.label})",
                ref.chapter in 1..book.chapterCount
            )
            assertTrue("Verse must be positive for ${ref.label}", ref.verse >= 1)
        }
    }

    @Test
    fun `ParentheticalNotesExtractor extracts inline parentheticals and rhetorical bracket tags`() {
        val sample = "Porque Deus [MET] amou o mundo (isto é, toda a humanidade) de tal maneira (hebraico: 'ahavah')."
        assertTrue(ParentheticalNotesExtractor.hasParentheticals(sample))
        assertEquals(3, ParentheticalNotesExtractor.countParentheticals(sample))

        val notes = ParentheticalNotesExtractor.extractNotes(
            activeText = sample,
            translationsMap = mapOf(
                "por_tft" to "Ele é a rocha [MTY] (ou seja, refúgio seguro)."
            )
        )
        assertTrue(notes.any { it.content.contains("isto é, toda a humanidade") })
        assertTrue(notes.any { it.content.contains("hebraico") && it.kindLabel == "Nota do original" })
        assertTrue(notes.any { it.content.startsWith("[MET]") && it.kindLabel == "Figura de linguagem" })
        assertTrue(notes.any { it.content.startsWith("[MTY]") && it.sourceLabel == "TfT" })

        assertFalse(ParentheticalNotesExtractor.hasParentheticals("texto ) sem ( abertura"))
        assertFalse(ParentheticalNotesExtractor.hasParentheticals("texto () vazio"))
        assertEquals(0, ParentheticalNotesExtractor.countParentheticals("texto () vazio"))
    }

    @Test
    fun `parseChapterJson skips headings and numeric poem indentation fields`() {
        val raw = """
            {
              "chapter": {
                "content": [
                  {
                    "type": "verse",
                    "number": 1,
                    "content": [
                      { "text": "O Senhor", "poem": 1 },
                      { "heading": "Título interno" },
                      { "poem": 2 },
                      "é o meu pastor."
                    ]
                  }
                ]
              }
            }
        """.trimIndent()
        val parsed = com.example.data.remote.BibleTranslationsService.parseChapterJson(raw)
        assertEquals("O Senhor é o meu pastor.", parsed[1])
    }

    @Test
    fun `FullBibleStore loads real ranked TSK cross-references with PT-BR previews for Gen 1_1 and John 3_16`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        assertTrue("DB must initialize", store.ensureReady())

        val genRefs = store.loadCrossRefsForChapter(bookOrder = 1, chapter = 1)
        val gen11 = genRefs[1]
        assertNotNull("Genesis 1:1 should have TSK cross-references", gen11)
        assertTrue("Genesis 1:1 should have multiple parallels", gen11!!.size >= 5)
        assertTrue("Genesis 1:1 parallels should include John 1:1", gen11.any { it.bookOrder == 43 && it.startChapter == 1 && it.startVerse == 1 })

        val enrichedGen = store.loadParallelVersesWithText(gen11.take(3))
        assertTrue("Enriched parallels must include real PT-BR text preview", enrichedGen.all { it.textPreview.isNotBlank() })

        val johnRefs = store.loadCrossRefsForChapter(bookOrder = 43, chapter = 3)
        val john316 = johnRefs[16]
        assertNotNull("John 3:16 should have TSK cross-references", john316)
        assertTrue("John 3:16 parallels should include Romans 5:8 or 1 John 4:9", john316!!.any {
            (it.bookOrder == 45 && it.startChapter == 5 && it.startVerse == 8) ||
                (it.bookOrder == 62 && it.startChapter == 4 && it.startVerse == 9)
        })
    }
}
