package com.example.data.corpus

import com.example.data.model.ReferenceCatalogEntry
import com.example.data.model.TranslationMetadata
import com.example.data.model.TranslationPhilosophy
import com.example.data.model.TranslationSource

object TranslationCatalog {

    const val PRIMARY_PT_ID = "por_blj"

    /** All 6 Portuguese (PT-BR) open-license translations pre-bundled 100% offline. */
    val bundledPortuguese: List<TranslationMetadata> = listOf(
        TranslationMetadata(
            id = "por_blj",
            shortCode = "BLIVRE",
            name = "Bíblia Livre",
            languageCode = "por",
            languageLabel = "Português (BR)",
            year = "2018",
            textualBase = "Textus Receptus / Texto Massorético (base JFA 1819)",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "CC BY 3.0 BR",
            attribution = "Diego Santos, Mario Sérgio e Marco Teles (2018) — CC BY 3.0 BR.",
            description = "Revisão aberta e fiel da clássica tradução de João Ferreira de Almeida (1819) em português brasileiro contemporâneo.",
            source = TranslationSource.PRIMARY_OFFLINE,
            coversOldTestament = true,
            coversNewTestament = true,
            coversDeuterocanonical = false
        ),
        TranslationMetadata(
            id = "por_bsl",
            shortCode = "BPM",
            name = "Bíblia Portuguesa Mundial",
            languageCode = "por",
            languageLabel = "Português (BR)",
            year = "2024",
            textualBase = "Texto Massorético / Texto Majoritário + LXX",
            philosophy = TranslationPhilosophy.OPTIMAL,
            scopeLabel = "79 livros (AT + NT + 13 Apócrifos/LXX)",
            licenseLabel = "Domínio Público",
            attribution = "World Portuguese Bible / eBible.org — Domínio Público.",
            description = "Tradução moderna e equilibrada em domínio público baseada no projeto World English Bible, incluindo livros deuterocanônicos e da Septuaginta em PT-BR.",
            source = TranslationSource.BUNDLED_OFFLINE,
            coversOldTestament = true,
            coversNewTestament = true,
            coversDeuterocanonical = true
        ),
        TranslationMetadata(
            id = "por_onbv",
            shortCode = "ONBV",
            name = "Nova Bíblia Viva (Open 2007)",
            languageCode = "por",
            languageLabel = "Português (BR)",
            year = "2007",
            textualBase = "Texto Crítico / Massorético",
            philosophy = TranslationPhilosophy.DYNAMIC,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "CC BY-SA 4.0",
            attribution = "Biblica® Open Nova Bíblia Viva 2007 — CC BY-SA 4.0.",
            description = "Edição aberta de leitura fluida e clara em português brasileiro, excelente para leitura devocional e comparação com traduções formais.",
            source = TranslationSource.BUNDLED_OFFLINE,
            coversOldTestament = true,
            coversNewTestament = true,
            coversDeuterocanonical = false
        ),
        TranslationMetadata(
            id = "por_matos",
            shortCode = "MATOS",
            name = "Pe. Matos Soares (1956)",
            languageCode = "por",
            languageLabel = "Português (Católica)",
            year = "1956",
            textualBase = "Vulgata Latina Clementina (com notas dos originais)",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "73 livros (Cânon Católico completo)",
            licenseLabel = "CC0 1.0",
            attribution = "Pe. Manuel de Matos Soares (1956), revisão bibliacatolica/biblia — CC0 1.0.",
            description = "Clássica tradução católica de estilo solene e formal, cobrindo todos os 73 livros incluindo Tobias, Judite, Sabedoria, Eclesiástico, Baruc e 1–2 Macabeus.",
            source = TranslationSource.BUNDLED_OFFLINE,
            coversOldTestament = true,
            coversNewTestament = true,
            coversDeuterocanonical = true
        ),
        TranslationMetadata(
            id = "por_blt",
            shortCode = "BLT",
            name = "Bíblia Livre Para Todos (NT)",
            languageCode = "por",
            languageLabel = "Português (BR)",
            year = "2020",
            textualBase = "Texto Crítico / Grego Koinê",
            philosophy = TranslationPhilosophy.DYNAMIC,
            scopeLabel = "27 livros (Novo Testamento)",
            licenseLabel = "CC BY-SA 4.0",
            attribution = "Free Bible Version / eBible.org — CC BY-SA 4.0.",
            description = "Novo Testamento em linguagem direta, natural e acessível, mantendo precisão nos conceitos teológicos centrais.",
            source = TranslationSource.BUNDLED_OFFLINE,
            coversOldTestament = false,
            coversNewTestament = true,
            coversDeuterocanonical = false
        ),
        TranslationMetadata(
            id = "por_tft",
            shortCode = "TFT",
            name = "Tradução para Tradutores (NT)",
            languageCode = "por",
            languageLabel = "Português (BR)",
            year = "2018",
            textualBase = "Texto Crítico / Análise Exegética",
            philosophy = TranslationPhilosophy.EXPLANATORY,
            scopeLabel = "27 livros (Novo Testamento)",
            licenseLabel = "CC BY-SA 4.0",
            attribution = "Ellis W. Deibler Jr. / eBible.org — CC BY-SA 4.0.",
            description = "Explicita sentidos implícitos, metáforas e relações lógicas do grego — ideal para estudo exegético e comparação de nuances.",
            source = TranslationSource.BUNDLED_OFFLINE,
            coversOldTestament = false,
            coversNewTestament = true,
            coversDeuterocanonical = false
        )
    )

