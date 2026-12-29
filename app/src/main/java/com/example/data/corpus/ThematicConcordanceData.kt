package com.example.data.corpus

enum class ThematicCategory(val label: String) {
    SALVATION("Salvação e Graça"),
    COVENANT("Aliança e Lei"),
    KINGDOM("Reino e Escatologia"),
    CHRISTOLOGY("Cristo e Espírito"),
    DEVOTION("Fé, Oração e Vida"),
    WISDOM("Criação e Sabedoria")
}

data class ThematicVerseRef(
    val label: String,
    val bookOrder: Int,
    val chapter: Int,
    val verse: Int,
    val note: String
)

data class ThematicEntry(
    val id: String,
    val title: String,
    val category: ThematicCategory,
    val originalTerm: String,
    val transliteration: String,
    val strongCode: String,
    val summary: String,
    val references: List<ThematicVerseRef>
)

data class GospelParallelGroup(
    val id: String,
    val title: String,
    val category: String,
    val refs: List<ThematicVerseRef>
)

object ThematicConcordanceData {

    val entries: List<ThematicEntry> = listOf(
        ThematicEntry(
            id = "grace",
            title = "Graça",
            category = ThematicCategory.SALVATION,
            originalTerm = "חֵן / χάρις",
            transliteration = "chen / charis",
            strongCode = "G5485",
            summary = "Favor imerecido de Deus que salva, sustenta e capacita o crente — da aliança com Noé à obra consumada em Cristo.",
            references = listOf(
                ThematicVerseRef("Gn 6:8", 1, 6, 8, "Noé achou graça (chen) diante do Senhor"),
                ThematicVerseRef("Êx 33:19", 2, 33, 19, "Soberania da misericórdia e do favor divino"),
                ThematicVerseRef("Sl 84:11", 19, 84, 11, "O Senhor dá graça e glória"),
                ThematicVerseRef("Jo 1:14", 43, 1, 14, "O Verbo cheio de graça e de verdade"),
                ThematicVerseRef("Rm 3:24", 45, 3, 24, "Justificados gratuitamente pela graça"),
                ThematicVerseRef("Rm 5:20", 45, 5, 20, "Onde abundou o pecado, superabundou a graça"),
                ThematicVerseRef("2Co 12:9", 47, 12, 9, "A minha graça te basta"),
                ThematicVerseRef("Ef 2:8", 49, 2, 8, "Pela graça sois salvos, por meio da fé"),
                ThematicVerseRef("Tt 2:11", 56, 2, 11, "A graça salvadora se manifestou a todos"),
                ThematicVerseRef("Hb 4:16", 58, 4, 16, "Aproximemo-nos do trono da graça")
            )
        ),
        ThematicEntry(
            id = "justification",
            title = "Justificação e Perdão",
            category = ThematicCategory.SALVATION,
            originalTerm = "צָדַק / δικαιόω",
            transliteration = "tsadaq / dikaioō",
            strongCode = "G1344",
            summary = "Declaração forense de justiça pela fé e remissão completa dos pecados diante do tribunal de Deus.",
            references = listOf(
                ThematicVerseRef("Gn 15:6", 1, 15, 6, "Creu Abraão, e isso lhe foi imputado por justiça"),
                ThematicVerseRef("Sl 32:1", 19, 32, 1, "Bem-aventurado aquele cuja transgressão é perdoada"),
                ThematicVerseRef("Is 53:11", 23, 53, 11, "O Servo justo justificará a muitos"),
                ThematicVerseRef("Hc 2:4", 35, 2, 4, "O justo viverá pela sua fé"),
                ThematicVerseRef("Rm 5:1", 45, 5, 1, "Justificados pela fé, temos paz com Deus"),
                ThematicVerseRef("Rm 8:1", 45, 8, 1, "Nenhuma condenação há para os que estão em Cristo"),
                ThematicVerseRef("Gl 2:16", 48, 2, 16, "Não pelas obras da lei, mas pela fé em Cristo"),
                ThematicVerseRef("1Jo 1:9", 62, 1, 9, "Fiel e justo para perdoar os pecados")
            )
        ),
        ThematicEntry(
            id = "redemption",
            title = "Redenção e Expiação",
            category = ThematicCategory.SALVATION,
            originalTerm = "גָּאַל / ἀπολύτρωσις",
            transliteration = "ga'al / apolytrōsis",
            strongCode = "G629",
            summary = "Resgate mediante preço — prefigurado no Êxodo e no Yom Kippur, cumprido no sacrifício de Cristo.",
            references = listOf(
                ThematicVerseRef("Êx 6:6", 2, 6, 6, "Resgatarei vocês com braço estendido"),
                ThematicVerseRef("Lv 17:11", 3, 17, 11, "A vida está no sangue dado para expiação"),
                ThematicVerseRef("Jó 19:25", 18, 19, 25, "Eu sei que o meu Redentor (go'el) vive"),
                ThematicVerseRef("Is 53:5", 23, 53, 5, "Transpassado pelas nossas iniquidades"),
                ThematicVerseRef("Mc 10:45", 41, 10, 45, "Dar a vida em resgate por muitos"),
                ThematicVerseRef("Ef 1:7", 49, 1, 7, "Redenção pelo seu sangue"),
                ThematicVerseRef("Hb 9:12", 58, 9, 12, "Obteve eterna redenção"),
                ThematicVerseRef("1Pe 1:18", 60, 1, 18, "Resgatados com sangue precioso")
            )
        ),
        ThematicEntry(
            id = "covenant",
            title = "Aliança",
            category = ThematicCategory.COVENANT,
            originalTerm = "בְּרִית / διαθήκη",
            transliteration = "berit / diathēkē",
            strongCode = "H1285",
            summary = "Pacto solene e relacional estabelecido por Deus com Noé, Abraão, Israel, Davi e renovado em Cristo.",
            references = listOf(
                ThematicVerseRef("Gn 9:9", 1, 9, 9, "Aliança com Noé e toda a terra"),
                ThematicVerseRef("Gn 12:2", 1, 12, 2, "Promessa de bênção a todas as famílias"),
                ThematicVerseRef("Êx 19:5", 2, 19, 5, "Povo de propriedade peculiar no Sinai"),
                ThematicVerseRef("2Sm 7:16", 10, 7, 16, "Aliança perpétua do trono de Davi"),
                ThematicVerseRef("Jr 31:31", 24, 31, 31, "Promessa da Nova Aliança"),
                ThematicVerseRef("Ez 36:26", 26, 36, 26, "Coração novo e espírito novo"),
                ThematicVerseRef("Lc 22:20", 42, 22, 20, "Nova aliança no meu sangue"),
                ThematicVerseRef("Hb 8:6", 58, 8, 6, "Mediador de uma aliança superior")
            )
        ),
        ThematicEntry(
            id = "law_torah",
            title = "Lei e Instrução (Torá)",
            category = ThematicCategory.COVENANT,
            originalTerm = "תּוֹרָה / νόμος",
            transliteration = "torah / nomos",
            strongCode = "H8451",
            summary = "Instrução revelada por Deus para moldar justiça, santidade e amor ao próximo, resumida por Jesus no mandamento do amor.",
            references = listOf(
                ThematicVerseRef("Êx 20:1", 2, 20, 1, "As Dez Palavras no Sinai"),
                ThematicVerseRef("Dt 6:5", 5, 6, 5, "O Shemá: amar o Senhor de todo o coração"),
                ThematicVerseRef("Sl 1:2", 19, 1, 2, "Prazer na Torá dia e noite"),
                ThematicVerseRef("Sl 119:105", 19, 119, 105, "Lâmpada para os meus pés"),
                ThematicVerseRef("Mt 5:17", 40, 5, 17, "Não vim revogar, mas cumprir"),
                ThematicVerseRef("Mt 22:37", 40, 22, 37, "Os dois grandes mandamentos"),
                ThematicVerseRef("Rm 7:12", 45, 7, 12, "A lei é santa, justa e boa"),
                ThematicVerseRef("Gl 3:24", 48, 3, 24, "A lei foi nosso tutor até Cristo")
            )
        ),
        ThematicEntry(
            id = "kingdom",
            title = "Reino de Deus",
            category = ThematicCategory.KINGDOM,
            originalTerm = "מַלְכוּת / βασιλεία",
            transliteration = "malkut / basileia",
            strongCode = "G932",
            summary = "O reinado soberano de Deus já inaugurado em Jesus Cristo e aguardado em consumação plena na nova criação.",
            references = listOf(
                ThematicVerseRef("Sl 103:19", 19, 103, 19, "O seu reino domina sobre tudo"),
                ThematicVerseRef("Dn 2:44", 27, 2, 44, "O reino que jamais será destruído"),
                ThematicVerseRef("Dn 7:14", 27, 7, 14, "Domínio eterno dado ao Filho do Homem"),
                ThematicVerseRef("Mc 1:15", 41, 1, 15, "O tempo está cumprido; o Reino está próximo"),
                ThematicVerseRef("Mt 6:33", 40, 6, 33, "Buscai primeiro o Reino de Deus"),
                ThematicVerseRef("Lc 17:21", 42, 17, 21, "O Reino está entre vós"),
                ThematicVerseRef("Rm 14:17", 45, 14, 17, "Justiça, paz e alegria no Espírito Santo"),
                ThematicVerseRef("Ap 11:15", 66, 11, 15, "O reino do mundo tornou-se de nosso Senhor")
            )
        ),
        ThematicEntry(
            id = "resurrection_eschatology",
            title = "Ressurreição e Nova Criação",
            category = ThematicCategory.KINGDOM,
            originalTerm = "ἀνάστασις",
            transliteration = "anastasis",
            strongCode = "G386",
            summary = "Esperança bíblica da vitória sobre a morte, juízo justo e restauração definitiva dos céus e da terra.",
            references = listOf(
                ThematicVerseRef("Is 25:8", 23, 25, 8, "Tragará a morte para sempre"),
                ThematicVerseRef("Is 65:17", 23, 65, 17, "Novos céus e nova terra"),
                ThematicVerseRef("Ez 37:5", 26, 37, 5, "Vale de ossos secos que revivem"),
                ThematicVerseRef("Dn 12:2", 27, 12, 2, "Muitos que dormem no pó ressuscitarão"),
                ThematicVerseRef("Jo 11:25", 43, 11, 25, "Eu sou a ressurreição e a vida"),
                ThematicVerseRef("1Co 15:20", 46, 15, 20, "Cristo ressuscitou como primícias"),
                ThematicVerseRef("1Ts 4:16", 52, 4, 16, "Os mortos em Cristo ressuscitarão primeiro"),
                ThematicVerseRef("Ap 21:4", 66, 21, 4, "Enxugará toda lágrima dos olhos")
            )
        ),
        ThematicEntry(
            id = "messiah_christ",
            title = "Messias e Encarnação",
            category = ThematicCategory.CHRISTOLOGY,
            originalTerm = "מָשִׁיחַ / Χριστός",
            transliteration = "mashiach / Christos",
            strongCode = "G5547",
            summary = "O Ungido prometido nas Escrituras de Israel — Profeta, Sacerdote e Rei — revelado plenamente em Jesus.",
            references = listOf(
                ThematicVerseRef("Gn 3:15", 1, 3, 15, "Protoevangelho: a semente da mulher"),
                ThematicVerseRef("Sl 2:7", 19, 2, 7, "Tu és meu Filho, hoje te gerei"),
                ThematicVerseRef("Sl 110:1", 19, 110, 1, "Senta-te à minha direita"),
                ThematicVerseRef("Is 9:6", 23, 9, 6, "Maravilhoso Conselheiro, Deus Forte"),
                ThematicVerseRef("Mq 5:2", 33, 5, 2, "Belém Efrata: de ti sairá o Governante"),
                ThematicVerseRef("Jo 1:1", 43, 1, 1, "No princípio era o Verbo (Logos)"),
                ThematicVerseRef("Fp 2:6", 50, 2, 6, "Sendo em forma de Deus, esvaziou-se"),
                ThematicVerseRef("Cl 1:15", 51, 1, 15, "Imagem do Deus invisível")
            )
        ),
        ThematicEntry(
            id = "holy_spirit",
            title = "Espírito Santo",
            category = ThematicCategory.CHRISTOLOGY,
            originalTerm = "רוּחַ / πνεῦμα",
            transliteration = "ruach / pneuma",
            strongCode = "G4151",
            summary = "Presença viva e poder criador de Deus que inspira as Escrituras, regenera o coração e capacita a Igreja.",
            references = listOf(
                ThematicVerseRef("Gn 1:2", 1, 1, 2, "O Espírito de Deus pairava sobre as águas"),
                ThematicVerseRef("Jl 2:28", 29, 2, 28, "Derramarei do meu Espírito sobre toda carne"),
                ThematicVerseRef("Jo 14:26", 43, 14, 26, "O Consolador vos ensinará todas as coisas"),
                ThematicVerseRef("At 2:4", 44, 2, 4, "Todos ficaram cheios do Espírito Santo"),
                ThematicVerseRef("Rm 8:14", 45, 8, 14, "Os guiados pelo Espírito são filhos de Deus"),
                ThematicVerseRef("1Co 12:4", 46, 12, 4, "Diversidade de dons, mas o mesmo Espírito"),
                ThematicVerseRef("Gl 5:22", 48, 5, 22, "O fruto do Espírito"),
                ThematicVerseRef("Ef 5:18", 49, 5, 18, "Enchei-vos do Espírito")
            )
        ),
        ThematicEntry(
            id = "faith",
            title = "Fé e Confiança",
            category = ThematicCategory.DEVOTION,
            originalTerm = "אֱמוּנָה / πίστις",
            transliteration = "emunah / pistis",
            strongCode = "G4102",
            summary = "Confiança firme e perseverante na fidelidade de Deus — não mera opinião, mas entrega obediente.",
            references = listOf(
                ThematicVerseRef("Gn 15:6", 1, 15, 6, "Modelo da fé de Abraão"),
                ThematicVerseRef("Sl 23:1", 19, 23, 1, "O Senhor é meu pastor"),
                ThematicVerseRef("Pv 3:5", 20, 3, 5, "Confia no Senhor de todo o coração"),
                ThematicVerseRef("Mc 9:24", 41, 9, 24, "Creio; ajuda a minha incredulidade"),
                ThematicVerseRef("Rm 10:17", 45, 10, 17, "A fé vem pelo ouvir a Palavra"),
                ThematicVerseRef("2Co 5:7", 47, 5, 7, "Andamos por fé e não por vista"),
                ThematicVerseRef("Hb 11:1", 58, 11, 1, "Certeza das coisas que se esperam"),
                ThematicVerseRef("Tg 2:17", 59, 2, 17, "Fé viva expressa em obras")
            )
        ),
        ThematicEntry(
            id = "love",
            title = "Amor (Chesed e Ágape)",
            category = ThematicCategory.DEVOTION,
            originalTerm = "חֶסֶד / ἀγάπη",
            transliteration = "chesed / agapē",
            strongCode = "G26",
            summary = "Amor leal de aliança e doação sacrificial que revela o próprio caráter de Deus e identifica os discípulos.",
            references = listOf(
                ThematicVerseRef("Dt 7:9", 5, 7, 9, "Deus fiel que guarda a aliança e a misericórdia"),
                ThematicVerseRef("Sl 136:1", 19, 136, 1, "A sua misericórdia dura para sempre"),
                ThematicVerseRef("Ct 8:7", 22, 8, 7, "As muitas águas não podem apagar o amor"),
                ThematicVerseRef("Jo 3:16", 43, 3, 16, "Porque Deus amou o mundo de tal maneira"),
                ThematicVerseRef("Jo 13:34", 43, 13, 34, "Um novo mandamento: amai-vos uns aos outros"),
                ThematicVerseRef("Rm 8:38", 45, 8, 38, "Nada pode nos separar do amor de Deus"),
                ThematicVerseRef("1Co 13:4", 46, 13, 4, "O hino supremo ao amor"),
                ThematicVerseRef("1Jo 4:8", 62, 4, 8, "Deus é amor")
            )
        ),
        ThematicEntry(
            id = "prayer",
            title = "Oração e Adoração",
            category = ThematicCategory.DEVOTION,
            originalTerm = "תְּפִלָּה / προσευχή",
            transliteration = "tefillah / proseuchē",
            strongCode = "G4335",
            summary = "Comunhão contínua com o Pai em louvor, confissão, súplica e ação de graças.",
            references = listOf(
                ThematicVerseRef("Sl 62:8", 19, 62, 8, "Derramai diante dele o vosso coração"),
                ThematicVerseRef("Sl 100:4", 19, 100, 4, "Entrai por suas portas com ação de graças"),
                ThematicVerseRef("Mt 6:9", 40, 6, 9, "O Pai Nosso"),
                ThematicVerseRef("Jo 4:24", 43, 4, 24, "Adorar em espírito e em verdade"),
                ThematicVerseRef("Fp 4:6", 50, 4, 6, "Em tudo, por oração e súplica"),
                ThematicVerseRef("1Ts 5:17", 52, 5, 17, "Orai sem cessar"),
                ThematicVerseRef("Tg 5:16", 59, 5, 16, "A oração do justo muito pode")
            )
        ),
        ThematicEntry(
            id = "peace",
            title = "Paz (Shalom)",
            category = ThematicCategory.DEVOTION,
            originalTerm = "שָׁלוֹם / εἰρήνη",
            transliteration = "shalom / eirēnē",
            strongCode = "H7965",
            summary = "Plenitude, integridade, reconciliação e descanso interior concedidos por Deus em meio às adversidades.",
            references = listOf(
                ThematicVerseRef("Nm 6:26", 4, 6, 26, "A bênção sacerdotal de paz"),
                ThematicVerseRef("Sl 4:8", 19, 4, 8, "Em paz me deito e logo pego no sono"),
                ThematicVerseRef("Is 26:3", 23, 26, 3, "Conservarás em perfeita paz"),
                ThematicVerseRef("Jo 14:27", 43, 14, 27, "Deixo-vos a paz, a minha paz vos dou"),
                ThematicVerseRef("Ef 2:14", 49, 2, 14, "Ele é a nossa paz"),
                ThematicVerseRef("Fp 4:7", 50, 4, 7, "Paz que excede todo o entendimento"),
                ThematicVerseRef("Cl 3:15", 51, 3, 15, "A paz de Cristo seja o árbitro")
            )
        ),
        ThematicEntry(
            id = "creation",
            title = "Criação e Providência",
            category = ThematicCategory.WISDOM,
            originalTerm = "בָּרָא / κτίζω",
            transliteration = "bara / ktizō",
            strongCode = "H1254",
            summary = "Obra soberana de Deus ao trazer ordem e vida à existência, sustentando todas as coisas pela sua palavra.",
            references = listOf(
                ThematicVerseRef("Gn 1:1", 1, 1, 1, "No princípio criou Deus os céus e a terra"),
                ThematicVerseRef("Gn 1:27", 1, 1, 27, "Humanidade à imagem de Deus"),
                ThematicVerseRef("Sl 19:1", 19, 19, 1, "Os céus proclamam a glória de Deus"),
                ThematicVerseRef("Sl 104:24", 19, 104, 24, "Com sabedoria fizeste todas as coisas"),
                ThematicVerseRef("Is 40:28", 23, 40, 28, "O Deus eterno não se cansa"),
                ThematicVerseRef("Jo 1:3", 43, 1, 3, "Todas as coisas foram feitas por ele"),
                ThematicVerseRef("Cl 1:16", 51, 1, 16, "Nele tudo subsiste"),
                ThematicVerseRef("Hb 11:3", 58, 11, 3, "O universo foi formado pela palavra de Deus")
            )
        ),
        ThematicEntry(
            id = "wisdom",
            title = "Sabedoria e Discernimento",
            category = ThematicCategory.WISDOM,
            originalTerm = "חָכְמָה / σοφία",
            transliteration = "chokmah / sophia",
            strongCode = "H2451",
            summary = "Arte prática de viver segundo o temor do Senhor, personificada em Provérbios e revelada em Cristo.",
            references = listOf(
                ThematicVerseRef("Jó 28:28", 18, 28, 28, "O temor do Senhor é a sabedoria"),
                ThematicVerseRef("Pv 1:7", 20, 1, 7, "Princípio da sabedoria"),
                ThematicVerseRef("Pv 9:10", 20, 9, 10, "Conhecer o Santo é prudência"),
                ThematicVerseRef("Ec 12:13", 21, 12, 13, "Conclusão de toda a questão"),
                ThematicVerseRef("1Co 1:24", 46, 1, 24, "Cristo, poder e sabedoria de Deus"),
                ThematicVerseRef("Tg 1:5", 59, 1, 5, "Se alguém tem falta de sabedoria, peça-a"),
                ThematicVerseRef("Tg 3:17", 59, 3, 17, "A sabedoria do alto é pura e pacífica")
            )
        ),
        ThematicEntry(
            id = "justice_ethics",
            title = "Justiça Social e Misericórdia",
            category = ThematicCategory.WISDOM,
            originalTerm = "מִשְׁפָּט / κρίσις",
            transliteration = "mishpat / krisis",
            strongCode = "H4941",
            summary = "Chamado profético e evangélico para defender o órfão, a viúva, o pobre e o estrangeiro com retidão.",
            references = listOf(
                ThematicVerseRef("Dt 10:18", 5, 10, 18, "Deus defende o órfão e a viúva"),
                ThematicVerseRef("Is 1:17", 23, 1, 17, "Aprendei a fazer o bem; procurai a justiça"),
                ThematicVerseRef("Am 5:24", 30, 5, 24, "Corra a justiça como um rio"),
                ThematicVerseRef("Mq 6:8", 33, 6, 8, "Praticar a justiça, amar a misericórdia"),
                ThematicVerseRef("Mt 25:40", 40, 25, 40, "Quando fizestes a um destes pequeninos"),
                ThematicVerseRef("Lc 4:18", 42, 4, 18, "Boas-novas aos pobres"),
                ThematicVerseRef("Tg 1:27", 59, 1, 27, "A religião pura e imaculada")
            )
        ),
        ThematicEntry(
            id = "suffering_hope",
            title = "Sofrimento e Consolo",
            category = ThematicCategory.DEVOTION,
            originalTerm = "תִּקְוָה / ἐλπίς",
            transliteration = "tiqvah / elpis",
            strongCode = "G1680",
            summary = "Companhia divina na dor e esperança firme de que as aflições presentes não se comparam à glória vindoura.",
            references = listOf(
                ThematicVerseRef("Sl 34:18", 19, 34, 18, "Perto está o Senhor dos quebrantados"),
                ThematicVerseRef("Lm 3:22", 25, 3, 22, "As misericórdias se renovam a cada manhã"),
                ThematicVerseRef("Is 41:10", 23, 41, 10, "Não temas, porque eu sou contigo"),
                ThematicVerseRef("Rm 8:18", 45, 8, 18, "Aflições presentes vs. glória a revelar"),
                ThematicVerseRef("Rm 8:28", 45, 8, 28, "Todas as coisas cooperam para o bem"),
                ThematicVerseRef("2Co 1:3", 47, 1, 3, "Deus de toda consolação"),
                ThematicVerseRef("1Pe 5:7", 60, 5, 7, "Lançai sobre ele toda a ansiedade")
            )
        ),
        ThematicEntry(
            id = "church_mission",
            title = "Igreja e Missão",
            category = ThematicCategory.KINGDOM,
            originalTerm = "ἐκκλησία",
            transliteration = "ekklēsia",
            strongCode = "G1577",
            summary = "Comunidade reunida pelo chamado do Evangelho para comunhão, ensino, serviço e testemunho às nações.",
            references = listOf(
                ThematicVerseRef("Mt 16:18", 40, 16, 18, "Edificarei a minha igreja"),
                ThematicVerseRef("Mt 28:19", 40, 28, 19, "A Grande Comissão"),
                ThematicVerseRef("At 1:8", 44, 1, 8, "Sereis minhas testemunhas até os confins"),
                ThematicVerseRef("At 2:42", 44, 2, 42, "Perseveravam no ensino e na comunhão"),
                ThematicVerseRef("1Co 12:27", 46, 12, 27, "Vós sois o corpo de Cristo"),
                ThematicVerseRef("Ef 4:11", 49, 4, 11, "Edificação dos santos para o serviço"),
                ThematicVerseRef("Ap 7:9", 66, 7, 9, "Multidão de todas as nações")
            )
        )
    )

