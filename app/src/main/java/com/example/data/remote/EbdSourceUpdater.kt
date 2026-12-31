package com.example.data.remote

import com.example.data.corpus.EbdZechariah2027Catalog
import com.example.data.model.EbdDiscoveredLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.InetAddress
import java.net.URI
import java.net.URL

data class EbdSourceFetchResult(
    val activeUrl: String,
    val pageTitle: String,
    val checkedAtMillis: Long,
    val lessonLinks: List<EbdDiscoveredLink>,
    val quarterlyLinks: List<EbdDiscoveredLink>,
    val notice: String = ""
)

object EbdSourceUpdater {
    const val DEFAULT_SOURCE_URL = "https://escola-ebd.com.br/revista-de-adultos-1-trimestre-2027-cpad/"
    private const val CONNECT_TIMEOUT_MS = 8_000
    private const val READ_TIMEOUT_MS = 8_000
    private const val MAX_RESPONSE_BYTES = 512 * 1024
    private const val MAX_REDIRECTS = 3

    private val ANCHOR_REGEX = Regex(
        """<a\s+[^>]*href\s*=\s*["']([^"'#]+)["'][^>]*>(.*?)</a>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val TITLE_REGEX = Regex(
        """<title[^>]*>(.*?)</title>""",
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    private val TAG_REGEX = Regex("""<[^>]+>""")
    private val WHITESPACE_REGEX = Regex("""\s+""")
    private val NUMERIC_ENTITY_REGEX = Regex("""&#(\d+);""")
    private val HEX_ENTITY_REGEX = Regex("""&#x([0-9a-fA-F]+);""")

    private val LESSON_PATTERN = Regex("""li[cç][aã]o\s*0?([1-9]|1[0-3])\b""", RegexOption.IGNORE_CASE)
    private val QUARTERLY_URL_PATTERN = Regex(
        """(trimestre|semestre|revista.*adultos|licoes-biblicas.*202[6-9]|202[7-9].*cpad|2030.*cpad)""",
        RegexOption.IGNORE_CASE
    )
    private val QUARTERLY_PERIOD_PATTERN = Regex(
        """([1-4][ºo]?\s*(?:trimestre|semestre)\s*(?:de\s*)?20\d{2}|20\d{2})""",
        RegexOption.IGNORE_CASE
    )

    fun isSafeHttpsUrlSyntax(rawUrl: String): Boolean {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty() || trimmed.length > 500) return false
        return try {
            val uri = URI(trimmed)
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            if (scheme != "https") return false
            if (!uri.rawUserInfo.isNullOrEmpty()) return false
            if (uri.port != -1 && uri.port != 443) return false
            if (host == "localhost" || host.endsWith(".local") || host.endsWith(".internal")) return false
            if (host.startsWith("[") || host.matches(Regex("""\d+\.\d+\.\d+\.\d+"""))) return false
            host.contains('.')
        } catch (_: Exception) {
            false
        }
    }

