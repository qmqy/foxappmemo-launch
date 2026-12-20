package com.rtneg.foxappmemo.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.dp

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

/** Interactive 5-star selector. Tap left half of a star for half, right half for full. */
@Composable
fun RatingSelector(
    rating: Int?,
    onRatingChange: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val current = rating ?: 0
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (i in 1..5) {
            val full = i * 2
            val half = full - 1
            val icon = iconFor(current, i)
            Box(
                modifier = Modifier.size(36.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = "$i star",
                    tint = if (icon == Icons.Filled.StarBorder) EmptyStarColor else StarColor,
                    modifier = Modifier.size(32.dp),
                )
                Row(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onRatingChange(if (current == half) null else half) },
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onRatingChange(if (current == full) null else full) },
                    )
                }
            }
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
