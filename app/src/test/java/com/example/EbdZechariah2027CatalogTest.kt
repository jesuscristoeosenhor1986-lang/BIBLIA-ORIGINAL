package com.example

import com.example.data.corpus.EbdZechariah2027Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EbdZechariah2027CatalogTest {

    @Test
    fun `catalog exposes all 13 doctoral Zechariah lessons in order with valid deep links`() {
        val lessons = EbdZechariah2027Catalog.allLessons
        assertEquals(13, lessons.size)
        assertEquals((1..13).toList(), lessons.map { it.number })
        assertEquals(38, EbdZechariah2027Catalog.metadata.biblicalBookOrder)

        lessons.forEach { lesson ->
            assertTrue("Title blank in lesson ${lesson.number}", lesson.title.isNotBlank())
            assertTrue("Date blank in lesson ${lesson.number}", lesson.dateLabel.isNotBlank())
            assertTrue("Reading ref blank in lesson ${lesson.number}", lesson.readingRef.isNotBlank())
            assertTrue("Historical context blank in lesson ${lesson.number}", lesson.dateAndHistoricalContext.length >= 120)
            assertTrue("Textual criticism blank in lesson ${lesson.number}", lesson.textualCriticismAndLxx.length >= 120)
            assertTrue("Grammatical exegesis blank in lesson ${lesson.number}", lesson.grammaticalExegesis.length >= 120)
            assertTrue("Canonical theology blank in lesson ${lesson.number}", lesson.canonicalAndMessianicTheology.length >= 100)
            assertTrue("Key terms missing in lesson ${lesson.number}", lesson.keyTerms.size >= 3)
            assertTrue("Bibliography missing in lesson ${lesson.number}", lesson.bibliographicAnchors.isNotEmpty())
            assertTrue("Seminar questions missing in lesson ${lesson.number}", lesson.seminarQuestions.size >= 3)
            assertTrue("Verse links missing in lesson ${lesson.number}", lesson.verseLinks.isNotEmpty())

            lesson.keyTerms.forEach { term ->
                assertTrue("Hebrew blank in lesson ${lesson.number}", term.hebrew.isNotBlank())
                assertTrue("Strong blank in lesson ${lesson.number}", term.strong.startsWith("H"))
                assertTrue("Analysis blank in lesson ${lesson.number}", term.analysis.isNotBlank())
            }

            lesson.verseLinks.forEach { link ->
                assertTrue("Invalid chapter ${link.chapter} in lesson ${lesson.number}", link.chapter in 1..14)
                assertTrue("Invalid verse ${link.verse} in lesson ${lesson.number}", link.verse >= 1)
            }

            assertEquals("Texto Áureo (Revista CPAD)", lesson.goldenTextLabel)
            assertEquals("Verdade Prática (Revista CPAD)", lesson.synthesisLabel)
            assertTrue("Golden text blank in lesson ${lesson.number}", lesson.goldenText.length >= 25)
            assertTrue("Practical truth blank in lesson ${lesson.number}", lesson.synthesisText.length >= 25)
            assertTrue("Objectives missing in lesson ${lesson.number}", lesson.lessonObjectives.size >= 3)
            assertEquals("Expected 3 magazine topics in lesson ${lesson.number}", 3, lesson.magazineTopics.size)
            assertTrue("Topics source note blank in lesson ${lesson.number}", lesson.topicsSourceNote.isNotBlank())
            assertEquals("Expected 5 practical class steps in lesson ${lesson.number}", 5, lesson.practicalClassSteps.size)
            assertTrue("Case study blank in lesson ${lesson.number}", lesson.classroomCaseStudy.length >= 60)
            assertTrue("Weekly challenge blank in lesson ${lesson.number}", lesson.weeklyChallenge.length >= 50)
            assertTrue("Theological schools note blank in lesson ${lesson.number}", lesson.theologicalSchoolsNote.length >= 60)

            val aiPrompt = lesson.buildTheologicalSchoolsAiPrompt()
            assertTrue("AI prompt missing critical axis in lesson ${lesson.number}", aiPrompt.contains("Análise Crítica"))
            assertTrue("AI prompt missing exegesis axis in lesson ${lesson.number}", aiPrompt.contains("Exegese"))
            assertTrue("AI prompt missing hermeneutics axis in lesson ${lesson.number}", aiPrompt.contains("Hermenêutica"))
            assertTrue("AI prompt missing theology axis in lesson ${lesson.number}", aiPrompt.contains("Teologia"))

            assertTrue("Reading ranges missing in lesson ${lesson.number}", lesson.readingRanges.isNotEmpty())
            lesson.readingRanges.forEach { range ->
                assertTrue("Invalid book order ${range.bookOrder} in lesson ${lesson.number}", range.bookOrder in 1..66)
                assertTrue("Invalid chapter ${range.chapter} in lesson ${lesson.number}", range.chapter >= 1)
                assertTrue("Invalid verse bounds in lesson ${lesson.number}", range.startVerse in 1..range.endVerse)
            }
            assertNotNull("Golden text ref missing in lesson ${lesson.number}", lesson.goldenTextRef)
            assertTrue(
                "Golden text language unexpected in lesson ${lesson.number}: ${lesson.goldenTextLanguage}",
                lesson.goldenTextLanguage == "Hebraico Massorético" || lesson.goldenTextLanguage == "Grego Koinê"
            )
            assertTrue("Golden text grammar note too short in lesson ${lesson.number}", lesson.goldenTextGrammarNote.length >= 150)
            assertTrue("Theological lenses missing in lesson ${lesson.number}", lesson.theologicalLenses.size >= 4)
            assertTrue("Eschatological lenses missing in lesson ${lesson.number}", lesson.eschatologicalLenses.size >= 3)

            assertNotNull(EbdZechariah2027Catalog.getLesson(lesson.number))
        }
    }
}
