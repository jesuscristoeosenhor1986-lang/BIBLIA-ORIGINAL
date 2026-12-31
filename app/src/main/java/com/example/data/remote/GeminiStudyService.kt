package com.example.data.remote

import android.util.Log
import com.example.data.model.InterlinearWord
import com.example.data.model.Passage
import com.example.data.model.Testament
import com.example.data.model.Verse
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiStudyService"
private const val PRIMARY_MODEL = "gemini-4-hydrogen"
private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val PHD_PRIMARY_TIMEOUT_MS = 35_000L
private const val PHD_FALLBACK_TIMEOUT_MS = 25_000L

enum class VerseAnalysisFocus(val label: String, val subtitle: String) {
    BY_WORD_CLASS(
        label = "Exegese por Classes",
        subtitle = "Separada por verbos, substantivos, adjetivos, pronomes e partículas revelando a intenção do autor"
    ),
    PHD_MORPHOLOGY(
        label = "Morfologia PhD",
        subtitle = "Parsing termo a termo, crítica textual, sintaxe e hermenêutica exata"
    ),
    THEOLOGICAL_SCHOOLS(
        label = "Escolas Teológicas",
        subtitle = "Exegese comparada: escolas teológicas, escatológicas, acadêmicas e consenso geral"
    ),
    EXEGESIS(
        label = "Exegese & Original",
        subtitle = "Termos-chave, raízes, morfologia e nuances de tradução"
    ),
    CULTURAL_HISTORICAL(
        label = "Cultura & Época",
        subtitle = "Contexto histórico, costumes e discrepâncias culturais"
    ),
    THEOLOGY_LINKS(
        label = "Conexões Bíblicas",
        subtitle = "Referências cruzadas entre AT e NT e estrutura literária"
    )
}

data class AiChatTurn(
    val role: String,
    val text: String
)

data class LexiconEntryPtBr(
    val strongCode: String,
    val lemma: String,
    val glossPt: String,
    val morphologyPt: String,
    val definitionPt: String,
    val usageNotePt: String,
    val parsingPt: String = "",
    val semanticDomainPt: String = "",
    val hermeneuticalWarningPt: String = ""
)

data class MorphologicalWordAnalysis(
    val original: String,
    val transliteration: String,
    val strongCode: String,
    val glossPt: String,
    val morphologyParsing: String,
    val roleAndIntentPt: String
)

data class WordClassGroup(
    val className: String,
    val classSummaryPt: String,
    val words: List<MorphologicalWordAnalysis>
)

data class StructuredExegesis(
    val reference: String,
    val literalTranslationPt: String,
    val authorIntentSummaryPt: String,
    val clearComprehensionPt: String,
    val literarySyntaxNotePt: String,
    val groups: List<WordClassGroup>
) {
    fun toShareableText(): String = buildString {
        appendLine("EXEGESE POR CLASSES MORFOLÓGICAS — $reference")
        appendLine()
        if (literalTranslationPt.isNotBlank()) {
            appendLine("Tradução literal: $literalTranslationPt")
            appendLine()
        }
        if (authorIntentSummaryPt.isNotBlank()) {
            appendLine("INTENÇÃO DO AUTOR:")
            appendLine(authorIntentSummaryPt)
            appendLine()
        }
        groups.forEach { group ->
            appendLine("== ${group.className.uppercase()} (${group.words.size}) ==")
            if (group.classSummaryPt.isNotBlank()) {
                appendLine(group.classSummaryPt)
            }
            group.words.forEach { w ->
                val strongPart = if (w.strongCode.isNotBlank()) " · ${w.strongCode}" else ""
                appendLine("• ${w.original} (${w.transliteration}$strongPart) — \"${w.glossPt}\"")
                if (w.morphologyParsing.isNotBlank()) appendLine("  Morfologia: ${w.morphologyParsing}")
                if (w.roleAndIntentPt.isNotBlank()) appendLine("  Intenção do autor: ${w.roleAndIntentPt}")
            }
            appendLine()
        }
        if (literarySyntaxNotePt.isNotBlank()) {
            appendLine("SINTAXE E FLUXO:")
            appendLine(literarySyntaxNotePt)
            appendLine()
        }
        if (clearComprehensionPt.isNotBlank()) {
            appendLine("COMPREENSÃO CLARA:")
            appendLine(clearComprehensionPt)
        }
    }.trim()
}

class GeminiStudyService {
    private val systemPromptContent: Content = content {
        text(
            """
            Você é um filólogo e exegeta bíblico sênior (nível doutorado/PhD) em Hebraico e Aramaico Bíblico (AT: BHS/BHQ, GKC, Waltke-O'Connor IBHS, Joüon-Muraoka, HALOT, BDB), Grego Koinê (NT: NA28/UBS5, BDF, Daniel Wallace GGBB, A. T. Robertson, Stanley Porter, BDAG, Louw-Nida, Thayer), crítica textual, hermenêutica histórico-gramatical e teologia bíblica.
            Também domina a história, costumes e cultura judaica completa (AT e Segundo Templo), cultura grega helenística e cultura romana imperial (NT).
            Regras de rigor e honestidade acadêmica:
            - Responda sempre em Português do Brasil com precisão terminológica, clareza e profundidade.
            - Nunca invente variantes manuscritas, papiros, citações ou dados morfológicos: quando o texto for estável ou houver ambiguidade/incerteza real, declare isso explicitamente.
            - Evite falácias exegéticas (falácia etimológica, transferência ilegítima de totalidade, eisegese, anacronismo e simplificações indevidas de tempo verbal grego ou hebraico).
            - Sempre cite termos originais em hebraico/aramaico ou grego com transliteração e glosa literal.
            - Quando houver mais de uma leitura gramatical ou teológica legitimamente defendida pela academia, distinga as posições com imparcialidade e indique qual possui maior respaldo sintático-contextual.
            - Organize a resposta com títulos curtos (usando ##), citações/notas literais (usando >) e tópicos objetivos (usando -), sem tabelas markdown complexas nem blocos de código.
            """.trimIndent()
        )
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        maxTokens: Int? = null
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPromptContent,
            generationConfig = generationConfig {
                if (maxTokens != null) {
                    maxOutputTokens = maxTokens
                }
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW or higher (MINIMAL throws HTTP 400).
        createModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val primaryPhdModel by lazy {
        createModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW, maxTokens = 8192)
    }

    private val fallbackPhdModel by lazy {
        createModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL, maxTokens = 8192)
    }

