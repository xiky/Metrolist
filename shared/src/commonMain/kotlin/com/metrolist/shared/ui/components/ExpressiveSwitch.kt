/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.shared.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.ui.haptics.rememberMetrolistHaptics
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.theme.LocalLiquidGlassEnabled
import com.metrolist.shared.ui.theme.isLiquidGlassDarkSurface

@Composable
fun ExpressiveSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val haptics = rememberMetrolistHaptics()
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val isDark = isLiquidGlassDarkSurface()
    val colors =
        if (liquidGlassEnabled) {
            if (isDark) {
                SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF111111),
                    checkedTrackColor = Color.White,
                    checkedBorderColor = Color.White,
                    checkedIconColor = Color.White,
                    uncheckedThumbColor = Color.White.copy(alpha = 0.78f),
                    uncheckedTrackColor = Color.White.copy(alpha = 0.14f),
                    uncheckedBorderColor = Color.White.copy(alpha = 0.30f),
                    uncheckedIconColor = Color(0xFF1C1C1E),
                )
            } else {
                SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF1C1C1E),
                    checkedBorderColor = Color(0xFF1C1C1E),
                    checkedIconColor = Color(0xFF1C1C1E),
                    uncheckedThumbColor = Color(0xFF3A3A3C),
                    uncheckedTrackColor = Color.Black.copy(alpha = 0.08f),
                    uncheckedBorderColor = Color.Black.copy(alpha = 0.20f),
                    uncheckedIconColor = Color.White,
                )
            }
        } else {
            SwitchDefaults.colors()
        }
    Switch(
        checked = checked,
        onCheckedChange =
            onCheckedChange?.let { onChange ->
                { value ->
                    haptics.toggle(value)
                    onChange(value)
                }
            },
        modifier = modifier,
        enabled = enabled,
        colors = colors,
        thumbContent = {
            if (checked) {
                Icon(
                    imageVector = MetrolistIcons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            } else {
                Icon(
                    imageVector = MetrolistIcons.Filled.Close,
                    contentDescription = null,
                    modifier = Modifier.size(SwitchDefaults.IconSize),
                )
            }
        },
    )
}
