package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.corpus.TranslationCatalog
import com.example.data.local.FullBibleStore
import com.example.data.remote.BibleTranslationsService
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
class TranslationsTest {

    @Test
    fun `all 6 bundled PT-BR translations load real verses for John 3 16`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = FullBibleStore(context)
        assertTrue("DB failed: ${store.lastError}", store.ensureReady())

        val john316 = store.loadPtTranslationsForVerse(43, 3, 16)
        val expectedIds = listOf("por_blj", "por_bsl", "por_onbv", "por_matos", "por_blt", "por_tft")
        for (id in expectedIds) {
            val txt = john316[id]
            assertNotNull("Missing John 3:16 for $id", txt)
            assertTrue("Expected 'Deus' in $id John 3:16: $txt", txt!!.contains("Deus", ignoreCase = true))
        }
    }

    @Test
    fun `OT and deuterocanonical chapters load across bundled PT-BR versions`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = FullBibleStore(context)
        assertTrue(store.ensureReady())

        val bslGen1 = store.loadPtTranslationChapter("por_bsl", 1, 1)
        assertTrue("Expected 31 verses in por_bsl Gen 1, got ${bslGen1.size}", bslGen1.size == 31)

        val onbvGen1 = store.loadPtTranslationChapter("por_onbv", 1, 1)
        assertTrue("Expected >= 30 verses in por_onbv Gen 1, got ${onbvGen1.size}", onbvGen1.size >= 30)

        val matosGen1 = store.loadPtTranslationChapter("por_matos", 1, 1)
        assertTrue("Expected 31 verses in por_matos Gen 1, got ${matosGen1.size}", matosGen1.size == 31)

        // Deuterocanonical Tobias 1 in Matos Soares & BPM
        val matosTob1 = store.loadPtTranslationChapter("por_matos", 67, 1)
        assertTrue("Expected verses in por_matos Tobias 1", matosTob1.isNotEmpty())
        val bslTob1 = store.loadPtTranslationChapter("por_bsl", 67, 1)
        assertTrue("Expected verses in por_bsl Tobias 1", bslTob1.isNotEmpty())

        // NT-only translations
        val bltMat1 = store.loadPtTranslationChapter("por_blt", 40, 1)
        assertTrue("Expected verses in por_blt Mat 1", bltMat1.isNotEmpty())
        val tftMat1 = store.loadPtTranslationChapter("por_tft", 40, 1)
        assertTrue("Expected verses in por_tft Mat 1", tftMat1.isNotEmpty())
        assertTrue("NT-only translation should return empty for OT", store.loadPtTranslationChapter("por_blt", 1, 1).isEmpty())

        val counts = store.getPtTranslationVerseCounts()
        assertTrue((counts["por_bsl"] ?: 0) > 35000)
        assertTrue((counts["por_matos"] ?: 0) > 34000)
        assertTrue((counts["por_onbv"] ?: 0) > 30000)
    }

    @Test
    fun `helloao chapter and catalog JSON parsers clean notes and punctuation`() {
        val sampleChapter = """
            {
              "chapter": {
                "number": 1,
                "content": [
                  {"type": "heading", "content": ["A Criação"]},
                  {"type": "verse", "number": 1, "content": ["No princípio, Deus", {"noteId": 0}, "criou os céus e a terra ."]},
                  {"type": "verse", "number": 2, "content": [{"text": "E a terra era sem forma"}, {"lineBreak": true}, "e vazia."]}
                ]
              }
            }
        """.trimIndent()
        val parsed = BibleTranslationsService.parseChapterJson(sampleChapter)
        assertEquals(2, parsed.size)
        assertEquals("No princípio, Deus criou os céus e a terra.", parsed[1])
        assertEquals("E a terra era sem forma e vazia.", parsed[2])

        val sampleCatalog = """
            {
              "translations": [
                {
                  "id": "eng_kjv",
                  "shortName": "KJV",
                  "name": "King James Version",
                  "englishName": "King James Version",
                  "language": "eng",
                  "languageEnglishName": "English",
                  "numberOfBooks": 66,
                  "licenseUrl": "https://ebible.org/"
                }
              ]
            }
        """.trimIndent()
        val catalog = BibleTranslationsService.parseCatalogJson(sampleCatalog)
        assertEquals(1, catalog.size)
        assertEquals("eng_kjv", catalog.first().id)
        assertEquals(66, catalog.first().numberOfBooks)
    }

    @Test
    fun `reference catalog links every copyrighted edition to a valid open alternative`() {
        assertEquals(6, TranslationCatalog.bundledPortuguese.size)
        assertTrue(TranslationCatalog.featuredWorldTranslations.size >= 15)
        TranslationCatalog.completeReferenceCatalog.forEach { entry ->
            val alt = TranslationCatalog.findById(entry.equivalentOpenId)
            assertNotNull("Invalid equivalentOpenId '${entry.equivalentOpenId}' on ${entry.id}", alt)
        }
    }
}
