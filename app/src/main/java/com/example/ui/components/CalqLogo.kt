package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Standardized display sizes for the official 1:1 CALQ brand logo across application contexts.
 */
object CalqLogoSizes {
    val Compact: Dp = 32.dp
    val Header: Dp = 48.dp
    val Drawer: Dp = 56.dp
    val Medium: Dp = 64.dp
    val LargeHeader: Dp = 80.dp
    val Prominent: Dp = 96.dp
    val About: Dp = 120.dp
    val Preview: Dp = 160.dp
}

/**
 * Official CALQ brand logo component backed by the single authoritative density-scaled
 * `R.drawable.calq_logo` artwork.
 *
 * Strictly preserves the original 1:1 square aspect ratio, proportions, colors, and full composition
 * using [ContentScale.Fit] without cropping, stretching, recoloring, or decorative overlays.
 * Constrains itself within parent bounds via [sizeIn] + [aspectRatio] so it never overflows
 * tighter containers.
 *
 * Pass `contentDescription = null` for purely decorative brand placements so TalkBack skips
 * redundant announcements, or supply a concise label (default `"CALQ"`) for primary brand identity.
 */
@Composable
fun CalqLogo(
    modifier: Modifier = Modifier,
    size: Dp = CalqLogoSizes.Header,
    contentDescription: String? = "CALQ",
    alignment: Alignment = Alignment.Center,
    semanticsConfig: (SemanticsPropertyReceiver.() -> Unit)? = null
) {
    val semanticsModifier = when {
        semanticsConfig != null -> Modifier.semantics(properties = semanticsConfig)
        contentDescription == null -> Modifier.clearAndSetSemantics {}
        else -> Modifier.semantics { this.contentDescription = contentDescription }
    }

    Image(
        painter = painterResource(id = R.drawable.calq_logo),
        contentDescription = contentDescription,
        alignment = alignment,
        contentScale = ContentScale.Fit,
        modifier = modifier
            .sizeIn(maxWidth = size, maxHeight = size)
            .aspectRatio(1f)
            .then(semanticsModifier)
    )
}
