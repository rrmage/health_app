package com.healthmonitor.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.CircularProgressIndicator
import kotlin.math.roundToInt

/**
 * A simple pull-to-refresh container.
 *
 * Pulling down past [pullThreshold] triggers [onRefresh]. While refreshing,
 * the [refreshIndicator] is shown.
 *
 * @param isRefreshing whether a refresh is currently in progress
 * @param onRefresh callback invoked when the user pulls down past the threshold and releases
 * @param pullThreshold distance (dp) the user must pull down before refresh is triggered
 * @param content the scrollable content (e.g., LazyColumn)
 */
@Composable
fun PullToRefreshContainer(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    pullThreshold: Dp = 60.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val density = LocalDensity.current
    val thresholdPx = with(density) { pullThreshold.toPx() }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var isPulling by remember { mutableStateOf(false) }
    var dragStarted by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, dragAmount ->
                        if (!isRefreshing && dragAmount > 0) {
                            dragStarted = true
                            dragOffset = (dragOffset + dragAmount).coerceIn(0f, thresholdPx * 1.5f)
                            isPulling = true
                        } else if (!isRefreshing && dragAmount < 0 && dragOffset > 0f) {
                            // Bounce back when releasing during pull
                            dragOffset = (dragOffset + dragAmount).coerceAtLeast(0f)
                            if (dragOffset == 0f) {
                                isPulling = false
                                dragStarted = false
                            }
                        }
                    },
                    onDragEnd = {
                        if (dragStarted && dragOffset >= thresholdPx && !isRefreshing) {
                            onRefresh()
                        }
                        dragOffset = 0f
                        isPulling = false
                        dragStarted = false
                    }
                )
            }
    ) {
        Column(
            modifier = Modifier
                .offset { IntOffset(0, dragOffset.roundToInt()) }
        ) {
            // Refresh indicator shown while pulling or refreshing
            if ((isPulling && dragOffset >= thresholdPx / 2) || isRefreshing) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .padding(top = 8.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            }

            Box(modifier = Modifier.fillMaxSize()) {
                content()
            }
        }
    }
}