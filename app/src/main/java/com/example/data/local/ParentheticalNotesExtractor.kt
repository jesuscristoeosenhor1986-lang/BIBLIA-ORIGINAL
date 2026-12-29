package com.example.data.local

import com.example.data.model.BibleCatalog

data class ParentheticalNote(
    val sourceLabel: String,
    val content: String,
    val kindLabel: String
)

data class ParallelReference(
    val bookOrder: Int,
    val startChapter: Int,
    val startVerse: Int,
    val endChapter: Int,
    val endVerse: Int,
    val votes: Int,
    val shortLabel: String,
    val textPreview: String = ""
) {
    val passageId: String
        get() = BibleCatalog.chapterId(bookOrder, startChapter)

    val focusVerseId: String
        get() = FullBibleStore.fullVerseId(bookOrder, startChapter, startVerse)
}

object ParentheticalNotesExtractor {

    private val parenRegex = Regex("\\(([^()]{2,260})\\)")
    private val bracketTagRegex = Regex("\\[(MET|MTY|HYP|EUP|SIM|IRO|SYD|PRS|RTH|CHI|DOU|SAR|IDM|LIT)\\]")

    private val tagExplanations: Map<String, String> = mapOf(
        "MET" to "Metáfora — comparação implícita entre duas realidades.",
        "MTY" to "Metonímia — uso de uma palavra associada (ex.: 'mão' por ação).",
        "HYP" to "Hipérbole — ênfase retórica para causar impacto espiritual.",
        "EUP" to "Eufemismo — expressão suavizada (ex.: 'dormir' por morrer).",
        "SIM" to "Símile — comparação explícita com 'como' ou 'semelhante a'.",
        "IRO" to "Ironia — afirmação cujo sentido pretendido é o oposto literal.",
        "SYD" to "Sinédoque — parte usada para representar o todo (ou vice-versa).",
        "PRS" to "Personificação — atributos humanos dados a coisas ou ideias.",
        "RTH" to "Pergunta Retórica — pergunta que enfatiza uma resposta óbvia.",
        "CHI" to "Quiasmo — estrutura poética em espelho (A–B–B'–A').",
        "DOU" to "Duplicação / Paralelismo enfático.",
        "SAR" to "Sarcasmo / repreensão incisiva.",
        "IDM" to "Expressão idiomática do original.",
        "LIT" to "Nota literal do texto fonte."
    )

    /** Returns true if text contains any parenthetical clarification `( ... )` or rhetorical tag `[MET]`. */
    fun hasParentheticals(text: String): Boolean =
        text.contains('(') && text.contains(')') || bracketTagRegex.containsMatchIn(text)

    /** Counts inline parenthetical remarks in a single verse string. */
    fun countParentheticals(text: String): Int =
        parenRegex.findAll(text).count() + bracketTagRegex.findAll(text).count()

    /**
     * Extracts all real parenthetical clarifications and bracketed rhetorical figures
     * across the active verse and all bundled PT-BR translations for comparison.
     */
    fun extractNotes(
        activeText: String,
        translationsMap: Map<String, String>
    ): List<ParentheticalNote> {
        val out = mutableListOf<ParentheticalNote>()
        val seenContent = mutableSetOf<String>()

        fun scan(sourceLabel: String, text: String) {
            parenRegex.findAll(text).forEach { match ->
                val raw = match.groupValues[1].trim()
                val key = raw.lowercase()
                if (raw.length >= 2 && seenContent.add(key)) {
                    val kind = when {
                        raw.startsWith("OU", ignoreCase = true) -> "Tradução alternativa"
                        raw.contains("hebr", ignoreCase = true) || raw.contains("greg", ignoreCase = true) -> "Nota do original"
                        else -> "Parêntese explicativo"
                    }
                    out.add(ParentheticalNote(sourceLabel = sourceLabel, content = raw, kindLabel = kind))
                }
            }
            bracketTagRegex.findAll(text).forEach { match ->
                val code = match.groupValues[1]
                val explanation = tagExplanations[code] ?: return@forEach
                val key = "tag_$code"
                if (seenContent.add(key)) {
                    out.add(
                        ParentheticalNote(
                            sourceLabel = sourceLabel,
                            content = "[$code] $explanation",
                            kindLabel = "Figura de linguagem"
                        )
                    )
                }
            }
        }

        scan("Texto ativo", activeText)
        val labelById = mapOf(
            "por_blj" to "BLIVRE",
            "por_bsl" to "BPM",
            "por_onbv" to "ONBV",
            "por_matos" to "Pe. Matos Soares",
            "por_blt" to "BLT",
            "por_tft" to "TfT"
        )
        translationsMap.forEach { (tid, txt) ->
            scan(labelById[tid] ?: tid.uppercase(), txt)
        }
        return out
    }

