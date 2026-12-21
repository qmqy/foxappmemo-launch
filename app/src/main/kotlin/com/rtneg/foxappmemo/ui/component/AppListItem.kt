package com.rtneg.foxappmemo.ui.component

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rtneg.foxappmemo.R
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.data.entity.AppWithTags

/** Launch the installed app identified by [packageName] via the system launcher intent. */
private fun launchApp(context: Context, packageName: String) {
    val intent = context.packageManager.getLaunchIntentForPackage(packageName)
    if (intent != null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } else {
        Toast.makeText(
            context,
            context.getString(R.string.cannot_launch_not_installed),
            Toast.LENGTH_SHORT,
        ).show()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppListItem(
    appWithTags: AppWithTags,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val app = appWithTags.app
    val inactive = AppStatus.isInactive(app.status)
    Card(
        modifier = modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            // Tap the icon to launch the app; tap the text area to edit the memo.
            // Inactive (uninstalled / to-uninstall) entries are dimmed and tapping
            // the icon explains the state instead of firing a failing launch.
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .alpha(if (inactive) 0.4f else 1f)
                    .clickable {
                        if (inactive) {
                            val msg = if (AppStatus.fromLabel(app.status) == AppStatus.UNINSTALLED) {
                                R.string.tap_uninstalled_hint
                            } else {
                                R.string.tap_to_uninstall_hint
                            }
                            Toast.makeText(context, context.getString(msg), Toast.LENGTH_SHORT).show()
                        } else {
                            launchApp(context, app.packageName)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                AppIcon(
                    packageName = app.packageName,
                    size = 40.dp,
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onClick),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                // App name + star rating on the same row. Package name is intentionally hidden.
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    RatingLabel(rating = app.rating)
                    StatusBadge(status = app.status)
                }

                // Memo shown directly on the card, up to 3 lines.
                val memo = app.memo
                if (!memo.isNullOrBlank()) {
                    Text(
                        text = memo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (appWithTags.tags.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        appWithTags.tags.forEach { tag ->
                            // Compact tag chips: plain tinted labels, much smaller
                            // than AssistChip so they don't dominate the card.
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                            ) {
                                Text(
                                    text = tag.name,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
