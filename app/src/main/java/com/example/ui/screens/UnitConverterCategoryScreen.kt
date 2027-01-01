package com.example.ui.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.HapticType
import com.example.audio.LocalTactileFeedback
import com.example.math.ConversionCategory
import com.example.ui.components.CalqSectionTopBar
import com.example.ui.components.elasticOverscroll
import com.example.ui.theme.CalqMonoTypography
import com.example.ui.theme.CalqMotion
import com.example.ui.theme.CalqShapes
import com.example.ui.theme.CalqSpacing
import com.example.ui.theme.LocalCalqColors
import com.example.ui.theme.rememberReducedMotion

private const val CATEGORY_GRID_COLUMNS = 3

@DrawableRes
internal fun ConversionCategory.iconResId(): Int = when (this) {
    ConversionCategory.LENGTH -> R.drawable.ic_converter_length
    ConversionCategory.AREA -> R.drawable.ic_converter_area
    ConversionCategory.VOLUME -> R.drawable.ic_converter_volume
    ConversionCategory.MASS -> R.drawable.ic_converter_mass
    ConversionCategory.TEMPERATURE -> R.drawable.ic_converter_temperature
    ConversionCategory.TIME -> R.drawable.ic_converter_time
    ConversionCategory.SPEED -> R.drawable.ic_converter_speed
}

/**
 * Dedicated Unit Converter category-selection screen presenting CALQ's seven supported
 * categories in a clean, three-column responsive card grid styled strictly with CALQ tokens.
 */
@Composable
fun UnitConverterCategoryScreen(
    onSelectCategory: (ConversionCategory) -> Unit,
    onOpenMenu: () -> Unit,
    onNavigateBack: (() -> Unit)? = null,
    carriedValue: String? = null,
    onClearCarriedValue: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val tactile = LocalTactileFeedback.current
    val view = LocalView.current
    val reducedMotion = rememberReducedMotion()
    val categoryRows = remember { ConversionCategory.entries.chunked(CATEGORY_GRID_COLUMNS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .testTag("unit_converter_category_screen")
    ) {
        CalqSectionTopBar(
            title = "Unit Converter",
            onOpenMenu = onOpenMenu,
            onNavigateBack = onNavigateBack,
            strongDivider = true
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .elasticOverscroll(Orientation.Vertical)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = CalqSpacing.pageMargin, vertical = CalqSpacing.md)
                    .testTag("converter_category_grid"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!carriedValue.isNullOrBlank()) {
                    Surface(
                        shape = CalqShapes.default,
                        color = colors.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(CalqSpacing.divider, colors.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics(mergeDescendants = true) {}
                            .testTag("converter_carried_value_banner")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Convert value: $carriedValue",
                                    style = CalqMonoTypography.monoMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Choose a category below to convert",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            if (onClearCarriedValue != null) {
                                IconButton(
                                    onClick = onClearCarriedValue,
                                    modifier = Modifier
                                        .size(CalqSpacing.touchTarget)
                                        .testTag("converter_clear_carried_value_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear carried value",
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                categoryRows.forEach { rowCategories ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowCategories.forEach { category ->
                            ConverterCategoryCard(
                                category = category,
                                reducedMotion = reducedMotion,
                                onClick = {
                                    tactile?.performHaptic(view, HapticType.TICK)
                                    onSelectCategory(category)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        repeat(CATEGORY_GRID_COLUMNS - rowCategories.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConverterCategoryCard(
    category: ConversionCategory,
    reducedMotion: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalCalqColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val baseContainer = if (colors.isDark) colors.surfaceContainerLow else colors.surfaceContainerLowest
    val pressedContainer = if (colors.isDark) colors.surfaceContainerHigh else colors.surfaceContainerLow

    val containerColor by animateColorAsState(
        targetValue = if (isPressed) pressedContainer else baseContainer,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(
                durationMillis = if (isPressed) CalqMotion.keyPressInDurationMs else CalqMotion.keyReleaseDurationMs,
                easing = FastOutSlowInEasing
            )
        },
        label = "converterCategoryCardBg"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed && !reducedMotion) CalqMotion.keyPressGlyphScale else 1f,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(
                durationMillis = if (isPressed) CalqMotion.keyPressInDurationMs else CalqMotion.keyReleaseDurationMs,
                easing = FastOutSlowInEasing
            )
        },
        label = "converterCategoryCardScale"
    )

    Surface(
        onClick = onClick,
        shape = CalqShapes.md,
        color = containerColor,
        border = BorderStroke(CalqSpacing.divider, colors.outlineVariant),
        interactionSource = interactionSource,
        modifier = modifier
            .defaultMinSize(minWidth = CalqSpacing.touchTarget, minHeight = 128.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "Open ${category.displayName} converter"
            }
            .testTag("converter_category_${category.name}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = category.iconResId()),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = category.displayName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
