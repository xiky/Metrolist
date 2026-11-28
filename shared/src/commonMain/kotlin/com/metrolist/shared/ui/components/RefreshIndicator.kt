package com.metrolist.shared.ui.components

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.metrolist.shared.ui.theme.LocalLiquidGlassEnabled
import com.metrolist.shared.ui.theme.isLiquidGlassDarkSurface
import com.metrolist.shared.ui.theme.liquidGlassContentColor

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val isDark = isLiquidGlassDarkSurface()
    val containerColor =
        if (liquidGlassEnabled) {
            if (isDark) Color(0xFF1C1C1E).copy(alpha = 0.84f) else Color.White.copy(alpha = 0.90f)
        } else {
            PullToRefreshDefaults.loadingIndicatorContainerColor
        }
    val indicatorColor =
        if (liquidGlassEnabled) {
            liquidGlassContentColor()
        } else {
            PullToRefreshDefaults.loadingIndicatorColor
        }
    PullToRefreshDefaults.LoadingIndicator(
        state = state,
        isRefreshing = isRefreshing,
        containerColor = containerColor,
        color = indicatorColor,
        modifier =
            modifier.then(
                if (!isRefreshing && state.distanceFraction == 0f) Modifier.clearAndSetSemantics {} else Modifier,
            ),
    )
}
