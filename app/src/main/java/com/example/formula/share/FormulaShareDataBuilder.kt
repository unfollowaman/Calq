package com.example.formula.share

import com.example.data.catalog.FormulaEntry
import com.example.data.catalog.FormulaInputSchema
import com.example.data.catalog.SolverMode
import com.example.data.catalog.UnitDimension
import com.example.formula.FormulaCalculationResult
import com.example.formula.FormulaMathHelpers
import com.example.formula.FormulaSolverRegistry
import com.example.formula.FormulaUnitSupport
import com.example.formula.OutputItem
import com.example.formula.SolverValue
import com.example.viewmodel.FormulaCalculatorState
import kotlin.math.abs

/**
 * Pure Kotlin builder that turns a [FormulaEntry] and optional [FormulaCalculatorState]
 * into an immutable [FormulaShareCardData] ready for offscreen rendering.
 *
 * Strictly guarantees:
 * - [FormulaCardVariant.CALCULATED] is emitted ONLY when a valid, non-empty
 *   [FormulaCalculationResult.Success] exists for the exact matching formula and active mode.
 * - Reference-only, incomplete, cleared, invalid, or error states ALWAYS emit
 *   [FormulaCardVariant.REFERENCE].
 * - Units and typed [SolverValue] representations are preserved accurately.
 */
object FormulaShareDataBuilder {

    private const val MAX_LIST_PREVIEW_ITEMS = 12
    private const val MAX_PAIRED_PREVIEW_ROWS = 8
    private const val MAX_REFERENCE_VARIABLES = 14
    private const val MAX_REFERENCE_CONDITIONS = 6

    fun build(
        formula: FormulaEntry,
        calculatorState: FormulaCalculatorState?
    ): FormulaShareCardData {
        val isExecutable = FormulaSolverRegistry.isExecutable(formula.id)
        val hasMatchingSuccess = calculatorState != null &&
            isExecutable &&
            calculatorState.formulaId == formula.id &&
            calculatorState.spec != null &&
            calculatorState.activeMode != null &&
            calculatorState.result is FormulaCalculationResult.Success &&
            calculatorState.result.outputs.isNotEmpty()

        val safeSlug = formula.id.lowercase().replace(Regex("[^a-z0-9_]+"), "_").trim('_').ifEmpty { "formula" }
        val constantsText = formula.constants.filter { !it.isUserEditable }.map { c ->
            val unitSuffix = c.unit?.let { " $it" }.orEmpty()
            "${c.symbol} = ${FormulaMathHelpers.formatDouble(c.value)}$unitSuffix"
        }

        return if (hasMatchingSuccess) {
            buildCalculatedCard(
                formula = formula,
                state = calculatorState!!,
                mode = calculatorState.activeMode!!,
                result = calculatorState.result as FormulaCalculationResult.Success,
                safeSlug = safeSlug,
                constantsText = constantsText
            )
        } else {
            buildReferenceCard(
                formula = formula,
                isExecutable = isExecutable,
                safeSlug = safeSlug,
                constantsText = constantsText
            )
        }
    }

    private fun buildReferenceCard(
        formula: FormulaEntry,
        isExecutable: Boolean,
        safeSlug: String,
        constantsText: List<String>
    ): FormulaShareCardData {
        val variables = formula.variables
            .take(MAX_REFERENCE_VARIABLES)
            .map { v ->
                ExportVariableItem(
                    symbol = v.symbol,
                    description = v.description,
                    unit = v.unit
                )
            }
        val extraVarCount = (formula.variables.size - variables.size).coerceAtLeast(0)
        val finalVars = if (extraVarCount > 0) {
            variables + ExportVariableItem(
                symbol = "+$extraVarCount",
                description = "Additional variables defined in CALQ."
            )
        } else {
            variables
        }

        val conditions = formula.conditions.filter { it.isNotBlank() }.take(MAX_REFERENCE_CONDITIONS)
        val specialCases = formula.specialCases.filter { it.isNotBlank() }.take(4)

        return FormulaShareCardData(
            formulaId = formula.id,
            categoryName = formula.category.displayName,
            title = formula.name,
            displayExpression = formula.expression,
            variant = FormulaCardVariant.REFERENCE,
            isInteractive = isExecutable,
            variables = finalVars,
            explanation = formula.explanation.trim(),
            unitsSummary = formula.units?.takeIf { it.isNotBlank() },
            conditions = conditions,
            specialCases = specialCases,
            constants = constantsText,
            suggestedFileName = "CALQ_${safeSlug}_reference.png",
            shareSubject = "${formula.name} — CALQ Formula Reference"
        )
    }

