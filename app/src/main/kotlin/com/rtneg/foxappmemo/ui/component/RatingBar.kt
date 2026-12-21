package com.rtneg.foxappmemo.ui.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.ceil
import kotlin.math.min

/**
 * Star rating stored as "half-star units" in an Int field:
 *   2 = 1 star, 3 = 1.5, 4 = 2, ... 10 = 5 stars. null = unrated.
 * Keeping the field type intact avoids any Room database migration.
 */
private val StarColor = Color(0xFFFFB300)
private val EmptyStarColor = Color(0xFFBDBDBD)

private fun iconFor(current: Int, star: Int) = when {
    current >= star * 2 -> Icons.Filled.Star
    current == star * 2 - 1 -> Icons.Filled.StarHalf
    else -> Icons.Filled.StarBorder
}

/** Map a horizontal touch position to a half-star unit (1..10). */
private fun ratingForPosition(x: Float, width: Float): Int {
    if (width <= 0f) return 1
    val value = ceil(x / width * 10f).toInt()
    return min(value, 10).coerceAtLeast(1)
}

/**
 * Interactive 5-star selector. Supports both tapping and dragging across
 * the stars: the touched position picks the value directly (left half of a
 * star = half star, right half = full star). Tapping the currently selected
 * value clears the rating.
 */
@Composable
fun RatingSelector(
    rating: Int?,
    onRatingChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = rating ?: 0
    Row(
        modifier = modifier
            // Key on `current` so the clear-on-tap check always sees the
            // latest value.
            .pointerInput(current) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    var last = ratingForPosition(down.position.x, size.width.toFloat())
                    onRatingChange(last)
                    var movedPastSlop = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        if (change.pressed) {
                            val value = ratingForPosition(change.position.x, size.width.toFloat())
                            if (value != last) {
                                movedPastSlop = true
                                onRatingChange(value)
                                last = value
                            }
                            change.consume()
                        } else {
                            // Simple tap on the already-selected value clears it.
                            if (!movedPastSlop && last == current && current > 0) {
                                onRatingChange(null)
                            }
                            break
                        }
                    }
                }
            },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..5) {
            val icon = iconFor(current, i)
            Icon(
                imageVector = icon,
                contentDescription = "$i star",
                tint = if (icon == Icons.Filled.StarBorder) EmptyStarColor else StarColor,
                modifier = Modifier.size(32.dp),
            )
        }
    }
}

/** Display-only 5-star row. Shows nothing when unrated. */
@Composable
fun RatingLabel(
    rating: Int?,
    modifier: Modifier = Modifier,
) {
    val current = rating ?: 0
    if (current < 2) return
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..5) {
            val icon = iconFor(current, i)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (icon == Icons.Filled.StarBorder) EmptyStarColor else StarColor,
                modifier = Modifier.size(11.dp),
            )
        }
    }
}
