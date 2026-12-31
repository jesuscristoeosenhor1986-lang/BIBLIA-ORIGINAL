package com.example.data.model

data class HebrewKeyTerm(
    val hebrew: String,
    val translit: String,
    val strong: String,
    val morphology: String,
    val analysis: String
)

data class EbdVerseLink(
    val label: String,
    val chapter: Int,
    val verse: Int
)

data class EbdLessonTopic(
    val number: String,
    val title: String,
    val summaryAndApplication: String
)

data class EbdClassStep(
    val durationLabel: String,
    val phase: String,
    val instructions: String
)

data class EbdPracticalClassPlan(
    val lessonNumber: Int,
    val lessonObjectives: List<String>,
    val magazineTopics: List<EbdLessonTopic>,
    val topicsSourceNote: String,
    val practicalClassSteps: List<EbdClassStep>,
    val classroomCaseStudy: String,
    val weeklyChallenge: String,
    val theologicalSchoolsNote: String
)

data class EbdVerseRange(
    val bookOrder: Int,
    val bookAbbrev: String,
    val chapter: Int,
    val startVerse: Int,
    val endVerse: Int
) {
    fun contains(verseNumber: Int): Boolean = verseNumber in startVerse..endVerse
}

data class EbdLensEntry(
    val schoolName: String,
    val focusLabel: String,
    val analysis: String
)

data class EbdDeepLessonEnrichment(
    val lessonNumber: Int,
    val readingRanges: List<EbdVerseRange>,
    val goldenTextRef: EbdVerseRange,
    val goldenTextLanguage: String,
    val goldenTextGrammarNote: String,
    val theologicalLenses: List<EbdLensEntry>,
    val eschatologicalLenses: List<EbdLensEntry>
)

data class EbdDiscoveredLink(
    val title: String,
    val url: String,
    val badge: String = ""
)

data class EbdExegeticalLesson(
    val number: Int,
    val dateLabel: String,
    val title: String,
    val readingRef: String,
    val primaryChapter: Int,
    val primaryVerse: Int,
    val goldenTextLabel: String,
    val goldenText: String,
    val synthesisLabel: String,
    val synthesisText: String,
    val dateAndHistoricalContext: String,
    val literaryStructureAndGenre: String,
    val textualCriticismAndLxx: String,
    val grammaticalExegesis: String,
    val keyTerms: List<HebrewKeyTerm>,
    val canonicalAndMessianicTheology: String,
    val bibliographicAnchors: List<String>,
    val pastoralAndDidacticApplication: String,
    val seminarQuestions: List<String>,
    val verseLinks: List<EbdVerseLink>,
    val lessonObjectives: List<String> = emptyList(),
    val magazineTopics: List<EbdLessonTopic> = emptyList(),
    val topicsSourceNote: String = "",
    val practicalClassSteps: List<EbdClassStep> = emptyList(),
    val classroomCaseStudy: String = "",
    val weeklyChallenge: String = "",
    val theologicalSchoolsNote: String = "",
    val readingRanges: List<EbdVerseRange> = emptyList(),
    val goldenTextRef: EbdVerseRange? = null,
    val goldenTextLanguage: String = "",
    val goldenTextGrammarNote: String = "",
    val theologicalLenses: List<EbdLensEntry> = emptyList(),
    val eschatologicalLenses: List<EbdLensEntry> = emptyList()
) {
    fun withPracticalPlan(plan: EbdPracticalClassPlan?): EbdExegeticalLesson {
        if (plan == null) return this
        return copy(
            lessonObjectives = plan.lessonObjectives,
            magazineTopics = plan.magazineTopics,
            topicsSourceNote = plan.topicsSourceNote,
            practicalClassSteps = plan.practicalClassSteps,
            classroomCaseStudy = plan.classroomCaseStudy,
            weeklyChallenge = plan.weeklyChallenge,
            theologicalSchoolsNote = plan.theologicalSchoolsNote
        )
    }

    fun withDeepEnrichment(enrichment: EbdDeepLessonEnrichment?): EbdExegeticalLesson {
        if (enrichment == null) return this
        return copy(
            readingRanges = enrichment.readingRanges,
            goldenTextRef = enrichment.goldenTextRef,
            goldenTextLanguage = enrichment.goldenTextLanguage,
            goldenTextGrammarNote = enrichment.goldenTextGrammarNote,
            theologicalLenses = enrichment.theologicalLenses,
            eschatologicalLenses = enrichment.eschatologicalLenses
        )
    }

    fun buildTheologicalSchoolsAiPrompt(): String {
        val topicsSummary = magazineTopics.joinToString("; ") { "${it.number} - ${it.title}" }
        return buildString {
            append("Analise a Lição $number da EBD CPAD (1º Trimestre 2027 — Zacarias): ")
            append("\"$title\" (Leitura Bíblica em Classe: $readingRef). ")
            append("Texto Áureo: $goldenText ")
            append("Verdade Prática: $synthesisText ")
            if (topicsSummary.isNotBlank()) {
                append("Tópicos da aula: $topicsSummary. ")
            }
            append("Apresente a análise comparada pelas principais escolas teológicas ")
            append("(Pentecostal/Dispensacionalista, Reformada/Aliança, Amilenista, Histórico-Gramatical, ")
            append("Crítica Textual/LXX e Hermenêutica Judaica do 2º Templo) nos 4 eixos: ")
            append("1) Análise Crítica; 2) Exegese (hebraico/grego + Strong); 3) Hermenêutica e Escatologia; 4) Teologia e Aplicação Prática em sala de aula.")
        }
    }
}

data class EbdQuarterlyMetadata(
    val title: String,
    val subtitle: String,
    val quarterLabel: String,
    val publisher: String,
    val commentator: String,
    val biblicalBookPt: String,
    val biblicalBookHebrew: String,
    val biblicalBookOrder: Int,
    val sourceUrl: String,
    val prolegomenaTitle: String,
    val prolegomenaSummary: List<Pair<String, String>>
)