    /** Parses compact `cross_refs.refs` format (`"43.1.1-1.3:391|58.11.3:282"`) into structured references. */
    fun parseCrossRefs(raw: String): List<ParallelReference> {
        if (raw.isBlank()) return emptyList()
        val out = mutableListOf<ParallelReference>()
        raw.split('|').forEach { token ->
            val trimmed = token.trim()
            if (trimmed.isEmpty()) return@forEach
            val parts = trimmed.split(':')
            val refPart = parts[0]
            val votes = parts.getOrNull(1)?.toIntOrNull() ?: 0
            val rangeParts = refPart.split('-')
            val startTokens = rangeParts[0].split('.')
            if (startTokens.size != 3) return@forEach
            val b = startTokens[0].toIntOrNull() ?: return@forEach
            val sc = startTokens[1].toIntOrNull() ?: return@forEach
            val sv = startTokens[2].toIntOrNull() ?: return@forEach
            val book = BibleCatalog.getBook(b) ?: return@forEach

            var ec = sc
            var ev = sv
            if (rangeParts.size == 2) {
                val endTokens = rangeParts[1].split('.')
                if (endTokens.size == 2) {
                    ec = endTokens[0].toIntOrNull() ?: sc
                    ev = endTokens[1].toIntOrNull() ?: sv
                }
            }
            val abbrev = shortBookAbbrev(b, book.namePt)
            val label = when {
                ec == sc && ev == sv -> "$abbrev $sc:$sv"
                ec == sc -> "$abbrev $sc:$sv–$ev"
                else -> "$abbrev $sc:$sv–$ec:$ev"
            }
            out.add(
                ParallelReference(
                    bookOrder = b,
                    startChapter = sc,
                    startVerse = sv,
                    endChapter = ec,
                    endVerse = ev,
                    votes = votes,
                    shortLabel = label
                )
            )
        }
        return out
    }

    private fun shortBookAbbrev(order: Int, fallback: String): String = when (order) {
        1 -> "Gn"; 2 -> "Êx"; 3 -> "Lv"; 4 -> "Nm"; 5 -> "Dt"
        6 -> "Js"; 7 -> "Jz"; 8 -> "Rt"; 9 -> "1Sm"; 10 -> "2Sm"
        11 -> "1Rs"; 12 -> "2Rs"; 13 -> "1Cr"; 14 -> "2Cr"; 15 -> "Ed"
        16 -> "Ne"; 17 -> "Et"; 18 -> "Jó"; 19 -> "Sl"; 20 -> "Pv"
        21 -> "Ec"; 22 -> "Ct"; 23 -> "Is"; 24 -> "Jr"; 25 -> "Lm"
        26 -> "Ez"; 27 -> "Dn"; 28 -> "Os"; 29 -> "Jl"; 30 -> "Am"
        31 -> "Ob"; 32 -> "Jn"; 33 -> "Mq"; 34 -> "Na"; 35 -> "Hc"
        36 -> "Sf"; 37 -> "Ag"; 38 -> "Zc"; 39 -> "Ml"
        40 -> "Mt"; 41 -> "Mc"; 42 -> "Lc"; 43 -> "Jo"; 44 -> "At"
        45 -> "Rm"; 46 -> "1Co"; 47 -> "2Co"; 48 -> "Gl"; 49 -> "Ef"
        50 -> "Fp"; 51 -> "Cl"; 52 -> "1Ts"; 53 -> "2Ts"; 54 -> "1Tm"
        55 -> "2Tm"; 56 -> "Tt"; 57 -> "Fm"; 58 -> "Hb"; 59 -> "Tg"
        60 -> "1Pe"; 61 -> "2Pe"; 62 -> "1Jo"; 63 -> "2Jo"; 64 -> "3Jo"
        65 -> "Jd"; 66 -> "Ap"
        else -> fallback.take(4)
    }
}
