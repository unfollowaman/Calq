package com.example.formula.share

/**
 * Distinguishes the two supported exported formula card variants.
 * A [CALCULATED] card is generated strictly from a live, valid
 * `FormulaCalculationResult.Success` matching the active formula and mode.
 */
enum class FormulaCardVariant(val badgeLabel: String) {
    REFERENCE("REFERENCE CARD"),
    CALCULATED("CALCULATED RESULT")
}

/**
 * Variable symbol, plain-language meaning, and optional unit for a reference card.
 */
data class ExportVariableItem(
    val symbol: String,
    val description: String,
    val unit: String? = null
)

/**
 * Formatted user-supplied input value captured at export time.
 */
data class ExportInputItem(
    val symbol: String,
    val label: String,
    val valueText: String,
    val unit: String? = null
) {
    fun formattedWithUnit(): String =
        if (!unit.isNullOrBlank()) "$valueText $unit" else valueText
}

/**
 * Formatted typed calculation output preserved with units and optional interpretation note.
 */
data class ExportOutputItem(
    val symbol: String,
    val label: String,
    val valueText: String,
    val unit: String? = null,
    val note: String? = null,
    val classification: String? = null
) {
    fun formattedValue(): String =
        if (!unit.isNullOrBlank()) "$valueText $unit" else valueText
}

/**
 * Concise substitution or evaluation step rendered on a calculated card.
 */
data class ExportStepItem(
    val label: String,
    val expression: String
)

/**
 * Immutable, platform-independent snapshot consumed by the offscreen PNG card renderer.
 * Always reflects real catalogue and calculator state — never scraped from UI text.
 */
data class FormulaShareCardData(
    val formulaId: String,
    val categoryName: String,
    val title: String,
    val displayExpression: String,
    val variant: FormulaCardVariant,
    val isInteractive: Boolean,
    val modeLabel: String? = null,
    val angleUnitLabel: String? = null,
    val variables: List<ExportVariableItem> = emptyList(),
    val explanation: String = "",
    val unitsSummary: String? = null,
    val conditions: List<String> = emptyList(),
    val specialCases: List<String> = emptyList(),
    val constants: List<String> = emptyList(),
    val inputs: List<ExportInputItem> = emptyList(),
    val outputs: List<ExportOutputItem> = emptyList(),
    val steps: List<ExportStepItem> = emptyList(),
    val warnings: List<String> = emptyList(),
    val suggestedFileName: String,
    val shareSubject: String
)
