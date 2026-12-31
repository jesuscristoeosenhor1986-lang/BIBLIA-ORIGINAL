package com.example.data.corpus

enum class TheologicalSchoolCategory(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    THEOLOGICAL(
        label = "Tradições Teológicas",
        shortLabel = "Teológica",
        description = "Correntes confessionais e sistemas doutrinários históricos"
    ),
    HERMENEUTICAL(
        label = "Escolas de Hermenêutica",
        shortLabel = "Hermenêutica",
        description = "Métodos e teorias de interpretação do texto bíblico"
    ),
    CRITICAL(
        label = "Análise Crítica",
        shortLabel = "Crítica",
        description = "Métodos histórico-críticos, literários e sócio-retóricos"
    ),
    ESCHATOLOGICAL(
        label = "Escolas Escatológicas",
        shortLabel = "Escatológica",
        description = "Sistemas de leitura das profecias, Reino e consumação"
    ),
    JEWISH_SECOND_TEMPLE(
        label = "Judaica & 2º Templo",
        shortLabel = "Judaica",
        description = "Tradições rabínicas, Qumran, helenismo judaico e NPP"
    )
}

data class TheologicalSchoolProfile(
    val id: String,
    val name: String,
    val category: TheologicalSchoolCategory,
    val originPeriod: String,
    val corePrinciple: String,
    val criticalAnalysisFocus: String,
    val exegesisMethod: String,
    val hermeneuticalKey: String,
    val theologicalEmphasis: String,
    val keyRepresentatives: String,
    val tensionsAndLimits: String
) {
    fun buildAiAnalysisPrompt(reference: String): String {
        val target = reference.trim().ifBlank { "uma passagem bíblica central (ex.: Romanos 8:1-4 ou Zacarias 12:10)" }
        return buildString {
            appendLine("Faça uma análise acadêmica rigorosa e imparcial de $target sob a perspectiva da escola/método: $name (${category.label}).")
            appendLine()
            appendLine("Organize obrigatoriamente nos 4 eixos abaixo:")
            appendLine("## 1. Análise Crítica")
            appendLine("- Aplique o enfoque crítico próprio desta escola (textual, fontes, forma, redação, literário, retórico ou histórico-social, conforme pertinente).")
            appendLine("## 2. Exegese no Original")
            appendLine("- Ancore nos termos originais (hebraico/aramaico ou grego koinê), sintaxe, estrutura e base textual.")
            appendLine("## 3. Hermenêutica")
            appendLine("- Explique os pressupostos e regras interpretativas que esta escola utiliza para ler o texto e atualizar seu sentido.")
            appendLine("## 4. Síntese Teológica e Tensões")
            appendLine("- Apresente a conclusão teológica desta escola e compare honestamente com as principais objeções ou alternativas levantadas por outras tradições.")
        }.trim()
    }
}

