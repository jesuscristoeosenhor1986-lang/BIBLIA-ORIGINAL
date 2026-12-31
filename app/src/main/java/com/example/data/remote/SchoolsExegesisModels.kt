package com.example.data.remote

enum class SchoolsAnalysisLens(
    val label: String,
    val shortLabel: String,
    val description: String
) {
    ALL(
        label = "Geral (4 eixos)",
        shortLabel = "Geral",
        description = "Análise crítica, exegese, hermenêutica e síntese teológica integradas"
    ),
    CRITICAL(
        label = "Análise Crítica",
        shortLabel = "Crítica",
        description = "Crítica textual, fontes, forma, redação, literária e sócio-retórica"
    ),
    EXEGESIS(
        label = "Exegese",
        shortLabel = "Exegese",
        description = "Base lexical, morfológica e sintática no original hebraico ou grego"
    ),
    HERMENEUTICS(
        label = "Hermenêutica",
        shortLabel = "Hermenêutica",
        description = "Pressupostos, regras interpretativas e atualização do sentido"
    ),
    THEOLOGY(
        label = "Teológica",
        shortLabel = "Teológica",
        description = "Doutrina, tradição confessional e impacto histórico-redentivo"
    )
}

data class SchoolPerspective(
    val schoolName: String,
    val category: String,
    val stanceSummaryPt: String,
    val textualBasisPt: String,
    val keyRepresentativesPt: String,
    val critiqueOrTensionPt: String,
    val criticalAnalysisPt: String = "",
    val hermeneuticsPt: String = "",
    val theologyNotePt: String = ""
)

data class SchoolsExegesis(
    val reference: String,
    val generalConsensusPt: String,
    val hermeneuticalNotePt: String,
    val eschatologicalRelevancePt: String,
    val perspectives: List<SchoolPerspective>,
    val convergenceSummaryPt: String,
    val lens: SchoolsAnalysisLens = SchoolsAnalysisLens.ALL
) {
    fun toShareableText(): String = buildString {
        appendLine("EXEGESE POR ESCOLAS TEOLÓGICAS, HERMENÊUTICAS, CRÍTICAS E GERAIS (${lens.label}) — $reference")
        appendLine()
        if (generalConsensusPt.isNotBlank()) {
            appendLine("CONSENSO GERAL (HISTÓRICO-GRAMATICAL):")
            appendLine(generalConsensusPt)
            appendLine()
        }
        if (hermeneuticalNotePt.isNotBlank()) {
            appendLine("EIXO HERMENÊUTICO E CRÍTICO DO DEBATE:")
            appendLine(hermeneuticalNotePt)
            appendLine()
        }
        if (eschatologicalRelevancePt.isNotBlank()) {
            appendLine("RELEVÂNCIA ESCATOLÓGICA:")
            appendLine(eschatologicalRelevancePt)
            appendLine()
        }
        perspectives.forEach { p ->
            appendLine("== ${p.schoolName.uppercase()} [${p.category}] ==")
            if (p.stanceSummaryPt.isNotBlank()) {
                appendLine(p.stanceSummaryPt)
            }
            if (p.criticalAnalysisPt.isNotBlank()) {
                appendLine("  Análise crítica: ${p.criticalAnalysisPt}")
            }
            if (p.textualBasisPt.isNotBlank()) {
                appendLine("  Exegese / Base textual: ${p.textualBasisPt}")
            }
            if (p.hermeneuticsPt.isNotBlank()) {
                appendLine("  Hermenêutica: ${p.hermeneuticsPt}")
            }
            if (p.theologyNotePt.isNotBlank()) {
                appendLine("  Síntese teológica: ${p.theologyNotePt}")
            }
            if (p.keyRepresentativesPt.isNotBlank()) {
                appendLine("  Referências/autores: ${p.keyRepresentativesPt}")
            }
            if (p.critiqueOrTensionPt.isNotBlank()) {
                appendLine("  Tensão/contraponto: ${p.critiqueOrTensionPt}")
            }
            appendLine()
        }
        if (convergenceSummaryPt.isNotBlank()) {
            appendLine("SÍNTESE COMPARATIVA (CONVERGÊNCIA E DIVERGÊNCIA):")
            appendLine(convergenceSummaryPt)
        }
    }.trim()
}
