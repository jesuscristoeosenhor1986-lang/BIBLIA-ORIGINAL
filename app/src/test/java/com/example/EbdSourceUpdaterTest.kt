package com.example

import com.example.data.remote.EbdSourceUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EbdSourceUpdaterTest {

    @Test
    fun `url validator accepts only public https urls without credentials or local hosts`() {
        assertTrue(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://escola-ebd.com.br/revista-de-adultos-1-trimestre-2027-cpad/"))
        assertTrue(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://escola-ebd.com.br/revista-de-adultos-2-trimestre-2027-cpad/"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("http://escola-ebd.com.br/"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("javascript:alert(1)"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("file:///etc/passwd"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://localhost/test"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://127.0.0.1/test"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://169.254.169.254/latest/meta-data"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://user:pass@escola-ebd.com.br/"))
        assertFalse(EbdSourceUpdater.isSafeHttpsUrlSyntax("https://escola-ebd.com.br:8080/"))
    }

    @Test
    fun `parser sanitizes html and extracts lesson and upcoming quarterly links`() {
        val sampleHtml = """
            <html>
              <head><title>Revista de Adultos &ndash; 1&ordm; Trimestre 2027 CPAD</title></head>
              <body>
                <a href="https://escola-ebd.com.br/licao-1-o-chamado-ao-arrependimento/"><span>Li&ccedil;&atilde;o 1</span> - O Chamado ao Arrependimento</a>
                <a href="https://escola-ebd.com.br/licao-13-futuro-glorioso/">Lição 13 - O Futuro Glorioso de Israel</a>
                <a href="https://escola-ebd.com.br/revista-de-adultos-2-trimestre-2027-cpad/">Revista de Adultos 2º Trimestre 2027 CPAD</a>
                <a href="/revista-adultos-2-semestre-2027-cpad/">Revista 2º Semestre 2027</a>
                <a href="javascript:void(0)">Lição 2 Maliciosa</a>
              </body>
            </html>
        """.trimIndent()

        val lessons = EbdSourceUpdater.parseLessonLinks(
            sampleHtml,
            "https://escola-ebd.com.br/revista-de-adultos-1-trimestre-2027-cpad/"
        )
        assertEquals(2, lessons.size)
        assertEquals("Lição 1", lessons[0].badge)
        assertEquals("Lição 13", lessons[1].badge)
        assertFalse(lessons.any { it.url.startsWith("javascript:") })

        val quarterlies = EbdSourceUpdater.parseQuarterlyLinks(
            sampleHtml,
            "https://escola-ebd.com.br/revista-de-adultos-1-trimestre-2027-cpad/"
        )
        assertEquals(2, quarterlies.size)
        assertTrue(quarterlies.any { it.url.contains("2-trimestre-2027") })
        assertTrue(quarterlies.any { it.url == "https://escola-ebd.com.br/revista-adultos-2-semestre-2027-cpad/" })
    }

    @Test
    fun `stripHtmlAndDecodeEntities removes tags and decodes entities`() {
        val cleaned = EbdSourceUpdater.stripHtmlAndDecodeEntities("<b>Lição &amp; Estudo</b> &mdash; &#8220;Zacarias&#8221;")
        assertEquals("Lição & Estudo — “Zacarias”", cleaned)
    }
}
