package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.corpus.MasoreticSymbolCatalog
import com.example.data.local.FullBibleStore
import com.example.data.local.MasoreticProcessor
import com.example.data.local.PhoneticPronunciationEngine
import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticSymbolCategory
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MasoreticTextTest {

    private val gen1_1Wlc = "בְּרֵאשִׁ֖ית בָּרָ֣א אֱלֹהִ֑ים אֵ֥ת הַשָּׁמַ֖יִם וְאֵ֥ת הָאָֽרֶץ׃"
    private val gen1_2Wlc = "וְהָאָ֗רֶץ הָיְתָ֥ה תֹ֨הוּ֙ וָבֹ֔הוּ וְחֹ֖שֶׁךְ עַל־פְּנֵ֣י תְה֑וֹם וְר֣וּחַ אֱלֹהִ֔ים מְרַחֶ֖פֶת עַל־פְּנֵ֥י הַמָּֽיִם׃"

    @Test
    fun stripTeamim_removesCantillationButKeepsNiqqud() {
        val niqqudOnly = MasoreticProcessor.stripTeamim(gen1_1Wlc)
        assertFalse("Te'amim should be removed", MasoreticProcessor.hasTeamim(niqqudOnly))
        assertTrue("Niqqud (qamets) should be preserved", niqqudOnly.contains('\u05B8'))
        assertTrue("Niqqud (dagesh) should be preserved", niqqudOnly.contains('\u05BC'))
        assertTrue("Shin dot should be preserved", niqqudOnly.contains('\u05C1'))
        assertTrue("Sof pasuq should be preserved", niqqudOnly.contains('\u05C3'))
    }

    @Test
    fun stripVowelsAndTeamim_leavesConsonantsOnly() {
        val consonantal = MasoreticProcessor.stripVowelsAndTeamim(gen1_1Wlc)
        assertFalse(consonantal.any { it in '\u0591'..'\u05C7' })
        assertTrue(consonantal.startsWith("בראשית"))
        assertTrue(consonantal.contains("אלהים"))
    }

    @Test
    fun extractMajorPauses_detectsAtnachtaAndZaqefAndSofPasuq() {
        val pauses1 = MasoreticProcessor.extractMajorPauses(gen1_1Wlc)
        val ids1 = pauses1.map { it.symbolId }.toSet()
        assertTrue(ids1.contains("atnachta"))
        assertTrue(ids1.contains("tipeha"))
        assertTrue(ids1.contains("sof_pasuq"))

        val pauses2 = MasoreticProcessor.extractMajorPauses(gen1_2Wlc)
        val ids2 = pauses2.map { it.symbolId }.toSet()
        assertTrue(ids2.contains("revia"))
        assertTrue(ids2.contains("zaqef_qatan"))
        assertTrue(ids2.contains("atnachta"))
    }

    @Test
    fun parseKetivQereJson_parsesRuth1_8() {
        val json = """[{"k":"יעשה","q":"יַ֣עַשׂ","s":"6213","pos":9}]"""
        val variants = MasoreticProcessor.parseKetivQereJson(json)
        assertEquals(1, variants.size)
        val v = variants.first()
        assertEquals("יעשה", v.ketiv)
        assertEquals("יַ֣עַשׂ", v.qere)
        assertEquals("H6213", v.strongCode)
        assertTrue(v.explanationPt.contains("Ketiv"))
        assertTrue(v.explanationPt.contains("Qere"))
    }

    @Test
    fun pronounceWithPauses_insertsProsodicMarkersAndDiffersByTradition() {
        val seph = MasoreticProcessor.pronounceWithPauses(gen1_1Wlc, HebrewPronunciationStyle.SEPHARDIC_MODERN)
        val tib = MasoreticProcessor.pronounceWithPauses(gen1_1Wlc, HebrewPronunciationStyle.TIBERIAN_CLASSICAL)

        assertTrue("Expected Atnachta pause divider ‖ in Sephardic output: $seph", seph.contains("‖"))
        assertTrue("Expected Atnachta pause divider ‖ in Tiberian output: $tib", tib.contains("‖"))
        assertNotEquals("Sephardic and Tiberian pronunciations should differ", seph, tib)

        val tts = PhoneticPronunciationEngine.toOfflineTtsText(seph)
        assertFalse("Pause symbols should be converted for TTS", tts.contains("‖"))
        assertTrue("TTS should keep comma pause", tts.contains(","))
    }

    @Test
    fun textForMode_returnsCorrectLayer() {
        val data = MasoreticProcessor.buildVerseData(
            wlcFull = gen1_1Wlc,
            kqJson = "",
            lxxGreek = "ΕΝ ΑΡΧΗ ἐποίησεν ὁ θεὸς τὸν οὐρανὸν καὶ τὴν γῆν.",
            bookOrder = 1
        )
        assertEquals(gen1_1Wlc, MasoreticProcessor.textForMode(data, MasoreticDisplayMode.FULL_CANTILLATION))
        assertFalse(MasoreticProcessor.hasTeamim(MasoreticProcessor.textForMode(data, MasoreticDisplayMode.NIQQUD)))
        assertFalse(MasoreticProcessor.textForMode(data, MasoreticDisplayMode.CONSONANTAL).any { it in '\u0591'..'\u05C7' })
    }

    @Test
    fun symbolCatalog_coversAllSevenCategoriesWithUniqueIds() {
        val entries = MasoreticSymbolCatalog.entries
        assertEquals(entries.size, entries.map { it.id }.toSet().size)
        val coveredCategories = entries.map { it.category }.toSet()
        assertEquals(MasoreticSymbolCategory.entries.toSet(), coveredCategories)
        entries.forEach { e ->
            assertTrue("Blank namePt for ${e.id}", e.namePt.isNotBlank())
            assertTrue("Blank exampleWithMark for ${e.id}", e.exampleWithMark.isNotBlank())
            assertTrue("Blank exampleWithoutMark for ${e.id}", e.exampleWithoutMark.isNotBlank())
            assertTrue("Blank sephardic for ${e.id}", e.phoneticSephardic.isNotBlank())
            assertTrue("Blank tiberian for ${e.id}", e.phoneticTiberian.isNotBlank())
        }
    }

    @Test
    fun fullBibleStore_loadsRealMasoreticLxxAndKetivQere() = runTest {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = FullBibleStore(context)
        assertTrue("Store should extract enriched DB", store.ensureReady())

        val gen1 = store.loadMasoreticChapter(1, 1)
        assertTrue("Genesis 1 should load all 31 verses", gen1.size >= 31)
        val v1 = gen1[1]
        assertNotNull(v1)
        assertTrue("Gen 1:1 should have real te'amim", MasoreticProcessor.hasTeamim(v1!!.wlcFull))
        assertTrue("Gen 1:1 should have real LXX Greek", !v1.lxxGreek.isNullOrBlank())

        val ruth1 = store.loadMasoreticChapter(8, 1)
        val r8 = ruth1[8]
        assertNotNull(r8)
        assertTrue("Ruth 1:8 should contain real Ketiv/Qere", r8!!.ketivQere.isNotEmpty())
        assertEquals("יעשה", r8.ketivQere.first().ketiv)

        val summaries = store.loadMasoreticBookSummaries()
        assertEquals(39, summaries.size)
        val totalKq = summaries.sumOf { it.kqVariantsCount }
        assertTrue("Expected > 1000 real Ketiv/Qere variants across OT, got $totalKq", totalKq > 1000)

        val kqList = store.loadKetivQereVerses(bookOrder = 8, limit = 20)
        assertTrue("Ruth should have K/Q verses", kqList.isNotEmpty())
    }
}
