package com.example.data.local

import com.example.data.model.HebrewPronunciationStyle
import com.example.data.model.KetivQereVariant
import com.example.data.model.MasoreticDisplayMode
import com.example.data.model.MasoreticPauseMark
import com.example.data.model.MasoreticVerseData
import com.example.data.model.PauseLevel
import org.json.JSONArray

/**
 * Deterministic utilities for processing Westminster Leningrad Codex (WLC) Hebrew text,
 * stripping/preserving niqqud and te'amim, detecting prosodic pause accents, parsing real
 * Ketiv/Qere annotations, and building phrase-aware pronunciation guides.
 */
object MasoreticProcessor {

    private val PAUSE_DEFINITIONS = listOf(
        PauseDef('\u0591', "֑", "Atnachta", "אֶתְנַחְתָּא", PauseLevel.MAJOR_DISJUNCTIVE,
            "Pausa principal que divide o versículo em duas metades lógicas.", "atnachta"),
        PauseDef('\u05C3', "׃", "Sof Pasuq", "סוֹף פָּסוּק", PauseLevel.VERSE_END,
            "Encerra o versículo e acompanha o Silluq na última palavra tônica.", "sof_pasuq"),
        PauseDef('\u0592', "֒", "Segolta", "סְגוֹלְתָּא", PauseLevel.MAJOR_DISJUNCTIVE,
            "Pausa forte usada antes da primeira metade do versículo (pós-positiva).", "segolta"),
        PauseDef('\u0594', "֔", "Zaqef Qatan", "זָקֵף קָטֹן", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Subdivide uma metade do versículo em frases menores com pausa média.", "zaqef_qatan"),
        PauseDef('\u0595', "֕", "Zaqef Gadol", "זָקֵף גָּדוֹל", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Equivalente enfático do Zaqef Qatan em palavras curtas ou isoladas.", "zaqef_gadol"),
        PauseDef('\u0596', "֖", "Tipeha", "טִפְּחָא", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Pausa cadencial imediatamente antes de Atnachta ou Silluq.", "tipeha"),
        PauseDef('\u0597', "֗", "Revi'a", "רְבִיעַ", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Pausa moderada (um losango sobre a consoante) que separa orações.", "revia"),
        PauseDef('\u0599', "֙", "Pashta", "פַּשְׁטָא", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Pausa leve geralmente antecedendo o Zaqef.", "pashta"),
        PauseDef('\u059B', "֛", "Tevir", "תְּבִיר", PauseLevel.SECONDARY_DISJUNCTIVE,
            "Pausa quebrada que prepara a transição para Tipeha.", "tevir")
    )

    private data class PauseDef(
        val ch: Char,
        val glyph: String,
        val namePt: String,
        val nameHebrew: String,
        val level: PauseLevel,
        val rolePt: String,
        val symbolId: String
    )

    /**
     * Removes cantillation accents (te'amim U+0591..U+05AF) and paseq while keeping
     * all vowel points (niqqud), dagesh, shin/sin dots, maqaf, meteg and sof pasuq.
     */
    fun stripTeamim(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (c in text) {
            if (c in '\u0591'..'\u05AF') continue
            if (c == '\u05C0') continue // paseq vertical bar
            if (c == '\u05BD') continue // meteg/silluq when stripping cantillation
            sb.append(c)
        }
        return sb.toString().replace(Regex("\\s{2,}"), " ").trim()
    }

    /**
     * Strips both vowel points (niqqud) and cantillation marks (te'amim), leaving
     * pure Hebrew consonants — mirroring an unpointed Torah scroll (Sefer Torá).
     */
    fun stripVowelsAndTeamim(text: String): String {
        if (text.isEmpty()) return ""
        val sb = StringBuilder(text.length)
        for (c in text) {
            when {
                c in '\u0591'..'\u05C7' -> {
                    if (c == '\u05BE') sb.append(' ') // replace maqaf with space in scroll view
                }
                else -> sb.append(c)
            }
        }
        return sb.toString().replace(Regex("\\s{2,}"), " ").trim()
    }

    fun textForMode(data: MasoreticVerseData, mode: MasoreticDisplayMode): String = when (mode) {
        MasoreticDisplayMode.CONSONANTAL -> data.consonantal
        MasoreticDisplayMode.NIQQUD -> data.niqqudOnly
        MasoreticDisplayMode.FULL_CANTILLATION,
        MasoreticDisplayMode.PARALLEL_LXX -> data.wlcFull
    }

    fun buildVerseData(
        wlcFull: String,
        kqJson: String,
        lxxGreek: String?,
        bookOrder: Int
    ): MasoreticVerseData {
        val niqqudOnly = stripTeamim(wlcFull)
        val consonantal = stripVowelsAndTeamim(wlcFull)
        val pauses = extractMajorPauses(wlcFull)
        val variants = parseKetivQereJson(kqJson)
        val lxxNote = if (!lxxGreek.isNullOrBlank()) lxxNoteForBook(bookOrder) else missingLxxNote(bookOrder)
        return MasoreticVerseData(
            wlcFull = wlcFull,
            niqqudOnly = niqqudOnly,
            consonantal = consonantal,
            ketivQere = variants,
            pauses = pauses,
            lxxGreek = lxxGreek?.takeIf { it.isNotBlank() },
            lxxNote = lxxNote
        )
    }

    fun extractMajorPauses(wlcFull: String): List<MasoreticPauseMark> {
        if (wlcFull.isEmpty()) return emptyList()
        return PAUSE_DEFINITIONS.filter { def ->
            wlcFull.indexOf(def.ch) >= 0
        }.map { def ->
            MasoreticPauseMark(
                symbol = "ב" + def.glyph,
                unicodeChar = def.ch,
                namePt = def.namePt,
                nameHebrew = def.nameHebrew,
                level = def.level,
                rolePt = def.rolePt,
                symbolId = def.symbolId
            )
        }
    }

    fun parseKetivQereJson(kqJson: String): List<KetivQereVariant> {
        val trimmed = kqJson.trim()
        if (trimmed.isEmpty() || !trimmed.startsWith("[")) return emptyList()
        return try {
            val arr = JSONArray(trimmed)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val ketiv = obj.optString("k", "").trim()
                    val qere = obj.optString("q", "").trim()
                    val strongNum = obj.optString("s", "").trim()
                    val pos = obj.optInt("pos", 0)
                    if (ketiv.isBlank() && qere.isBlank()) continue
                    val strongCode = if (strongNum.isNotEmpty() && strongNum.all { it.isDigit() }) {
                        "H$strongNum"
                    } else {
                        strongNum
                    }
                    add(
                        KetivQereVariant(
                            ketiv = ketiv,
                            qere = qere,
                            strongCode = strongCode,
                            wordPosition = pos,
                            explanationPt = buildKqExplanation(ketiv, qere)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun buildKqExplanation(ketiv: String, qere: String): String {
        val cleanQ = stripVowelsAndTeamim(qere)
        return when {
            ketiv.isBlank() && qere.isNotBlank() ->
                "Qere velo Ketiv: a tradição massorética manda ler “$cleanQ” embora a palavra não apareça escrita nas consoantes."
            qere.isBlank() && ketiv.isNotBlank() ->
                "Ketiv velo Qere: as consoantes “$ketiv” permanecem escritas no texto, mas não são pronunciadas na leitura pública."
            else ->
                "No manuscrito está escrito “$ketiv” (Ketiv), mas os massoretas vocalizaram e instruem ler “$cleanQ” (Qere)."
        }
    }

    /**
     * Generates a PT-BR syllabic pronunciation guide preserving prosodic breathing markers
     * from major Masoretic disjunctive accents (‖ for Atnachta, │ for Zaqef / Segolta / Revi'a).
     */
    fun pronounceWithPauses(
        wlcFull: String,
        style: HebrewPronunciationStyle
    ): String {
        val clean = wlcFull.trim()
        if (clean.isEmpty()) return ""
        val words = clean.split(Regex("\\s+")).filter { it.isNotBlank() }
        val result = mutableListOf<String>()
        words.forEachIndexed { idx, word ->
            if (word == "\u05C0") return@forEachIndexed // skip standalone paseq
            val spoken = PhoneticPronunciationEngine.pronounceHebrew(word, style)
            if (spoken.isBlank()) return@forEachIndexed
            val hasAtnachta = word.indexOf('\u0591') >= 0
            val hasSecondaryBreak = word.indexOf('\u0592') >= 0 ||
                word.indexOf('\u0594') >= 0 ||
                word.indexOf('\u0595') >= 0 ||
                word.indexOf('\u0597') >= 0
            val isLast = idx == words.lastIndex
            result.add(spoken)
            if (!isLast) {
                when {
                    hasAtnachta -> result.add("‖")
                    hasSecondaryBreak -> result.add("│")
                }
            }
        }
        return result.joinToString(" ")
    }

    fun lxxNoteForBook(bookOrder: Int): String? = when (bookOrder) {
        19 -> "Nota LXX: nos Salmos 10–147, a numeração da Septuaginta frequentemente difere em 1 capítulo/versículo da numeração massorética."
        24 -> "Nota LXX: em Jeremias, a Septuaginta apresenta ordem distinta e cerca de 1/8 do texto mais curto que o Texto Massorético."
        11, 12 -> "Nota LXX: a edição grega de Swete (1930) organiza Reis como 3 e 4 Reinos, com pequenas diferenças de ordem."
        20 -> "Nota LXX: Provérbios na Septuaginta contém rearranjos temáticos e alguns provérbios extras."
        else -> null
    }

    private fun missingLxxNote(bookOrder: Int): String = when (bookOrder) {
        19 -> "Sem correspondência exata para esta numeração na LXX (nos Salmos, a Septuaginta costuma diferir em 1)."
        else -> "Este versículo não possui correspondência direta com a mesma numeração na Septuaginta (Swete 1930)."
    }

    /**
     * Quick check if a text string contains any Hebrew cantillation mark (U+0591..U+05AF).
     */
    fun hasTeamim(text: String): Boolean = text.any { it in '\u0591'..'\u05AF' }
}