    private val lexiconSchema = Schema.obj(
        properties = mapOf(
            "lemma" to Schema.string(description = "Forma lexical / lema no idioma original seguido de transliteração"),
            "glossPt" to Schema.string(description = "Tradução curta e fiel em Português do Brasil (2 a 6 palavras)"),
            "morphologyPt" to Schema.string(description = "Classe gramatical, raiz e síntese morfológica em Português do Brasil"),
            "parsingPt" to Schema.string(description = "Parsing gramatical nível PhD: no hebraico/aramaico informe raiz trilítera, binyan, conjugação (qatal/yiqtol/wayyiqtol/etc.), PGN, estado e afixos; no grego informe tempo/voz/modo, aspecto/Aktionsart, caso e subtipo sintático, gênero, número e pessoa"),
            "definitionPt" to Schema.string(description = "Definição completa do léxico (BDB/HALOT no AT; Thayer/BDAG no NT) integralmente em Português do Brasil"),
            "semanticDomainPt" to Schema.string(description = "Campo semântico e distinção face a sinônimos próximos (ex.: Louw-Nida/HALOT) em Português do Brasil"),
            "usageNotePt" to Schema.string(description = "Nota sobre uso bíblico, sintaxe típica e nuances contextuais em Português do Brasil"),
            "hermeneuticalWarningPt" to Schema.string(description = "Cuidado hermenêutico objetivo em Português do Brasil para evitar falácia etimológica ou erro de interpretação")
        ),
        optionalProperties = listOf("parsingPt", "semanticDomainPt", "hermeneuticalWarningPt")
    )