    private fun buildCalculatedCard(
        formula: FormulaEntry,
        state: FormulaCalculatorState,
        mode: SolverMode,
        result: FormulaCalculationResult.Success,
        safeSlug: String,
        constantsText: List<String>
    ): FormulaShareCardData {
        val supportsUnits = state.spec?.supportsUnitConversion == true
        val inputs = extractInputs(mode, state, supportsUnits)
        val outputs = result.outputs.map { formatOutputItem(it) }
        val showModeLabel = (state.spec?.modes?.size ?: 0) > 1
        val modeLabel = if (showModeLabel) mode.label else null
        val angleLabel = if (mode.requiresAngleUnit) state.angleUnit.label else null

        val steps = buildSubstitutionSteps(
            formula = formula,
            mode = mode,
            state = state,
            inputs = inputs,
            outputs = outputs,
            supportsUnits = supportsUnits
        )

        val variables = formula.variables
            .filter { v ->
                mode.inputs.any { it.variableId == v.id } ||
                    result.outputs.any { it.variableId == v.id }
            }
            .take(8)
            .map { ExportVariableItem(symbol = it.symbol, description = it.description, unit = it.unit) }

        return FormulaShareCardData(
            formulaId = formula.id,
            categoryName = formula.category.displayName,
            title = formula.name,
            displayExpression = formula.expression,
            variant = FormulaCardVariant.CALCULATED,
            isInteractive = true,
            modeLabel = modeLabel,
            angleUnitLabel = angleLabel,
            variables = variables,
            explanation = formula.shortDescription.trim(),
            unitsSummary = formula.units?.takeIf { it.isNotBlank() },
            constants = constantsText,
            inputs = inputs,
            outputs = outputs,
            steps = steps,
            warnings = result.warnings.filter { it.isNotBlank() }.take(3),
            suggestedFileName = "CALQ_${safeSlug}_result.png",
            shareSubject = "${formula.name} Result — CALQ"
        )
    }

