package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.corpus.CulturalContextData
import com.example.data.corpus.CulturalSphere
import com.example.data.local.FullBibleStore
import com.example.data.model.BibleCatalog
import com.example.ui.BibliaAuthenticatedApp
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BibleNavigationAndStoreTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `full bible store extracts asset and loads all 152 books including all apocrypha`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = FullBibleStore(context)
        val ready = store.ensureReady()
        assertTrue(
            "FullBibleStore.ensureReady() returned false! lastError=${store.lastError}",
            ready
        )

        val total = store.getTotalVersesCount()
        assertTrue("Expected > 55000 verses, got $total", total > 55000)

        // Verify chapter 1 and final chapter of every single book (1..152) across OT, NT, and Apocrypha
        for (book in BibleCatalog.books) {
            val firstChapter = store.loadChapter(book.order, 1, emptyMap())
            assertNotNull("Missing ${book.namePt} 1", firstChapter)
            assertTrue(
                "Expected verses in ${book.namePt} 1",
                (firstChapter?.verses?.size ?: 0) > 0
            )
            if (book.chapterCount > 1) {
                val lastChapter = store.loadChapter(book.order, book.chapterCount, emptyMap())
                assertNotNull("Missing ${book.namePt} ${book.chapterCount}", lastChapter)
                assertTrue(
                    "Expected verses in ${book.namePt} ${book.chapterCount}",
                    (lastChapter?.verses?.size ?: 0) > 0
                )
            }
        }

        // Spot-check real PT-BR & Greek Swete deuterocanonical text
        val tobias1 = store.loadChapter(67, 1, emptyMap())!!
        assertTrue(tobias1.verses.first().ptBrText.contains("Tobias"))
        assertTrue(tobias1.verses.first().originalText.contains("Τωβε"))

        val macc1 = store.loadChapter(73, 1, emptyMap())!!
        assertTrue(macc1.verses.first().ptBrText.contains("Alexandre"))

        // Spot-check book 83 (Oração de Manassés) bundled PT-BR + Greek
        val manasses = store.loadChapter(83, 1, emptyMap())!!
        assertTrue(
            "Expected PT-BR 'Senhor' in Oração de Manassés, got: ${manasses.verses.first().ptBrText}",
            manasses.verses.first().ptBrText.contains("Senhor", ignoreCase = true)
        )
        assertTrue(manasses.verses.first().originalText.isNotBlank())

        val ps151 = store.loadChapter(84, 1, emptyMap())!!
        assertTrue(ps151.verses.first().originalText.contains("ψαλμὸς"))

        // Spot-check 1 Enoque (107 ch), Jubileus (50 ch), Jasar (91 ch)
        val enoch1 = store.loadChapter(87, 1, emptyMap())!!
        assertTrue(enoch1.verses.first().originalText.isNotBlank())
        assertNotNull(store.loadChapter(87, 107, emptyMap()))
        assertNotNull(store.loadChapter(89, 50, emptyMap()))
        assertNotNull(store.loadChapter(90, 91, emptyMap()))

        // Spot-check NT Apocrypha & Apostolic Fathers
        val thomas = store.loadChapter(141, 1, emptyMap())!!
        assertTrue(thomas.verses.isNotEmpty())
        val didache16 = store.loadChapter(150, 16, emptyMap())!!
        assertTrue(didache16.verses.isNotEmpty())
        val ignatius13 = store.loadChapter(152, 13, emptyMap())!!
        assertTrue(ignatius13.verses.isNotEmpty())

        // Verify PT-BR translation flag
        assertTrue(!FullBibleStore.needsPtBrTranslation(67))
        assertTrue(!FullBibleStore.needsPtBrTranslation(83))
        assertTrue(FullBibleStore.needsPtBrTranslation(87))
        assertTrue(FullBibleStore.needsPtBrTranslation(150))

        val searchTobias = store.search("Tobias", emptyMap(), limit = 10)
        assertTrue("Expected search hits for 'Tobias' in apocrypha", (searchTobias.summary?.apocryphaOccurrences ?: 0) > 0)
    }

    @Test
    fun `books catalog covers all 152 books across OT, NT, and Apocrypha`() {
        assertEquals(152, BibleCatalog.books.size)
        assertEquals(39, BibleCatalog.otBooksCount)
        assertEquals(27, BibleCatalog.ntBooksCount)
        assertEquals(86, BibleCatalog.apocryphaBooksCount)
        assertEquals("Gênesis", BibleCatalog.books.first().namePt)
        assertEquals("Apocalipse", BibleCatalog.getBook(66)?.namePt)
        assertEquals("Tobias", BibleCatalog.getBook(67)?.namePt)
        assertEquals("Oração de Manassés", BibleCatalog.getBook(83)?.namePt)
        assertEquals(107, BibleCatalog.getBook(87)?.chapterCount)
        assertEquals(50, BibleCatalog.getBook(89)?.chapterCount)
        assertEquals(91, BibleCatalog.getBook(90)?.chapterCount)
        assertEquals(16, BibleCatalog.getBook(150)?.chapterCount)
        assertEquals(13, BibleCatalog.getBook(152)?.chapterCount)
    }

    @Test
    fun `user can open OT and NT books and chapters in ReaderScreen`() {
        composeTestRule.setContent {
            BibliaAuthenticatedApp()
        }
        composeTestRule.waitForIdle()

        // Navigate to Books tab
        composeTestRule.onNodeWithTag("nav_books").performClick()
        composeTestRule.waitForIdle()

        // Filter for Exodus (OT) and open chapter 2
        composeTestRule.onNodeWithTag("books_search_input").performTextInput("Êxodo")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("book_card_exo").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pick_chapter_2_2").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("pick_whole_chapter_2_2").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("chapter_picker_back_to_chapters").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pick_chapter_2_2").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("pick_whole_chapter_2_2").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("pick_whole_chapter_2_2").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("verse_card_full_2_2_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onAllNodesWithText("Êxodo 2")[0].assertIsDisplayed()
        composeTestRule.onNodeWithTag("verse_card_full_2_2_1").assertIsDisplayed()

        // Navigate back, filter for Revelation (NT) and open chapter 22 verse 1 via verse grid
        composeTestRule.onNodeWithTag("reader_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("books_search_clear").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("books_search_input").performTextInput("Apocalipse")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("book_card_rev").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chapter_picker_grid").performScrollToKey(22)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pick_chapter_66_22").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("pick_verse_66_22_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("verse_picker_grid").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pick_verse_66_22_1").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("verse_card_full_66_22_1").fetchSemanticsNodes().isNotEmpty() &&
                composeTestRule.onAllNodesWithTag("reader_chapter_picker_trigger").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("verse_card_full_66_22_1").assertIsDisplayed()

        // Reopen chapter picker inside ReaderScreen and jump to verse 5 in the same chapter
        composeTestRule.onNodeWithTag("reader_chapter_picker_trigger").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("chapter_picker_grid").performScrollToKey(22)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pick_chapter_66_22").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("pick_verse_66_22_5").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("pick_verse_66_22_5").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.waitUntil(timeoutMillis = 10_000L) {
            composeTestRule.onAllNodesWithTag("verse_card_full_66_22_5").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("verse_card_full_66_22_5").assertIsDisplayed()
    }

    @Test
    fun `cultural context covers complete OT Jewish customs and NT Jewish Greek Roman cultures`() {
        val ot = CulturalContextData.oldTestamentTopics
        val nt = CulturalContextData.newTestamentTopics

        assertTrue("Expected comprehensive OT Jewish topics", ot.size >= 8)
        assertTrue("All OT topics must belong to Jewish OT sphere", ot.all { it.sphere == CulturalSphere.JEWISH_OT })

        assertTrue("Expected NT Jewish topics", nt.any { it.sphere == CulturalSphere.JEWISH_NT })
        assertTrue("Expected NT Greek topics", nt.any { it.sphere == CulturalSphere.GREEK_NT })
        assertTrue("Expected NT Roman topics", nt.any { it.sphere == CulturalSphere.ROMAN_NT })

        // Verify all clickable scripture reference links point to valid books & chapters
        (ot + nt).forEach { topic ->
            assertTrue("Expected scripture links for ${topic.id}", topic.references.isNotEmpty())
            topic.references.forEach { ref ->
                val book = BibleCatalog.getBook(ref.bookOrder)
                assertNotNull("Invalid bookOrder ${ref.bookOrder} in ${topic.id}", book)
                assertTrue(
                    "Invalid chapter ${ref.chapter} for ${book?.namePt} in ${topic.id}",
                    ref.chapter in 1..(book?.chapterCount ?: 0)
                )
            }
        }
    }
}