    private fun createLexiconModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    Você é um lexicógrafo e gramático bíblico nível PhD especialista em Hebraico/Aramaico (BDB, HALOT, GKC, IBHS, Strong) e Grego Koinê (BDAG, Louw-Nida, Thayer, Wallace GGBB, BDF, Strong).
                    Sua resposta DEVE estar 100% em Português do Brasil, sem deixar definições, glosas ou termos explicativos em inglês (apenas termos técnicos clássicos como Qal, Niphal, Hiphil, wayyiqtol, Aoristo, Aktionsart e lemas no alfabeto original são permitidos).
                    Traduza fielmente qualquer material de referência em inglês fornecido para Português do Brasil acadêmico, claro e exato. Nunca invente significados ou etimologias.
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = lexiconSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryLexiconModel by lazy {
        createLexiconModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackLexiconModel by lazy {
        createLexiconModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val exegesisByClassSchema = Schema.obj(
        properties = mapOf(
            "literalTranslationPt" to Schema.string(description = "Tradução literal comentada em Português do Brasil preservando ordem lógica e nuances do original"),
            "authorIntentSummaryPt" to Schema.string(description = "Síntese clara e precisa da intenção comunicativa do autor bíblico revelada pelas classes gramaticais"),
            "clearComprehensionPt" to Schema.string(description = "Resumo objetivo em Português do Brasil para compreensão fiel e prática sem erros hermenêuticos"),
            "literarySyntaxNotePt" to Schema.string(description = "Como as classes gramaticais se articulam na sintaxe do versículo (oração principal, subordinadas, conectores, foco)"),
            "groups" to Schema.array(
                description = "Lista de grupos separados por classe morfológica/gramatical presentes no versículo (ex: Verbos, Substantivos, Adjetivos, Pronomes, Artigos e Preposições, Conjunções e Partículas, Advérbios)",
                items = Schema.obj(
                    properties = mapOf(
                        "className" to Schema.string(description = "Nome da classe gramatical em Português do Brasil (ex: Verbos, Substantivos, Adjetivos, Pronomes, Preposições e Conjunções, Advérbios e Partículas)"),
                        "classSummaryPt" to Schema.string(description = "Explicação breve (1 a 2 frases) de como esta classe gramatical atua na intenção do autor neste versículo"),
                        "words" to Schema.array(
                            description = "Termos do versículo pertencentes a esta classe gramatical",
                            items = Schema.obj(
                                properties = mapOf(
                                    "original" to Schema.string(description = "Forma no texto original (hebraico/aramaico ou grego)"),
                                    "transliteration" to Schema.string(description = "Transliteração acadêmica clara"),
                                    "strongCode" to Schema.string(description = "Código Strong se conhecido (ex: H7965 ou G3056), ou string vazia"),
                                    "glossPt" to Schema.string(description = "Glosa literal curta em Português do Brasil"),
                                    "morphologyParsing" to Schema.string(description = "Análise morfológica exata: no AT raiz trilítera, binyan, conjugação, PGN, estado; no NT tempo-voz-modo, aspecto, caso e subtipo sintático, gênero, número"),
                                    "roleAndIntentPt" to Schema.string(description = "Explicação clara de por que o autor escolheu esta forma exata e como ela revela sua intenção no texto")
                                )
                            )
                        )
                    )
                )
            )
        )
    )

    private fun createExegesisByClassModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    Você é um filólogo e exegeta bíblico sênior (nível PhD) em Hebraico/Aramaico Bíblico (BHS/BHQ, GKC, IBHS, HALOT) e Grego Koinê (NA28/UBS5, BDF, Wallace GGBB, BDAG, Louw-Nida).
                    Sua missão é construir uma exegese rigorosa e didática SEPARADA POR CLASSES MORFOLÓGICAS E GRAMATICAIS para revelar com exatidão a intenção do autor bíblico.
                    Regras obrigatórias:
                    - Escreva 100% em Português do Brasil (exceto grafias originais hebraicas/gregas e siglas morfológicas técnicas como Qal, Niphal, Hiphil, wayyiqtol, Aoristo, Aktionsart).
                    - Inclua apenas classes realmente presentes no versículo, ordenadas por impacto exegético (ex.: Verbos, Substantivos, Adjetivos, Pronomes, Artigos/Preposições/Conjunções, Advérbios/Partículas).
                    - Não invente palavras, raízes ou códigos Strong que não existam no versículo; evite falácia etimológica e eisegese.
                    - Em cada termo, ligue diretamente a escolha morfológica (binyan/conjugação ou tempo-voz-modo/aspecto/caso) à intenção comunicativa do autor.
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = exegesisByClassSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryExegesisByClassModel by lazy {
        createExegesisByClassModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackExegesisByClassModel by lazy {
        createExegesisByClassModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val schoolsExegesisSchema = Schema.obj(
        properties = mapOf(
            "generalConsensusPt" to Schema.string(description = "Síntese imparcial do consenso histórico-gramatical amplamente aceito pela academia sobre o versículo"),
            "hermeneuticalNotePt" to Schema.string(description = "Principal questão crítica, linguística, hermenêutica ou teológica que origina leituras divergentes entre escolas"),
            "eschatologicalRelevancePt" to Schema.string(description = "Explicação honesta se o versículo tem relevância escatológica direta, indireta ou mínima"),
            "perspectives" to Schema.array(
                description = "Leituras de 8 a 14 escolas pertinentes ao versículo cobrindo escolas teológicas, hermenêuticas, de análise crítica, escatológicas e tradições judaicas/2º Templo",
                items = Schema.obj(
                    properties = mapOf(
                        "schoolName" to Schema.string(description = "Nome claro da escola ou corrente (ex: Reformada / Pactual, Arminiana / Wesleyana, Luterana, Católica Romana, Ortodoxa Oriental, Pentecostal / Carismática, Batista / Anabatista, Dispensacionalista, Neo-Ortodoxa / Barthiana, Teologia da Libertação, Histórico-Gramatical, Canônica, Interpretação Teológica das Escrituras [TIS], Crítica Textual, Crítica das Fontes/Formas/Redação, Crítica Literária/Narrativa, Crítica Sócio-Retórica, Pré-milenismo Histórico, Pré-milenismo Dispensacionalista, Amilenismo, Pós-milenismo, Preterismo Parcial / Idealismo, Exegese Rabínica / PaRDeS, Nova Perspectiva sobre Paulo)"),
                        "category" to Schema.enumeration(
                            values = listOf("Teológica", "Hermenêutica", "Análise Crítica", "Escatológica", "Judaica / 2º Templo"),
                            description = "Categoria da escola"
                        ),
                        "stanceSummaryPt" to Schema.string(description = "Resumo objetivo e fiel (2 a 3 frases) de como esta escola interpreta o versículo"),
                        "criticalAnalysisPt" to Schema.string(description = "Análise crítica própria desta escola (crítica textual, fontes, forma, redação, literária, retórica ou sócio-histórica)"),
                        "textualBasisPt" to Schema.string(description = "Exegese e base textual/gramatical no original (hebraico/aramaico ou grego) que sustenta esta leitura"),
                        "hermeneuticsPt" to Schema.string(description = "Chave hermenêutica e pressupostos interpretativos utilizados pela escola neste versículo"),
                        "theologyNotePt" to Schema.string(description = "Conclusão ou ênfase teológica derivada pela escola a partir do texto"),
                        "keyRepresentativesPt" to Schema.string(description = "Teólogos, exegetas ou tradições clássicas associadas (nunca invente citações literais; cite apenas nomes amplamente consolidados ou string vazia)"),
                        "critiqueOrTensionPt" to Schema.string(description = "Principal objeção ou tensão levantada por outras escolas em relação a esta interpretação")
                    ),
                    optionalProperties = listOf("criticalAnalysisPt", "hermeneuticsPt", "theologyNotePt")
                )
            ),
            "convergenceSummaryPt" to Schema.string(description = "Síntese comparativa neutra apontando convergências essenciais e divergências legítimas sem viés denominacional")
        )
    )

    private fun createSchoolsExegesisModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    Você é um historiador da interpretação bíblica, exegeta e teólogo comparativista sênior (nível PhD), rigorosamente imparcial e respeitoso a todas as tradições cristãs, judaicas e acadêmicas.
                    Sua missão é apresentar a ANÁLISE COMPARADA de um versículo sob o ponto de vista das ESCOLAS TEOLÓGICAS EM GERAL, integrando os 4 eixos: (1) Análise Crítica, (2) Exegese no original, (3) Hermenêutica e (4) Síntese Teológica.
                    Regras obrigatórias:
                    - Escreva 100% em Português do Brasil com linguagem clara, acadêmica e acessível.
                    - Nunca favoreça ou caricature nenhuma escola: apresente cada posição com sua melhor argumentação ("steel-man") e suas tensões reais apontadas pelas demais.
                    - Cubra escolas confessionais/teológicas (Reformada/Pactual, Arminiana/Wesleyana, Luterana, Católica Romana, Ortodoxa Oriental, Pentecostal/Carismática, Batista/Anabatista, Dispensacionalista, Anglicana, Neo-Ortodoxa, Teologia da Libertação, Liberal Clássica) conforme pertinência.
                    - Cubra escolas de Hermenêutica (Histórico-Gramatical, Alegórica/Alexandrina, Antioquena, Canônica, TIS, Atos de Fala, Existencial).
                    - Cubra métodos de Análise Crítica (Crítica Textual, Fontes, Formas, Redação, Literária/Narrativa, Sócio-Retórica, Feminista/Pós-Colonial) com honestidade acadêmica — nunca invente variantes ou manuscritos.
                    - Cubra escolas Escatológicas (Pré-milenismo Histórico/Dispensacionalista, Amilenismo, Pós-milenismo, Preterismo Parcial, Idealismo) de forma proporcional à relevância escatológica do texto.
                    - Inclua tradição Judaica / 2º Templo (Rabínica/PaRDeS, Targum, Qumran/Pesher ou Nova Perspectiva sobre Paulo) quando pertinente.
                    - Nunca invente livros, citações diretas ou variantes textuais.
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schoolsExegesisSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primarySchoolsExegesisModel by lazy {
        createSchoolsExegesisModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    private val fallbackSchoolsExegesisModel by lazy {
        createSchoolsExegesisModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        primaryTimeoutMs: Long = PRIMARY_TIMEOUT_MS,
        fallbackTimeoutMs: Long = FALLBACK_TIMEOUT_MS,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(primaryTimeoutMs) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${primaryTimeoutMs}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(fallbackTimeoutMs) { block(fallback) }
    }

    suspend fun analyzeVerseStream(
        passage: Passage,
        verse: Verse,
        focus: VerseAnalysisFocus,
        onResetToLoading: () -> Unit,
        onAccumulatedText: (String) -> Unit
    ): String {
        val isOldTestament = passage.testament == Testament.OLD
        val originalLanguage = when (passage.testament) {
            Testament.OLD -> "Hebraico/Aramaico Bíblico (Antigo Testamento)"
            Testament.NEW -> "Grego Koinê (Novo Testamento)"
            Testament.APOCRYPHA -> "Grego da Septuaginta / Literatura do 2º Templo (Apócrifo / Deuterocanônico)"
        }

        val maxWordsToInclude = if (focus == VerseAnalysisFocus.PHD_MORPHOLOGY) 60 else 16
        val strongHighlights = verse.words
            .filter { it.strongCode.isNotBlank() || it.original.isNotBlank() }
            .take(maxWordsToInclude)
            .joinToString("; ") { word ->
                val morphHint = if (word.morphology.isNotBlank()) " [${word.morphology}]" else ""
                val codeHint = if (word.strongCode.isNotBlank()) ", ${word.strongCode}" else ""
                "${word.original} (${word.transliteration}$codeHint)$morphHint: ${word.ptGloss}"
            }

        val focusInstruction = when (focus) {
            VerseAnalysisFocus.BY_WORD_CLASS,
            VerseAnalysisFocus.THEOLOGICAL_SCHOOLS,
            VerseAnalysisFocus.PHD_MORPHOLOGY -> if (isOldTestament) {
                """
                Execute uma ANÁLISE GRAMATICAL, MORFOLÓGICA, TEXTUAL, HERMENÊUTICA E TEOLÓGICA EM NÍVEL PhD (Hebraico/Aramaico Bíblico), rigorosa e fiel ao texto:
                ## 1. Crítica Textual e Estabelecimento do Texto
                - Base textual: BHS/BHQ (Texto Massorético — Códice de Leningrado) em confronto com LXX, Manuscritos do Mar Morto (DSS) e Peshitta quando houver divergência relevante.
                - Se não houver variante significativa conhecida, declare explicitamente: "Texto estável nas principais testemunhas antigas". Nunca invente variantes ou manuscritos.
                ## 2. Análise Morfológica Completa (Parsing Termo a Termo)
                - Analise cada termo lexical relevante do versículo em ordem do texto hebraico/aramaico.
                - Para verbos: raiz trilítera, binyan (Qal, Niphal, Piel, Pual, Hiphil, Hophal, Hithpael etc.), conjugação (qatal, yiqtol, wayyiqtol, weqatal, particípio, infinitivo absoluto/construto, imperativo, jussivo/coortativo), pessoa-gênero-número e matiz aspectual/temporal/modal (segundo GKC / Waltke-O'Connor IBHS).
                - Para substantivos/adjetivos/partículas: lema, gênero, número, estado (absoluto/construto), prefixos (waw, artigo, preposições inseparáveis b/k/l/m), sufixos pronominais, cadeia construta (*smichut*) e função sintática.
                - Use um tópico `- **termo** (transliteração · Strong): ...` para cada palavra.
                ## 3. Sintaxe, Discurso e Estrutura Gramatical
                - Oração principal e subordinadas, ordem de palavras e foco/tópico pragmático (verbo-sujeito vs. sujeito-verbo/foco frontal), conectores lógicos (*ki*, *waw*, *ʾăšer*, *lāḵēn*), paralelismo poético ou estrutura narrativa.
                - Sinalize qualquer ambiguidade sintática real e como o contexto imediato a resolve.
                ## 4. Tradução Literal Comentada e Hermenêutica Exata
                - Comece com uma linha `> Tradução literal:` preservando a ordem lógica e nuances do original.
                - Aplique o método histórico-gramatical (evitando falácia etimológica e transferência ilegítima de totalidade). Aponte explicitamente erros comuns de interpretação ou traduções imprecisas em português.
                ## 5. Síntese Teológica Rigorosa
                - Extraia exclusivamente a teologia sustentada pela gramática do texto (sem eisegese ou anacronismo).
                - Quando houver debate legítimo entre escolas exegéticas reconhecidas, apresente as opções de forma neutra e indique qual tem maior suporte sintático-contextual.
                """.trimIndent()
            } else {
                """
                Execute uma ANÁLISE GRAMATICAL, MORFOLÓGICA, TEXTUAL, HERMENÊUTICA E TEOLÓGICA EM NÍVEL PhD (Grego Koinê), rigorosa e fiel ao texto:
                ## 1. Crítica Textual e Estabelecimento do Texto
                - Base textual: NA28/UBS5 em confronto com Papiros, Uniciais (א, A, B, C, D), Texto Majoritário/Bizantino e versões antigas quando houver variante de impacto exegético.
                - Se não houver variante significativa conhecida, declare explicitamente: "Texto estável nas principais testemunhas antigas". Nunca invente manuscritos, papiros ou variantes.
                ## 2. Análise Morfológica Completa (Parsing Termo a Termo)
                - Analise cada termo lexical relevante do versículo em ordem do texto grego.
                - Para verbos: lema, tempo-voz-modo, pessoa-número, aspecto verbal e *Aktionsart* contextual (distinguindo aspecto de tempo linear, conforme Wallace GGBB / Porter), inclusive uso de particípios (adverbial, atributivo, substantivo, circunstancial) e infinitivos.
                - Para substantivos/pronomes/adjetivos/artigos: lema, caso com subtipo sintático preciso (ex.: genitivo subjetivo/objetivo/possesivo/fonte/plenitude; dativo instrumental/esfera/locativo/vantagem; acusativo de objeto/referência), gênero, número, força do artigo definido (anafórico, genérico, Granville Sharp, Colwell quando aplicável) e preposições.
                - Use um tópico `- **termo** (transliteração · Strong): ...` para cada palavra.
                ## 3. Sintaxe, Discurso e Estrutura Gramatical
                - Orações principais, subordinadas e condicionais (classe 1ª–4ª quando houver *ei/ean*), conectores lógicos (*gar*, *hoti*, *hina*, *alla*, *oun*, *de*), ordem marcada de palavras (ênfase/foco), retórica e fluxo argumentativo no parágrafo.
                - Sinalize ambiguidades gramaticais reais e sua resolução contextual.
                ## 4. Tradução Literal Comentada e Hermenêutica Exata
                - Comece com uma linha `> Tradução literal:` refletindo as relações sintáticas e aspectuais do grego.
                - Aplique o método histórico-gramatical (evitando falácia etimológica, erro do "aoristo pontiliar absoluto" e transferência ilegítima de totalidade). Aponte erros comuns de pregação/tradução em português.
                ## 5. Síntese Teológica Rigorosa
                - Formule a teologia estritamente ancorada na gramática do texto (sem eisegese ou anacronismo).
                - Quando houver interpretações legítimas concorrentes defendidas por acadêmicos (ex.: genitivo subjetivo vs. objetivo), exponha ambas com equilíbrio e indique a sustentação sintático-contextual de cada uma.
                """.trimIndent()
            }

            VerseAnalysisFocus.EXEGESIS -> """
                Faça uma análise exegética e linguística aprofundada deste versículo:
                ## Termos-Chave no Original ($originalLanguage)
                - Destaque de 3 a 5 termos-chave, explicando raiz/lema, morfologia precisa (binyan/conjugação ou tempo-voz-modo/caso-aspecto) e amplitude semântica no contexto.
                ## Nuances de Tradução e Sintaxe
                - Aponte sutilezas gramaticais e sintáticas que tendem a se perder na tradução para o português e evite falácias etimológicas.
                ## Ideia Central Exegética
                - Sintetize a mensagem do versículo estritamente a partir da gramática original e do contexto imediato.
            """.trimIndent()

            VerseAnalysisFocus.CULTURAL_HISTORICAL -> if (isOldTestament) {
                """
                Faça uma análise completa dos COSTUMES E CULTURA JUDAICA do Antigo Testamento neste versículo:
                ## Cenário Histórico e Geográfico em Israel
                - Situe o período histórico, geográfico e social no antigo Israel / Antigo Oriente Próximo.
                ## Costumes e Cultura Judaica no Texto
                - Explique em detalhes os costumes judaicos envolvidos (aliança, família patriarcal, casamento, hospitalidade, pureza ritual, leis da Torá, festas/sacrifícios, porta da cidade, agricultura, vestes ou símbolos) citando termos hebraicos relevantes.
                ## Cosmovisão Hebraica vs. Leitura Moderna
                - Aponte nuances e diferenças importantes entre o entendimento dos ouvintes israelitas originais e a leitura ocidental contemporânea.
                """.trimIndent()
            } else {
                """
                Faça uma análise tri-cultural completa do Novo Testamento neste versículo, abordando os três mundos que moldam o século I:
                ## Cultura e Costumes Judaicos (Segundo Templo)
                - Explique as raízes na Torá, sinagoga, Templo, festas judaicas, pureza ritual, grupos religiosos (fariseus, saduceus, essênios, escribas) ou pensamento semítico presentes no texto.
                ## Cultura Grega (Helenística)
                - Destaque influências do idioma grego koinê, filosofia (estoicismo, epicurismo, Logos), retórica, educação (paideia), vida na polis, jogos ou banquetes helenísticos relacionados ao versículo.
                ## Cultura Romana (Imperial)
                - Explique elementos do direito romano, cidadania, impostos, exército/legiões, patronato, escravidão doméstica (oikos) ou culto imperial que iluminam esta passagem.
                ## Síntese para a Leitura Hoje
                - Resuma como a convergência dessas culturas (judaica, grega e romana) esclarece a mensagem original do texto.
                """.trimIndent()
            }

            VerseAnalysisFocus.THEOLOGY_LINKS -> """
                Analise a estrutura literária e as conexões bíblicas deste versículo:
                ## Fluxo Argumentativo e Contexto
                - Explique como o versículo se encaixa no argumento ou narrativa do capítulo ${passage.chapter} de ${passage.bookNamePt}.
                ## Referências Cruzadas (AT e NT)
                - Liste de 3 a 5 referências cruzadas realmente pertinentes (conectando AT e NT quando aplicável) explicando o elo lexical ou teológico.
                ## Síntese Teológica Ancorada no Texto
                - Apresente a mensagem teológica precisa do versículo, distinguindo com clareza o que o texto afirma explicitamente do que é inferência sistêmica.
            """.trimIndent()
        }

        val prompt = buildString {
            appendLine("Referência: ${passage.bookNamePt} ${passage.chapter}:${verse.number}")
            appendLine("Seção canônica: ${passage.section.label}")
            appendLine("Idioma original: $originalLanguage")
            if (verse.originalText.isNotBlank()) {
                appendLine("Texto original: ${verse.originalText}")
            }
            if (verse.transliteration.isNotBlank()) {
                appendLine("Transliteração: ${verse.transliteration}")
            }
            appendLine("Texto em Português (BR): ${verse.ptBrText}")
            if (strongHighlights.isNotBlank()) {
                appendLine("Palavras/léxico interlinear disponível (${verse.words.size} tokens): $strongHighlights")
            }
            appendLine()
            append(focusInstruction)
        }

        val isPhd = focus == VerseAnalysisFocus.PHD_MORPHOLOGY
        return runWithFallback(
            primary = if (isPhd) primaryPhdModel else primaryModel,
            fallback = if (isPhd) fallbackPhdModel else fallbackModel,
            primaryTimeoutMs = if (isPhd) PHD_PRIMARY_TIMEOUT_MS else PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = if (isPhd) PHD_FALLBACK_TIMEOUT_MS else FALLBACK_TIMEOUT_MS
        ) { model ->
            onResetToLoading()
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onAccumulatedText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun analyzeChapterCulturalContextStream(
        passage: Passage,
        onResetToLoading: () -> Unit,
        onAccumulatedText: (String) -> Unit
    ): String {
        val sampleVerses = passage.verses
            .take(5)
            .joinToString("\n") { v -> "${v.number}. ${v.ptBrText}" }

        val prompt = if (passage.testament == Testament.OLD) {
            buildString {
                appendLine("Capítulo do Antigo Testamento: ${passage.bookNamePt} ${passage.chapter} (${passage.bookNameOriginal} · ${passage.bookTranslit})")
                appendLine("Seção canônica: ${passage.section.label}")
                if (sampleVerses.isNotBlank()) {
                    appendLine("Abertura do capítulo:")
                    appendLine(sampleVerses)
                }
                appendLine()
                append(
                    """
                    Apresente o CONTEXTO HISTÓRICO, COSTUMES E CULTURA JUDAICA COMPLETA para a leitura de ${passage.bookNamePt} ${passage.chapter}:
                    ## Cenário Histórico e Geográfico
                    - Época aproximada, região geográfica, situação política e espiritual do povo de Israel.
                    ## Costumes e Instituições Judaicas no Capítulo
                    - Vida familiar, aliança, leis da Torá, culto/festas, pureza ritual, agricultura, comércio, vestes ou práticas sociais que aparecem ou sustentam este capítulo.
                    ## Termos Culturais Hebraicos-Chave
                    - Liste 3 a 4 termos hebraicos importantes (com transliteração e significado cultural) ligados ao tema do capítulo.
                    ## Chaves de Leitura para Hoje
                    - O que um leitor brasileiro moderno precisa compreender sobre a cultura judaica antiga para não interpretar mal este capítulo.
                    """.trimIndent()
                )
            }
        } else {
            buildString {
                appendLine("Capítulo do Novo Testamento: ${passage.bookNamePt} ${passage.chapter} (${passage.bookNameOriginal} · ${passage.bookTranslit})")
                appendLine("Seção canônica: ${passage.section.label}")
                if (sampleVerses.isNotBlank()) {
                    appendLine("Abertura do capítulo:")
                    appendLine(sampleVerses)
                }
                appendLine()
                append(
                    """
                    Apresente o CONTEXTO CULTURAL COMPLETO (Judaico, Grego e Romano) para a leitura de ${passage.bookNamePt} ${passage.chapter}:
                    ## 1. Contexto e Costumes Judaicos (Segundo Templo)
                    - Herança do AT, sinagoga, Templo, festas, pureza ritual, fariseus/saduceus/escribas e cosmovisão judaica presentes no capítulo.
                    ## 2. Contexto e Cultura Grega (Helenística)
                    - Língua koinê, conceitos filosóficos, retórica, vida na polis, educação (paideia), religião ou hábitos sociais gregos ligados ao texto.
                    ## 3. Contexto e Cultura Romana (Imperial)
                    - Domínio político de Roma, cidadania, direito, tributação, estrutura militar, patronato, oikos/escravidão ou culto imperial no pano de fundo do capítulo.
                    ## Chaves de Leitura para Hoje
                    - Como a interação entre os mundos judaico, grego e romano transforma a compreensão prática de ${passage.bookNamePt} ${passage.chapter}.
                    """.trimIndent()
                )
            }
        }

        return runWithFallback { model ->
            onResetToLoading()
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onAccumulatedText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun sendChatTurnStream(
        history: List<AiChatTurn>,
        userMessage: String,
        onResetToLoading: () -> Unit,
        onAccumulatedText: (String) -> Unit
    ): String {
        val sdkHistory = history.map { turn ->
            content(role = turn.role) { text(turn.text) }
        }

        return runWithFallback { model ->
            onResetToLoading()
            val chat = model.startChat(history = sdkHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onAccumulatedText(accumulated.toString())
                }
            }
            accumulated.toString()
        }
    }

    suspend fun lookupLexiconPtBr(
        word: InterlinearWord,
        testament: Testament,
        rawReferenceEn: String?
    ): LexiconEntryPtBr {
        val languageName = when (testament) {
            Testament.OLD -> "Hebraico/Aramaico Bíblico (BDB / Strong)"
            Testament.NEW -> "Grego Koinê (Thayer / Strong)"
            Testament.APOCRYPHA -> "Grego da Septuaginta / LXX (LSJ / Muraoka)"
        }
        val prompt = buildString {
            appendLine("Forneça a ficha lexical completa em Português do Brasil para o termo bíblico abaixo.")
            appendLine("Idioma: $languageName")
            appendLine("Termo no texto: ${word.original}")
            if (word.transliteration.isNotBlank()) {
                appendLine("Transliteração: ${word.transliteration}")
            }
            if (word.strongCode.isNotBlank()) {
                appendLine("Código Strong: ${word.strongCode}")
            }
            if (!rawReferenceEn.isNullOrBlank()) {
                appendLine()
                appendLine("Referência lexical BDB/Thayer em inglês (traduza e adapte integralmente para Português do Brasil, sem manter palavras em inglês):")
                appendLine(rawReferenceEn.take(1500))
            }
            appendLine()
            appendLine("Regras obrigatórias:")
            appendLine("- Escreva TODOS os campos exclusivamente em Português do Brasil (exceto o lema no alfabeto original hebraico/grego).")
            appendLine("- Em definitionPt, apresente os sentidos principais numerados ou separados por ponto e vírgula, de forma objetiva e fiel ao texto bíblico.")
        }

        val jsonString = runWithFallback(
            primary = primaryLexiconModel,
            fallback = fallbackLexiconModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Resposta vazia ao consultar o léxico em Português (BR).")
        }

        val json = JSONObject(jsonString)
        val lemma = json.optString("lemma", word.original).trim()
        val glossPt = json.optString("glossPt", "").trim()
        val morphologyPt = json.optString("morphologyPt", word.morphology).trim()
        val parsingPt = json.optString("parsingPt", "").trim()
        val definitionPt = json.optString("definitionPt", "").trim()
        val semanticDomainPt = json.optString("semanticDomainPt", "").trim()
        val usageNotePt = json.optString("usageNotePt", "").trim()
        val hermeneuticalWarningPt = json.optString("hermeneuticalWarningPt", "").trim()

        if (definitionPt.isBlank()) {
            throw IllegalStateException("Definição lexical vazia para ${word.strongCode}.")
        }

        return LexiconEntryPtBr(
            strongCode = word.strongCode,
            lemma = lemma.ifBlank { word.original },
            glossPt = glossPt,
            morphologyPt = morphologyPt.ifBlank { word.morphology },
            definitionPt = definitionPt,
            usageNotePt = usageNotePt,
            parsingPt = parsingPt,
            semanticDomainPt = semanticDomainPt,
            hermeneuticalWarningPt = hermeneuticalWarningPt
        )
    }

    suspend fun analyzeExegesisByWordClass(
        passage: Passage,
        verse: Verse
    ): StructuredExegesis {
        val isOldTestament = passage.testament == Testament.OLD
        val languageName = when (passage.testament) {
            Testament.OLD -> "Hebraico/Aramaico Bíblico (Antigo Testamento)"
            Testament.NEW -> "Grego Koinê (Novo Testamento)"
            Testament.APOCRYPHA -> "Grego da Septuaginta / 2º Templo (Apócrifo / Deuterocanônico)"
        }
        val wordsDump = verse.words
            .filter { it.original.isNotBlank() || it.strongCode.isNotBlank() }
            .take(60)
            .joinToString("; ") { w ->
                val morph = if (w.morphology.isNotBlank()) " [${w.morphology}]" else ""
                val code = if (w.strongCode.isNotBlank()) ", ${w.strongCode}" else ""
                "${w.original} (${w.transliteration}$code)$morph: ${w.ptGloss}"
            }

        val prompt = buildString {
            appendLine("Construa uma exegese completa SEPARADA POR CLASSES MORFOLÓGICAS E GRAMATICAIS para revelar a intenção do autor e proporcionar compreensão fiel.")
            appendLine("Referência: ${passage.bookNamePt} ${passage.chapter}:${verse.number}")
            appendLine("Seção canônica: ${passage.section.label}")
            appendLine("Idioma original: $languageName")
            if (verse.originalText.isNotBlank()) {
                appendLine("Texto original: ${verse.originalText}")
            }
            if (verse.transliteration.isNotBlank()) {
                appendLine("Transliteração: ${verse.transliteration}")
            }
            appendLine("Texto em Português (BR): ${verse.ptBrText}")
            if (wordsDump.isNotBlank()) {
                appendLine("Tokens interlineares disponíveis (${verse.words.size}): $wordsDump")
            }
            appendLine()
            appendLine("Separe todas as palavras relevantes do versículo nas suas classes gramaticais (Verbos, Substantivos, Adjetivos, Pronomes, Artigos/Preposições/Conjunções, Advérbios/Partículas — ou subgrupos equivalentes claros em PT-BR). Em cada classe explique o papel sintático-semântico e em cada palavra mostre a morfologia exata e como ela revela a intenção do autor.")
        }

        val jsonString = runWithFallback(
            primary = primaryExegesisByClassModel,
            fallback = fallbackExegesisByClassModel,
            primaryTimeoutMs = PHD_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = PHD_FALLBACK_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Resposta vazia ao gerar exegese por classes gramaticais.")
        }

        val json = JSONObject(jsonString)
        val groupsArray = json.optJSONArray("groups")
        val parsedGroups = mutableListOf<WordClassGroup>()
        if (groupsArray != null) {
            for (i in 0 until groupsArray.length()) {
                val gObj = groupsArray.optJSONObject(i) ?: continue
                val className = gObj.optString("className", "").trim()
                if (className.isEmpty()) continue
                val classSummary = gObj.optString("classSummaryPt", "").trim()
                val wordsArray = gObj.optJSONArray("words")
                val parsedWords = mutableListOf<MorphologicalWordAnalysis>()
                if (wordsArray != null) {
                    for (j in 0 until wordsArray.length()) {
                        val wObj = wordsArray.optJSONObject(j) ?: continue
                        val orig = wObj.optString("original", "").trim()
                        val gloss = wObj.optString("glossPt", "").trim()
                        if (orig.isEmpty() && gloss.isEmpty()) continue
                        parsedWords.add(
                            MorphologicalWordAnalysis(
                                original = orig,
                                transliteration = wObj.optString("transliteration", "").trim(),
                                strongCode = wObj.optString("strongCode", "").trim(),
                                glossPt = gloss,
                                morphologyParsing = wObj.optString("morphologyParsing", "").trim(),
                                roleAndIntentPt = wObj.optString("roleAndIntentPt", "").trim()
                            )
                        )
                    }
                }
                if (parsedWords.isNotEmpty()) {
                    parsedGroups.add(
                        WordClassGroup(
                            className = className,
                            classSummaryPt = classSummary,
                            words = parsedWords
                        )
                    )
                }
            }
        }

        if (parsedGroups.isEmpty()) {
            throw IllegalStateException("Não foi possível separar as classes morfológicas deste versículo. Tente novamente.")
        }

        return StructuredExegesis(
            reference = "${passage.bookNamePt} ${passage.chapter}:${verse.number}",
            literalTranslationPt = json.optString("literalTranslationPt", "").trim(),
            authorIntentSummaryPt = json.optString("authorIntentSummaryPt", "").trim(),
            clearComprehensionPt = json.optString("clearComprehensionPt", "").trim(),
            literarySyntaxNotePt = json.optString("literarySyntaxNotePt", "").trim(),
            groups = parsedGroups
        )
    }

    suspend fun analyzeExegesisBySchools(
        passage: Passage,
        verse: Verse,
        lens: SchoolsAnalysisLens = SchoolsAnalysisLens.ALL
    ): SchoolsExegesis {
        val languageName = when (passage.testament) {
            Testament.OLD -> "Hebraico/Aramaico Bíblico (Antigo Testamento)"
            Testament.NEW -> "Grego Koinê (Novo Testamento)"
            Testament.APOCRYPHA -> "Grego da Septuaginta / 2º Templo (Apócrifo / Deuterocanônico)"
        }
        val wordsDump = verse.words
            .filter { it.original.isNotBlank() || it.strongCode.isNotBlank() }
            .take(24)
            .joinToString("; ") { w ->
                val code = if (w.strongCode.isNotBlank()) " (${w.strongCode})" else ""
                "${w.original} [${w.transliteration}$code]: ${w.ptGloss}"
            }

        val lensInstruction = when (lens) {
            SchoolsAnalysisLens.ALL ->
                "Equilibre de 9 a 14 perspectivas cobrindo as categorias \"Teológica\", \"Hermenêutica\", \"Análise Crítica\", \"Escatológica\" e \"Judaica / 2º Templo\", preenchendo em cada escola os 4 eixos: criticalAnalysisPt, textualBasisPt (exegese), hermeneuticsPt e theologyNotePt."
            SchoolsAnalysisLens.CRITICAL ->
                "Foque prioritariamente em ANÁLISE CRÍTICA (Crítica Textual, Fontes, Formas, Redação, Literária/Narrativa, Sócio-Retórica, Pós-Colonial/Feminista e comparações com tradições confessionais), detalhando especialmente criticalAnalysisPt."
            SchoolsAnalysisLens.EXEGESIS ->
                "Foque prioritariamente em EXEGESE NO ORIGINAL (hebraico/aramaico ou grego), mostrando como diferentes escolas (Histórico-Gramatical, Reformada, Arminiana, Luterana, Católica, Ortodoxa, Pentecostal, Judaica/2º Templo e Crítica Literária) lêem léxico, morfologia e sintaxe — detalhando especialmente textualBasisPt."
            SchoolsAnalysisLens.HERMENEUTICS ->
                "Foque prioritariamente em ESCOLAS DE HERMENÊUTICA (Histórico-Gramatical, Alexandrina/Alegórica, Antioquena/Theoria, Canônica, TIS, Atos de Fala, Existencial, PaRDeS e Libertação), detalhando especialmente hermeneuticsPt e os pressupostos de cada método."
            SchoolsAnalysisLens.THEOLOGY ->
                "Foque prioritariamente em ESCOLAS TEOLÓGICAS E ESCATOLÓGICAS (Reformada, Arminiana/Wesleyana, Luterana, Católica, Ortodoxa, Pentecostal, Batista/Anabatista, Dispensacionalista, Neo-Ortodoxa, Libertação e Escatologia), detalhando especialmente theologyNotePt."
        }

        val prompt = buildString {
            appendLine("Faça uma análise comparada e imparcial deste versículo sob as ESCOLAS TEOLÓGICAS EM GERAL (análise crítica, exegese, hermenêutica e teológica).")
            appendLine("Eixo selecionado pelo leitor: ${lens.label} — ${lens.description}")
            appendLine("Referência: ${passage.bookNamePt} ${passage.chapter}:${verse.number}")
            appendLine("Seção canônica: ${passage.section.label}")
            appendLine("Idioma original: $languageName")
            if (verse.originalText.isNotBlank()) {
                appendLine("Texto original: ${verse.originalText}")
            }
            if (verse.transliteration.isNotBlank()) {
                appendLine("Transliteração: ${verse.transliteration}")
            }
            appendLine("Texto em Português (BR): ${verse.ptBrText}")
            if (wordsDump.isNotBlank()) {
                appendLine("Termos principais do versículo: $wordsDump")
            }
            appendLine()
            appendLine(lensInstruction)
            appendLine("Se o versículo não tratar diretamente de escatologia, explique com transparência em eschatologicalRelevancePt.")
        }

        val jsonString = runWithFallback(
            primary = primarySchoolsExegesisModel,
            fallback = fallbackSchoolsExegesisModel,
            primaryTimeoutMs = PHD_PRIMARY_TIMEOUT_MS,
            fallbackTimeoutMs = PHD_FALLBACK_TIMEOUT_MS
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("Resposta vazia ao gerar análise por escolas teológicas.")
        }

        val json = JSONObject(jsonString)
        val arr = json.optJSONArray("perspectives")
        val perspectives = mutableListOf<SchoolPerspective>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("schoolName", "").trim()
                val stance = obj.optString("stanceSummaryPt", "").trim()
                if (name.isEmpty() || stance.isEmpty()) continue
                perspectives.add(
                    SchoolPerspective(
                        schoolName = name,
                        category = obj.optString("category", "Teológica").trim().ifBlank { "Teológica" },
                        stanceSummaryPt = stance,
                        textualBasisPt = obj.optString("textualBasisPt", "").trim(),
                        keyRepresentativesPt = obj.optString("keyRepresentativesPt", "").trim(),
                        critiqueOrTensionPt = obj.optString("critiqueOrTensionPt", "").trim(),
                        criticalAnalysisPt = obj.optString("criticalAnalysisPt", "").trim(),
                        hermeneuticsPt = obj.optString("hermeneuticsPt", "").trim(),
                        theologyNotePt = obj.optString("theologyNotePt", "").trim()
                    )
                )
            }
        }

        if (perspectives.isEmpty()) {
            throw IllegalStateException("Não foi possível comparar as escolas teológicas para este versículo. Tente novamente.")
        }

        return SchoolsExegesis(
            reference = "${passage.bookNamePt} ${passage.chapter}:${verse.number}",
            generalConsensusPt = json.optString("generalConsensusPt", "").trim(),
            hermeneuticalNotePt = json.optString("hermeneuticalNotePt", "").trim(),
            eschatologicalRelevancePt = json.optString("eschatologicalRelevancePt", "").trim(),
            perspectives = perspectives,
            convergenceSummaryPt = json.optString("convergenceSummaryPt", "").trim(),
            lens = lens
        )
    }

    private val chapterTranslationSchema = Schema.obj(
        properties = mapOf(
            "verses" to Schema.array(
                description = "Lista de versículos traduzidos exatamente na mesma ordem e numeração do lote enviado",
                items = Schema.obj(
                    properties = mapOf(
                        "number" to Schema.integer(description = "Número exato do versículo"),
                        "ptBr" to Schema.string(description = "Tradução fiel, reverente e natural em Português do Brasil")
                    )
                )
            )
        )
    )

    private fun createTranslationModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    """
                    Você é um tradutor bíblico e erudito em literatura judaica do Segundo Templo, Septuaginta (grego) e cristianismo primitivo.
                    Traduza fielmente cada versículo fornecido para Português do Brasil (PT-BR) claro, natural e reverente, no estilo clássico das traduções bíblicas em português.
                    Regras obrigatórias:
                    - Mantenha a numeração EXATA de cada versículo enviado.
                    - Não omita, não resuma e não adicione comentários, notas ou explicações.
                    - Se houver texto em grego original sem inglês, traduza diretamente do grego antigo.
                    - Padronize nomes próprios bíblicos em português (ex.: Enoque, Abraão, Isaque, Jacó, Moisés, Davi, Salomão, Baruque, Judá, Jerusalém, Senhor).
                    """.trimIndent()
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = chapterTranslationSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val fastTranslationModel by lazy {
        createTranslationModel(modelName = FALLBACK_MODEL, level = ThinkingLevel.MINIMAL)
    }

    private val accurateTranslationModel by lazy {
        createTranslationModel(modelName = PRIMARY_MODEL, level = ThinkingLevel.LOW)
    }

    suspend fun translateChapterToPtBr(
        passage: Passage,
        existing: Map<Int, String> = emptyMap(),
        onProgress: suspend (translated: Int, total: Int, partialMap: Map<Int, String>) -> Unit = { _, _, _ -> }
    ): Map<Int, String> {
        val result = existing.toMutableMap()
        val pending = passage.verses.filter { v ->
            !result.containsKey(v.number) && (
                (v.ptBrText.isNotBlank() && !v.ptBrText.startsWith("(Texto original grego")) ||
                    v.originalText.isNotBlank()
                )
        }
        val total = passage.verses.size
        if (pending.isEmpty()) {
            onProgress(result.size, total, result.toMap())
            return result.toMap()
        }

        val chunkSize = 20
        val chunks = pending.chunked(chunkSize)
        for (chunk in chunks) {
            currentCoroutineContext().ensureActive()
            val prompt = buildString {
                appendLine("Livro: ${passage.bookNamePt} — Capítulo ${passage.chapter} (${passage.section.label})")
                appendLine("Traduza TODOS os ${chunk.size} versículos abaixo para Português do Brasil (PT-BR):")
                appendLine()
                chunk.forEach { v ->
                    val sourceText = if (v.ptBrText.isNotBlank() &&
                        v.ptBrText != "—" &&
                        !v.ptBrText.startsWith("(Texto original grego")
                    ) {
                        v.ptBrText
                    } else {
                        v.originalText
                    }
                    appendLine("[${v.number}] $sourceText")
                }
            }
            val jsonString = runWithFallback(
                primary = fastTranslationModel,
                fallback = accurateTranslationModel,
                primaryTimeoutMs = 30_000L,
                fallbackTimeoutMs = 45_000L
            ) { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { c ->
                    buffer.append(c.text.orEmpty())
                }
                buffer.toString()
            }
            if (jsonString.isNotBlank()) {
                val arr = JSONObject(jsonString).optJSONArray("verses")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val num = obj.optInt("number", -1)
                        val pt = obj.optString("ptBr", "").trim()
                        if (num > 0 && pt.isNotEmpty()) {
                            result[num] = pt
                        }
                    }
                }
            }
            onProgress(result.size.coerceAtMost(total), total, result.toMap())
        }
        return result.toMap()
    }
}