    private fun validateResolvablePublicHttpsUrl(rawUrl: String): URI? {
        if (!isSafeHttpsUrlSyntax(rawUrl)) return null
        return try {
            val uri = URI(rawUrl.trim())
            val host = uri.host ?: return null
            val addresses = InetAddress.getAllByName(host)
            if (addresses.isEmpty()) return null
            val allPublic = addresses.all { addr ->
                !addr.isAnyLocalAddress &&
                    !addr.isLoopbackAddress &&
                    !addr.isLinkLocalAddress &&
                    !addr.isSiteLocalAddress &&
                    !addr.isMulticastAddress
            }
            if (allPublic) uri else null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchSource(rawUrl: String, checkSiteIndex: Boolean = true): Result<EbdSourceFetchResult> =
        withContext(Dispatchers.IO) {
            val normalizedUrl = rawUrl.trim().ifEmpty { DEFAULT_SOURCE_URL }
            if (!isSafeHttpsUrlSyntax(normalizedUrl)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Use um link público válido começando com https:// (ex.: https://escola-ebd.com.br/...).")
                )
            }

            val primaryUri = validateResolvablePublicHttpsUrl(normalizedUrl)
                ?: return@withContext Result.failure(
                    IllegalArgumentException("Não foi possível validar o endereço da fonte ou o dispositivo está sem conexão.")
                )

            val primaryHtml = try {
                downloadHtmlSafely(primaryUri)
            } catch (e: Exception) {
                return@withContext Result.failure(
                    IllegalStateException("Falha ao consultar a fonte (${e.message ?: "sem resposta"}). Verifique a conexão e tente novamente.")
                )
            }

            val title = extractPageTitle(primaryHtml).ifBlank {
                EbdZechariah2027Catalog.metadata.title
            }
            val lessonLinks = parseLessonLinks(primaryHtml, primaryUri.toString())
            val combinedQuarterlies = linkedMapOf<String, EbdDiscoveredLink>()
            parseQuarterlyLinks(primaryHtml, primaryUri.toString()).forEach {
                combinedQuarterlies.putIfAbsent(it.url, it)
            }

            var notice = ""
            if (checkSiteIndex) {
                val indexUri = try {
                    URI("https://${primaryUri.host}/")
                } catch (_: Exception) {
                    null
                }
                if (indexUri != null && indexUri.toString() != primaryUri.toString()) {
                    try {
                        val validIndex = validateResolvablePublicHttpsUrl(indexUri.toString())
                        if (validIndex != null) {
                            val indexHtml = downloadHtmlSafely(validIndex)
                            parseQuarterlyLinks(indexHtml, validIndex.toString()).forEach {
                                combinedQuarterlies.putIfAbsent(it.url, it)
                            }
                        }
                    } catch (_: Exception) {
                        notice = "Lições da página atual lidas; não foi possível verificar a página inicial de próximos trimestres agora."
                    }
                }
            }

            Result.success(
                EbdSourceFetchResult(
                    activeUrl = primaryUri.toString(),
                    pageTitle = title,
                    checkedAtMillis = System.currentTimeMillis(),
                    lessonLinks = lessonLinks,
                    quarterlyLinks = combinedQuarterlies.values.toList().take(24),
                    notice = notice
                )
            )
        }

    private fun downloadHtmlSafely(initialUri: URI): String {
        var currentUri = initialUri
        repeat(MAX_REDIRECTS + 1) {
            val connection = (URL(currentUri.toString()).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                requestMethod = "GET"
                setRequestProperty("User-Agent", "BibliaOriginalAndroid/1.0 (+EBD source checker)")
                setRequestProperty("Accept", "text/html,application/xhtml+xml")
            }
            try {
                val code = connection.responseCode
                if (code in 300..399) {
                    val location = connection.getHeaderField("Location").orEmpty().trim()
                    if (location.isEmpty()) throw IllegalStateException("Redirecionamento inválido")
                    val resolved = currentUri.resolve(location).toString()
                    currentUri = validateResolvablePublicHttpsUrl(resolved)
                        ?: throw IllegalStateException("Redirecionamento bloqueado por segurança")
                } else if (code in 200..299) {
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(4096)
                    var total = 0
                    connection.inputStream.use { input ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            val toWrite = minOf(read, MAX_RESPONSE_BYTES - total)
                            if (toWrite > 0) {
                                output.write(buffer, 0, toWrite)
                                total += toWrite
                            }
                            if (total >= MAX_RESPONSE_BYTES) break
                        }
                    }
                    return output.toString(Charsets.UTF_8.name())
                } else {
                    throw IllegalStateException("HTTP $code")
                }
            } finally {
                connection.disconnect()
            }
        }
        throw IllegalStateException("Muitos redirecionamentos")
    }

    fun extractPageTitle(html: String): String {
        val raw = TITLE_REGEX.find(html)?.groupValues?.get(1).orEmpty()
        return stripHtmlAndDecodeEntities(raw).take(140)
    }

    fun parseLessonLinks(html: String, baseUrl: String): List<EbdDiscoveredLink> {
        val baseUri = try { URI(baseUrl) } catch (_: Exception) { return emptyList() }
        val results = linkedMapOf<Int, EbdDiscoveredLink>()
        for (match in ANCHOR_REGEX.findAll(html)) {
            val href = match.groupValues[1].trim()
            val text = stripHtmlAndDecodeEntities(match.groupValues[2])
            if (text.length < 4) continue
            val resolvedUrl = resolveSafeHttps(baseUri, href) ?: continue
            val lessonMatch = LESSON_PATTERN.find("$text $resolvedUrl") ?: continue
            val number = lessonMatch.groupValues[1].toIntOrNull() ?: continue
            if (number in 1..13 && !results.containsKey(number)) {
                results[number] = EbdDiscoveredLink(
                    title = text.take(120),
                    url = resolvedUrl,
                    badge = "Lição $number"
                )
            }
        }
        return results.entries.sortedBy { it.key }.map { it.value }
    }

