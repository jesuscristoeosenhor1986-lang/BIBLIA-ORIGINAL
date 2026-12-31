package com.example

import com.example.data.corpus.TheologicalSchoolCategory
import com.example.data.corpus.TheologicalSchoolsCatalog
import com.example.data.remote.SchoolPerspective
import com.example.data.remote.SchoolsAnalysisLens
import com.example.data.remote.SchoolsExegesis
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TheologicalSchoolsCatalogTest {

    @Test
    fun allCategoriesArePopulatedWithUniqueValidSchools() {
        val schools = TheologicalSchoolsCatalog.allSchools
        assertEquals(schools.size, schools.map { it.id }.distinct().size)
        assertTrue("Expected at least 30 schools", schools.size >= 30)

        TheologicalSchoolCategory.entries.forEach { category ->
            val count = TheologicalSchoolsCatalog.countByCategory(category)
            assertTrue("Category ${category.name} should have at least 3 schools", count >= 3)
        }

        schools.forEach { school ->
            assertTrue("Blank id", school.id.isNotBlank())
            assertTrue("Blank name for ${school.id}", school.name.isNotBlank())
            assertTrue("Blank corePrinciple for ${school.id}", school.corePrinciple.isNotBlank())
            assertTrue("Blank criticalAnalysisFocus for ${school.id}", school.criticalAnalysisFocus.isNotBlank())
            assertTrue("Blank exegesisMethod for ${school.id}", school.exegesisMethod.isNotBlank())
            assertTrue("Blank hermeneuticalKey for ${school.id}", school.hermeneuticalKey.isNotBlank())
            assertTrue("Blank theologicalEmphasis for ${school.id}", school.theologicalEmphasis.isNotBlank())
            assertTrue("Blank tensionsAndLimits for ${school.id}", school.tensionsAndLimits.isNotBlank())
        }
    }

    @Test
    fun filterMatchesCategoryAndSearchQuery() {
        val critical = TheologicalSchoolsCatalog.filter(TheologicalSchoolCategory.CRITICAL, "")
        assertTrue(critical.isNotEmpty())
        assertTrue(critical.all { it.category == TheologicalSchoolCategory.CRITICAL })

        val calvino = TheologicalSchoolsCatalog.filter(null, "Calvino")
        assertTrue(calvino.any { it.id == "reformada_pactual" })

        val textual = TheologicalSchoolsCatalog.filter(TheologicalSchoolCategory.CRITICAL, "textual")
        assertTrue(textual.any { it.id == "critica_textual" })
    }

    @Test
    fun promptIncludesAllFourAnalyticalAxes() {
        val school = TheologicalSchoolsCatalog.allSchools.first()
        val prompt = school.buildAiAnalysisPrompt("Romanos 8:28")
        assertTrue(prompt.contains("Romanos 8:28"))
        assertTrue(prompt.contains("Análise Crítica"))
        assertTrue(prompt.contains("Exegese"))
        assertTrue(prompt.contains("Hermenêutica"))
        assertTrue(prompt.contains("Teológica"))
    }

    @Test
    fun shareableSchoolsExegesisIncludesAllFourAxes() {
        val exegesis = SchoolsExegesis(
            reference = "João 1:1",
            generalConsensusPt = "Consenso textual estável.",
            hermeneuticalNotePt = "Debate sobre anartria de theos.",
            eschatologicalRelevancePt = "Mínima.",
            perspectives = listOf(
                SchoolPerspective(
                    schoolName = "Histórico-Gramatical",
                    category = "Hermenêutica",
                    stanceSummaryPt = "Leitura sintática e contextual.",
                    textualBasisPt = "Regra de Colwell e ordem marcada.",
                    keyRepresentativesPt = "Wallace",
                    critiqueOrTensionPt = "Tensão com leituras especulativas.",
                    criticalAnalysisPt = "Texto estável em P66 e P75.",
                    hermeneuticsPt = "Sentido intencionado pelo autor.",
                    theologyNotePt = "Divindade e distinção pessoal do Logos."
                )
            ),
            convergenceSummaryPt = "Convergência na centralidade do Logos.",
            lens = SchoolsAnalysisLens.ALL
        )
        val text = exegesis.toShareableText()
        assertTrue(text.contains("Análise crítica: Texto estável em P66 e P75."))
        assertTrue(text.contains("Exegese / Base textual: Regra de Colwell e ordem marcada."))
        assertTrue(text.contains("Hermenêutica: Sentido intencionado pelo autor."))
        assertTrue(text.contains("Síntese teológica: Divindade e distinção pessoal do Logos."))
    }
}