    private fun extractInputs(
        mode: SolverMode,
        state: FormulaCalculatorState,
        supportsUnits: Boolean
    ): List<ExportInputItem> {
        val list = mutableListOf<ExportInputItem>()
        for (input in mode.inputs) {
            when (input) {
                is FormulaInputSchema.Scalar -> {
                    val raw = state.scalarInputs[input.variableId].orEmpty().trim()
                    val displayValue = when {
                        raw.isNotEmpty() -> normalizeNumericDisplay(raw)
                        input.defaultConstant != null -> FormulaMathHelpers.formatDouble(input.defaultConstant)
                        else -> continue
                    }
                    val unit = if (raw.isEmpty() && input.defaultConstant != null && supportsUnits && input.dimension != UnitDimension.NONE) {
                        FormulaUnitSupport.baseUnitId(input.dimension)
                            ?.let { FormulaUnitSupport.symbolFor(input.dimension, it).takeIf(String::isNotBlank) }
                            ?: input.unitLabel?.takeIf { it.isNotBlank() }
                    } else {
                        resolveInputUnit(input, state, supportsUnits)
                    }
                    list += ExportInputItem(
                        symbol = input.symbol,
                        label = input.label,
                        valueText = displayValue,
                        unit = unit
                    )
                }
                is FormulaInputSchema.CoordinatePoint -> {
                    val parts = input.components.mapNotNull { comp ->
                        val raw = state.scalarInputs[comp.variableId].orEmpty().trim()
                        if (raw.isEmpty()) null else normalizeNumericDisplay(raw)
                    }
                    if (parts.isNotEmpty()) {
                        list += ExportInputItem(
                            symbol = input.symbol,
                            label = input.label,
                            valueText = "(${parts.joinToString(", ")})"
                        )
                    }
                }
                is FormulaInputSchema.NumberList -> {
                    val values = state.listInputs[input.variableId]
                        .orEmpty()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { normalizeNumericDisplay(it) }
                    if (values.isNotEmpty()) {
                        val shown = values.take(MAX_LIST_PREVIEW_ITEMS)
                        val suffix = if (values.size > shown.size) ", … (${values.size} values)" else ""
                        list += ExportInputItem(
                            symbol = input.symbol,
                            label = "${input.label} (n = ${values.size})",
                            valueText = "[${shown.joinToString(", ")}$suffix]"
                        )
                    }
                }
                is FormulaInputSchema.PairedList -> {
                    val rows = state.pairedInputs[input.variableId]
                        .orEmpty()
                        .filter { it.xText.isNotBlank() && it.yText.isNotBlank() }
                    if (rows.isNotEmpty()) {
                        val shown = rows.take(MAX_PAIRED_PREVIEW_ROWS)
                            .map { "(${normalizeNumericDisplay(it.xText.trim())}, ${normalizeNumericDisplay(it.yText.trim())})" }
                        val suffix = if (rows.size > shown.size) ", … (${rows.size} pairs)" else ""
                        list += ExportInputItem(
                            symbol = "${input.xLabel}/${input.yLabel}",
                            label = "${input.label} (${rows.size} pairs)",
                            valueText = shown.joinToString(", ") + suffix
                        )
                    }
                }
            }
        }
        return list
    }

    private fun resolveInputUnit(
        input: FormulaInputSchema.Scalar,
        state: FormulaCalculatorState,
        supportsUnits: Boolean
    ): String? {
        if (input.requiresAngleUnit) return state.angleUnit.symbol
        if (supportsUnits && input.dimension != UnitDimension.NONE) {
            val selectedId = state.inputUnits[input.variableId]
            if (selectedId != null) {
                return FormulaUnitSupport.symbolFor(input.dimension, selectedId).takeIf { it.isNotBlank() }
            }
        }
        return input.unitLabel?.takeIf { it.isNotBlank() }
    }

    private fun normalizeNumericDisplay(raw: String): String {
        val cleaned = raw.trim().replace('−', '-')
        val parsed = FormulaMathHelpers.parseStrictNumber(cleaned)
        return if (parsed != null) FormulaMathHelpers.formatDouble(parsed) else cleaned
    }

    internal fun formatOutputItem(item: OutputItem): ExportOutputItem {
        return when (val v = item.value) {
            is SolverValue.RootSet -> {
                val rootsText = v.roots.joinToString(", ") { formatSolverValue(it) }
                ExportOutputItem(
                    symbol = item.symbol,
                    label = item.label,
                    valueText = rootsText.ifEmpty { v.classification },
                    unit = item.unit?.takeIf { it.isNotBlank() },
                    note = item.note,
                    classification = v.classification
                )
            }
            else -> ExportOutputItem(
                symbol = item.symbol,
                label = item.label,
                valueText = formatSolverValue(v),
                unit = item.unit?.takeIf { it.isNotBlank() },
                note = item.note
            )
        }
    }

    fun formatSolverValue(value: SolverValue): String = when (value) {
        is SolverValue.Scalar -> FormulaMathHelpers.formatDouble(value.value)
        is SolverValue.ExactInteger -> {
            val exact = value.value.toString()
            if (exact.length <= 24) exact
            else value.approxDouble?.let { "${FormulaMathHelpers.formatDouble(it)} (${exact.length} digits)" }
                ?: "${exact.take(10)}… (${exact.length} digits)"
        }
        is SolverValue.Complex -> FormulaMathHelpers.formatComplex(value.real, value.imaginary)
        is SolverValue.Point2D ->
            "(${FormulaMathHelpers.formatDouble(value.x)}, ${FormulaMathHelpers.formatDouble(value.y)})"
        is SolverValue.Point3D ->
            "(${FormulaMathHelpers.formatDouble(value.x)}, ${FormulaMathHelpers.formatDouble(value.y)}, ${FormulaMathHelpers.formatDouble(value.z)})"
        is SolverValue.MultiScalar -> value.values.entries.joinToString(" · ") { (k, num) ->
            "$k = ${FormulaMathHelpers.formatDouble(num)}"
        }
        is SolverValue.RootSet -> {
            val roots = value.roots.joinToString(", ") { formatSolverValue(it) }
            if (roots.isEmpty()) value.classification else "${value.classification}: $roots"
        }
        is SolverValue.TextLabel -> value.text
    }

