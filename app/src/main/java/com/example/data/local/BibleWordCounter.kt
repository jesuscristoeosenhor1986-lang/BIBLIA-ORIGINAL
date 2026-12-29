package com.example.data.local

import java.text.Normalizer

/**
 * Deterministic Unicode-aware text normalization and occurrence counter for
 * Portuguese (BR), Hebrew/Greek original script, and Strong's concordance tags.
 */
object BibleWordCounter {

    private val combiningMarksRegex = Regex("\\p{Mn}+")
    private val strongBlockRegex = Regex("<S>[^<]*</S>")
    private val anyTagRegex = Regex("<[^>]+>")
    private val whitespaceRegex = Regex("\\s+")
    private val strongCodeQueryRegex = Regex("^([HhGg])(\\d{1,4})$")
    private val strongTokenTagRegex = Regex("([^\\s\\u05BE]*<S>(\\d+)</S>[^\\s\\u05BE]*)")

    data class HighlightRange(val start: Int, val endExclusive: Int)

    fun parseStrongQuery(rawQuery: String): Pair<Boolean, String>? {
        val match = strongCodeQueryRegex.matchEntire(rawQuery.trim()) ?: return null
        val isHebrew = match.groupValues[1].equals("H", ignoreCase = true)
        val num = match.groupValues[2].toIntOrNull()?.toString() ?: match.groupValues[2]
        return isHebrew to num
    }

    fun isOriginalScriptText(text: String): Boolean =
        text.any { ch ->
            ch in '\u0590'..'\u05FF' || // Hebrew
                ch in '\u0370'..'\u03FF' || // Greek & Coptic
                ch in '\u1F00'..'\u1FFF' // Greek Extended
        }

    fun isGreekScriptText(text: String): Boolean =
        text.any { ch ->
            ch in '\u0370'..'\u03FF' || // Greek & Coptic
                ch in '\u1F00'..'\u1FFF' // Greek Extended
        }

    fun isHebrewScriptText(text: String): Boolean =
        text.any { ch -> ch in '\u0590'..'\u05FF' }

    private fun foldChar(c: Char): Char = when (val lowered = c.lowercaseChar()) {
        'ς' -> 'σ'
        'ך' -> 'כ'
        'ם' -> 'מ'
        'ן' -> 'נ'
        'ף' -> 'פ'
        'ץ' -> 'צ'
        else -> lowered
    }

