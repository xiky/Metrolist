@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShortNavigationBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.components.focusOutline
import com.metrolist.shared.ui.theme.LocalLiquidGlassEnabled
import com.metrolist.shared.ui.theme.liquidGlassContentColor
import com.metrolist.shared.ui.theme.liquidGlassItemSurface
import com.metrolist.shared.ui.theme.liquidGlassPillIndicatorColor
import com.metrolist.shared.ui.theme.liquidGlassSurface
import kotlin.math.abs
import kotlin.math.roundToInt

val LocalFloatingNavBar = compositionLocalOf { false }

private val FloatingBarHeight = 64.dp
private val FloatingItemHeight = 48.dp
private val FloatingBarShadow = 6.dp
private val DropletSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)

@Composable
internal fun <T> FloatingNavigation(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    navigationVisible: Boolean,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    onBarHeightChanged: (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    AnimatedVisibility(
        visible = navigationVisible,
        modifier = modifier,
        enter =
            expandVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                expandFrom = Alignment.Bottom,
            ),
        exit =
            shrinkVertically(
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 700f),
                shrinkTowards = Alignment.Bottom,
            ),
    ) {
        FloatingNavigationBar(
            items = items,
            selectedKey = selectedKey,
            onSelect = onSelect,
            separateKey = separateKey,
            itemModifier = itemModifier,
            modifier =
                Modifier.onSizeChanged { size ->
                    onBarHeightChanged(with(density) { size.height.toDp() })
                },
        )
    }
}

@Composable
private fun <T> FloatingNavigationBar(
    items: List<AdaptiveNavigationItem<T>>,
    selectedKey: T?,
    onSelect: (T) -> Unit,
    separateKey: T?,
    itemModifier: @Composable (T) -> Modifier,
    modifier: Modifier = Modifier,
) {
    val pillItems = items.filter { it.key != separateKey }
    val separateItem = items.firstOrNull { it.key == separateKey }
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val density = LocalDensity.current
    val itemBounds = remember { mutableStateMapOf<T, Pair<Float, Float>>() }
    val selectedBounds = selectedKey?.let { itemBounds[it] }

    Row(
        modifier =
            modifier
                .wrapContentWidth()
                .windowInsetsPadding(ShortNavigationBarDefaults.windowInsets)
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier =
                Modifier
                    .wrapContentWidth()
                    .height(FloatingBarHeight)
                    .then(
                        if (liquidGlassEnabled) {
                            Modifier.liquidGlassSurface(
                                shape = CircleShape,
                                blurRadius = 12.dp,
                                refractionHeight = 14.dp,
                                refractionAmount = 28.dp,
                            )
                        } else {
                            Modifier
                        },
                    ),
            shape = CircleShape,
            color = if (liquidGlassEnabled) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = if (liquidGlassEnabled) 0.dp else FloatingBarShadow,
        ) {
            Box(
                modifier = Modifier.wrapContentWidth().padding(horizontal = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (liquidGlassEnabled && selectedBounds != null) {
                    val animatedX by animateFloatAsState(
                        targetValue = selectedBounds.first,
                        animationSpec = DropletSpring,
                        label = "liquidDropletX",
                    )
                    val animatedWidth by animateFloatAsState(
                        targetValue = selectedBounds.second,
                        animationSpec = DropletSpring,
                        label = "liquidDropletWidth",
                    )
                    val isGliding = abs(animatedX - selectedBounds.first) > 2f
                    val dropletScaleX by animateFloatAsState(
                        targetValue = if (isGliding) 1.05f else 1f,
                        animationSpec = DropletSpring,
                        label = "liquidDropletScaleX",
                    )
                    val dropletScaleY by animateFloatAsState(
                        targetValue = if (isGliding) 1.08f else 1f,
                        animationSpec = DropletSpring,
                        label = "liquidDropletScaleY",
                    )
                    Box(
                        modifier =
                            Modifier
                                .offset { IntOffset(animatedX.roundToInt(), 0) }
                                .width(with(density) { animatedWidth.coerceAtLeast(0f).toDp() })
                                .height(FloatingItemHeight)
                                .graphicsLayer {
                                    scaleX = dropletScaleX
                                    scaleY = dropletScaleY
                                }.liquidGlassItemSurface(
                                    shape = CircleShape,
                                    selected = true,
                                ),
                    )
                }
                Row(
                    modifier = Modifier.wrapContentWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    pillItems.forEach { item ->
                        FloatingNavigationItem(
                            item = item,
                            selected = item.key == selectedKey,
                            onClick = { onSelect(item.key) },
                            modifier =
                                itemModifier(item.key).onGloballyPositioned { coords ->
                                    itemBounds[item.key] = coords.positionInParent().x to coords.size.width.toFloat()
                                },
                        )
                    }
                }
            }
        }

        if (separateItem != null) {
            val selected = separateItem.key == selectedKey
            val container by animateColorAsState(
                if (liquidGlassEnabled) {
                    liquidGlassPillIndicatorColor(selected)
                } else if (selected) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainer
                },
                label = "floatingSearchContainer",
            )
            val content by animateColorAsState(
                if (liquidGlassEnabled) {
                    liquidGlassContentColor()
                } else if (selected) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                label = "floatingSearchContent",
            )
            Surface(
                onClick = { onSelect(separateItem.key) },
                modifier =
                    Modifier
                        .size(FloatingBarHeight)
                        .then(
                            if (liquidGlassEnabled) {
                                Modifier.liquidGlassSurface(
                                    shape = CircleShape,
                                    blurRadius = 12.dp,
                                    refractionHeight = 14.dp,
                                    refractionAmount = 26.dp,
                                    emphasized = selected,
                                )
                            } else {
                                Modifier
                            },
                        ).then(itemModifier(separateItem.key)),
                shape = CircleShape,
                color = container,
                contentColor = content,
                shadowElevation = if (liquidGlassEnabled) 0.dp else FloatingBarShadow,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = if (selected) separateItem.selectedIcon else separateItem.icon,
                        contentDescription = separateItem.label,
                    )
                }
            }
        }
    }
}

@Composable
private fun <T> FloatingNavigationItem(
    item: AdaptiveNavigationItem<T>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val glassContentColor = liquidGlassContentColor()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (liquidGlassEnabled && isPressed) 0.94f else 1f,
        animationSpec = DropletSpring,
        label = "floatingItemPressScale",
    )
    val indicator by animateColorAsState(
        if (liquidGlassEnabled) {
            Color.Transparent
        } else if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0f)
        },
        label = "floatingItemIndicator",
    )
    val contentColor by animateColorAsState(
        if (liquidGlassEnabled) {
            if (selected) {
                glassContentColor
            } else {
                glassContentColor.copy(alpha = 0.68f)
            }
        } else if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "floatingItemContent",
    )
    Row(
        modifier =
            modifier
                .height(FloatingItemHeight)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }.clip(CircleShape)
                .background(indicator)
                .focusOutline(CircleShape)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interactionSource,
                    indication = ripple(),
                ).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
            exit = fadeOut() + shrinkHorizontally(spring(dampingRatio = 0.9f, stiffness = 700f)),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = item.selectedIcon, contentDescription = null, tint = contentColor)
                Spacer(Modifier.width(8.dp))
            }
        }
        Text(
            text = item.label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