    val classicParallels: List<GospelParallelGroup> = listOf(
        GospelParallelGroup(
            id = "par_baptism",
            title = "Batismo de Jesus",
            category = "Harmonia dos Evangelhos",
            refs = listOf(
                ThematicVerseRef("Mt 3:13", 40, 3, 13, "Mateus"),
                ThematicVerseRef("Mc 1:9", 41, 1, 9, "Marcos"),
                ThematicVerseRef("Lc 3:21", 42, 3, 21, "Lucas"),
                ThematicVerseRef("Jo 1:32", 43, 1, 32, "João")
            )
        ),
        GospelParallelGroup(
            id = "par_feeding_5000",
            title = "Multiplicação dos 5 pães",
            category = "Harmonia dos Evangelhos",
            refs = listOf(
                ThematicVerseRef("Mt 14:13", 40, 14, 13, "Mateus"),
                ThematicVerseRef("Mc 6:32", 41, 6, 32, "Marcos"),
                ThematicVerseRef("Lc 9:10", 42, 9, 10, "Lucas"),
                ThematicVerseRef("Jo 6:1", 43, 6, 1, "João")
            )
        ),
        GospelParallelGroup(
            id = "par_transfiguration",
            title = "Transfiguração",
            category = "Harmonia dos Evangelhos",
            refs = listOf(
                ThematicVerseRef("Mt 17:1", 40, 17, 1, "Mateus"),
                ThematicVerseRef("Mc 9:2", 41, 9, 2, "Marcos"),
                ThematicVerseRef("Lc 9:28", 42, 9, 28, "Lucas")
            )
        ),
        GospelParallelGroup(
            id = "par_last_supper",
            title = "Instituição da Ceia",
            category = "Harmonia dos Evangelhos",
            refs = listOf(
                ThematicVerseRef("Mt 26:26", 40, 26, 26, "Mateus"),
                ThematicVerseRef("Mc 14:22", 41, 14, 22, "Marcos"),
                ThematicVerseRef("Lc 22:19", 42, 22, 19, "Lucas"),
                ThematicVerseRef("1Co 11:23", 46, 11, 23, "Paulo")
            )
        ),
        GospelParallelGroup(
            id = "par_david_covenant",
            title = "Aliança com Davi (AT)",
            category = "Reis / Samuel × Crônicas",
            refs = listOf(
                ThematicVerseRef("2Sm 7:12", 10, 7, 12, "2 Samuel"),
                ThematicVerseRef("1Cr 17:11", 13, 17, 11, "1 Crônicas"),
                ThematicVerseRef("Sl 89:3", 19, 89, 3, "Salmo 89")
            )
        ),
        GospelParallelGroup(
            id = "par_decalogue",
            title = "Os Dez Mandamentos",
            category = "Paralelos no Pentateuco",
            refs = listOf(
                ThematicVerseRef("Êx 20:1", 2, 20, 1, "Sinai (Êxodo)"),
                ThematicVerseRef("Dt 5:6", 5, 5, 6, "Campinas de Moabe (Dt)")
            )
        ),
        GospelParallelGroup(
            id = "par_servant_song",
            title = "Servo Sofredor (AT → NT)",
            category = "Citações AT → NT",
            refs = listOf(
                ThematicVerseRef("Is 53:4", 23, 53, 4, "Profecia em Isaías"),
                ThematicVerseRef("Mt 8:17", 40, 8, 17, "Cumprimento em Mateus"),
                ThematicVerseRef("At 8:32", 44, 8, 32, "Filipe e o eunuco"),
                ThematicVerseRef("1Pe 2:24", 60, 2, 24, "1 Pedro")
            )
        )
    )
}
