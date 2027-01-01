package com.example.ui.formula

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.formula.examples.ExampleDifficulty
import com.example.formula.examples.FormulaWorkedExample
import com.example.formula.examples.WorkedExampleStep
import com.example.ui.components.CalqChip
import com.example.ui.components.TypesetMathText
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors

/**
 * Reusable collapsible Worked Examples section rendered inside Formula Library detail screen.
 * Preserves CALQ's warm editorial Material 3 aesthetic across light, dark, narrow, and large-font modes.
 */
@Composable
fun WorkedExamplesSection(
    examples: List<FormulaWorkedExample>,
    isExpanded: Boolean,
    selectedExampleId: String?,
    lastLoadedExampleId: String?,
    reducedMotion: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectExample: (String) -> Unit,
    onTryExample: ((FormulaWorkedExample) -> Unit)?,
    modifier: Modifier = Modifier
) {
    if (examples.isEmpty()) return

    val colors = LocalCalqColors.current
    val activeExample = examples.firstOrNull { it.id == selectedExampleId } ?: examples.first()
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(durationMillis = if (reducedMotion) 0 else CalqMotion.microDurationMs),
        label = "workedExamplesChevron"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("worked_examples_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "WORKED EXAMPLES",
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )

        Surface(
            shape = CalqShapes.md,
            color = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest,
            border = BorderStroke(CalqSpacing.divider, if (isExpanded) colors.gridBorder else colors.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header / Expand-Collapse Toggle (min 48dp touch target)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = CalqSpacing.touchTarget)
                        .clickable(onClick = onToggleExpanded)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("worked_examples_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CalqShapes.default)
                            .background(colors.primaryContainer.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (activeExample.isConceptualOnly) {
                                Icons.AutoMirrored.Outlined.MenuBook
                            } else {
                                Icons.Outlined.Lightbulb
                            },
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (examples.size == 1) {
                                "1 worked example"
                            } else {
                                "${examples.size} worked examples"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                        Text(
                            text = activeExample.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = if (isExpanded) "Collapse worked examples" else "Expand worked examples",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = if (reducedMotion) EnterTransition.None else {
                        expandVertically(tween(CalqMotion.enterDurationMs)) + fadeIn(tween(CalqMotion.enterDurationMs))
                    },
                    exit = if (reducedMotion) ExitTransition.None else {
                        shrinkVertically(tween(CalqMotion.exitDurationMs)) + fadeOut(tween(CalqMotion.exitDurationMs))
                    }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(thickness = CalqSpacing.divider, color = colors.outlineVariant)

                        if (examples.size > 1) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .elasticOverscroll(Orientation.Horizontal, maxStretch = 36.dp)
                                    .horizontalScroll(rememberScrollState())
                                    .testTag("worked_examples_switcher"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                examples.forEach { ex ->
                                    CalqChip(
                                        label = ex.title,
                                        selected = ex.id == activeExample.id,
                                        onClick = { onSelectExample(ex.id) },
                                        modifier = Modifier.testTag("worked_example_chip_${ex.id}")
                                    )
                                }
                            }
                        }

                        WorkedExampleCard(
                            example = activeExample,
                            isLoaded = lastLoadedExampleId == activeExample.id,
                            onTryExample = if (!activeExample.isConceptualOnly) onTryExample else null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkedExampleCard(
    example: FormulaWorkedExample,
    isLoaded: Boolean,
    onTryExample: ((FormulaWorkedExample) -> Unit)?
) {
    val colors = LocalCalqColors.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worked_example_card_${example.id}"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title + Metadata Badges
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = example.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            ) {
                DifficultyBadge(difficulty = example.difficulty)

                if (example.isConceptualOnly) {
                    Surface(
                        shape = CalqShapes.full,
                        color = colors.surfaceContainer,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                        modifier = Modifier.testTag("worked_example_conceptual_badge")
                    ) {
                        Text(
                            text = "Conceptual illustration",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!example.isConceptualOnly && example.modeId != null && example.modeId != "default") {
                    Surface(
                        shape = CalqShapes.full,
                        color = colors.surfaceContainer,
                        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
                    ) {
                        Text(
                            text = "Mode: ${example.modeId.replace('_', ' ')}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Problem Statement
        Text(
            text = example.problemStatement,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurface
        )

        // Given Values
        if (example.givenVariables.isNotEmpty()) {
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "GIVEN",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    example.givenVariables.forEach { gv ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TypesetMathText(
                                expression = gv.symbol,
                                style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.primary,
                                modifier = Modifier.widthIn(min = 48.dp, max = 88.dp)
                            )
                            Text(
                                text = buildString {
                                    append(gv.displayValue)
                                    if (!gv.unit.isNullOrBlank()) append(" ${gv.unit}")
                                },
                                style = CalqMonoTypography.monoSmall,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Assumptions
        if (example.assumptions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                example.assumptions.forEach { assumption ->
                    Text(
                        text = "Assumption: $assumption",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        // Step-by-Step Solution
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "SOLUTION STEPS",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            example.steps.forEach { step ->
                WorkedExampleStepRow(step = step)
            }
        }

        // Final Answer Box
        WorkedExampleAnswerBox(example = example)

        // Interpretation & Notes
        Text(
            text = example.interpretation,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        if (!example.notes.isNullOrBlank()) {
            Text(
                text = example.notes,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        // Action Button ("Try this example") — strictly executable formulas only
        if (onTryExample != null && !example.isConceptualOnly) {
            TryExampleButton(
                isLoaded = isLoaded,
                onClick = { onTryExample(example) }
            )
            if (isLoaded) {
                Text(
                    text = "Loaded into the calculator above. Scroll up to adjust values or compare results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.primary,
                    modifier = Modifier.testTag("worked_example_loaded_notice")
                )
            }
        } else if (example.isConceptualOnly) {
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Reference illustration only — this symbolic formula is not linked to the numeric calculator.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun DifficultyBadge(difficulty: ExampleDifficulty) {
    val colors = LocalCalqColors.current
    val bgColor = when (difficulty) {
        ExampleDifficulty.BASIC -> colors.surfaceContainer
        ExampleDifficulty.INTERMEDIATE -> colors.primaryContainer.copy(alpha = 0.55f)
        ExampleDifficulty.ADVANCED -> colors.primaryContainer
    }
    val fgColor = when (difficulty) {
        ExampleDifficulty.BASIC -> colors.onSurfaceVariant
        ExampleDifficulty.INTERMEDIATE -> colors.primary
        ExampleDifficulty.ADVANCED -> colors.onPrimaryContainer
    }
    Surface(
        shape = CalqShapes.full,
        color = bgColor,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant)
    ) {
        Text(
            text = difficulty.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = fgColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun WorkedExampleStepRow(step: WorkedExampleStep) {
    val colors = LocalCalqColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(24.dp)
                .clip(CircleShape)
                .background(colors.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step.stepNumber.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface
            )
            Text(
                text = step.explanation,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Surface(
                shape = CalqShapes.default,
                color = colors.surfaceContainerLow,
                border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                TypesetMathText(
                    expression = step.expression,
                    style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.Medium),
                    color = colors.onSurface,
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
            if (!step.substitution.isNullOrBlank()) {
                TypesetMathText(
                    expression = step.substitution,
                    style = CalqMonoTypography.monoSmall,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                )
            }
            if (!step.intermediateResult.isNullOrBlank()) {
                val unitSuffix = if (!step.unit.isNullOrBlank()) " ${step.unit}" else ""
                Text(
                    text = "→ ${step.intermediateResult}$unitSuffix",
                    style = CalqMonoTypography.monoSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primary
                )
            }
        }
    }
}

@Composable
private fun WorkedExampleAnswerBox(example: FormulaWorkedExample) {
    val colors = LocalCalqColors.current
    Surface(
        shape = CalqShapes.md,
        color = colors.primaryContainer.copy(alpha = if (colors.isDark) 0.25f else 0.45f),
        border = BorderStroke(CalqSpacing.divider, colors.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worked_example_answer_box")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "FINAL ANSWER",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary
            )
            TypesetMathText(
                expression = example.finalAnswerSummary,
                style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
                modifier = Modifier.horizontalScroll(rememberScrollState())
            )
        }
    }
}

@Composable
private fun TryExampleButton(
    isLoaded: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalCalqColors.current
    Button(
        onClick = onClick,
        shape = CalqShapes.default,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalqSpacing.touchTarget)
            .testTag("worked_example_try_button")
    ) {
        Icon(
            imageVector = if (isLoaded) Icons.Outlined.Check else Icons.Outlined.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isLoaded) "Loaded in calculator" else "Try this example",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