    /** Curated major world & historic open-license translations fetched on-demand & cached offline. */
    val featuredWorldTranslations: List<TranslationMetadata> = listOf(
        TranslationMetadata(
            id = "lat_clv",
            shortCode = "VULG",
            name = "Vulgata Latina Clementina (1598)",
            languageCode = "lat",
            languageLabel = "Latim",
            year = "1598",
            textualBase = "Tradução Latina de São Jerônimo (rev. Sixto-Clementina)",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Vulgata Clementina / eBible.org — Domínio Público.",
            description = "Texto latino histórico usado por mais de um milênio no Ocidente e base direta de traduções clássicas.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "eng_kjv",
            shortCode = "KJV",
            name = "King James Version (1769)",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "1611/1769",
            textualBase = "Textus Receptus / Texto Massorético",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "King James (Authorized) Version / eBible.org — Domínio Público.",
            description = "A mais influente tradução inglesa clássica, célebre por sua fidelidade literal e beleza literária.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "BSB",
            shortCode = "BSB",
            name = "Berean Standard Bible",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "2020",
            textualBase = "Texto Crítico (Nestle-Aland / SBLGNT) / WLC",
            philosophy = TranslationPhilosophy.OPTIMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "CC0 / Domínio Público",
            attribution = "Berean Standard Bible (berean.bible) — Domínio Público.",
            description = "Uma das melhores traduções modernas em inglês liberadas em domínio público, com equilíbrio entre literalidade e fluidez.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "ENGWEBP",
            shortCode = "WEB",
            name = "World English Bible",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "2023",
            textualBase = "ASV 1901 / Texto Majoritário",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "World English Bible / eBible.org — Domínio Público.",
            description = "Atualização moderna e precisa da American Standard Version em inglês claro e sem direitos autorais.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "eng_asv",
            shortCode = "ASV",
            name = "American Standard Version (1901)",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "1901",
            textualBase = "Texto Crítico (Westcott-Hort) / TM",
            philosophy = TranslationPhilosophy.LITERAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "American Standard Version (1901) / eBible.org — Domínio Público.",
            description = "Referência acadêmica literal que serviu de base para NASB, RSV e WEB.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "eng_ylt",
            shortCode = "YLT",
            name = "Young's Literal Translation",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "1862/1898",
            textualBase = "Textus Receptus / Texto Massorético",
            philosophy = TranslationPhilosophy.LITERAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Robert Young / eBible.org — Domínio Público.",
            description = "Preserva rigorosamente os tempos verbais do hebraico e grego para estudo técnico aprofundado.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "eng_lsv",
            shortCode = "LSV",
            name = "Literal Standard Version",
            languageCode = "eng",
            languageLabel = "Inglês",
            year = "2020",
            textualBase = "Texto Massorético / Texto Crítico",
            philosophy = TranslationPhilosophy.LITERAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "CC BY-SA 4.0",
            attribution = "Covenant Press / eBible.org — CC BY-SA 4.0.",
            description = "Revisão moderna da YLT em inglês atual, muito usada em exegese palavra por palavra.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "eng_jps",
            shortCode = "JPS17",
            name = "JPS Tanakh (1917)",
            languageCode = "eng",
            languageLabel = "Inglês (Judaica)",
            year = "1917",
            textualBase = "Texto Massorético (Bíblia Hebraica)",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "39 livros (Tanakh / AT)",
            licenseLabel = "Domínio Público",
            attribution = "Jewish Publication Society (1917) / eBible.org — Domínio Público.",
            description = "Clássica tradução judaica do Tanakh em inglês, excelente para estudar o AT na perspectiva hebraica tradicional.",
            source = TranslationSource.HELLOAO_ONLINE,
            coversOldTestament = true,
            coversNewTestament = false
        ),
        TranslationMetadata(
            id = "spa_r09",
            shortCode = "RV1909",
            name = "Reina-Valera 1909",
            languageCode = "spa",
            languageLabel = "Espanhol",
            year = "1909",
            textualBase = "Textus Receptus / Texto Massorético",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Reina-Valera 1909 / eBible.org — Domínio Público.",
            description = "Padrão histórico em língua espanhola, muito próximo em estilo e base textual da Almeida clássica.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "spa_onbv",
            shortCode = "NBV-ES",
            name = "Open Nueva Biblia Viva (2008)",
            languageCode = "spa",
            languageLabel = "Espanhol",
            year = "2008",
            textualBase = "Texto Crítico / Massorético",
            philosophy = TranslationPhilosophy.DYNAMIC,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "CC BY-SA 4.0",
            attribution = "Biblica® Open Nueva Biblia Viva 2008 — CC BY-SA 4.0.",
            description = "Equivalente espanhola moderna da Nova Bíblia Viva em linguagem clara e acessível.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "fra_lsg",
            shortCode = "LSG",
            name = "Louis Segond (1910)",
            languageCode = "fra",
            languageLabel = "Francês",
            year = "1910",
            textualBase = "Texto Massorético / Texto Crítico",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Louis Segond (1910) / eBible.org — Domínio Público.",
            description = "A tradução francesa de referência clássica para estudo bíblico e teológico.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "deu_l12",
            shortCode = "LUT12",
            name = "Lutherbibel (1912)",
            languageCode = "deu",
            languageLabel = "Alemão",
            year = "1912",
            textualBase = "Textus Receptus / Texto Massorético",
            philosophy = TranslationPhilosophy.OPTIMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Martin Luther (rev. 1912) / eBible.org — Domínio Público.",
            description = "Edição clássica revisada da histórica tradução alemã de Martinho Lutero.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "ita_riv",
            shortCode = "RIV27",
            name = "Riveduta (1927)",
            languageCode = "ita",
            languageLabel = "Italiano",
            year = "1927",
            textualBase = "Texto Massorético / Texto Crítico",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Giovanni Luzzi — Riveduta 1927 / eBible.org — Domínio Público.",
            description = "Fiel tradução italiana clássica amplamente usada em igrejas e seminários.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "rus_syn",
            shortCode = "SYN",
            name = "Bíblia Sinodal Russa",
            languageCode = "rus",
            languageLabel = "Russo",
            year = "1876",
            textualBase = "Texto Massorético + LXX / Textus Receptus",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Russian Synodal Translation / eBible.org — Domínio Público.",
            description = "Principal tradução histórica do cristianismo de língua russa.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "grc_sbl",
            shortCode = "SBLGNT",
            name = "SBL Greek New Testament",
            languageCode = "grc",
            languageLabel = "Grego Koinê",
            year = "2010",
            textualBase = "Texto Crítico Acadêmico (Michael W. Holmes)",
            philosophy = TranslationPhilosophy.ORIGINAL,
            scopeLabel = "27 livros (NT Grego)",
            licenseLabel = "CC BY 4.0",
            attribution = "Society of Biblical Literature / Logos — CC BY 4.0.",
            description = "Edição crítica acadêmica padrão do Novo Testamento em grego koinê para comparação com Tischendorf.",
            source = TranslationSource.HELLOAO_ONLINE,
            coversOldTestament = false,
            coversNewTestament = true
        ),
        TranslationMetadata(
            id = "grc_byz",
            shortCode = "BYZ",
            name = "NT Grego Bizantino (RP2005)",
            languageCode = "grc",
            languageLabel = "Grego Koinê",
            year = "2005",
            textualBase = "Forma de Texto Bizantino / Majoritário",
            philosophy = TranslationPhilosophy.ORIGINAL,
            scopeLabel = "27 livros (NT Grego)",
            licenseLabel = "Domínio Público",
            attribution = "Robinson-Pierpont Byzantine Textform — Domínio Público.",
            description = "Representa a família textual majoritária da Igreja Grega, útil para comparar variantes com o Texto Crítico.",
            source = TranslationSource.HELLOAO_ONLINE,
            coversOldTestament = false,
            coversNewTestament = true
        ),
        TranslationMetadata(
            id = "heb_mod",
            shortCode = "HEB-M",
            name = "Hebraico Moderno (Tanakh + NT)",
            languageCode = "heb",
            languageLabel = "Hebraico",
            year = "1976",
            textualBase = "AT Hebraico + Tradução Delitzsch/Moderno do NT",
            philosophy = TranslationPhilosophy.ORIGINAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Hebrew Bible / eBible.org — Domínio Público.",
            description = "Permite comparar o Novo Testamento também vertido para o hebraico, além do Tanakh.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "cmn_cu1",
            shortCode = "CUV",
            name = "Chinese Union Version (简体)",
            languageCode = "cmn",
            languageLabel = "Chinês",
            year = "1919",
            textualBase = "Texto Massorético / Texto Crítico",
            philosophy = TranslationPhilosophy.FORMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Chinese Union Version / eBible.org — Domínio Público.",
            description = "Tradução chinesa histórica mais conhecida e estudada no mundo.",
            source = TranslationSource.HELLOAO_ONLINE
        ),
        TranslationMetadata(
            id = "jpn_kou",
            shortCode = "KOUGO",
            name = "口語訳聖書 (Kougo-yaku)",
            languageCode = "jpn",
            languageLabel = "Japonês",
            year = "1955",
            textualBase = "Texto Massorético / Texto Crítico",
            philosophy = TranslationPhilosophy.OPTIMAL,
            scopeLabel = "66 livros (AT + NT)",
            licenseLabel = "Domínio Público",
            attribution = "Japan Bible Society (1955) — Domínio Público.",
            description = "Clássica tradução japonesa em linguagem coloquial padrão.",
            source = TranslationSource.HELLOAO_ONLINE
        )
    )

