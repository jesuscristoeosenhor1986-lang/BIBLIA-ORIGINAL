package com.example.data.model

/**
 * Controls which Masoretic layer is shown for Old Testament (Hebrew) verses.
 */
enum class MasoreticDisplayMode(val label: String, val shortLabel: String, val description: String) {
    CONSONANTAL(
        label = "Consonantal",
        shortLabel = "Sem vogais",
        description = "Somente consoantes, como num pergaminho tradicional (Sefer Torá)"
    ),
    NIQQUD(
        label = "Com Niqqud",
        shortLabel = "Niqqud",
        description = "Consoantes e sinais vocálicos massoréticos sem acentos de cantilação"
    ),
    FULL_CANTILLATION(
        label = "Massorético Completo",
        shortLabel = "Te'amim",
        description = "Códice de Leningrado (WLC) integral com niqqud e te'amim"
    ),
    PARALLEL_LXX(
        label = "Comparar LXX",
        shortLabel = "LXX",
        description = "Lado a lado: Massorético, Consonantal e Septuaginta Grega (Swete 1930)"
    )
}

/**
 * Controls which Hebrew pronunciation tradition(s) are displayed beneath OT verses.
 */
enum class PronunciationViewMode(val label: String, val shortLabel: String) {
    SEPHARDIC("Sefardita Moderna", "Sefardita"),
    TIBERIAN("Tiberiana Clássica", "Tiberiana"),
    BOTH("Ambas (Comparada)", "Ambas")
}

/**
 * Represents a real Ketiv (written in scroll) vs Qere (read aloud) variant from the WLC.
 */
data class KetivQereVariant(
    val ketiv: String,
    val qere: String,
    val strongCode: String = "",
    val wordPosition: Int = 0,
    val isPerpetuum: Boolean = false,
    val explanationPt: String = ""
)

enum class PauseLevel(val label: String) {
    VERSE_END("Fim de versículo"),
    MAJOR_DISJUNCTIVE("Pausa principal"),
    SECONDARY_DISJUNCTIVE("Pausa secundária")
}

/**
 * Describes a cantillation pause accent (te'amim disjunctive mark) detected in a verse.
 */
data class MasoreticPauseMark(
    val symbol: String,
    val unicodeChar: Char,
    val namePt: String,
    val nameHebrew: String,
    val level: PauseLevel,
    val rolePt: String,
    val symbolId: String
)

/**
 * Enriched Masoretic and Septuagint parallel data for a single Old Testament verse.
 */
data class MasoreticVerseData(
    val wlcFull: String,
    val niqqudOnly: String,
    val consonantal: String,
    val ketivQere: List<KetivQereVariant>,
    val pauses: List<MasoreticPauseMark>,
    val lxxGreek: String? = null,
    val lxxNote: String? = null
)

/**
 * Summary of Ketiv/Qere coverage for one of the 39 OT books in the Masoretic Hub.
 */
data class MasoreticBookSummary(
    val bookOrder: Int,
    val bookNamePt: String,
    val nameOriginal: String,
    val sectionLabel: String,
    val chaptersCount: Int,
    val kqVersesCount: Int,
    val kqVariantsCount: Int
)

/**
 * Entry returned when browsing verses that contain Ketiv/Qere variants.
 */
data class KetivQereVerseRef(
    val bookOrder: Int,
    val bookNamePt: String,
    val chapter: Int,
    val verse: Int,
    val wlcFull: String,
    val ptBrText: String,
    val variants: List<KetivQereVariant>
)

enum class MasoreticSymbolCategory(val label: String, val shortLabel: String) {
    NIQQUD("Vogais (Niqqud)", "Niqqud"),
    DAGESH_POINTS("Daguesh & Pontos", "Daguesh"),
    STRUCTURAL("Sinais Estruturais", "Sinais"),
    TEAMIM_DISJUNCTIVE("Te'amim Disjuntivos", "Pausas"),
    TEAMIM_CONJUNCTIVE("Te'amim Conjuntivos", "Ligação"),
    PAUSAL_FORMS("Formas Pausais", "Pausais"),
    KETIV_QERE("Ketiv / Qere", "K / Q")
}

data class MasoreticSymbolEntry(
    val id: String,
    val category: MasoreticSymbolCategory,
    val glyph: String,
    val namePt: String,
    val nameHebrew: String,
    val unicodeHex: String,
    val functionPt: String,
    val exampleWithMark: String,
    val exampleWithoutMark: String,
    val exampleMeaningPt: String,
    val phoneticSephardic: String,
    val phoneticTiberian: String,
    val referenceLabel: String,
    val passageId: String,
    val verseNumber: Int,
    val tipPt: String
)