    /**
     * Strips accents/combining diacritics (including Hebrew niqqud and Greek polytonic marks),
     * folds Greek final sigma (ς -> σ) and Hebrew final (sofit) letters, and lowercases the text.
     * Preserves character count for safe highlighting via [normalizeWithIndexMap].
     */
    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
            .lowercase()
            .replace('ς', 'σ')
            .replace('ך', 'כ')
            .replace('ם', 'מ')
            .replace('ן', 'נ')
            .replace('ף', 'פ')
            .replace('ץ', 'צ')
    }

    /**
     * Normalizes [input] while returning a mapping from each normalized character index
     * back to the corresponding index in [input]. This guarantees accurate highlight spans
     * even for precomposed/decomposed accented characters (e.g., "fé", "coração", "שָׁלוֹם").
     */
    fun normalizeWithIndexMap(input: String): Pair<String, IntArray> {
        val sb = StringBuilder(input.length)
        val indexMap = IntArray(input.length * 2 + 1)
        var outLen = 0

        for (i in input.indices) {
            val ch = input[i]
            val nfd = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
            for (k in nfd.indices) {
                val c = nfd[k]
                val type = Character.getType(c)
                if (type == Character.NON_SPACING_MARK.toInt() ||
                    type == Character.ENCLOSING_MARK.toInt() ||
                    type == Character.COMBINING_SPACING_MARK.toInt()
                ) {
                    continue
                }
                val lowered = foldChar(c)
                if (outLen >= indexMap.size) break
                sb.append(lowered)
                indexMap[outLen] = i
                outLen++
            }
        }
        return sb.toString() to indexMap.copyOf(outLen)
    }

    fun isWordChar(c: Char): Boolean = c.isLetterOrDigit() || c == '\'' || c == '’'

    /**
     * Finds all match ranges in [text] for [normalizedQuery] according to [wholeWord].
     * Accent-insensitive and case-insensitive.
     */
    fun findRanges(
        text: String,
        normalizedQuery: String,
        wholeWord: Boolean
    ): List<HighlightRange> {
        if (text.isEmpty() || normalizedQuery.isEmpty()) return emptyList()
        val (normText, indexMap) = normalizeWithIndexMap(text)
        if (normText.isEmpty() || indexMap.isEmpty()) return emptyList()

        val qLen = normalizedQuery.length
        val ranges = mutableListOf<HighlightRange>()
        var searchFrom = 0

        while (searchFrom <= normText.length - qLen) {
            val idx = normText.indexOf(normalizedQuery, startIndex = searchFrom)
            if (idx < 0) break
            val endNorm = idx + qLen

            val validBoundary = if (wholeWord) {
                val beforeOk = idx == 0 || !isWordChar(normText[idx - 1])
                val afterOk = endNorm >= normText.length || !isWordChar(normText[endNorm])
                beforeOk && afterOk
            } else {
                true
            }

            if (validBoundary) {
                val origStart = indexMap[idx]
                // Expand origEnd to include any trailing combining marks attached to the last matched base char
                var origEnd = if (endNorm < indexMap.size) {
                    indexMap[endNorm]
                } else {
                    text.length
                }
                if (endNorm == indexMap.size) {
                    origEnd = text.length
                } else {
                    // Also cover the case where the base char has combining marks right before the next char
                    var lastCharIdx = indexMap[endNorm - 1] + 1
                    while (lastCharIdx < text.length && isCombiningMark(text[lastCharIdx])) {
                        lastCharIdx++
                    }
                    origEnd = maxOf(origEnd, lastCharIdx).coerceAtMost(text.length)
                }
                if (origEnd > origStart) {
                    ranges.add(HighlightRange(origStart, origEnd))
                }
                searchFrom = endNorm
            } else {
                searchFrom = idx + 1
            }
        }
        return ranges
    }

    fun countOccurrencesInNormalized(
        normalizedText: String,
        normalizedQuery: String,
        wholeWord: Boolean
    ): Int {
        if (normalizedText.isEmpty() || normalizedQuery.isEmpty()) return 0
        val qLen = normalizedQuery.length
        var count = 0
        var searchFrom = 0

        while (searchFrom <= normalizedText.length - qLen) {
            val idx = normalizedText.indexOf(normalizedQuery, startIndex = searchFrom)
            if (idx < 0) break
            val endIdx = idx + qLen

            val validBoundary = if (wholeWord) {
                val beforeOk = idx == 0 || !isWordChar(normalizedText[idx - 1])
                val afterOk = endIdx >= normalizedText.length || !isWordChar(normalizedText[endIdx])
                beforeOk && afterOk
            } else {
                true
            }

            if (validBoundary) {
                count++
                searchFrom = endIdx
            } else {
                searchFrom = idx + 1
            }
        }
        return count
    }

    /**
     * Counts exact occurrences of Strong's tag `<S>strongNum</S>` inside a tagged verse string
     * and extracts the clean surface forms of matching Hebrew/Greek words for highlighting.
     */
    fun matchStrongInTaggedVerse(
        taggedOriginal: String,
        strongNum: String
    ): Pair<Int, Set<String>> {
        val targetTag = "<S>$strongNum</S>"
        if (!taggedOriginal.contains(targetTag)) return 0 to emptySet()

        var count = 0
        val matchedWords = linkedSetOf<String>()
        val tokens = taggedOriginal.split(whitespaceRegex)
        for (rawToken in tokens) {
            if (!rawToken.contains(targetTag)) continue
            val subTokens = if (rawToken.contains('\u05BE')) rawToken.split('\u05BE') else listOf(rawToken)
            for (sub in subTokens) {
                // Count exact tag occurrences within this sub-token (handles composite tags if any)
                var pos = 0
                var matchedInSub = false
                while (true) {
                    val found = sub.indexOf(targetTag, startIndex = pos)
                    if (found < 0) break
                    count++
                    matchedInSub = true
                    pos = found + targetTag.length
                }
                if (matchedInSub) {
                    val clean = anyTagRegex.replace(strongBlockRegex.replace(sub, ""), "").trim()
                    if (clean.isNotEmpty()) {
                        matchedWords.add(clean)
                    }
                }
            }
        }
        // Fallback count in case tags spanned unusual delimiters
        if (count == 0) {
            for (m in strongTokenTagRegex.findAll(taggedOriginal)) {
                if (m.groupValues[2] == strongNum) {
                    count++
                    val clean = anyTagRegex.replace(strongBlockRegex.replace(m.groupValues[1], ""), "").trim()
                    if (clean.isNotEmpty()) matchedWords.add(clean)
                }
            }
        }
        return count to matchedWords
    }

    private val greekPunctuationTrimChars = charArrayOf(
        ',', '.', ';', ':', '·', '?', '!', '(', ')', '—', '–', '«', '»', '"', '\'', '’', '᾽', '᾿', '[', ']'
    )

    /**
     * Matches a normalized Greek Unicode query (accent- and final-sigma-insensitive)
     * against a clean Greek verse string, returning (count, matchedOriginalTokens).
     */
    fun matchGreekUnicodeInVerse(
        cleanOriginal: String,
        normalizedQuery: String,
        wholeWord: Boolean
    ): Pair<Int, Set<String>> {
        if (cleanOriginal.isEmpty() || normalizedQuery.isEmpty()) return 0 to emptySet()
        var count = 0
        val matched = linkedSetOf<String>()
        val tokens = cleanOriginal.split(whitespaceRegex)
        for (raw in tokens) {
            val token = raw.trim(*greekPunctuationTrimChars)
            if (token.isEmpty()) continue
            val normToken = normalize(token)
            val hits = if (wholeWord) {
                if (normToken == normalizedQuery) 1 else 0
            } else {
                countOccurrencesInNormalized(normToken, normalizedQuery, wholeWord = false)
            }
            if (hits > 0) {
                count += hits
                matched.add(token)
            }
        }
        return count to matched
    }

    /**
     * Transliterates each token of a clean Greek NT verse via [ScriptTransliterator.transliterateGreek]
     * and matches against a normalized Latin transliteration query (e.g., "logos", "agape", "charis").
     * Returns (count, matchedOriginalGreekTokens) for direct highlighting in the Greek text.
     */
    fun matchGreekTranslitInVerse(
        cleanOriginal: String,
        normalizedQuery: String,
        wholeWord: Boolean
    ): Pair<Int, Set<String>> {
        if (cleanOriginal.isEmpty() || normalizedQuery.isEmpty()) return 0 to emptySet()
        var count = 0
        val matched = linkedSetOf<String>()
        val tokens = cleanOriginal.split(whitespaceRegex)
        for (raw in tokens) {
            val token = raw.trim(*greekPunctuationTrimChars)
            if (token.isEmpty()) continue
            val translit = ScriptTransliterator.transliterateGreek(token)
            val normTranslit = normalize(translit)
            val hits = if (wholeWord) {
                if (normTranslit == normalizedQuery) 1 else 0
            } else {
                countOccurrencesInNormalized(normTranslit, normalizedQuery, wholeWord = false)
            }
            if (hits > 0) {
                count += hits
                matched.add(token)
            }
        }
        return count to matched
    }

    private val hebrewTokenSplitRegex = Regex("[\\s\\u05BE]+")
    private val hebrewPunctuationTrimChars = charArrayOf(
        '׃', '׀', ',', '.', ';', ':', '?', '!', '(', ')', '—', '–', '"', '\'', '’', '[', ']'
    )

    /**
     * Normalizes Latin transliterations of Hebrew words so common spelling variants match
     * (e.g., "kadosh"/"qadosh", "tsedek"/"tsedeq", "torah"/"tora", "'olam"/"olam", "tzedakah"/"tsedaqa").
     */
    fun normalizeHebrewTranslit(input: String): String {
        val base = normalize(input)
            .replace("'", "")
            .replace("’", "")
            .replace("‘", "")
            .replace("ʻ", "")
            .replace("ʿ", "")
            .replace("kh", "ch")
            .replace("ph", "f")
            .replace("tz", "ts")
            .replace("q", "k")
            .replace("-", "")
        return if (base.length >= 4 && base.endsWith('h') && !base.endsWith("ch")) {
            base.dropLast(1)
        } else {
            base
        }
    }

    /**
     * Matches a normalized Hebrew Unicode query (niqqud-, cantillation-, and final-letter-insensitive)
     * against a clean Hebrew OT verse string, splitting on whitespace and maqaf (־).
     * Returns (count, matchedOriginalHebrewTokens).
     */
    fun matchHebrewUnicodeInVerse(
        cleanOriginal: String,
        normalizedQuery: String,
        wholeWord: Boolean
    ): Pair<Int, Set<String>> {
        if (cleanOriginal.isEmpty() || normalizedQuery.isEmpty()) return 0 to emptySet()
        var count = 0
        val matched = linkedSetOf<String>()
        val tokens = cleanOriginal.split(hebrewTokenSplitRegex)
        for (raw in tokens) {
            val token = raw.trim(*hebrewPunctuationTrimChars)
            if (token.isEmpty()) continue
            val normToken = normalize(token)
            val hits = if (wholeWord) {
                if (normToken == normalizedQuery) 1 else 0
            } else {
                countOccurrencesInNormalized(normToken, normalizedQuery, wholeWord = false)
            }
            if (hits > 0) {
                count += hits
                matched.add(token)
            }
        }
        return count to matched
    }

    /**
     * Transliterates each token of a clean Hebrew OT verse via [ScriptTransliterator.transliterateHebrew]
     * and matches against a normalized Latin transliteration query (e.g., "shalom", "chesed", "torah").
     * Returns (count, matchedOriginalHebrewTokens) for direct highlighting in the Hebrew text.
     */
    fun matchHebrewTranslitInVerse(
        cleanOriginal: String,
        normalizedHebrewQuery: String,
        wholeWord: Boolean
    ): Pair<Int, Set<String>> {
        if (cleanOriginal.isEmpty() || normalizedHebrewQuery.isEmpty()) return 0 to emptySet()
        var count = 0
        val matched = linkedSetOf<String>()
        val tokens = cleanOriginal.split(hebrewTokenSplitRegex)
        for (raw in tokens) {
            val token = raw.trim(*hebrewPunctuationTrimChars)
            if (token.isEmpty()) continue
            val translit = ScriptTransliterator.transliterateHebrew(token)
            val normTranslit = normalizeHebrewTranslit(translit)
            val hits = if (wholeWord) {
                if (normTranslit == normalizedHebrewQuery) 1 else 0
            } else {
                countOccurrencesInNormalized(normTranslit, normalizedHebrewQuery, wholeWord = false)
            }
            if (hits > 0) {
                count += hits
                matched.add(token)
            }
        }
        return count to matched
    }

    private fun isCombiningMark(c: Char): Boolean {
        val type = Character.getType(c)
        return type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt()
    }
}
