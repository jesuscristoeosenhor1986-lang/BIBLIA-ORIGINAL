package com.example.data.corpus

import com.example.data.model.EbdExegeticalLesson
import com.example.data.model.EbdVerseLink
import com.example.data.model.HebrewKeyTerm

internal val ebdZechariahLessons1To5: List<EbdExegeticalLesson> = listOf(
    EbdExegeticalLesson(
        number = 1,
        dateLabel = "3 de janeiro de 2027",
        title = "O Chamado ao Arrependimento e à Esperança",
        readingRef = "Zacarias 1.1–6",
        primaryChapter = 1,
        primaryVerse = 3,
        goldenTextLabel = "Texto Áureo (Revista CPAD)",
        goldenText = "“Arrependei-vos, pois, e convertei-vos, para que sejam apagados os vossos pecados, e venham, assim, os tempos do refrigério pela presença do Senhor.” (At 3.19)",
        synthesisLabel = "Verdade Prática (Revista CPAD)",
        synthesisText = "Deus chama o seu povo ao arrependimento e apresenta-lhe uma esperança gloriosa.",
        dateAndHistoricalContext = "Datado no oitavo mês do segundo ano de Dario I Histaspes (outubro–novembro de 520 a.C., cf. Zc 1.1), cerca de dois meses após o primeiro oráculo de Ageu (Ag 1.1) e um mês antes da segunda pregação de Ageu sobre a fundação do templo (Ag 2.10). A província persa de Yehud enfrentava crise econômica, frustração com a pequenez do Segundo Templo e letargia espiritual pós-exílica. O tríplice patronímico (“Zacarias, filho de Berequias, filho de Ido”) vincula o profeta à linhagem sacerdotal retornada com Zorobabel e Josué (Ne 12.4,16), conferindo autoridade cultual e profética simultânea. A omissão de Berequias em Ed 5.1 e 6.14 segue a convenção semítica de designar o neto pelo chefe de casa sacerdotal mais proeminente (Ido).",
        literaryStructureAndGenre = "O prólogo (1.1–6) funciona como moldura hermenêutica de todo o bloco de Zacarias 1–8 (Proto-Zacarias). Apresenta estrutura concêntrica (inclusio com o verbo שׁוּב — shuv — repetido 6 vezes): A) Datação e comissão profética (v.1); B) Ira divina sobre os antepassados (v.2); C) Imperativo central e promessa mútua da aliança (v.3); D) Proibição de repetir a desobediência dos pais e pergunta retórica sobre a transitoriedade humana versus a perenidade da Palavra (vv.4–5); E) Confissão comunitária de arrependimento dos próprios ouvintes (v.6b). O gênero é oráculo de arrependimento (Mahnwort) fundido com sentença histórica de aliança.",
        textualCriticismAndLxx = "No v.1, o Texto Massorético (WLC/BHS) traz בֶּרֶכְיָה (Berechyah), alinhado à LXX (Βαραχίου), enquanto o manuscrito 4QXIIa preserva a mesma tradição onomástica. No v.3, a fórmula de mensageiro tripartite (כֹּה אָמַר יְהוָה צְבָאוֹת … נְאֻם יְהוָה צְבָאוֹת … אָמַר יְהוָה צְבָאוֹת) produz ênfase retórica incomum; a LXX suaviza ligeiramente a repetição traduzindo κύριος παντοκράτωρ (“Senhor Todo-Poderoso”). No v.6, o verbo הִשִּׂיגוּ (“alcançaram”, Hiphil pf. 3cp de נָשַׂג) é vertido pela LXX como κατελάβοσαν (“apoderaram-se/atingiram”), sublinhando a eficácia jurídica irreversível dos decretos punitivos da Torá (Dt 28.15,45). O Qere/Kethib não apresenta variantes graves na perícope.",
        grammaticalExegesis = "O eixo sintático do v.3 articula um imperativo Qal masculino plural (שׁוּבוּ אֵלַי — shuvu elai) seguido por weqatal com valor consecutivo-promissório (וְאָשׁוּב אֲלֵיכֶם — ve’ashuv aleichem): a conversão não é barganha meritória, mas restabelecimento da reciprocidade pactual (cf. Dt 30.1–3; Ml 3.7). No v.2, a figura etimológica קָצַף יְהוָה … קָצֶף (qatsaf … qatsef, cognato acusativo) intensifica a santidade ferida de YHWH antes do exílio. No v.4, a construção negativa אַל־תִּהְיוּ (“não vos torneis”) com jussivo adverte contra a solidariedade intergeracional no pecado. No v.5, o contraste entre as perguntas retóricas (“onde estão os pais? viverão para sempre os profetas?”) prepara o v.6: embora a geração morra, דְּבָרַי וְחֻקַּי (“as minhas palavras e os meus estatutos”) sobrevivem historicamente e produzem o arrependimento (וַיָּשׁוּבוּ וַיֹּאמְרוּ, wayyiqtol narrativo que atesta o retorno efetivo da audiência).",
        keyTerms = listOf(
            HebrewKeyTerm(
                hebrew = "שׁוּבוּ אֵלַי",
                translit = "shuvu elai",
                strong = "H7725",
                morphology = "Qal Impv. 2mp + prep. + suf. 1cs",
                analysis = "Raiz-eixo de todo o livro e da teologia deuteronomista da conversão. Denota mudança concreta de direção espacial, ética e pactual (metanoia relacional), não mero remorso afetivo. Repetida seis vezes em 1.3–6."
            ),
            HebrewKeyTerm(
                hebrew = "זְכַרְיָה",
                translit = "Zecharyah",
                strong = "H2148",
                morphology = "Nome próprio teofórico (qatal + YH)",
                analysis = "Significa “YHWH se lembrou”. Em contexto pós-exílico, a raiz זָכַר (zakar) não é memória passiva, mas memória pactual operante que gera intervenção salvífica (cf. Êx 2.24; Gn 8.1)."
            ),
            HebrewKeyTerm(
                hebrew = "צְבָאוֹת",
                translit = "tseva’ot",
                strong = "H6635",
                morphology = "Subst. fem. pl. (em aposição a YHWH)",
                analysis = "Ocorre 53 vezes em Zacarias (quase metade em 1–8). Confere soberania cósmica e militar a YHWH diante do império persa: o Senhor comanda hostes celestes superiores a Dario."
            ),
            HebrewKeyTerm(
                hebrew = "וְחֻקַּי",
                translit = "vechuqqai",
                strong = "H2706",
                morphology = "Conj. + subst. masc. pl. + suf. 1cs",
                analysis = "Decretos gravados/estipulações da aliança. Emparelhado com דְּבָרַי (“minhas palavras”), demonstra que a profecia pós-exílica ratifica e aplica a Torá escrita (cf. Lv 26; Dt 28)."
            )
        ),
        canonicalAndMessianicTheology = "Na linha canônica, Zacarias 1.3 retoma diretamente o chamado do Sinai e da restauração deuteronômica (Dt 4.29–30; 30.2–3; Jr 25.4–5) e prepara Malaquias 3.7. No Novo Testamento, a exortação é assumida na pregação inaugural do Reino (Mc 1.15; At 3.19) e na promessa de Tiago 4.8 (“chegai-vos a Deus, e ele se chegará a vós”). Cristologicamente, a perenidade da Palavra profética (v.6) e a abertura da graça antes das oito visões noturnas antecipam o Evangelho: a restauração do templo e da comunidade esbarra no coração impenitente; somente o retorno pactual abre caminho para o Messias (Zc 3.8; 6.12).",
        bibliographicAnchors = listOf(
            "Boda, Mark J. — The Book of Zechariah (NICOT, Eerdmans, 2016), p. 69–92.",
            "Meyers, Carol L. & Meyers, Eric M. — Haggai, Zechariah 1–8 (AB 25B, Doubleday, 1987).",
            "Baldwin, Joyce G. — Haggai, Zechariah and Malachi (TOTC, IVP, 1972).",
            "Klein, George L. — Zechariah (NAC 21B, B&H, 2008)."
        ),
        pastoralAndDidacticApplication = "A reconstrução institucional (templo, projetos, estrutura) jamais substitui a conversão do coração. O professor da EBD deve enfatizar que a história dos antepassados serve de espelho exegético e não de condenação fatalista: a Palavra permanece viva quando a Igreja reconhece a justiça dos juízos divinos e abraça o convite à esperança.",
        seminarQuestions = listOf(
            "Por que Zacarias abre o livro com um chamado à conversão antes mesmo das promessas consoladoras das oito visões noturnas?",
            "Como o binômio שׁוּבוּ אֵלַי / וְאָשׁוּב אֲלֵיכֶם reflete a tensão bíblica entre iniciativa soberana da graça e responsabilidade humana?",
            "Que diferença há entre a lembrança humana da história e a categoria profética de “alcançar” (הִשִּׂיגוּ) aplicada à Palavra de Deus?"
        ),
        verseLinks = listOf(
            EbdVerseLink("Zc 1.1", 1, 1),
            EbdVerseLink("Zc 1.3", 1, 3),
            EbdVerseLink("Zc 1.6", 1, 6)
        )
    ),
    EbdExegeticalLesson(
        number = 2,
        dateLabel = "10 de janeiro de 2027",
        title = "Deus Está Presente entre o seu Povo",
        readingRef = "Zacarias 1.7–17",
        primaryChapter = 1,
        primaryVerse = 16,
        goldenTextLabel = "Texto Áureo (Revista CPAD)",
        goldenText = "“Porque assim diz o SENHOR: Certamente que, passados setenta anos na Babilônia, vos visitarei e cumprirei sobre vós a minha boa palavra, tornando-vos a trazer a este lugar.” (Jr 29.10)",
        synthesisLabel = "Verdade Prática (Revista CPAD)",
        synthesisText = "O infinito amor de Deus é revelado com clareza nas Escrituras.",
        dateAndHistoricalContext = "Proferida em 24 de Sebate (15 de fevereiro de 519 a.C.), no segundo ano de Dario I, três meses após o prólogo de 1.1–6. Dario acabara de suprimir as revoltas do início do reinado (Inscrição de Behistun), trazendo uma paz imperial (“toda a terra está em repouso”, v.11) que, para os exilados de Judá, parecia confirmar o atraso das promessas escatológicas de Ag 2.6–7 (“farei tremer todas as nações”).",
        literaryStructureAndGenre = "Primeira das oito visões noturnas (מַרְאוֹת לַיְלָה), que formam o eixo quiástico de Zc 1.7–6.8 (esta visão forma par concêntrico com a oitava, Zc 6.1–8 — ambas apresentam patrulhas equinas enviadas por toda a terra). Estrutura: A) Superescrito cronológico (v.7); B) Cenário simbólico: o cavaleiro sobre cavalo vermelho entre as murtas no vale profundo (vv.8–11); C) Intercessão do Anjo de YHWH após setenta anos (vv.12–13); D) Oráculo de zelo e reconstrução com tripla fórmula de consolação (vv.14–17).",
        textualCriticismAndLxx = "No v.8, a expressão בַּמְּצֻלָה (“no vale/profundidade”) é vertida na LXX por ἀνὰ μέσον τῶν δύο ὀρέων τῶν κατασκίων (“no meio dos dois montes sombrios”), possivelmente lendo ou harmonizando com o vale do Cedrom e com os montes de bronze de 6.1. As murtas (הֲדַסִּים, hadassim; LXX μύρτοι, embora alguns MSS leiam ὁρέων) evocam vegetação perene de vale e possivelmente aludem ao nome Hadassa (Ester) e à promessa de Is 41.19; 55.13. A cor dos cavalos (אֲדֻמִּים, שְׂרֻקִּים, לְבָנִים — vermelhos, baios/malhados e brancos) é traduzida na LXX como πυρροί, ψαροί/ποικίλοι e λευκοί.",
        grammaticalExegesis = "Observe o contraste sintático entre o v.11 (יֹשֶׁבֶת וְשֹׁקָטֶת — particípios femininos ativos estativos, “assentada e tranquila”, descrevendo a autocomplacência das potências gentílicas) e a paixão divina do v.14 (קִנֵּאתִי לִירוּשָׁלִַם קִנְאָה גְדוֹלָה — Piel perfeito com cognato acusativo, traduzindo zelo pactual ardente). No v.12, o verbo וַיַּעַן (“respondeu”, wayyiqtol) introduz uma lamentação interrogativa típica dos Salmos (עַד־מָתַי — “até quando?”). No v.16, שַׁבְתִּי (Qal pf. 1cs de שׁוּב, “voltei-me”) cumpre literalmente a promessa condicional de 1.3: a resposta ao retorno do povo é o retorno de YHWH com compaixão (בְּרַחֲמִים, plural de intensificação).",
        keyTerms = listOf(
            HebrewKeyTerm(
                hebrew = "מַלְאַךְ יְהוָה",
                translit = "mal’akh YHWH",
                strong = "H4397 + H3068",
                morphology = "Construto masc. sg. + Tetragrama",
                analysis = "Figura teofânica distinta de YHWH como intercessor (v.12) e simultaneamente identificada com o cavaleiro entre as murtas (v.11). Antecipa o Logos mediador e a intercessão sacerdotal do Filho (Hb 7.25)."
            ),
            HebrewKeyTerm(
                hebrew = "הֲדַסִּים",
                translit = "hadassim",
                strong = "H1918",
                morphology = "Subst. masc. pl. c/ artigo",
                analysis = "Murtas: arbustos perfumados sempre verdes que crescem em depressões úmidas. Simbolizam o remanescente humilde, porém vivo e preservado sob a guarda divina em meio às nações."
            ),
            HebrewKeyTerm(
                hebrew = "קִנֵּאתִי",
                translit = "qin’eti",
                strong = "H7065",
                morphology = "Piel pf. 1cs + cognato acusativo",
                analysis = "Zelo pactual inflamado — amor protetor e judicial de YHWH por Sião. O mesmo campo semântico aparece em Jl 2.18 e Zc 8.2."
            ),
            HebrewKeyTerm(
                hebrew = "בְּרַחֲמִים",
                translit = "berachamim",
                strong = "H7356",
                morphology = "Prep. + subst. masc. pl. abstrato",
                analysis = "Ligado semanticamente a רֶחֶם (rechem, “útero”). Indica ternura visceral, misericórdia pactual ativa que reverte os 70 anos de disciplina anunciados em Jr 25.11–12; 29.10."
            )
        ),
        canonicalAndMessianicTheology = "Os “setenta anos” (v.12) dialogam diretamente com Jeremias 25.11–12 e 2Cr 36.21, mostrando que o término do exílio babilônico (539/538 a.C.) não concluíra ainda a plena restauração cultual e territorial (586–516 a.C. = 70 anos entre destruição e dedicação do templo!). No eixo cristológico, o Anjo do Senhor que está no meio das murtas e intercede “até quando?” prefigura o Emanuel (“Deus conosco”, Mt 1.23; 28.20) e o Cristo que caminha no meio dos sete candeeiros (Ap 1.13; 2.1).",
        bibliographicAnchors = listOf(
            "Meyers, C. L. & Meyers, E. M. — Haggai, Zechariah 1–8 (AB 25B, 1987), p. 108–134.",
            "Boda, M. J. — The Book of Zechariah (NICOT, 2016), p. 115–152.",
            "Petterson, Anthony R. — Behold Your King: The Hope for the House of David in the Book of Zechariah (T&T Clark, 2009)."
        ),
        pastoralAndDidacticApplication = "A quietude aparente da história secular não significa inação de Deus. A Igreja aprende a orar com a persistência de “até quando?” (v.12), confiando na patrulha onisciente do Senhor e na certeza de que Sua misericórdia antecede qualquer reconstrução visível.",
        seminarQuestions = listOf(
            "Como os dois cálculos históricos dos “setenta anos” (605–536 a.C. e 586–516 a.C.) esclarecem a intercessão do v.12?",
            "De que modo o uso de שׁוּב no v.16 responde diretamente à convocação de Zacarias 1.3?",
            "Quais paralelos teológicos conectam o cavaleiro entre as murtas com o Cristo glorificado em Apocalipse 1–2?"
        ),
        verseLinks = listOf(
            EbdVerseLink("Zc 1.8", 1, 8),
            EbdVerseLink("Zc 1.12", 1, 12),
            EbdVerseLink("Zc 1.16", 1, 16)
        )
    ),
    EbdExegeticalLesson(
        number = 3,
        dateLabel = "17 de janeiro de 2027",
        title = "O Poder de Deus contra os Inimigos",
        readingRef = "Zacarias 1.18–21 (TM 2.1–4)",
        primaryChapter = 1,
        primaryVerse = 21,
        goldenTextLabel = "Texto Áureo (Revista CPAD)",
        goldenText = "“Tua é, SENHOR, a magnificência, e o poder, e a honra, e a vitória, e a majestade; porque teu é tudo quanto há nos céus e na terra; teu é, SENHOR, o reino, e tu te exaltaste sobre todos como chefe.” (1Cr 29.11)",
        synthesisLabel = "Verdade Prática (Revista CPAD)",
        synthesisText = "Deus permanece soberano sobre a história e derrota todos os poderes que se levantam contra o seu povo.",
        dateAndHistoricalContext = "Mesma noite de 24 de Sebate (519 a.C.). Nota técnica de numeração: no Texto Massorético (WLC/BHS), estes quatro versículos iniciam o capítulo 2 (Zc 2.1–4), enquanto a Septuaginta e as Bíblias em português os agrupam ao final do capítulo 1 (Zc 1.18–21). A comunidade de Judá temia o retorno da agressividade imperial de nações vizinhas (cf. Ed 4) e recordava o trauma da dispersão promovida por Assíria e Babilônia.",
        literaryStructureAndGenre = "Segunda visão noturna (par quiástico da sétima visão, Zc 5.5–11 — remoção da impiedade). Estrutura binária extremamente enxuta: A) Visão dos quatro chifres e pergunta explicativa (vv.18–19); B) Visão dos quatro artífices/ferreiros e resposta teológica que assegura o juízo sobre os opressores (vv.20–21). O número quatro simboliza totalidade cósmica dos pontos cardeais (universalidade da dispersão e da contraofensiva divina).",
        textualCriticismAndLxx = "No v.20, o termo חָרָשִׁים (charashim) significa literalmente “artesãos qualificados / ferreiros / carpinteiros”. A LXX verte como τέκτονας (“carpinteiros/artífices”), o que influenciou uma rica tradição exegética patrística; já a Vulgata usa fabros (“ferreiros”). No v.21, o verbo לְהַחֲרִיד (Hiphil inf. cstr. de חָרַד, “fazer tremer / aterrorizar”) é traduzido pela LXX como τοῦ ὀξῦναι αὐτοὺς εἰς χεῖρας αὐτῶν (“para afiá-los em suas mãos”), possivelmente por confusão gráfica entre ר (resh) e ד (dalet) com חָרַץ/חָדַד. O TM preserva melhor a simetria semântica entre dispersar e aterrorizar/derrubar.",
        grammaticalExegesis = "Note a oposição entre o Piel infinito construto לְזָרוֹת (“para espalhar”, v.19 e 21, raiz זָרָה, frequentemente usada para joeirar grãos ao vento) e o Piel infinito construto לְיַדּוֹת (“para arremessar abaixo / abater”, v.21, raiz יָדָה no Piel, uso raro que evoca derrubada violenta de poder militar). A expressão לְרֹאשׁוֹ (“para levantar a cabeça”, v.21) é metonímia hebraica para recuperar dignidade e autogoverno: os inimigos oprimiram Judá a ponto de “ninguém levantar a cabeça” (כְּפִי אִישׁ לֹא־נָשָׂא רֹאשׁוֹ). A resposta de Deus não é meramente defensiva; é judiciária e retributiva (lex talionis imperial).",
        keyTerms = listOf(
            HebrewKeyTerm(
                hebrew = "קְרָנוֹת",
                translit = "qeranot",
                strong = "H7161",
                morphology = "Subst. fem. pl. (de קֶרֶן)",
                analysis = "“Chifres”: metáfora do Antigo Oriente Próximo para poder militar, orgulho soberano e realeza agressiva (cf. Sl 75.4–5; Dn 7.7; 8.3–8)."
            ),
            HebrewKeyTerm(
                hebrew = "חָרָשִׁים",
                translit = "charashim",
                strong = "H2796",
                morphology = "Subst. masc. pl.",
                analysis = "“Artífices / ferreiros / construtores”: agentes enviados por YHWH para neutralizar os chifres. Indica competência técnica precisa — Deus desmonta cada império com o instrumento exato."
            ),
            HebrewKeyTerm(
                hebrew = "לְזָרוֹת",
                translit = "lezarot",
                strong = "H2219",
                morphology = "Prep. + Piel inf. cstr.",
                analysis = "“Espalhar / dispersar” como palha ao vento. Evoca a perda da integridade territorial e cúltica de Judá, Israel e Jerusalém durante o exílio."
            ),
            HebrewKeyTerm(
                hebrew = "לְיַדּוֹת",
                translit = "leyaddot",
                strong = "H3034",
                morphology = "Prep. + Piel inf. cstr. (uso raro)",
                analysis = "No Piel, significa “atirar fora / derribar” (cf. Lm 3.53). Contrasta com a ação no Hiphil (“louvar/confessar”). Expressa destituição radical da tirania."
            )
        ),
        canonicalAndMessianicTheology = "Enquanto a leitura histórico-política identifica os quatro chifres com a totalidade das potências hostis (Assíria, Babilônia, Medo-Pérsia, Grécia/Roma na leitura tipológico-apocalíptica de Daniel 2 e 7), o princípio canônico transcende a cronologia: o “chifre” exaltado contra o povo da aliança sempre provoca a resposta do Senhor dos Exércitos (Sl 2; Ap 17–19). Cristologicamente, a mesma tensão culmina na vitória de Cristo sobre os poderes hostis (Cl 2.15; 1Co 15.24–25): em contraste com os chifres bestiais, o Cordeiro possui “sete chifres” de poder perfeito e legítimo (Ap 5.6).",
        bibliographicAnchors = listOf(
            "Boda, M. J. — The Book of Zechariah (NICOT, 2016), p. 153–167.",
            "Klein, G. L. — Zechariah (NAC 21B, 2008), p. 105–112.",
            "Duguid, Iain M. — Haggai, Zechariah and Malachi (REC, P&R, 2010)."
        ),
        pastoralAndDidacticApplication = "A perícope protege os crentes tanto do pessimismo diante de poderes hostis quanto do triunfalismo violento: os “quatro artífices” não são o povo pegando em armas, mas agentes soberanamente enviados por Deus para demolir estruturas opressoras.",
        seminarQuestions = listOf(
            "Por que a numeração de Zc 1.18–21 difere entre o Texto Massorético (2.1–4) e as versões portuguesas?",
            "Quais argumentos favorecem uma interpretação simbólico-universal versus uma leitura histórico-linear para os “quatro chifres”?",
            "Como diferenciar a ação de Deus contra os impérios hostis da tentação humana de revanchismo político?"
        ),
        verseLinks = listOf(
            EbdVerseLink("Zc 1.18", 1, 18),
            EbdVerseLink("Zc 1.20", 1, 20),
            EbdVerseLink("Zc 1.21", 1, 21)
        )
    ),
    EbdExegeticalLesson(
        number = 4,
        dateLabel = "24 de janeiro de 2027",
        title = "Jerusalém e o Homem com o Cordel de Medir",
        readingRef = "Zacarias 2.1–13 (TM 2.5–17)",
        primaryChapter = 2,
        primaryVerse = 5,
        goldenTextLabel = "Texto Áureo (Revista CPAD)",
        goldenText = "“Assim, virão muitos povos e poderosas nações buscar, em Jerusalém, o Senhor dos Exércitos e suplicar a bênção do Senhor.” (Zc 8.22)",
        synthesisLabel = "Verdade Prática (Revista CPAD)",
        synthesisText = "Essa é uma das mensagens proféticas que apresenta o estado de Jerusalém ontem, hoje e o seu futuro glorioso.",
        dateAndHistoricalContext = "Terceira visão da noite de 24 de Sebate (519 a.C.). A cidade de Jerusalém ainda se encontrava em escombros e vulnerável, com poucos habitantes e sem muralhas (que só seriam concluídas décadas depois por Neemias em 445 a.C.). Além disso, grande parte dos judeus permanecia acomodada na Babilônia sob domínio persa.",
        literaryStructureAndGenre = "Par concêntrico da sexta visão (5.1–4, o rolo voador que mede e purifica). Compõe-se de duas unidades articuladas: I) Visão do homem com o cordel de medir e oráculo de expansão/proteção (vv.1–5; TM 5–9); II) Duplo chamado poético-profético com fórmula הוֹי (hoi, vv.6–13; TM 10–17): fuga da Babilônia (vv.6–9), regozijo pela habitação divina em Sião e inclusão universal de nações (vv.10–11), posse da herança e silêncio teofânico cósmico (vv.12–13).",
        textualCriticismAndLxx = "No v.8 (TM 2.12), ocorre uma das expressões mais debatidas da crítica textual do AT: אַחַר כָּבוֹד שְׁלָחַנִי (“após glória enviou-me”), lida pela LXX como ὀπίσω δόξης ἀπέσταλκέν με. Alguns críticos propõem emenda para אֶחָד/אַחֲרֵי, mas o TM é perfeitamente defensável: YHWH envia o mensageiro “na busca/em vindicação de Sua glória” ou “depois de restaurar Sua glória”. Ainda no v.8, a forma בָּבַת עֵינוֹ (“menina do seu olho”) é preservada pelo TM e corroborada por Dt 32.10 e Sl 17.8; a LXX traduz ὡς κόρης ὀφθαλμοῦ αὐτοῦ. A expressão כִּי יְדַעְתֶּם (“sabereis”, vv.9,11) ecoa a fórmula de reconhecimento profética de Ezequiel.",
        grammaticalExegesis = "No v.4 (TM 8), פְּרָזוֹת (perazot, “cidades abertas / sem muros”, plural de amplitude) contrapõe-se às fortificações defensivas tradicionais: o excesso demográfico (רֹב אָדָם וּבְהֵמָה) inviabilizará muros de pedra. O v.5 (TM 9) usa sintaxe nominal solene enfatizando o pronome pessoal independente אֲנִי (“Eu mesmo”) em posição frontal: “Eu lhe serei (אֶהְיֶה־לָּהּ) muro de fogo”. No v.10–11 (TM 14–15), רָנִּי וְשִׂמְחִי (“canta e alegra-te”, imperativos femininos dirigidos à personificada Filha de Sião) fundamenta-se na promessa iminente וְשָׁכַנְתִּי בְתוֹכֵךְ (“e habitarei no meio de ti”, teologia da Shekinah). No v.13 (TM 17), o imperativo הַס (has, interjeição onomatopeica de silêncio litúrgico, cf. Hc 2.20; Sf 1.7) ordena reverência absoluta diante de כָּל־בָּשָׂר (“toda carne”).",
        keyTerms = listOf(
            HebrewKeyTerm(
                hebrew = "חֶבֶל מִדָּה",
                translit = "chevel middah",
                strong = "H2256 + H4060",
                morphology = "Construto masc. sg. + subst. fem.",
                analysis = "Cordel de agrimensura. Ao contrário de Ezequiel 40–48 (que mede limites fixos), aqui o anjo interrompe a medição para revelar que a graça divina ultrapassa fronteiras humanas."
            ),
            HebrewKeyTerm(
                hebrew = "בָּבַת עֵינוֹ",
                translit = "bavat eino",
                strong = "H892 + H5869",
                morphology = "Hapax parcial (cf. Dt 32.10 אישׁון)",
                analysis = "“A pupila/menina do olho”: metáfora de sensibilidade extrema e guarda instintiva. Tocar em Sião provoca reação imediata da justiça divina."
            ),
            HebrewKeyTerm(
                hebrew = "וְשָׁכַנְתִּי",
                translit = "veshakhanti",
                strong = "H7931",
                morphology = "Weqatal Qal 1cs (raiz שׁכן)",
                analysis = "Raiz do substantivo pós-bíblico Shekinah e de מִשְׁכָּן (tabernáculo). No NT, ressoa literalmente no ἐσκήνωσεν (“tabernaculou”) de Jo 1.14 e Ap 21.3."
            ),
            HebrewKeyTerm(
                hebrew = "גּוֹיִם רַבִּים",
                translit = "goyim rabbim",
                strong = "H1471 + H7227",
                morphology = "Subst. masc. pl. + adj.",
                analysis = "“Muitas nações” que se agregarão (וְנִלְווּ, Niphal de לָוָה, “unir-se em aliança”) a YHWH — eco de Is 2.2–4 e prenúncio da Igreja multiétnica."
            )
        ),
        canonicalAndMessianicTheology = "Esta visão forma uma ponte direta entre Êxodo 13.21 (coluna de fogo protetora), Isaías 60 (glória residente sobre Sião), João 1.14 (o Verbo habitando entre nós) e Apocalipse 21.1–27 (a Nova Jerusalém sem necessidade de muros defensivos humanos, iluminada pela glória de Deus e do Cordeiro). Note também o paradoxo trinitário já esboçado nos vv.8–9 e 11: YHWH dos Exércitos envia alguém que fala como o próprio YHWH e que é reconhecido pelo envio (“conhecereis que YHWH dos Exércitos me enviou”) — um dos textos veterotestamentários mais fecundos para a distinção de pessoas na Deidade.",
        bibliographicAnchors = listOf(
            "Boda, M. J. — The Book of Zechariah (NICOT, 2016), p. 168–202.",
            "Merrill, Eugene H. — Haggai, Zechariah, Malachi (Biblical Studies Press, 2003).",
            "Webb, Barry G. — The Message of Zechariah (BST, IVP, 2003)."
        ),
        pastoralAndDidacticApplication = "A proteção e expansão do Reino não dependem de fortificações defensivas ou isolamento cultural. Deus chama o seu povo a sair das “babilônias” de acomodação e receber com reverência o avanço missionário entre todas as nações.",
        seminarQuestions = listOf(
            "Qual o contraste teológico entre medir a cidade em Zacarias 2 e medir o templo em Ezequiel 40?",
            "Como os versículos 8–11 revelam simultaneamente o envio de YHWH e a presença pessoal de YHWH entre seu povo?",
            "Que implicações missionárias decorrem da promessa de que “muitas nações se unirão ao Senhor naquele dia”?"
        ),
        verseLinks = listOf(
            EbdVerseLink("Zc 2.4", 2, 4),
            EbdVerseLink("Zc 2.5", 2, 5),
            EbdVerseLink("Zc 2.10", 2, 10),
            EbdVerseLink("Zc 2.11", 2, 11)
        )
    ),
    EbdExegeticalLesson(
        number = 5,
        dateLabel = "31 de janeiro de 2027",
        title = "O Simbolismo da Purificação do Sumo Sacerdote Josué",
        readingRef = "Zacarias 3.1–10",
        primaryChapter = 3,
        primaryVerse = 4,
        goldenTextLabel = "Texto Áureo (Revista CPAD)",
        goldenText = "“Ouve, pois, Josué, sumo sacerdote, tu e os teus companheiros que se assentam diante de ti, porque são homens portentosos; eis que eu farei vir o meu servo, o Renovo.” (Zc 3.8)",
        synthesisLabel = "Verdade Prática (Revista CPAD)",
        synthesisText = "Em Cristo, Deus perdoa, purifica e restaura todos os que se aproximam dEle pela fé.",
        dateAndHistoricalContext = "Mesma noite de 24 de Sebate (519 a.C.). Josué, filho de Jeozadaque (cf. Ag 1.1; Ed 3.2), exercia o sumo sacerdócio na comunidade restaurada após o exílio. Como o antigo templo fora destruído e o culto suspenso por décadas, pairavam dúvidas teológicas graves: seria ainda válido um sacerdócio oriundo de uma nação manchada pelo pecado exílico?",
        literaryStructureAndGenre = "Junto com o capítulo 4, Zacarias 3 ocupa o coração teológico do quiasmo das oito visões (ponto de inflexão central!). Gênero: cena de conselho divino / tribunal celestial (sôd, cf. Jó 1–2; 1Rs 22.19–22). Estrutura: A) Acusação e repreensão de Satanás (vv.1–2); B) Remoção das vestes imundas, purificação e investidura com mitra pura (vv.3–5); C) Solene encargo sacerdotal condicional (vv.6–7); D) Oráculo messiânico do Renovo, da pedra com sete olhos e da remoção instantânea da iniquidade em paz escatológica (vv.8–10).",
        textualCriticismAndLxx = "No v.1, הַשָּׂטָן (hasatan) aparece com artigo definido, designando o ofício forense de “o Acusador/Adversário” no tribunal divino; a LXX usa ὁ διάβολος (“o caluniador/acusador”). No v.3, צֹאִים (tso’im, literalmente “imundas de excremento/dejetos”, termo fortíssimo na Torá, cf. Dt 23.14; Is 4.4) é suavizado pela LXX para ῥυπαρά (“sujas”). No v.5, o TM lê וָאֹמַר (“e eu disse”, 1cs — Zacarias intervém na visão), enquanto a Peshitta e parte da tradição textual preferem leitura na 3ms (“e ele disse”). No v.9, פִּתֻּחָהּ (“sua gravação/entalhe”) é relacionado à inscrição no diadema sacerdotal (Êx 28.36) ou às pedras peitorais.",
        grammaticalExegesis = "Observe a inversão judicial do v.2: duas vezes o verbo יִגְעַר (Qal impf. jussivo de גָּעַר, “repreenda”) é lançado contra o Acusador antes mesmo que Josué profira defesa. A justificação é inteiramente monergística: “um tição tirado do fogo” (אוּד מֻצָּל מֵאֵשׁ — Hophal part. de נָצַל, cf. Am 4.11). No v.4, o Hiphil perfeito הֶעֱבַרְתִּי (“fiz passar de ti”) expressa transferência definitiva da culpa (עָוֹן). No v.8, אַנְשֵׁי מוֹפֵת (“homens de presságio/sinal”, não apenas “maravilhosos”) indica que Josué e seus colegas são tipos vivos do futuro הַצֶּמַח (“o Renovo”). No v.9, וּמַשְׁתִּי אֶת־עֲוֹן הָאָרֶץ הַהִיא בְּיוֹם אֶחָד (“e tirarei a iniquidade desta terra em um só dia”) contrasta radicalmente com a repetição anual do Yom Kippur (Lv 16).",
        keyTerms = listOf(
            HebrewKeyTerm(
                hebrew = "הַשָּׂטָן",
                translit = "hasatan",
                strong = "H7854",
                morphology = "Art. def. + subst. masc. sg.",
                analysis = "“O Acusador”: promotor judicial do conselho celeste. O verbo cognato לְשִׂטְנוֹ (v.1, “para acusá-lo”) cria aliteração jurídico-dramática com o substantivo."
            ),
            HebrewKeyTerm(
                hebrew = "בְּגָדִים צֹאִים",
                translit = "begadim tso’im",
                strong = "H899 + H6674",
                morphology = "Subst. masc. pl. + adj. masc. pl.",
                analysis = "Vestes maculadas de impureza ritual e moral extrema. Representam a culpa coletiva de Judá que tornaria impossível a mediação sacerdotal sem purificação graciosa."
            ),
            HebrewKeyTerm(
                hebrew = "צֶמַח",
                translit = "Tsemach",
                strong = "H6780",
                morphology = "Subst. masc. sg. (título messiânico)",
                analysis = "“Renovo / Broto”: título davídico-messiânico herdado de Jr 23.5; 33.15 e Is 4.2, desenvolvido em Zc 6.12. Une linhagem real davídica e função expiatória."
            ),
            HebrewKeyTerm(
                hebrew = "בְּיוֹם אֶחָד",
                translit = "beyom echad",
                strong = "H3117 + H259",
                morphology = "Prep. + subst. + num. cardinal",
                analysis = "“Em um único dia”: ponto culminante da soteriologia de Zacarias. Cumpre-se de modo definitivo e irrepetível na cruz do Calvário (cf. Hb 7.27; 9.12,28; 10.10)."
            )
        ),
        canonicalAndMessianicTheology = "Zacarias 3 apresenta um dos retratos mais claros da justificação pela graça no Antigo Testamento (dupla imputação tipológica: remoção das vestes sujas + revestimento com vestes festivas מַחֲלָצוֹת, cf. Is 61.10; 2Co 5.21; Ap 7.14). A “pedra com sete olhos” (v.9) aponta simultaneamente para a pedra fundamental do templo, a onisciência divina (4.10) e a pedra angular cristológica (Sl 118.22; 1Pe 2.4–6; Ap 5.6). O v.10 (“cada um convidará o seu próximo debaixo da videira e da figueira”) evoca o shalom davídico-salomônico (1Rs 4.25; Mq 4.4) consumado no Reino de Cristo.",
        bibliographicAnchors = listOf(
            "Boda, M. J. — The Book of Zechariah (NICOT, 2016), p. 221–263.",
            "Meyers, C. L. & Meyers, E. M. — Haggai, Zechariah 1–8 (AB 25B, 1987), p. 178–226.",
            "Rose, Wolter H. — Zemah and Zerubbabel: Messianic Expectations in the Early Postexilic Period (JSOTSup 304, 2000)."
        ),
        pastoralAndDidacticApplication = "Diante da consciência de culpa ou da acusação espiritual (Ap 12.10), a segurança do crente não repousa na própria dignidade ritual, mas na absolvição soberana de Cristo — que troca nossas “vestes imundas” pela Sua justiça em um único e definitivo sacrifício.",
        seminarQuestions = listOf(
            "Por que a vestimenta de Josué é o foco visual central do tribunal celeste e como isso ilumina a doutrina da justificação?",
            "Qual a relação exegética entre o título עַבְדִּי צֶמַח (“meu servo, o Renovo”) e os oráculos de Isaías 4.2 e Jeremias 23.5?",
            "Como a frase בְּיוֹם אֶחָד (v.9) prepara a teologia de Hebreus 9–10 sobre o sacrifício único de Cristo?"
        ),
        verseLinks = listOf(
            EbdVerseLink("Zc 3.1", 3, 1),
            EbdVerseLink("Zc 3.4", 3, 4),
            EbdVerseLink("Zc 3.8", 3, 8),
            EbdVerseLink("Zc 3.9", 3, 9)
        )
    )
)