    fun parseQuarterlyLinks(html: String, baseUrl: String): List<EbdDiscoveredLink> {
        val baseUri = try { URI(baseUrl) } catch (_: Exception) { return emptyList() }
        val results = linkedMapOf<String, EbdDiscoveredLink>()
        for (match in ANCHOR_REGEX.findAll(html)) {
            val href = match.groupValues[1].trim()
            val text = stripHtmlAndDecodeEntities(match.groupValues[2])
            if (text.length < 6) continue
            val resolvedUrl = resolveSafeHttps(baseUri, href) ?: continue
            if (resolvedUrl.equals(baseUrl.trim(), ignoreCase = true)) continue
            if (!QUARTERLY_URL_PATTERN.containsMatchIn("$text $resolvedUrl")) continue
            if (LESSON_PATTERN.containsMatchIn(resolvedUrl)) continue
            val period = QUARTERLY_PERIOD_PATTERN.find("$text $resolvedUrl")?.groupValues?.get(1)
                ?.replace(WHITESPACE_REGEX, " ")
                ?.trim()
                .orEmpty()
            results.putIfAbsent(
                resolvedUrl,
                EbdDiscoveredLink(
                    title = text.take(120),
                    url = resolvedUrl,
                    badge = period.ifBlank { "Revista EBD" }
                )
            )
        }
        return results.values.toList()
    }

    private fun resolveSafeHttps(baseUri: URI, href: String): String? {
        return try {
            val resolved = baseUri.resolve(href).toString()
            if (isSafeHttpsUrlSyntax(resolved)) resolved else null
        } catch (_: Exception) {
            null
        }
    }

    fun stripHtmlAndDecodeEntities(raw: String): String {
        val withoutTags = TAG_REGEX.replace(raw, " ")
        val decodedCommon = withoutTags
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&ndash;", "–")
            .replace("&mdash;", "—")
            .replace("&ldquo;", "“")
            .replace("&rdquo;", "”")
            .replace("&ordm;", "º")
            .replace("&ordf;", "ª")
            .replace("&ccedil;", "ç")
            .replace("&Ccedil;", "Ç")
            .replace("&atilde;", "ã")
            .replace("&Atilde;", "Ã")
            .replace("&otilde;", "õ")
            .replace("&Otilde;", "Õ")
            .replace("&aacute;", "á")
            .replace("&Aacute;", "Á")
            .replace("&eacute;", "é")
            .replace("&Eacute;", "É")
            .replace("&iacute;", "í")
            .replace("&Iacute;", "Í")
            .replace("&oacute;", "ó")
            .replace("&Oacute;", "Ó")
            .replace("&uacute;", "ú")
            .replace("&Uacute;", "Ú")
            .replace("&acirc;", "â")
            .replace("&ecirc;", "ê")
            .replace("&ocirc;", "ô")
        val decodedNumeric = NUMERIC_ENTITY_REGEX.replace(decodedCommon) { m ->
            val code = m.groupValues[1].toIntOrNull()
            if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else " "
        }
        val decodedHex = HEX_ENTITY_REGEX.replace(decodedNumeric) { m ->
            val code = m.groupValues[1].toIntOrNull(16)
            if (code != null && code in 32..0x10FFFF) String(Character.toChars(code)) else " "
        }
        return WHITESPACE_REGEX.replace(decodedHex, " ").trim()
    }

    fun encodeLinksToJson(links: List<EbdDiscoveredLink>): String {
        val array = org.json.JSONArray()
        links.forEach { link ->
            val obj = org.json.JSONObject()
            obj.put("title", link.title)
            obj.put("url", link.url)
            obj.put("badge", link.badge)
            array.put(obj)
        }
        return array.toString()
    }

    fun decodeLinksFromJson(rawJson: String): List<EbdDiscoveredLink> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val array = org.json.JSONArray(rawJson)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val url = obj.optString("url").trim()
                    val title = obj.optString("title").trim()
                    if (url.isNotEmpty() && title.isNotEmpty() && isSafeHttpsUrlSyntax(url)) {
                        add(
                            EbdDiscoveredLink(
                                title = title,
                                url = url,
                                badge = obj.optString("badge").trim()
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
