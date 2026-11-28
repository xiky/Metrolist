@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.metrolist.shared.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.round
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.clear_search
import com.metrolist.shared.generated.resources.playlist_direction_ascending
import com.metrolist.shared.generated.resources.playlist_direction_descending
import com.metrolist.shared.model.HistorySortMode
import com.metrolist.shared.model.SortDirection
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.ExpressiveSelectionMenu
import com.metrolist.shared.ui.menu.trackPressPosition
import com.metrolist.shared.ui.theme.LocalLiquidGlassEnabled
import com.metrolist.shared.ui.theme.MdSpacing
import com.metrolist.shared.ui.theme.liquidGlassContentColor
import com.metrolist.shared.ui.theme.liquidGlassItemSurface
import com.metrolist.shared.ui.tv.tvFocusHighlight
import org.jetbrains.compose.resources.stringResource

data class HistoryFilterBarText(
    val searchLabel: String,
    val sortLabels: Map<HistorySortMode, String>,
    val sortOptions: String,
)

@Composable
fun HistoryFilterBar(
    text: HistoryFilterBarText,
    query: String,
    onQueryChange: (String) -> Unit,
    sort: HistorySortMode,
    onSortChange: (HistorySortMode) -> Unit,
    sortDirection: SortDirection,
    onSortDirectionChange: (SortDirection) -> Unit,
    selectionActions: (@Composable () -> Unit)? = null,
    showSearch: Boolean = true,
    modifier: Modifier = Modifier,
) {
    var sortExpanded by remember { mutableStateOf(false) }
    var sortMenuOffset by remember { mutableStateOf(IntOffset.Zero) }
    val textFieldState = rememberTextFieldState(initialText = query)
    val focusManager = LocalFocusManager.current
    val searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded)
    val latestQuery by rememberUpdatedState(query)
    val latestOnQueryChange by rememberUpdatedState(onQueryChange)

    LaunchedEffect(query) {
        if (textFieldState.text.toString() != query) {
            textFieldState.setTextAndPlaceCursorAtEnd(query)
        }
    }

    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }
            .collect { text ->
                if (text != latestQuery) {
                    latestOnQueryChange(text)
                }
            }
    }

    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    val searchBarColors =
        SearchBarDefaults.colors(
            containerColor = if (liquidGlassEnabled) Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh,
        )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MdSpacing.xs),
    ) {
        if (showSearch) {
            Surface(
                shape = SearchBarDefaults.inputFieldShape,
                content = {
                    SearchBarDefaults.InputField(
                        textFieldState = textFieldState,
                        searchBarState = searchBarState,
                        onSearch = { focusManager.clearFocus() },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(text.searchLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = MetrolistIcons.Default.Search,
                                contentDescription = null,
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }, shapes = IconButtonDefaults.shapes()) {
                                    Icon(
                                        imageVector = MetrolistIcons.Default.Clear,
                                        contentDescription = stringResource(Res.string.clear_search),
                                    )
                                }
                            }
                        },
                        colors = searchBarColors.inputFieldColors,
                    )
                },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(
                            if (liquidGlassEnabled) {
                                Modifier.liquidGlassItemSurface(shape = CircleShape)
                            } else {
                                Modifier
                            },
                        ),
                color = searchBarColors.containerColor,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.trackPressPosition { sortMenuOffset = it.round() }) {
                    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
                    val glassContentColor = liquidGlassContentColor()
                    val leadingSortShape =
                        RoundedCornerShape(
                            topStart = 24.dp,
                            bottomStart = 24.dp,
                            topEnd = 4.dp,
                            bottomEnd = 4.dp,
                        )
                    val trailingSortShape =
                        RoundedCornerShape(
                            topStart = 4.dp,
                            bottomStart = 4.dp,
                            topEnd = 24.dp,
                            bottomEnd = 24.dp,
                        )
                    val sortButtonColors =
                        if (liquidGlassEnabled) {
                            ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color.Transparent,
                                contentColor = glassContentColor,
                                disabledContainerColor = Color.Transparent,
                                disabledContentColor = glassContentColor.copy(alpha = 0.38f),
                            )
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        }
                    SplitButtonLayout(
                        leadingButton = {
                            SplitButtonDefaults.TonalLeadingButton(
                                onClick = { sortExpanded = true },
                                colors = sortButtonColors,
                                modifier =
                                    Modifier
                                        .then(
                                            if (liquidGlassEnabled) {
                                                Modifier.liquidGlassItemSurface(shape = leadingSortShape)
                                            } else {
                                                Modifier
                                            },
                                        ).tvFocusHighlight(leadingSortShape)
                                        .menuAnchorSemantics(sortExpanded),
                            ) {
                                Text(
                                    text = text.sortLabels.getValue(sort),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        trailingButton = {
                            SplitButtonDefaults.TrailingButton(
                                colors = sortButtonColors,
                                elevation =
                                    if (liquidGlassEnabled) {
                                        ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp)
                                    } else {
                                        ButtonDefaults.filledTonalButtonElevation()
                                    },
                                onClick = {
                                    onSortDirectionChange(
                                        if (sortDirection ==
                                            SortDirection.ASCENDING
                                        ) {
                                            SortDirection.DESCENDING
                                        } else {
                                            SortDirection.ASCENDING
                                        },
                                    )
                                },
                                modifier =
                                    Modifier
                                        .then(
                                            if (liquidGlassEnabled) {
                                                Modifier.liquidGlassItemSurface(shape = trailingSortShape)
                                            } else {
                                                Modifier
                                            },
                                        ).tvFocusHighlight(trailingSortShape)
                                        .clip(trailingSortShape),
                                shapes = SplitButtonDefaults.trailingButtonShapesFor(SplitButtonDefaults.SmallContainerHeight),
                            ) {
                                val rotation by animateFloatAsState(
                                    targetValue = if (sortDirection == SortDirection.ASCENDING) 180f else 0f,
                                    label = "History sort arrow",
                                )
                                Icon(
                                    imageVector = MetrolistIcons.Outlined.KeyboardArrowDown,
                                    contentDescription =
                                        stringResource(
                                            if (sortDirection ==
                                                SortDirection.ASCENDING
                                            ) {
                                                Res.string.playlist_direction_descending
                                            } else {
                                                Res.string.playlist_direction_ascending
                                            },
                                        ),
                                    modifier =
                                        Modifier
                                            .size(SplitButtonDefaults.TrailingIconSize)
                                            .graphicsLayer { rotationZ = rotation },
                                )
                            }
                        },
                    )
                    ExpressiveSelectionMenu(
                        expanded = sortExpanded,
                        onDismissRequest = { sortExpanded = false },
                        anchorOffset = sortMenuOffset,
                        options = HistorySortMode.entries,
                        selectedOption = sort,
                        optionLabel = { text.sortLabels.getValue(it) },
                        onOptionSelected = { option -> onSortChange(option) },
                    )
                }
                selectionActions?.invoke()
            }
        }
    }
}