    val allKnownTranslations: List<TranslationMetadata> =
        bundledPortuguese + featuredWorldTranslations

    fun findById(id: String): TranslationMetadata? =
        allKnownTranslations.firstOrNull { it.id == id }

    /**
     * Complete transparent reference catalog including BOTH open-license versions (usable directly
     * inside the app) AND major copyrighted PT-BR / international versions (educational comparison
     * metadata + recommended open-license alternative).
     */
    val completeReferenceCatalog: List<ReferenceCatalogEntry> = listOf(
        // --- Abertas / Disponíveis no app ---
        ReferenceCatalogEntry("ref_blivre", "BLIVRE", "Bíblia Livre", "Português (BR)", "2018", "Projeto Bíblia Livre", "Textus Receptus / TM", TranslationPhilosophy.FORMAL, "CC BY 3.0 BR — Disponível offline", true, "por_blj", "por_blj", "Atualização aberta de João Ferreira de Almeida (1819)."),
        ReferenceCatalogEntry("ref_bpm", "BPM", "Bíblia Portuguesa Mundial", "Português (BR)", "2024", "eBible.org", "TM / Majoritário + LXX", TranslationPhilosophy.OPTIMAL, "Domínio Público — Disponível offline", true, "por_bsl", "por_bsl", "Inclui 13 livros deuterocanônicos e da Septuaginta em PT-BR."),
        ReferenceCatalogEntry("ref_onbv", "ONBV", "Open Nova Bíblia Viva", "Português (BR)", "2007", "Biblica®", "Texto Crítico / TM", TranslationPhilosophy.DYNAMIC, "CC BY-SA 4.0 — Disponível offline", true, "por_onbv", "por_onbv", "Edição aberta de linguagem clara e moderna."),
        ReferenceCatalogEntry("ref_matos", "MATOS", "Pe. Matos Soares", "Português (Católica)", "1956", "Edições Paulinas (orig.)", "Vulgata Clementina", TranslationPhilosophy.FORMAL, "CC0 1.0 — Disponível offline", true, "por_matos", "por_matos", "73 livros completos do cânon católico em português clássico."),
        ReferenceCatalogEntry("ref_blt", "BLT", "Bíblia Livre Para Todos (NT)", "Português (BR)", "2020", "Free Bible Version", "Texto Crítico", TranslationPhilosophy.DYNAMIC, "CC BY-SA 4.0 — Disponível offline", true, "por_blt", "por_blt", "NT em português simples e fluente."),
        ReferenceCatalogEntry("ref_tft", "TFT", "Tradução para Tradutores (NT)", "Português (BR)", "2018", "SIL / eBible.org", "Texto Crítico / Exegese", TranslationPhilosophy.EXPLANATORY, "CC BY-SA 4.0 — Disponível offline", true, "por_tft", "por_tft", "Explicita figuras de linguagem e conexões lógicas do grego."),

        // --- Principais versões comerciais em Português (apenas ficha comparativa) ---
        ReferenceCatalogEntry("ref_nvi", "NVI", "Nova Versão Internacional", "Português (BR)", "2000/2023", "Biblica®", "Texto Crítico / TM", TranslationPhilosophy.OPTIMAL, "Direitos reservados (Biblica) — Não distribuída offline", false, null, "por_onbv", "Equilíbrio entre forma e clareza. Alternativa aberta mais próxima: Open Nova Bíblia Viva (ONBV, também da Biblica®).", officialUrl = "https://www.bible.com/pt/versions/129-nvi-nova-versao-internacional", youVersionCode = "NVI"),
        ReferenceCatalogEntry("ref_nvt", "NVT", "Nova Versão Transformadora", "Português (BR)", "2016", "Mundo Cristão", "Texto Crítico / TM", TranslationPhilosophy.DYNAMIC, "Direitos reservados (Mundo Cristão) — Não distribuída offline", false, null, "por_onbv", "Fluência e clareza contemporâneas. Alternativa aberta mais próxima: ONBV ou BLT (NT).", officialUrl = "https://www.bible.com/pt/versions/1930-nvt-nova-versao-transformadora", youVersionCode = "NVT"),
        ReferenceCatalogEntry("ref_a21", "A21", "Almeida Século 21", "Português (BR)", "2010", "Vida Nova", "Texto Crítico + TR notas", TranslationPhilosophy.FORMAL, "Direitos reservados (Vida Nova) — Não distribuída offline", false, null, "por_bsl", "Tradição Almeida com notas críticas. Alternativa aberta mais próxima: BPM ou BLIVRE.", officialUrl = "https://www.bible.com/pt/versions/2645-a21-biblia-almeida-seculo-21", youVersionCode = "A21"),
        ReferenceCatalogEntry("ref_ara", "ARA", "Almeida Revista e Atualizada", "Português (BR)", "1959/1993", "SBB", "Texto Crítico / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (SBB) — Não distribuída offline", false, null, "por_bsl", "Referência formal evangélica brasileira. Alternativa aberta mais próxima: BPM ou BLIVRE.", officialUrl = "https://www.bible.com/pt/versions/1608-ara-almeida-revista-e-atualizada", youVersionCode = "ARA"),
        ReferenceCatalogEntry("ref_arc", "ARC", "Almeida Revista e Corrigida", "Português (BR)", "1969/2009", "SBB", "Textus Receptus / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (SBB) — Não distribuída offline", false, null, "por_blj", "Baseada na tradição Textus Receptus. Alternativa aberta mais próxima: Bíblia Livre (BLIVRE).", officialUrl = "https://www.bible.com/pt/versions/212-arc-almeida-revista-e-corrigida-2009", youVersionCode = "ARC"),
        ReferenceCatalogEntry("ref_acf", "ACF", "Almeida Corrigida Fiel", "Português (BR)", "1994/2011", "SBTB", "Textus Receptus / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (SBTB) — Não distribuída offline", false, null, "por_blj", "Fiel ao Textus Receptus. Alternativa aberta mais próxima: Bíblia Livre (BLIVRE).", officialUrl = "https://www.bibliaonline.com.br/acf"),
        ReferenceCatalogEntry("ref_naa", "NAA", "Nova Almeida Atualizada", "Português (BR)", "2017", "SBB", "Texto Crítico / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (SBB) — Não distribuída offline", false, null, "por_bsl", "Atualização moderna da ARA. Alternativa aberta mais próxima: BPM (ou BSB em inglês).", officialUrl = "https://www.bible.com/pt/versions/1840-naa-nova-almeida-atualizada", youVersionCode = "NAA"),
        ReferenceCatalogEntry("ref_ntlh", "NTLH", "Nova Tradução na Linguagem de Hoje", "Português (BR)", "2000", "SBB", "Texto Crítico / TM", TranslationPhilosophy.DYNAMIC, "Direitos reservados (SBB) — Não distribuída offline", false, null, "por_tft", "Linguagem popular e acessível. Alternativa aberta mais próxima: ONBV ou TFT (NT).", officialUrl = "https://www.bible.com/pt/versions/211-ntlh-nova-traducao-na-linguagem-de-hoje", youVersionCode = "NTLH"),
        ReferenceCatalogEntry("ref_kja", "KJA", "King James Atualizada", "Português (BR)", "1999", "Abba Press", "Textus Receptus / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (Abba Press) — Não distribuída offline", false, null, "eng_kjv", "Inspirada na KJV inglesa. No app você tem a KJV 1769 original e a BLIVRE.", officialUrl = "https://www.bible.com/pt/versions/450-kja-king-james-atualizada", youVersionCode = "KJA"),
        ReferenceCatalogEntry("ref_bj", "BJ", "Bíblia de Jerusalém", "Português (BR)", "1981/2002", "Paulus", "Texto Crítico / TM / LXX", TranslationPhilosophy.FORMAL, "Direitos reservados (Paulus) — Não distribuída offline", false, null, "por_matos", "Referência acadêmica católica com 73 livros. Alternativa aberta mais próxima: Pe. Matos Soares."),
        ReferenceCatalogEntry("ref_avm", "AVM", "Bíblia Ave-Maria", "Português (BR)", "1959", "Editora Ave-Maria", "Originais + Vulgata", TranslationPhilosophy.OPTIMAL, "Direitos reservados (Ave-Maria) — Não distribuída offline", false, null, "por_matos", "Popular edição católica de 73 livros. Alternativa aberta mais próxima: Pe. Matos Soares."),
        ReferenceCatalogEntry("ref_cnbb", "CNBB", "Tradução Oficial da CNBB", "Português (BR)", "2001/2018", "CNBB", "Texto Crítico / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (CNBB) — Não distribuída offline", false, null, "por_matos", "Tradução litúrgica católica brasileira. Alternativa aberta mais próxima: Pe. Matos Soares."),
        ReferenceCatalogEntry("ref_past", "PASTORAL", "Bíblia do Peregrino / Pastoral", "Português (BR)", "1990/2014", "Paulus", "Texto Crítico / TM", TranslationPhilosophy.DYNAMIC, "Direitos reservados (Paulus) — Não distribuída offline", false, null, "por_matos", "Edição católica de notas pastorais. Alternativa aberta mais próxima: Pe. Matos Soares + ONBV."),

        // --- Principais versões comerciais em Inglês ---
        ReferenceCatalogEntry("ref_esv", "ESV", "English Standard Version", "Inglês", "2001/2016", "Crossway", "Texto Crítico / TM", TranslationPhilosophy.FORMAL, "Direitos reservados (Crossway) — Não distribuída offline", false, null, "BSB", "Literal moderna. Alternativa aberta no app: BSB ou WEB.", officialUrl = "https://www.bible.com/versions/59-esv-english-standard-version", youVersionCode = "ESV"),
        ReferenceCatalogEntry("ref_niv", "NIV", "New International Version", "Inglês", "1978/2011", "Biblica®", "Texto Crítico / TM", TranslationPhilosophy.OPTIMAL, "Direitos reservados (Biblica) — Não distribuída offline", false, null, "BSB", "Equivalência dinâmica equilibrada. Alternativa aberta no app: BSB.", officialUrl = "https://www.bible.com/versions/111-niv-new-international-version", youVersionCode = "NIV"),
        ReferenceCatalogEntry("ref_nkjv", "NKJV", "New King James Version", "Inglês", "1982", "Thomas Nelson", "Textus Receptus / TM", TranslationPhilosophy.FORMAL, "Direitos reservados — Não distribuída offline", false, null, "eng_kjv", "Atualização da KJV. Alternativa aberta no app: KJV 1769 ou LSV."),
        ReferenceCatalogEntry("ref_nasb", "NASB", "New American Standard Bible", "Inglês", "1971/2020", "Lockman Foundation", "Texto Crítico / TM", TranslationPhilosophy.LITERAL, "Direitos reservados — Não distribuída offline", false, null, "eng_asv", "Ultra-literal acadêmica. Alternativa aberta no app: ASV 1901 ou YLT."),
        ReferenceCatalogEntry("ref_nlt", "NLT", "New Living Translation", "Inglês", "1996/2015", "Tyndale House", "Texto Crítico / TM", TranslationPhilosophy.DYNAMIC, "Direitos reservados — Não distribuída offline", false, null, "por_onbv", "Leitura fluida e dinâmica. Alternativa aberta no app: ONBV ou BBE.")
    )

    /** Highlighted commercial PT-BR translations listed inside the top-bar dropdown menu. */
    val topBarCommercialVersions: List<ReferenceCatalogEntry> = listOfNotNull(
        completeReferenceCatalog.firstOrNull { it.shortCode == "NVI" },
        completeReferenceCatalog.firstOrNull { it.shortCode == "NVT" },
        completeReferenceCatalog.firstOrNull { it.shortCode == "A21" }
    )

    fun buildOfficialChapterUrl(
        entry: ReferenceCatalogEntry,
        bookCode: String,
        chapter: Int
    ): String? {
        val code = entry.youVersionCode ?: return entry.officialUrl
        val yvVersionId = when (code) {
            "NVI" -> "129"
            "NVT" -> "1930"
            "A21" -> "2645"
            "ARA" -> "1608"
            "ARC" -> "212"
            "NAA" -> "1840"
            "NTLH" -> "211"
            "KJA" -> "450"
            "ESV" -> "59"
            "NIV" -> "111"
            else -> return entry.officialUrl
        }
        return "https://www.bible.com/pt/bible/$yvVersionId/${bookCode.uppercase()}.$chapter.$code"
    }
}