object TheologicalSchoolsCatalog {
    val allSchools: List<TheologicalSchoolProfile> = listOf(
        // ============================================================
        // 1. TRADIÇÕES TEOLÓGICAS & CONFESSIONAIS
        // ============================================================
        TheologicalSchoolProfile(
            id = "reformada_pactual",
            name = "Reformada / Teologia Pactual",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVI–XXI · Genebra, Países Baixos, Escócia",
            corePrinciple = "Soberania absoluta de Deus e unidade orgânica da história da redenção sob as alianças (Obras, Graça e Redenção).",
            criticalAnalysisFocus = "Valoriza crítica textual conservadora (reconstrução fiel do autógrafo), análise literária canônica e coerência histórico-redentiva frente à alta crítica cética.",
            exegesisMethod = "Método histórico-gramatical combinado com teologia bíblica tipológica (promessa e cumprimento em Cristo).",
            hermeneuticalKey = "Analogia da Escritura (Scriptura sui interpres): textos claros iluminam textos obscuros; continuidade substancial entre AT e NT.",
            theologicalEmphasis = "Doutrinas da graça, eleição incondicional, justificação forense somente pela fé, santificação progressiva e glória de Deus (Soli Deo Gloria).",
            keyRepresentatives = "João Calvino, Herman Bavinck, Geerhardus Vos, Abraham Kuyper, R. C. Sproul",
            tensionsAndLimits = "Críticos apontam risco de sobrepor grades sistemáticas (alianças) às nuances particulares de autores individuais e debates internos sobre Israel e Igreja."
        ),
        TheologicalSchoolProfile(
            id = "arminiana_wesleyana",
            name = "Arminiana / Wesleyana",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVII–XXI · Holanda, Inglaterra, Movimento Metodista",
            corePrinciple = "Graça preveniente universal de Deus que restaura a liberdade humana para responder ou resistir ao chamado salvífico.",
            criticalAnalysisFocus = "Combina rigor filológico e histórico-crítico moderado com leitura pastoral voltada à responsabilidade moral e à história da recepção.",
            exegesisMethod = "Histórico-gramatical atento aos imperativos, condicionais, advertências de apostasia e apelos universais à fé.",
            hermeneuticalKey = "O caráter amoroso e justo de Deus revelado em Cristo como lente para harmonizar passagens de soberania e livre-arbítrio.",
            theologicalEmphasis = "Expiação ilimitada, graça preveniente, fé cooperante não meritória, segurança condicional e perfeição cristã (amor perfeito).",
            keyRepresentatives = "Jacó Armínio, John Wesley, Roger Olson, I. Howard Marshall, Ben Witherington III",
            tensionsAndLimits = "Reformados questionam como conciliar presciência e soberania com autonomia libertária; outros apontam tensão na leitura de textos como Rm 9."
        ),
        TheologicalSchoolProfile(
            id = "luterana",
            name = "Luterana / Confessional",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVI–XXI · Wittenberg, Alemanha, Escandinávia",
            corePrinciple = "Distinção estrutural entre Lei e Evangelho como chave para compreender toda a Escritura e centrar tudo na cruz.",
            criticalAnalysisFocus = "Tradicionalmente robusta em filologia clássica e crítica textual; ramos modernos também dialogam intensamente com a crítica histórica.",
            exegesisMethod = "Sentido literal-gramatical focado na tensão entre o juízo da Lei e a promessa incondicional do Evangelho.",
            hermeneuticalKey = "Cristocentricidade (Was Christum treibet): a teologia da cruz (theologia crucis) em oposição à teologia da glória.",
            theologicalEmphasis = "Justificação forense sola fide, eficácia dos meios de graça (Palavra e sacramentos), paradoxo simul iustus et peccator.",
            keyRepresentatives = "Martinho Lutero, Filipe Melâncton, C. F. W. Walther, Gerhard Forde, Robert Kolb",
            tensionsAndLimits = "Críticos observam possível polarização excessiva entre Lei e Evangelho ao ler o AT ou a carta de Tiago."
        ),
        TheologicalSchoolProfile(
            id = "catolica_romana",
            name = "Católica Romana",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. I–XXI · Tradição Apostólica, Concílios, Dei Verbum",
            corePrinciple = "Sagrada Escritura, Sagrada Tradição e Magistério vivo atuam juntos na transmissão fiel da revelação divina.",
            criticalAnalysisFocus = "Incentiva formalmente o uso responsável do método histórico-crítico (Divino Afflante Spiritu; Pontifícia Comissão Bíblica) integrado à leitura eclesial.",
            exegesisMethod = "Articulação do sentido literal (histórico-gramatical e crítico) com o sentido espiritual (alegórico, moral e anagógico).",
            hermeneuticalKey = "Ler o texto no espírito em que foi escrito: unidade da Escritura, Tradição viva da Igreja e analogia da fé (Dei Verbum 12).",
            theologicalEmphasis = "Encarnação e sacramentalidade, cooperação graça-liberdade, comunhão dos santos, eclesiologia petrina e doutrina social.",
            keyRepresentatives = "Agostinho, Tomás de Aquino, Joseph Ratzinger (Bento XVI), Raymond E. Brown, N. T. Wright (em diálogo)",
            tensionsAndLimits = "Protestantes questionam a autoridade normativa atribuída à Tradição e ao Magistério para definir interpretações vinculantes."
        ),
        TheologicalSchoolProfile(
            id = "ortodoxa_oriental",
            name = "Ortodoxa Oriental",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. I–XXI · Padres Gregos, Constantinopla, Alexandria",
            corePrinciple = "Teologia apofática, comunhão trinitária e theosis (deificação por participação nas energias divinas incriadas).",
            criticalAnalysisFocus = "Prioriza a tradição textual bizantina/LXX como texto vivo da Igreja, usando a crítica histórica apenas como ferramenta auxiliar subordinada à mente dos Padres.",
            exegesisMethod = "Leitura tipológica, litúrgica e patrística no interior da experiência do Espírito Santo na Igreja.",
            hermeneuticalKey = "Phronema (mente patrística e eclesial): a Escritura é compreendida plenamente dentro da liturgia e da comunhão dos santos.",
            theologicalEmphasis = "Encarnação cósmica, vitória sobre a morte (Christus Victor), distinção essência-energias e sinergia livre com a graça.",
            keyRepresentatives = "Atanásio, Basílio, Gregório de Nazianzo, João Crisóstomo, Vladimir Lossky, John Zizioulas",
            tensionsAndLimits = "Acadêmicos ocidentais apontam menor ênfase em disputas forenses/textuais isoladas e risco de subordinar o sentido histórico ao uso patrístico."
        ),
        TheologicalSchoolProfile(
            id = "pentecostal_carismatica",
            name = "Pentecostal / Carismática",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XX–XXI · Azusa St., Avivalismos Globais, CPAD",
            corePrinciple = "Continuidade contemporânea da obra, dons e manifestações do Espírito Santo na vida e missão da Igreja.",
            criticalAnalysisFocus = "Adoção crescente de exegese evangélica acadêmica (especialmente de Lucas-Atos e epístolas paulinas) contra vieses cessacionistas ou racionalistas.",
            exegesisMethod = "Histórico-gramatical sensível à teologia narrativa de Lucas-Atos, pneumatologia e gênero testemunhal.",
            hermeneuticalKey = "Hermenêutica do Espírito (Palavra e Espírito): o mesmo Espírito que inspirou o texto ilumina sua aplicação hoje, sem criar novas revelações contrárias à Bíblia.",
            theologicalEmphasis = "Batismo no Espírito Santo, dons carismáticos, cura divina, santidade e urgência missionária/escatológica.",
            keyRepresentatives = "Gordon Fee, Craig Keener, Amos Yong, Roger Stronstad, Esequias Soares",
            tensionsAndLimits = "Cessacionistas criticam a passagem de narrativas descritivas (Atos) para normas prescritivas; acadêmicos alertam contra subjetivismo experiencial."
        ),
        TheologicalSchoolProfile(
            id = "batista_anabatista",
            name = "Batista / Anabatista (Igreja Livre)",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVI–XXI · Zurique, Inglaterra, América",
            corePrinciple = "Autoridade suprema das Escrituras, discipulado voluntário, igreja regenerada e liberdade de consciência.",
            criticalAnalysisFocus = "Acentua crítica textual e leitura direta das fontes originais, resistindo a imposições estatais ou conciliares sobre o texto.",
            exegesisMethod = "Histórico-gramatical focado no Novo Testamento como norma definitiva da eclesiologia e ética comunitária.",
            hermeneuticalKey = "Primazia do Sermão do Monte e do NT na interpretação do AT (sobretudo em tradições anabatistas de paz e não-violência).",
            theologicalEmphasis = "Batismo de crentes, sacerdócio universal, autonomia da igreja local, separação Igreja-Estado e ética radical do Reino.",
            keyRepresentatives = "Menno Simons, John Howard Yoder, David Dockery, Thomas Schreiner, Miroslav Volf",
            tensionsAndLimits = "Pode gerar fragmentação interpretativa devido à ausência de confissão universal vinculante; debates sobre pacifismo e alianças."
        ),
        TheologicalSchoolProfile(
            id = "dispensacionalista",
            name = "Dispensacionalista (Clássico e Progressivo)",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XIX–XXI · John N. Darby, Dallas Theological Seminary",
            corePrinciple = "Distinção consistente entre Israel nacional e Igreja, bem como administrações (dispensações) distintas na história bíblica.",
            criticalAnalysisFocus = "Forte compromisso com inerrância, crítica textual evangélica e leitura literal das profecias veterotestamentárias.",
            exegesisMethod = "Hermenêutica histórico-gramatical estrita ('literal consistente'), evitando espiritualizar promessas territoriais e nacionais.",
            hermeneuticalKey = "Prioridade do sentido original do AT (revelação progressiva): o NT não anula nem redefine as promessas feitas a Israel.",
            theologicalEmphasis = "Alianças Abraâmica, Davídica e Nova cumpridas literalmente, papel futuro de Israel e centralidade da glória divina na história.",
            keyRepresentatives = "Lewis Sperry Chafer, Charles Ryrie, John Walvoord, Darrell Bock, Craig Blaising",
            tensionsAndLimits = "Teólogos pactuais criticam fragmentação da história redentiva e leitura excessivamente literalista de linguagem apocalíptica simbólica."
        ),
        TheologicalSchoolProfile(
            id = "anglicana_via_media",
            name = "Anglicana / Via Media",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVI–XXI · Inglaterra, Comunhão Anglicana Global",
            corePrinciple = "Equilíbrio entre Escritura (suprema), Tradição (orientadora) e Razão (ferramenta crítica) — o 'tripé' de Richard Hooker.",
            criticalAnalysisFocus = "Tradição acadêmica de altíssimo nível em crítica textual, história do cristianismo antigo e filologia clássica.",
            exegesisMethod = "Integração equilibrada de crítica histórica, leitura literária, patrística e contexto litúrgico.",
            hermeneuticalKey = "Diálogo harmônico entre texto bíblico, reflexão racional rigorosa e continuidade litúrgico-patrística.",
            theologicalEmphasis = "Encarnação, sacramentalidade moderada, catolicidade reformada e abertura ao diálogo ecumênico e cultural.",
            keyRepresentatives = "Richard Hooker, J. I. Packer, John Stott, N. T. Wright, Richard Bauckham",
            tensionsAndLimits = "Críticos apontam que a amplitude da Via Media pode dificultar fronteiras doutrinárias precisas em temas contemporâneos."
        ),
        TheologicalSchoolProfile(
            id = "neo_ortodoxa_barthiana",
            name = "Neo-Ortodoxa / Teologia Dialética",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XX · Karl Barth, Suíça e Alemanha",
            corePrinciple = "A Bíblia é testemunho humano falível que se torna Palavra de Deus no evento soberano da revelação em Jesus Cristo.",
            criticalAnalysisFocus = "Aceita livremente métodos histórico-críticos para analisar a humanidade do texto, mas critica o historicismo que tenta aprisionar a voz divina.",
            exegesisMethod = "Exegese teológica pós-crítica: atravessa a crítica histórica para escutar o 'assunto' (Sache) teológico vivo da passagem.",
            hermeneuticalKey = "Cristocentrismo radical: Deus só é conhecido porque Deus se revela soberanamente em Cristo, nunca por teologia natural autônoma.",
            theologicalEmphasis = "Alteridade qualitativa de Deus, eleição universal centrada em Cristo, reconciliação e crítica à idolatria cultural/religiosa.",
            keyRepresentatives = "Karl Barth, Emil Brunner, Dietrich Bonhoeffer, Thomas F. Torrance",
            tensionsAndLimits = "Conservadores criticam a recusa à inerrância proposicional; liberais apontam que o modelo parece imune à verificação racional externa."
        ),
        TheologicalSchoolProfile(
            id = "teologia_libertacao",
            name = "Teologia da Libertação / Latino-Americana",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XX–XXI · América Latina (Medellín, Puebla)",
            corePrinciple = "A leitura bíblica parte do encontro com Deus na história e da opção preferencial pelos pobres e oprimidos.",
            criticalAnalysisFocus = "Emprega análise histórico-crítica aliada à análise sócio-econômica e ideológica (suspeita contra leituras que justificam opressão).",
            exegesisMethod = "Círculo hermenêutico (práxis → crítica social → texto bíblico → práxis transformadora), enfatizando Êxodo e profetas.",
            hermeneuticalKey = "Releitura a partir do reverso da história: quem sofre opressão percebe dimensões libertadoras que leituras privilegiadas ignoram.",
            theologicalEmphasis = "Reino de Deus como libertação integral (espiritual e histórica), justiça social, solidariedade comunitária e conversão estrutural.",
            keyRepresentatives = "Gustavo Gutiérrez, Leonardo Boff, Carlos Mesters, Jon Sobrino, José Comblin",
            tensionsAndLimits = "Críticos apontam risco de reduzir a salvação espiritual a categorias políticas ou sobrepor modelos sociológicos ao sentido original do texto."
        ),
        TheologicalSchoolProfile(
            id = "liberal_classica",
            name = "Teologia Liberal Clássica / Racionalista",
            category = TheologicalSchoolCategory.THEOLOGICAL,
            originPeriod = "Séc. XVIII–XXI · Iluminismo, Alemanha, Academia Moderna",
            corePrinciple = "Reinterpretação da fé cristã em diálogo direto com a razão científica, a autonomia crítica e a experiência ética moderna.",
            criticalAnalysisFocus = "Pioneira da alta crítica (fontes, história das religiões, crítica histórica estrita), distinguindo fatos verificáveis de linguagem mítica.",
            exegesisMethod = "Exegese histórico-crítica e comparada no contexto das religiões do Antigo Oriente Próximo e do mundo helenístico.",
            hermeneuticalKey = "Desenvolvimento moral e religioso: o núcleo eterno ético-espiritual é separado das cosmovisões culturais antigas.",
            theologicalEmphasis = "Imanência divina, ética do amor universal, Jesus como mestre/exemplo espiritual e progresso moral da humanidade.",
            keyRepresentatives = "Friedrich Schleiermacher, Adolf von Harnack, Albrecht Ritschl, Ernst Troeltsch",
            tensionsAndLimits = "Neo-ortodoxos e evangélicos criticam o esvaziamento da transcendência, encarnação, ressurreição histórica e autoridade normativa da Bíblia."
        ),

        // ============================================================
        // 2. ESCOLAS DE HERMENÊUTICA
        // ============================================================
        TheologicalSchoolProfile(
            id = "herm_historico_gramatical",
            name = "Hermenêutica Histórico-Gramatical",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. XVI–XXI · Reforma e Exegese Evangélica/Acadêmica",
            corePrinciple = "O sentido primário do texto é aquele intencionado pelo autor humano em seu idioma original, gênero e situação histórica.",
            criticalAnalysisFocus = "Baseia-se em crítica textual sólida e análise linguística sincrônica/diacrônica; cautelosa com hipóteses especulativas de fontes sem evidência material.",
            exegesisMethod = "Lexicografia (HALOT/BDAG), morfologia, sintaxe, gênero literário, contexto imediato e contexto histórico-cultural.",
            hermeneuticalKey = "Um sentido único (sensus unus) com múltiplas aplicações legítimas; recusa a alegoria arbitrária.",
            theologicalEmphasis = "Objetividade do texto inspirado e proteção contra leituras subjetivas ou eisegéticas.",
            keyRepresentatives = "Walter Kaiser, Grant Osborne, Gordon Fee, Moisés Silva, D. A. Carson",
            tensionsAndLimits = "Críticos pós-modernos e canônicos alertam que o sentido textual pode ultrapassar a consciência psicológica estrita do autor original."
        ),
        TheologicalSchoolProfile(
            id = "herm_alexandrina",
            name = "Escola de Alexandria (Alegórica / Espiritual)",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. II–V · Alexandria, Egito",
            corePrinciple = "Por trás do sentido literal (corpo), o texto sagrado oculta sentidos morais (alma) e espirituais/alegóricos (espírito).",
            criticalAnalysisFocus = "Atenta à LXX e à comparação textual (ex.: Hexapla de Orígenes), mas voltada à unidade metafísica e espiritual do texto.",
            exegesisMethod = "Três ou quatro níveis de leitura (base da Quadriga medieval: literal, alegórico, tropológico/moral e anagógico).",
            hermeneuticalKey = "As aparentes dificuldades ou escândalos do literal são pistas da Providência para elevar o leitor ao sentido espiritual em Cristo.",
            theologicalEmphasis = "Logos eterno permeando toda a Escritura e pedagogia divina para a purificação da alma.",
            keyRepresentatives = "Filo (antecessor), Clemente de Alexandria, Orígenes, Agostinho (parcialmente)",
            tensionsAndLimits = "Sem controle contextual rigoroso, a alegoria pode impor ao texto ideias externas (eisegese platônica ou doutrinária)."
        ),
        TheologicalSchoolProfile(
            id = "herm_antioquena",
            name = "Escola de Antioquia (Literal / Theoria)",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. III–V · Antioquia da Síria",
            corePrinciple = "Fidelidade rigorosa ao sentido histórico-gramatical, admitindo profundidade tipológica (theoria) somente sobre base literal real.",
            criticalAnalysisFocus = "Rejeitava alegorias fantasiosas e comparava cuidadosamente traduções gregas e siríacas com o contexto narrativo.",
            exegesisMethod = "Análise gramatical, retórica clássica e coerência histórica dos eventos narrados.",
            hermeneuticalKey = "A theoria (visão espiritual/profética) jamais apaga a história; o evento real do AT prefigura legitimamente Cristo.",
            theologicalEmphasis = "Realidade concreta da história da salvação e da humanidade plena de Jesus Cristo.",
            keyRepresentatives = "Diodoro de Tarso, Teodoro de Mopsuéstia, João Crisóstomo, Teodoreto",
            tensionsAndLimits = "Alguns expoentes restringiram demais referências messiânicas no AT ou foram associados a controvérsias cristológicas posteriores."
        ),
        TheologicalSchoolProfile(
            id = "herm_canonica",
            name = "Hermenêutica Canônica",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. XX–XXI · Brevard Childs, Yale",
            corePrinciple = "O objeto definitivo da interpretação teológica é a forma final canônica do texto tal como recebida pela comunidade de fé.",
            criticalAnalysisFocus = "Não rejeita a crítica histórica (fontes/redação), mas considera a forma final canônica mais normativa que estágios hipotéticos anteriores.",
            exegesisMethod = "Leitura intra-textual e intertextual considerando a posição de cada livro dentro da arquitetura completa do cânon.",
            hermeneuticalKey = "A comunidade crente preservou e moldou os textos para falar a gerações futuras; portanto, a forma final gera significado teológico.",
            theologicalEmphasis = "Ponte frutífera entre academia crítica e teologia bíblica da Igreja.",
            keyRepresentatives = "Brevard S. Childs, James A. Sanders, Christopher Seitz, Rolf Rendtorff",
            tensionsAndLimits = "Críticos históricos dizem que minimiza tensões reais entre fontes; conservadores questionam como trata a autoria tradicional."
        ),
        TheologicalSchoolProfile(
            id = "herm_tis",
            name = "Interpretação Teológica das Escrituras (TIS)",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. XXI · Movimento Ecumênico e Acadêmico",
            corePrinciple = "A Bíblia deve ser lida teologicamente como Palavra do Deus Triúno em diálogo com a Regra de Fé e a tradição interpretativa.",
            criticalAnalysisFocus = "Valoriza ferramentas críticas e filológicas como preparatórias, mas rejeita o positivismo histórico que proíbe falar de Deus na exegese.",
            exegesisMethod = "Combina exegese detalhada, leitura canônica, recepção patrística/histórica e discernimento eclesial.",
            hermeneuticalKey = "A hermenêutica é tanto espiritual e ética quanto técnica: requer virtude, oração e escuta comunitária sob a Regra de Fé.",
            theologicalEmphasis = "Recuperação do propósito formativo, doxológico e trinitário da leitura bíblica.",
            keyRepresentatives = "Kevin Vanhoozer, Stephen Fowl, Daniel Treier, Richard Hays, R. R. Reno",
            tensionsAndLimits = "Críticos temem que a 'Regra de Fé' limite perguntas incômodas ou permita que o dogma sobreponha o sentido gramatical exato."
        ),
        TheologicalSchoolProfile(
            id = "herm_atos_fala",
            name = "Hermenêutica dos Atos de Fala & Realismo Crítico",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. XX–XXI · Filosofia da Linguagem e Teologia",
            corePrinciple = "Palavras não apenas descrevem fatos: elas realizam ações comunicativas (prometer, ordenar, perdoar, convocar).",
            criticalAnalysisFocus = "Aplica filosofia da linguagem (Austin/Searle) e epistemologia do realismo crítico (Lonergan/Wright) para superar objetivismo ingênuo e relativismo.",
            exegesisMethod = "Distingue força locucionária (conteúdo), ilocucionária (ação pretendida pelo autor) e perlocucionária (efeito no ouvinte).",
            hermeneuticalKey = "O significado reside na ação comunicativa estabilizada no texto; o leitor deve corresponder fielmente ao chamado da ação divina.",
            theologicalEmphasis = "Responsabilidade ética do intérprete, suficiência comunicativa da Escritura e diálogo racional com a pluralidade.",
            keyRepresentatives = "Anthony Thiselton, Kevin Vanhoozer, Nicholas Wolterstorff, N. T. Wright",
            tensionsAndLimits = "Requer familiaridade conceitual filosófica e pode parecer técnica demais para leitura devocional cotidiana."
        ),
        TheologicalSchoolProfile(
            id = "herm_existencial",
            name = "Hermenêutica Existencial / Desmitologização",
            category = TheologicalSchoolCategory.HERMENEUTICAL,
            originPeriod = "Séc. XX · Marburg, Alemanha",
            corePrinciple = "O leitor moderno não consegue crer literalmente no mito antigo, mas pode decifrar sua chamada existencial para vida autêntica.",
            criticalAnalysisFocus = "Totalmente integrada à crítica das formas e da história das religiões, distinguindo o kerygma da cosmovisão pré-científica.",
            exegesisMethod = "Análise da forma literária seguida de tradução existencial (baseada em Heidegger) sobre angústia, decisão, culpa e graça.",
            hermeneuticalKey = "Pré-compreensão (Vorverständnis) e fusão de horizontes: o texto interpela a existência concreta do ser humano diante de Deus.",
            theologicalEmphasis = "Decisão de fé no encontro com o kerygma proclamado hoje, livre de segurança objetivista.",
            keyRepresentatives = "Rudolf Bultmann, Ernst Fuchs, Gerhard Ebeling, Hans-Georg Gadamer (base filosófica)",
            tensionsAndLimits = "Críticos apontam que pode dissolver eventos históricos centrais (encarnação, milagres, ressurreição corporal) em símbolos subjetivos."
        ),

        // ============================================================
        // 3. ESCOLAS DE ANÁLISE CRÍTICA
        // ============================================================
        TheologicalSchoolProfile(
            id = "critica_textual",
            name = "Crítica Textual (Baixa Crítica)",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XVIII–XXI · Filologia e Manuscritologia",
            corePrinciple = "Reconstruir a forma textual mais antiga e confiável possível a partir de manuscritos, papiros, códices e versões antigas.",
            criticalAnalysisFocus = "Compara testemunhas externas (BHS/BHQ, DSS, LXX, Peshitta; NA28/UBS5, Papiros, Uniciais, Bizantino) e evidência interna (critérios de transcrição).",
            exegesisMethod = "Mapeia variantes de leitura, avalia erros de escriba (haplografia, ditografia, homeoteleuto) ou alterações teológicas conscientes.",
            hermeneuticalKey = "Lectio difficilior potior e lectio brevior aplicadas com cautela e coerência estilística (CBGM no NT).",
            theologicalEmphasis = "Disciplina indispensável para todas as escolas: garante que a exegese trabalhe sobre o texto real e declare incertezas com honestidade.",
            keyRepresentatives = "Bruce Metzger, Emanuel Tov, Bart Ehrman, Kurt & Barbara Aland, Tommy Wasserman",
            tensionsAndLimits = "Debates contínuos entre ecletismo racional, prioridade do texto mais antigo e valor da tradição majoritária/bizantina ou variantes como 'história viva'."
        ),
        TheologicalSchoolProfile(
            id = "critica_fontes",
            name = "Crítica das Fontes (Documentária / Sinótica)",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XVIII–XXI · Estudos do Pentateuco e Evangelhos",
            corePrinciple = "Investigar fontes escritas anteriores utilizadas e combinadas pelos autores ou editores na composição do livro bíblico.",
            criticalAnalysisFocus = "Detecta duplas narrativas, variações de estilo/vocabulário, nomes divinos (Pentateuco: J/E/D/P) e dependência literária (Problema Sinótico: Marcos, Q, M, L).",
            exegesisMethod = "Comparação paralela (sinopse), análise vocabular e estratificação textual de camadas redacionais.",
            hermeneuticalKey = "O texto bíblico pode ser resultado de tradição escrita multifacetada em diálogo ao longo dos séculos.",
            theologicalEmphasis = "Esclarece diferenças entre relatos paralelos (ex.: Evangelhos ou Reis/Crônicas) e o desenvolvimento histórico da fé.",
            keyRepresentatives = "Julius Wellhausen, B. H. Streeter, Mark Goodacre, Joel Baden, Richard Friedman",
            tensionsAndLimits = "Hipóteses sobre fontes perdidas (como J, E ou Q) são fortemente debatidas entre acadêmicos atuais e rejeitadas por setores conservadores."
        ),
        TheologicalSchoolProfile(
            id = "critica_formas",
            name = "Crítica das Formas (Formgeschichte)",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XX · Hermann Gunkel, Martin Dibelius",
            corePrinciple = "Identificar os gêneros orais pré-literários e seu contexto vital na comunidade (Sitz im Leben) antes da fixação escrita.",
            criticalAnalysisFocus = "Classifica salmos, oráculos proféticos, parábolas, hinos, ditos de sabedoria, controvérsias e narrativas de milagres.",
            exegesisMethod = "Analisa estrutura típica de gênero, fórmulas de abertura/fecho e função litúrgica, pedagógica ou polêmica na comunidade antiga.",
            hermeneuticalKey = "O gênero literário e a transmissão oral determinam quais perguntas históricas e teológicas são adequadas a cada unidade.",
            theologicalEmphasis = "Mostra como a fé bíblica nasceu viva em adoração, pregação, liturgia e confronto missionário.",
            keyRepresentatives = "Hermann Gunkel, Sigmund Mowinckel, Martin Dibelius, Rudolf Bultmann, Claus Westermann",
            tensionsAndLimits = "Risco de especular sobre 'Sitz im Leben' invisíveis ou subestimar o papel ativo de testemunhas oculares e autores individuais."
        ),
        TheologicalSchoolProfile(
            id = "critica_redacao",
            name = "Crítica da Redação (Redaktionsgeschichte)",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XX–XXI · Pós-Guerra, Alemanha e Internacional",
            corePrinciple = "Estudar cada autor/redator bíblico como teólogo criativo que selecionou, editou e organizou fontes para uma audiência específica.",
            criticalAnalysisFocus = "Analisa ênfases editoriais, inserções, omissões, molduras literárias e costuras narrativas entre blocos paralelos.",
            exegesisMethod = "Compara a versão de um episódio em Marcos, Mateus e Lucas (ou Reis e Crônicas) para identificar a intenção teológica do autor final.",
            hermeneuticalKey = "O arranjo intencional do conjunto (macroestrutura) carrega tanto significado quanto os detalhes de cada frase.",
            theologicalEmphasis = "Valoriza a voz teológica distinta de Mateus, Marcos, Lucas, João, do Cronista e do editor final dos livros proféticos.",
            keyRepresentatives = "Hans Conzelmann, Willi Marxsen, Günther Bornkamm, H. G. M. Williamson",
            tensionsAndLimits = "Depende muitas vezes de hipóteses anteriores da crítica das fontes; exagerar mudanças editoriais pode obscurecer unidade literária."
        ),
        TheologicalSchoolProfile(
            id = "critica_narrativa_literaria",
            name = "Crítica Literária & Narrativa",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XX–XXI · Robert Alter, Meir Sternberg, Mark Powell",
            corePrinciple = "Ler o texto bíblico como obra literária coesa, analisando enredo, personagens, ponto de vista, ironia, ritmo e cenas-tipo.",
            criticalAnalysisFocus = "Enfoque sincrônico no texto final, contrastando com a fragmentação diacrônica da crítica das fontes.",
            exegesisMethod = "Examina repetições-chave (Leitwort), quiasmos, inclusões, elipses temporais, diálogo e ambiguidades poéticas intencionais.",
            hermeneuticalKey = "A forma artística do texto é inseparável de sua mensagem teológica; 'como' o texto diz define 'o que' ele diz.",
            theologicalEmphasis = "Restaura a beleza, dramaticidade e sutileza retórica das narrativas hebraicas e evangélicas.",
            keyRepresentatives = "Robert Alter, Meir Sternberg, Adele Berlin, David Rhoads, Jean-Pierre Sonnet",
            tensionsAndLimits = "Críticos históricos apontam risco de ignorar camadas históricas e fatores socioeconômicos reais por trás da superfície literária."
        ),
        TheologicalSchoolProfile(
            id = "critica_socio_retorica",
            name = "Crítica Retórica & Sócio-Retórica",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XX–XXI · George Kennedy, Vernon Robbins, Ben Witherington",
            corePrinciple = "Analisar como a argumentação persuasiva (ethos, pathos, logos) interage com estruturas sociais, honra/vergonha e cultura do mundo antigo.",
            criticalAnalysisFocus = "Cruza cinco texturas: interna (literária), intertextual, social/cultural, ideológica e sagrada.",
            exegesisMethod = "Mapeia exórdio, proposição, provas, refutação e peroração junto com patronato, pureza, parentesco e status social.",
            hermeneuticalKey = "Textos bíblicos foram escritos para persuadir ouvintes reais em ecologias culturais específicas (judaica, grega e romana).",
            theologicalEmphasis = "Ilumina cartas paulinas, profetas e evangelhos com precisão histórica, retórica e sociológica.",
            keyRepresentatives = "Vernon K. Robbins, Bruce Malina, Jerome Neyrey, George A. Kennedy, Ben Witherington III",
            tensionsAndLimits = "Cuidado para não impor categorias retóricas greco-romanas rígidas a textos de matriz puramente semítica ou popular."
        ),
        TheologicalSchoolProfile(
            id = "critica_contextual_feminista",
            name = "Crítica Feminista, Pós-Colonial & Resposta do Leitor",
            category = TheologicalSchoolCategory.CRITICAL,
            originPeriod = "Séc. XX–XXI · Estudos Culturais e Globais",
            corePrinciple = "Examinar como gênero, poder imperial, etnia e localização social do leitor moldam tanto o texto quanto suas interpretações históricas.",
            criticalAnalysisFocus = "Hermenêutica da suspeita sobre relações de poder, império (Assíria, Babilônia, Roma), colonialismo moderno e vozes silenciadas.",
            exegesisMethod = "Releitura atenta a personagens femininas, povos colonizados, retórica anti-imperial e efeitos éticos das interpretações.",
            hermeneuticalKey = "Nenhum intérprete é totalmente neutro; tornar explícito o ponto de vista melhora a honestidade acadêmica e ética.",
            theologicalEmphasis = "Dignidade humana igualitária, crítica a abusos de autoridade e escuta das igrejas do Sul Global.",
            keyRepresentatives = "Elisabeth Schüssler Fiorenza, Phyllis Trible, R. S. Sugirtharajah, Musa Dube, Richard Horsley",
            tensionsAndLimits = "Críticos conservadores apontam que critérios ideológicos modernos podem julgar ou rejeitar o texto em vez de submeter-se a ele."
        ),

        // ============================================================
        // 4. ESCOLAS ESCATOLÓGICAS
        // ============================================================
        TheologicalSchoolProfile(
            id = "escat_premilenismo_historico",
            name = "Pré-milenismo Histórico (Clássico)",
            category = TheologicalSchoolCategory.ESCHATOLOGICAL,
            originPeriod = "Séc. II–IV e XX–XXI · Igreja Antiga e Contemporânea",
            corePrinciple = "Cristo voltará visivelmente após a grande tribulação para inaugurar um reino messiânico terreno de mil anos (Ap 20).",
            criticalAnalysisFocus = "Atenção à literatura patrística primitiva (Pápias, Justino, Irineu) e à estrutura apocalíptica de Daniel, Zacarias e Apocalipse.",
            exegesisMethod = "Leitura histórico-gramatical que combina literalidade na sequência da parousia e milênio com simbolismo em números apocalípticos.",
            hermeneuticalKey = "A Igreja atravessa a história e a tribulação (pós-tribulacionista); unidade do povo de Deus com esperança futura para Israel.",
            theologicalEmphasis = "Vitória visível e concreta de Cristo sobre a história antes do estado eterno final.",
            keyRepresentatives = "Irineu de Lyon, Justino Mártir, George Eldon Ladd, Wayne Grudem, Albert Mohler",
            tensionsAndLimits = "Amilenistas questionam a necessidade de um reino intermediário após a ressurreição; dispensacionalistas contestam a ausência de distinção rígida Israel-Igreja."
        ),
        TheologicalSchoolProfile(
            id = "escat_premilenismo_disp",
            name = "Pré-milenismo Dispensacionalista",
            category = TheologicalSchoolCategory.ESCHATOLOGICAL,
            originPeriod = "Séc. XIX–XXI · Evangélica Clássica e Contemporânea",
            corePrinciple = "Arrebatamento da Igreja antes da tribulação de 7 anos (ou variante midi/pós), segunda vinda em glória e milênio centrado em Israel restaurado.",
            criticalAnalysisFocus = "Exegese profética detalhada das 70 semanas de Daniel 9, Ezequiel 36–48, Zacarias 12–14 e Apocalipse 4–20.",
            exegesisMethod = "Literalismo consistente na leitura das promessas de terra, trono davídico e restauração nacional de Israel.",
            hermeneuticalKey = "A Igreja é mistério distinto de Israel; promessas incondicionais do AT aguardam cumprimento terreno futuro.",
            theologicalEmphasis = "Esperança iminente na volta de Cristo e fidelidade literal de Deus às alianças abraâmica e davídica.",
            keyRepresentatives = "John Walvoord, J. Dwight Pentecost, Thomas Ice, Esequias Soares (linha clássica brasileira)",
            tensionsAndLimits = "Críticos apontam falta de respaldo explícito para duas etapas separadas na vinda e leitura hiper-literal de símbolos apocalípticos."
        ),
        TheologicalSchoolProfile(
            id = "escat_amilenismo",
            name = "Amilenismo (Milênio Inaugurado)",
            category = TheologicalSchoolCategory.ESCHATOLOGICAL,
            originPeriod = "Séc. IV–XXI · Agostinho, Reforma, Reformada/Católica/Ortodoxa",
            corePrinciple = "Os 'mil anos' de Ap 20 simbolizam a era presente da Igreja, entre a primeira e a segunda vinda de Cristo ('já, mas ainda não').",
            criticalAnalysisFocus = "Reconhece paralelismo recapitulativo nas visões de Apocalipse e lê o gênero apocalíptico à luz das cartas e evangelhos.",
            exegesisMethod = "O NT interpreta o AT: textos didáticos claros (evangelhos e epístolas) governam a leitura de textos simbólicos (Apocalipse).",
            hermeneuticalKey = "Recapitulação literária + 'já e ainda não': o Reino foi inaugurado na cruz/ressurreição e será consumado de uma vez na parousia.",
            theologicalEmphasis = "Unicidade da volta de Cristo, ressurreição geral, juízo final imediato e novos céus e nova terra.",
            keyRepresentatives = "Agostinho, Anthony Hoekema, G. K. Beale, Kim Riddlebarger, Sam Storms",
            tensionsAndLimits = "Pré-milenistas criticam a espiritualização de profecias específicas do AT (ex.: Zc 14) e a leitura não literal da 'primeira ressurreição' em Ap 20."
        ),
        TheologicalSchoolProfile(
            id = "escat_posmilenismo",
            name = "Pós-milenismo",
            category = TheologicalSchoolCategory.ESCHATOLOGICAL,
            originPeriod = "Séc. XVII–XXI · Puritanos, Avivalismo, Reconstrucionismo",
            corePrinciple = "O evangelho avançará historicamente pelo poder do Espírito até gerar uma era prolongada de paz, justiça e conversão global antes da volta de Cristo.",
            criticalAnalysisFocus = "Ênfase em textos sobre expansão universal do Reino (Sl 2, 72, 110; Is 2, 11; Mt 13:31–33; 28:18–20; 1Co 15:25).",
            exegesisMethod = "Histórico-gramatical combinado com confiança na eficácia redentiva histórica da Grande Comissão.",
            hermeneuticalKey = "As profecias de triunfo do Messias cumprem-se progressivamente na história atual por meio da pregação e discipulado das nações.",
            theologicalEmphasis = "Otimismo escatológico, engajamento cultural, missão integral e vitória histórica do Evangelho.",
            keyRepresentatives = "Jonathan Edwards, Charles Hodge, B. B. Warfield, Loraine Boettner, Kenneth Gentry",
            tensionsAndLimits = "Críticos apontam dificuldade em harmonizar um 'século de ouro' terreno com advertências sobre apostasia e tribulação crescentes até o fim."
        ),
        TheologicalSchoolProfile(
            id = "escat_preterismo_idealismo",
            name = "Preterismo Parcial & Idealismo (Simbólico)",
            category = TheologicalSchoolCategory.ESCHATOLOGICAL,
            originPeriod = "Séc. XVII–XXI · Estudos de Literatura Apocalíptica",
            corePrinciple = "Preterismo parcial lê grande parte do Sermão Profético e Apocalipse como cumprida no séc. I (70 d.C.); Idealismo vê padrões espirituais recorrentes.",
            criticalAnalysisFocus = "Confronta intimamente fontes históricas judaico-romanas (Flávio Josefo) e convenções simbólicas do gênero apocalíptico antigo.",
            exegesisMethod = "Leva muito a sério os marcadores de iminência ('em breve', 'esta geração') e o destinatário imediato perseguido sob Roma.",
            hermeneuticalKey = "Apocalipse comunica esperança teológica atemporal (Idealismo) e/ou juízo histórico pactual sobre Jerusalém/Roma (Preterismo parcial), mantendo a parousia futura.",
            theologicalEmphasis = "Relevância imediata para os primeiros leitores e aplicação contínua da vitória do Cordeiro contra todo império opressor.",
            keyRepresentatives = "R. C. Sproul (preterismo parcial), William Hendriksen (idealismo), G. K. Beale (idealismo eclético)",
            tensionsAndLimits = "Críticos questionam datações pré-70 d.C. e alertam contra o preterismo pleno (que nega a ressurreição física futura e foge à ortodoxia histórica)."
        ),

        // ============================================================
        // 5. TRADIÇÕES JUDAICAS & 2º TEMPLO
        // ============================================================
        TheologicalSchoolProfile(
            id = "jud_rabinica_pardes",
            name = "Exegese Rabínica Clássica (PaRDeS / Midrash)",
            category = TheologicalSchoolCategory.JEWISH_SECOND_TEMPLE,
            originPeriod = "Séc. I–XXI · Mishná, Talmude, Targum, Rashi, Maimônides",
            corePrinciple = "A Torá possui 'setenta faces' de significado reveladas em diálogo comunitário contínuo entre texto escrito e tradição oral.",
            criticalAnalysisFocus = "Foca na leitura atenta de palavras raras, grafia plena/defeituosa, masorá e tradições targúmicas aramaicas.",
            exegesisMethod = "Quatro níveis PaRDeS: Peshat (literal), Remez (alusivo), Derash (homilético/midráshico) e Sod (místico/esotérico).",
            hermeneuticalKey = "Regras hermenêuticas de Hillel e R. Ishmael (ex.: qal wa-chomer — do menor para o maior) aplicadas à halakhah (ética) e haggadah (narrativa).",
            theologicalEmphasis = "Centralidade da aliança, santificação da vida cotidiana, responsabilidade moral e memória viva de Israel.",
            keyRepresentatives = "Hillel, Rashi, Ibn Ezra, Maimônides, Nachmânides (Ramban), Abraham Joshua Heschel",
            tensionsAndLimits = "Para cristãos, diverge na leitura cristológica do Tanakh; acadêmicos distinguem o sentido histórico original (peshat) de elaborações midráshicas."
        ),
        TheologicalSchoolProfile(
            id = "jud_qumran_pesher",
            name = "Qumran / Exegese Pesher (2º Templo)",
            category = TheologicalSchoolCategory.JEWISH_SECOND_TEMPLE,
            originPeriod = "Séc. II a.C. – I d.C. · Manuscritos do Mar Morto",
            corePrinciple = "Os mistérios ocultos dos profetas antigos cumprem-se diretamente no tempo presente e na comunidade escatológica fiel.",
            criticalAnalysisFocus = "Essencial para a crítica textual do AT (testemunhas proto-massoréticas, pré-samaritanas e alinhadas à LXX).",
            exegesisMethod = "Citação profética seguida da fórmula 'sua interpretação (pesher) refere-se a…', conectando texto antigo à crise contemporânea.",
            hermeneuticalKey = "Atualização escatológica inspirada: o texto foi escrito pensando na última geração que agora vive o conflito luz vs. trevas.",
            theologicalEmphasis = "Senso agudo de iminência messiânica, pureza pactual e paralelo histórico valioso para entender o NT.",
            keyRepresentatives = "Comunidade de Qumran (1QpHab, 4QFlor), Florentino García Martínez, Geza Vermes, James VanderKam",
            tensionsAndLimits = "Método altamente seletivo e comunitário; não segue regras histórico-gramaticais modernas, servindo hoje como fonte histórica comparativa."
        ),
        TheologicalSchoolProfile(
            id = "jud_nova_perspectiva",
            name = "Nova Perspectiva sobre Paulo (NPP) & 2º Templo",
            category = TheologicalSchoolCategory.JEWISH_SECOND_TEMPLE,
            originPeriod = "Séc. XX–XXI · E. P. Sanders, James Dunn, N. T. Wright",
            corePrinciple = "O judaísmo do 2º Templo era religião de graça pactual ('nomismo pactual'), e não mero legalismo meritório de auto-salvação.",
            criticalAnalysisFocus = "Reexamina literatura intertestamentária (1 Enoque, Jubileus, Salmos de Salomão, Qumran) para reconstruir o contexto real de Paulo.",
            exegesisMethod = "Releitura de 'obras da lei' (marcadores identitários étnicos: circuncisão, sábado, dieta) e 'justiça de Deus' (fidelidade à aliança).",
            hermeneuticalKey = "Ler Paulo primeiro como judeu fariseu transformado pelo Messias Jesus no contexto da inclusão dos gentios no povo da aliança.",
            theologicalEmphasis = "Unidade multiétnica da Igreja, fidelidade de Deus às promessas abraâmicas e ressurreição como nova criação.",
            keyRepresentatives = "E. P. Sanders, James D. G. Dunn, N. T. Wright, Paula Fredriksen",
            tensionsAndLimits = "Reformados e luteranos (ex.: Piper, Westerholm, Schreiner) apontam risco de minimizar a culpa individual, a imputação e a oposição Paulo vs. meritocracia."
        )
    )

    fun filter(
        category: TheologicalSchoolCategory?,
        query: String
    ): List<TheologicalSchoolProfile> {
        val q = query.trim().lowercase()
        return allSchools.filter { school ->
            val matchesCategory = category == null || school.category == category
            val matchesQuery = q.isEmpty() ||
                school.name.lowercase().contains(q) ||
                school.corePrinciple.lowercase().contains(q) ||
                school.criticalAnalysisFocus.lowercase().contains(q) ||
                school.exegesisMethod.lowercase().contains(q) ||
                school.hermeneuticalKey.lowercase().contains(q) ||
                school.theologicalEmphasis.lowercase().contains(q) ||
                school.keyRepresentatives.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    fun countByCategory(category: TheologicalSchoolCategory): Int =
        allSchools.count { it.category == category }
}
