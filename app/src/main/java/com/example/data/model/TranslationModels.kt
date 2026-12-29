package com.example.data.model

enum class TranslationPhilosophy(val label: String) {
    FORMAL("Equivalência Formal"),
    OPTIMAL("Equilibrada / Ótima"),
    DYNAMIC("Equivalência Dinâmica"),
    LITERAL("Ultra-Literal"),
    EXPLANATORY("Explicativa / Estudo"),
    ORIGINAL("Texto Original")
}

enum class TranslationSource {
    /** Stored directly in the bundled offline SQLite database (`verses` table). */
    PRIMARY_OFFLINE,
    /** Stored directly in the bundled offline SQLite database (`pt_translations` table). */
    BUNDLED_OFFLINE,
    /** Open-license translation fetched on-demand from bible.helloao.org and cached offline in SQLite. */
    HELLOAO_ONLINE
}

data class TranslationMetadata(
    val id: String,
    val shortCode: String,
    val name: String,
    val languageCode: String,
    val languageLabel: String,
    val year: String,
    val textualBase: String,
    val philosophy: TranslationPhilosophy,
    val scopeLabel: String,
    val licenseLabel: String,
    val attribution: String,
    val description: String,
    val source: TranslationSource,
    val coversOldTestament: Boolean = true,
    val coversNewTestament: Boolean = true,
    val coversDeuterocanonical: Boolean = false
) {
    val isOfflineBundled: Boolean
        get() = source != TranslationSource.HELLOAO_ONLINE

    fun coversBook(bookOrder: Int): Boolean = when {
        bookOrder in 1..39 -> coversOldTestament
        bookOrder in 40..66 -> coversNewTestament
        bookOrder in 67..77 -> coversDeuterocanonical
        bookOrder in 78..84 -> id == "por_bsl"
        else -> false
    }
}

data class ReferenceCatalogEntry(
    val id: String,
    val shortCode: String,
    val name: String,
    val languageLabel: String,
    val year: String,
    val publisher: String,
    val textualBase: String,
    val philosophy: TranslationPhilosophy,
    val licenseSummary: String,
    val isOpenInApp: Boolean,
    val openTranslationId: String? = null,
    val equivalentOpenId: String,
    val notes: String,
    val officialUrl: String? = null,
    val youVersionCode: String? = null
)

data class RemoteTranslationSummary(
    val id: String,
    val shortName: String,
    val name: String,
    val englishName: String,
    val languageCode: String,
    val languageEnglishName: String,
    val numberOfBooks: Int,
    val licenseUrl: String
)

data class ComparedVerseEntry(
    val translationId: String,
    val shortCode: String,
    val title: String,
    val languageLabel: String,
    val philosophyLabel: String,
    val licenseLabel: String,
    val text: String,
    val isBundledOffline: Boolean,
    val isActivePrimary: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
