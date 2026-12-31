package com.example.data.corpus

import com.example.data.model.EbdExegeticalLesson
import com.example.data.model.EbdQuarterlyMetadata

object EbdZechariah2027Catalog {

    val metadata = EbdQuarterlyMetadata(
        title = "Tornai para mim e Eu Tornarei para vós",
        subtitle = "Arrependimento, Restauração e o Reino de Cristo no Livro de Zacarias",
        quarterLabel = "Adultos · 1º Trimestre 2027",
        publisher = "CPAD — Lições Bíblicas (Professor)",
        commentator = "Pr. Esequias Soares",
        biblicalBookPt = "Zacarias",
        biblicalBookHebrew = "זְכַרְיָה",
        biblicalBookOrder = 38,
        sourceUrl = "https://escola-ebd.com.br/revista-de-adultos-1-trimestre-2027-cpad/",
        prolegomenaTitle = "Prolegômenos Doutorais ao Livro de Zacarias",
        prolegomenaSummary = listOf(
            "Autoria & Unidade Canônica" to
                "O Proto-Zacarias (caps. 1–8) traz datas exatas entre 520–518 a.C. (reinado de Dario I). O Deutero-Zacarias (caps. 9–14) não contém datas persas e adota estilo poético-apocalíptico com dois “oráculos” (מַשָּׂא, 9.1 e 12.1), refletindo fase mais tardia do ministério do mesmo profeta — unido tematicamente por Sião, purificação, inclusão das nações e liderança messiânica.",
            "Estrutura Concêntrica (Caps. 1–6)" to
                "As oito visões noturnas formam quiasmo simétrico perfeito: (1) Cavalos patrulhando a terra ↔ (8) Carros executando juízo; (2) Quatro chifres e artífices ↔ (7) Mulher no efa expulsa para Sinar; (3) Cordel de medir Jerusalém ↔ (6) Rolo voador medindo o pecado; no centro absoluto, (4) Purificação de Josué/Renovo e (5) Castiçal de ouro e Duas Oliveiras.",
            "Testemunhas Textuais" to
                "O estudo compara sistematicamente o Texto Massorético (WLC/BHS — Códice de Leningrado), a Septuaginta (LXX — tradição de Swete/Rahlfs), os fragmentos dos Doze Profetas em Qumran (4QXIIa), o Targum Jonatã e as citações diretas do Novo Testamento (Mt, Mc, Jo, Ap).",
            "Metodologia Exegética" to
                "Cada lição segue o método histórico-gramatical e teológico-canônico: cronologia persa, crítica textual e LXX, sintaxe hebraica (binyanim, aspectos verbais, figuras etimológicas), léxico com Strong, intertextualidade AT/NT, bibliografia acadêmica de referência e questões de seminário."
        )
    )

    private val practicalPlansByLesson =
        (ebdZechariahPracticalPlans1To7 + ebdZechariahPracticalPlans8To13)
            .associateBy { it.lessonNumber }

    private val deepEnrichmentByLesson =
        (ebdZechariahDeepLenses1To7 + ebdZechariahDeepLenses8To13)
            .associateBy { it.lessonNumber }

    val allLessons: List<EbdExegeticalLesson> =
        (ebdZechariahLessons1To5 + ebdZechariahLessons6To9 + ebdZechariahLessons10To13)
            .map { lesson ->
                lesson
                    .withPracticalPlan(practicalPlansByLesson[lesson.number])
                    .withDeepEnrichment(deepEnrichmentByLesson[lesson.number])
            }

    fun getLesson(number: Int): EbdExegeticalLesson? =
        allLessons.firstOrNull { it.number == number }
}
