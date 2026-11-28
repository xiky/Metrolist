/*
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.Shadow

val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }
val LocalLiquidGlassBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }
val LocalLiquidGlassFallbackOnly = staticCompositionLocalOf { false }

@Composable
fun isLiquidGlassDarkSurface(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun liquidGlassContentColor(): Color = if (isLiquidGlassDarkSurface()) Color.White else Color(0xFF111111)

@Composable
fun liquidGlassTintColor(emphasized: Boolean = false): Color {
    val isDark = isLiquidGlassDarkSurface()
    return if (isDark) {
        Color(0xFF1C1C1E).copy(alpha = if (emphasized) 0.46f else 0.34f)
    } else {
        Color.White.copy(alpha = if (emphasized) 0.48f else 0.36f)
    }
}

@Composable
fun liquidGlassPillIndicatorColor(selected: Boolean): Color {
    val isDark = isLiquidGlassDarkSurface()
    if (!selected) return Color.Transparent
    return if (isDark) {
        Color.White.copy(alpha = 0.20f)
    } else {
        Color.Black.copy(alpha = 0.08f)
    }
}

@Composable
fun liquidGlassModalContainerColor(): Color {
    val isDark = isLiquidGlassDarkSurface()
    return if (isDark) {
        Color(0xFF1C1C1E).copy(alpha = 0.80f)
    } else {
        Color.White.copy(alpha = 0.84f)
    }
}

@Composable
fun liquidGlassRimBorder(
    width: Dp = 0.75.dp,
    accentColor: Color? = null,
): BorderStroke {
    val isDark = isLiquidGlassDarkSurface()
    val brush =
        if (accentColor != null) {
            Brush.linearGradient(
                colors =
                    listOf(
                        accentColor.copy(alpha = if (isDark) 0.65f else 0.55f),
                        Color.White.copy(alpha = if (isDark) 0.20f else 0.50f),
                        accentColor.copy(alpha = if (isDark) 0.42f else 0.35f),
                    ),
            )
        } else if (isDark) {
            Brush.linearGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.22f),
                    ),
            )
        } else {
            Brush.linearGradient(
                colors =
                    listOf(
                        Color.White.copy(alpha = 0.88f),
                        Color.White.copy(alpha = 0.32f),
                        Color.White.copy(alpha = 0.68f),
                    ),
            )
        }
    return BorderStroke(width, brush)
}

/**
 * Lightweight GPU-cheap specular glass surface for scrolling items (category chips, list action buttons,
 * search inputs, and video-mode fallbacks) without per-item offscreen backdrop passes.
 */
@Composable
fun Modifier.liquidGlassItemSurface(
    shape: Shape,
    selected: Boolean = false,
    accentColor: Color? = null,
    enabled: Boolean = LocalLiquidGlassEnabled.current,
    alpha: Float = 1f,
): Modifier {
    val clampedAlpha = alpha.coerceIn(0f, 1f)
    if (!enabled || clampedAlpha <= 0f) return this
    val isDark = isLiquidGlassDarkSurface()
    val baseFill =
        when {
            accentColor != null -> accentColor.copy(alpha = (if (isDark) 0.58f else 0.65f) * clampedAlpha)
            selected && isDark -> Color.White.copy(alpha = 0.22f * clampedAlpha)
            selected -> Color.Black.copy(alpha = 0.08f * clampedAlpha)
            isDark -> Color(0xFF1C1C1E).copy(alpha = 0.52f * clampedAlpha)
            else -> Color.White.copy(alpha = 0.66f * clampedAlpha)
        }
    val sheenBrush =
        Brush.verticalGradient(
            colors =
                if (isDark) {
                    listOf(
                        Color.White.copy(alpha = (if (selected) 0.20f else 0.11f) * clampedAlpha),
                        Color.White.copy(alpha = 0.02f * clampedAlpha),
                        Color.Black.copy(alpha = 0.08f * clampedAlpha),
                    )
                } else {
                    listOf(
                        Color.White.copy(alpha = (if (selected) 0.52f else 0.44f) * clampedAlpha),
                        Color.White.copy(alpha = 0.14f * clampedAlpha),
                        Color.Black.copy(alpha = (if (selected) 0.06f else 0.03f) * clampedAlpha),
                    )
                },
        )
    val rim =
        liquidGlassRimBorder(
            width = if (selected) 1.dp else 0.75.dp,
            accentColor = accentColor,
        )
    return this
        .background(baseFill, shape)
        .background(sheenBrush, shape)
        .border(rim, shape)
}

@Composable
fun LiquidGlassActionIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    iconSize: Dp = 20.dp,
    glassSize: Dp = 36.dp,
) {
    if (LocalLiquidGlassEnabled.current) {
        Box(
            modifier =
                Modifier
                    .size(glassSize)
                    .liquidGlassItemSurface(shape = CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = modifier.size(iconSize),
            )
        }
    } else {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier,
        )
    }
}

@Composable
fun Modifier.liquidGlassSurface(
    shape: CornerBasedShape,
    backdrop: LayerBackdrop? = LocalLiquidGlassBackdrop.current,
    enabled: Boolean = LocalLiquidGlassEnabled.current,
    blurRadius: Dp = 10.dp,
    refractionHeight: Dp = 14.dp,
    refractionAmount: Dp = 26.dp,
    chromaticAberration: Boolean = true,
    depthEffect: Boolean = true,
    emphasized: Boolean = false,
    tintColor: Color? = null,
    alpha: Float = 1f,
): Modifier {
    val clampedAlpha = alpha.coerceIn(0f, 1f)
    if (!enabled || clampedAlpha <= 0f) return this
    val fallbackOnly = LocalLiquidGlassFallbackOnly.current
    if (backdrop == null || fallbackOnly) {
        return this.liquidGlassItemSurface(
            shape = shape,
            selected = emphasized && tintColor == null,
            accentColor = tintColor?.copy(alpha = 1f),
            enabled = true,
            alpha = clampedAlpha,
        )
    }
    val isDark = isLiquidGlassDarkSurface()
    val resolvedTint = tintColor ?: liquidGlassTintColor(emphasized = emphasized)
    val specularAlpha = (if (isDark) 0.65f else 0.92f) * clampedAlpha
    val shadowAlpha = (if (isDark) 0.28f else 0.11f) * clampedAlpha
    return this.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(radius = blurRadius.toPx() * clampedAlpha)
            lens(
                refractionHeight = refractionHeight.toPx() * clampedAlpha,
                refractionAmount = refractionAmount.toPx() * clampedAlpha,
                depthEffect = depthEffect,
                chromaticAberration = chromaticAberration,
            )
        },
        highlight = {
            Highlight(
                width = 0.75.dp,
                alpha = specularAlpha,
            )
        },
        shadow = {
            Shadow(
                radius = 14.dp,
                color = Color.Black.copy(alpha = shadowAlpha),
            )
        },
        onDrawSurface = {
            drawRect(resolvedTint.copy(alpha = resolvedTint.alpha * clampedAlpha))
            if (isDark) {
                drawRect(Color.White.copy(alpha = 0.06f * clampedAlpha))
            }
        },
    )
}