    private fun buildSubstitutionSteps(
        formula: FormulaEntry,
        mode: SolverMode,
        state: FormulaCalculatorState,
        inputs: List<ExportInputItem>,
        outputs: List<ExportOutputItem>,
        supportsUnits: Boolean
    ): List<ExportStepItem> {
        fun scalarText(varId: String): String? {
            val raw = state.scalarInputs[varId].orEmpty().trim()
            if (raw.isEmpty()) return null
            val num = FormulaMathHelpers.parseStrictNumber(raw) ?: return raw
            return wrapNeg(FormulaMathHelpers.formatDouble(num), num < 0)
        }

        fun scalarRaw(varId: String): String? {
            val raw = state.scalarInputs[varId].orEmpty().trim()
            if (raw.isEmpty()) return null
            val num = FormulaMathHelpers.parseStrictNumber(raw) ?: return raw
            return FormulaMathHelpers.formatDouble(num)
        }

        fun inputUnitSuffix(varId: String, dim: UnitDimension): String {
            if (!supportsUnits || dim == UnitDimension.NONE) return ""
            val id = state.inputUnits[varId] ?: return ""
            val sym = FormulaUnitSupport.symbolFor(dim, id)
            return if (sym.isNotBlank()) " $sym" else ""
        }

        val steps = mutableListOf<ExportStepItem>()

        when (formula.id) {
            "geo_pythagorean" -> when (mode.modeId) {
                "solve_hypotenuse" -> {
                    val a = scalarText("leg_a")
                    val b = scalarText("leg_b")
                    val ua = inputUnitSuffix("leg_a", UnitDimension.LENGTH)
                    val ub = inputUnitSuffix("leg_b", UnitDimension.LENGTH)
                    if (a != null && b != null) {
                        steps += ExportStepItem("Substitute", "c = √(($a$ua)² + ($b$ub)²)")
                    }
                }
                "solve_leg_a" -> {
                    val c = scalarText("hyp_c")
                    val b = scalarText("leg_b")
                    val uc = inputUnitSuffix("hyp_c", UnitDimension.LENGTH)
                    val ub = inputUnitSuffix("leg_b", UnitDimension.LENGTH)
                    if (c != null && b != null) {
                        steps += ExportStepItem("Substitute", "a = √(($c$uc)² − ($b$ub)²)")
                    }
                }
                "solve_leg_b" -> {
                    val c = scalarText("hyp_c")
                    val a = scalarText("leg_a")
                    val uc = inputUnitSuffix("hyp_c", UnitDimension.LENGTH)
                    val ua = inputUnitSuffix("leg_a", UnitDimension.LENGTH)
                    if (c != null && a != null) {
                        steps += ExportStepItem("Substitute", "b = √(($c$uc)² − ($a$ua)²)")
                    }
                }
            }
            "geo_triangle_area" -> {
                val b = scalarRaw("base_b")
                val h = scalarRaw("height_h")
                if (b != null && h != null) {
                    val ub = inputUnitSuffix("base_b", UnitDimension.LENGTH)
                    val uh = inputUnitSuffix("height_h", UnitDimension.LENGTH)
                    steps += ExportStepItem("Substitute", "A = ½ × $b$ub × $h$uh")
                }
            }
            "geo_heron" -> {
                val a = scalarRaw("side_a")
                val b = scalarRaw("side_b")
                val c = scalarRaw("side_c")
                if (a != null && b != null && c != null) {
                    val av = FormulaMathHelpers.parseStrictNumber(a)
                    val bv = FormulaMathHelpers.parseStrictNumber(b)
                    val cv = FormulaMathHelpers.parseStrictNumber(c)
                    steps += ExportStepItem("Sides", "a = $a, b = $b, c = $c")
                    if (av != null && bv != null && cv != null) {
                        val s = 0.5 * (av + bv + cv)
                        steps += ExportStepItem("Semi-perimeter", "s = ${FormulaMathHelpers.formatDouble(s)}")
                    }
                }
            }
            "geo_circle_area" -> {
                val r = scalarText("radius_r")
                val ur = inputUnitSuffix("radius_r", UnitDimension.LENGTH)
                if (r != null) {
                    steps += ExportStepItem("Substitute", "A = π × ($r$ur)²")
                }
            }
            "geo_circle_circumference" -> {
                val r = scalarRaw("radius_r")
                val ur = inputUnitSuffix("radius_r", UnitDimension.LENGTH)
                if (r != null) {
                    steps += ExportStepItem("Substitute", "C = 2 × π × $r$ur")
                }
            }
            "alg_quadratic" -> {
                val a = scalarRaw("coeff_a")
                val b = scalarRaw("coeff_b")
                val c = scalarRaw("coeff_c")
                if (a != null && b != null && c != null) {
                    val aNum = FormulaMathHelpers.parseStrictNumber(a)
                    val bNum = FormulaMathHelpers.parseStrictNumber(b)
                    val cNum = FormulaMathHelpers.parseStrictNumber(c)
                    val aTerm = when (aNum) {
                        1.0 -> "x²"
                        -1.0 -> "−x²"
                        else -> "${a}x²"
                    }
                    val bTerm = formatSignedTerm(bNum, "x", b)
                    val cTerm = formatSignedConst(cNum, c)
                    steps += ExportStepItem("Equation", "$aTerm $bTerm $cTerm = 0")
                    val disc = outputs.firstOrNull { it.symbol == "Δ" }
                    if (disc != null) {
                        steps += ExportStepItem("Discriminant", "Δ = b² − 4ac = ${disc.formattedValue()}")
                    }
                }
            }
            "fin_simple_interest" -> {
                val p = scalarRaw("principal_p")
                val r = scalarRaw("rate_r_pct")
                val t = scalarRaw("time_t")
                if (p != null && r != null && t != null) {
                    val rDec = FormulaMathHelpers.parseStrictNumber(r)?.div(100.0)
                    val rText = rDec?.let { FormulaMathHelpers.formatDouble(it) } ?: "$r%"
                    steps += ExportStepItem("Substitute", "I = $p × $rText × $t")
                }
            }
            "fin_compound_interest" -> {
                val p = scalarRaw("principal_p")
                val r = scalarRaw("rate_r_pct")
                val n = scalarRaw("periods_n")
                val t = scalarRaw("time_t")
                if (p != null && r != null && n != null && t != null) {
                    val rDec = FormulaMathHelpers.parseStrictNumber(r)?.div(100.0)
                    val rText = rDec?.let { FormulaMathHelpers.formatDouble(it) } ?: "$r%"
                    steps += ExportStepItem("Substitute", "A = $p × (1 + $rText/$n)^($n × $t)")
                }
            }
            "fin_continuous_compound" -> {
                val p = scalarRaw("principal_p")
                val r = scalarRaw("rate_r_pct")
                val t = scalarRaw("time_t")
                if (p != null && r != null && t != null) {
                    val rDec = FormulaMathHelpers.parseStrictNumber(r)?.div(100.0)
                    val rText = rDec?.let { FormulaMathHelpers.formatDouble(it) } ?: "$r%"
                    steps += ExportStepItem("Substitute", "A = $p × e^($rText × $t)")
                }
            }
            "phys_kinetic" -> {
                val m = scalarRaw("mass_m")
                val v = scalarText("speed_v")
                val um = inputUnitSuffix("mass_m", UnitDimension.MASS)
                val uv = inputUnitSuffix("speed_v", UnitDimension.SPEED)
                if (m != null && v != null) {
                    steps += ExportStepItem("Substitute", "KE = ½ × $m$um × ($v$uv)²")
                }
            }
            "phys_potential" -> {
                val m = scalarRaw("mass_m")
                val g = scalarRaw("const_g") ?: FormulaMathHelpers.formatDouble(FormulaMathHelpers.STANDARD_GRAVITY)
                val h = scalarRaw("height_h")
                val um = inputUnitSuffix("mass_m", UnitDimension.MASS)
                val ug = inputUnitSuffix("const_g", UnitDimension.ACCELERATION)
                val uh = inputUnitSuffix("height_h", UnitDimension.LENGTH)
                if (m != null && h != null) {
                    steps += ExportStepItem("Substitute", "PE = $m$um × $g$ug × $h$uh")
                }
            }
            "phys_power" -> if (mode.modeId == "work_over_time") {
                val w = scalarRaw("work_w")
                val t = scalarRaw("time_t")
                val uw = inputUnitSuffix("work_w", UnitDimension.ENERGY)
                val ut = inputUnitSuffix("time_t", UnitDimension.TIME)
                if (w != null && t != null) {
                    steps += ExportStepItem("Substitute", "P = $w$uw ÷ $t$ut")
                }
            }
            "coord_distance" -> {
                val x1 = scalarRaw("x1")
                val y1 = scalarRaw("y1")
                val x2 = scalarRaw("x2")
                val y2 = scalarRaw("y2")
                if (x1 != null && y1 != null && x2 != null && y2 != null) {
                    steps += ExportStepItem("Substitute", "d = √(($x2 − $x1)² + ($y2 − $y1)²)")
                }
            }
            "coord_distance_3d" -> {
                val x1 = scalarRaw("x1")
                val y1 = scalarRaw("y1")
                val z1 = scalarRaw("z1")
                val x2 = scalarRaw("x2")
                val y2 = scalarRaw("y2")
                val z2 = scalarRaw("z2")
                if (x1 != null && y1 != null && z1 != null && x2 != null && y2 != null && z2 != null) {
                    steps += ExportStepItem("Substitute", "d = √(($x2−$x1)² + ($y2−$y1)² + ($z2−$z1)²)")
                }
            }
            "coord_slope" -> {
                val x1 = scalarRaw("x1")
                val y1 = scalarRaw("y1")
                val x2 = scalarRaw("x2")
                val y2 = scalarRaw("y2")
                if (x1 != null && y1 != null && x2 != null && y2 != null) {
                    steps += ExportStepItem("Substitute", "m = ($y2 − $y1) ÷ ($x2 − $x1)")
                }
            }
        }

        // Fallback: if no bespoke substitution exists for this mode, show a clean mode + evaluated summary
        if (steps.isEmpty() && inputs.isNotEmpty() && outputs.isNotEmpty()) {
            val inlineInputs = inputs.joinToString(", ") { "${it.symbol} = ${it.formattedWithUnit()}" }
            if (inlineInputs.length <= 120) {
                steps += ExportStepItem("Evaluate", inlineInputs)
            }
        }

        // Add explicit final evaluation summary when there is a single clean primary output
        if (outputs.isNotEmpty()) {
            val primary = outputs.first()
            steps += ExportStepItem("Result", "${primary.symbol} = ${primary.formattedValue()}")
        }

        return steps
    }

    private fun wrapNeg(text: String, isNegative: Boolean): String = if (isNegative) "($text)" else text

    private fun formatSignedTerm(num: Double?, varSym: String, fallback: String): String {
        if (num == null) return "+ $fallback$varSym"
        val sign = if (num < 0) "−" else "+"
        return "$sign ${FormulaMathHelpers.formatDouble(abs(num))}$varSym"
    }

    private fun formatSignedConst(num: Double?, fallback: String): String {
        if (num == null) return "+ $fallback"
        val sign = if (num < 0) "−" else "+"
        return "$sign ${FormulaMathHelpers.formatDouble(abs(num))}"
    }
}
