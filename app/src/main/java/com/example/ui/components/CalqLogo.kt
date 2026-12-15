package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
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
 * Official CALQ brand logo component backed directly by the uploaded adaptive-icon foreground
 * (`R.drawable.ic_launcher_foreground`) paired with `R.color.ic_launcher_background` (#000000).
 *
 * Strictly preserves the original 1:1 square aspect ratio, proportions, colors, and full composition
 * while framing the adaptive-icon safe zone cleanly inside a rounded icon container so the white
 * foreground remains crisp in both light and dark themes.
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

    Box(
        contentAlignment = alignment,
        modifier = modifier
            .sizeIn(maxWidth = size, maxHeight = size)
            .aspectRatio(1f)
            .clip(RoundedCornerShape(percent = 22))
            .background(colorResource(id = R.color.ic_launcher_background))
            .then(semanticsModifier)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_launcher_foreground),
            contentDescription = null,
            alignment = Alignment.Center,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.38f
                    scaleY = 1.38f
                }
        )
    }
}
