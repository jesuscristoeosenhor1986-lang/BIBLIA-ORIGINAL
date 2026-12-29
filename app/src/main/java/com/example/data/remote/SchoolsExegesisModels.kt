package com.example.data.remote

data class SchoolPerspective(
    val schoolName: String,
    val category: String,
    val stanceSummaryPt: String,
    val textualBasisPt: String,
    val keyRepresentativesPt: String,
    val critiqueOrTensionPt: String
)

data class SchoolsExegesis(
    val reference: String,
    val generalConsensusPt: String,
    val hermeneuticalNotePt: String,
    val eschatologicalRelevancePt: String,
    val perspectives: List<SchoolPerspective>,
    val convergenceSummaryPt: String
) {
    fun toShareableText(): String = buildString {
        appendLine("EXEGESE POR ESCOLAS TEOLÓGICAS, ESCATOLÓGICAS E GERAIS — $reference")
        appendLine()
        if (generalConsensusPt.isNotBlank()) {
            appendLine("CONSENSO GERAL (HISTÓRICO-GRAMATICAL):")
            appendLine(generalConsensusPt)
            appendLine()
        }
        if (hermeneuticalNotePt.isNotBlank()) {
            appendLine("EIXO HERMENÊUTICO DO DEBATE:")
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
            if (p.textualBasisPt.isNotBlank()) {
                appendLine("  Base textual: ${p.textualBasisPt}")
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
