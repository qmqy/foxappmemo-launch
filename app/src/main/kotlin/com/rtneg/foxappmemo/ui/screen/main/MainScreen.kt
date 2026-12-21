package com.rtneg.foxappmemo.ui.screen.main

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rtneg.foxappmemo.R
import com.rtneg.foxappmemo.data.entity.AppRating
import com.rtneg.foxappmemo.data.entity.AppStatus
import com.rtneg.foxappmemo.data.entity.AppWithTags
import com.rtneg.foxappmemo.ui.component.AppListItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    onNavigateToAddEdit: (packageName: String?) -> Unit,
    onNavigateToInstalledApps: () -> Unit,
    onNavigateToAbout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var filterExpanded by remember { mutableStateOf(true) }
    var pendingDeletePackage by remember { mutableStateOf<String?>(null) }

    // Holds the JSON string captured at the moment the SAF file picker is opened.
    // Cleared after the picker returns (whether the user saved or cancelled).
    var capturedExportJson by remember { mutableStateOf<String?>(null) }

    val deleteMsg = stringResource(R.string.deleted)
    val exportSavedMsg = stringResource(R.string.export_saved)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        val json = capturedExportJson
        capturedExportJson = null
        if (uri != null && json != null) {
            scope.launch(Dispatchers.IO) {
                val message = try {
                    val stream = context.contentResolver.openOutputStream(uri)
                        ?: throw IllegalStateException("Unable to open output stream")
                    stream.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    exportSavedMsg
                } catch (e: Exception) {
                    context.getString(R.string.export_failed, e.message ?: "")
                }
                withContext(Dispatchers.Main) { snackbarHostState.showSnackbar(message) }
            }
        }
        viewModel.clearExportJson()
    }

    LaunchedEffect(uiState.exportJson) {
        val json = uiState.exportJson
        if (json != null) {
            capturedExportJson = json
            createDocumentLauncher.launch("foxappmemo-export.json")
        }
    }

    pendingDeletePackage?.let { pkg ->
        AlertDialog(
            onDismissRequest = { pendingDeletePackage = null },
            title = { Text(stringResource(R.string.delete_app)) },
            text = { Text(stringResource(R.string.delete_app_confirm, pkg)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteApp(pkg)
                    pendingDeletePackage = null
                    scope.launch { snackbarHostState.showSnackbar(deleteMsg) }
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeletePackage = null }) { Text(stringResource(R.string.cancel)) }
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                actions = {
                    IconButton(onClick = onNavigateToInstalledApps) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = stringResource(R.string.installed_apps))
                    }
                    IconButton(onClick = { viewModel.exportToJson() }) {
                        Icon(Icons.Default.IosShare, contentDescription = stringResource(R.string.export_json))
                    }
                    IconButton(onClick = onNavigateToAbout) {
                        Icon(Icons.Default.Info, contentDescription = stringResource(R.string.about))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                OutlinedTextField(
                    value = uiState.filter.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = { Text(stringResource(R.string.search_apps)) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_apps))
                    },
                    trailingIcon = {
                        if (uiState.filter.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear_search))
                            }
                        }
                    },
                    singleLine = true,
                )

                // Filter panel pinned near the top, expanded by default and collapsible
                // by tapping its header row.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { filterExpanded = !filterExpanded }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.FilterList,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.filter),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                        )
                        Icon(
                            imageVector = if (filterExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (filterExpanded) {
                        FilterPanel(
                            uiState = uiState,
                            onToggleStatus = viewModel::toggleStatus,
                            onToggleTag = viewModel::toggleTag,
                            onToggleRating = viewModel::toggleRating,
                            onClearFilters = viewModel::clearFilters,
                        )
                    }
                }

                if (uiState.apps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = if (uiState.filter.query.isNotEmpty() ||
                                uiState.filter.selectedStatuses.isNotEmpty() ||
                                uiState.filter.selectedTagIds.isNotEmpty() ||
                                uiState.filter.selectedRatings.isNotEmpty()
                            ) {
                                stringResource(R.string.no_apps_match_filters)
                            } else {
                                stringResource(R.string.no_apps)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        items(
                            items = uiState.apps,
                            key = { it.app.packageName },
                        ) { appWithTags ->
                            SwipeToDismissAppItem(
                                appWithTags = appWithTags,
                                onDismiss = { pendingDeletePackage = appWithTags.app.packageName },
                                onClick = { onNavigateToAddEdit(appWithTags.app.packageName) },
                            )
                        }
                    }
                }
            }

            FloatingActionButton(
                onClick = { onNavigateToAddEdit(null) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_app))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeToDismissAppItem(
    appWithTags: AppWithTags,
    onDismiss: () -> Unit,
    onClick: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                false
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete),
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        },
        enableDismissFromStartToEnd = false,
    ) {
        AppListItem(appWithTags = appWithTags, onClick = onClick)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterPanel(
    uiState: MainUiState,
    onToggleStatus: (AppStatus) -> Unit,
    onToggleTag: (Long) -> Unit,
    onToggleRating: (Int) -> Unit,
    onClearFilters: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.filter_status), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppStatus.entries.forEach { status ->
                FilterChip(
                    selected = status in uiState.filter.selectedStatuses,
                    onClick = { onToggleStatus(status) },
                    label = { Text(stringResource(status.labelResId)) },
                )
            }
        }

        if (uiState.allTags.isNotEmpty()) {
            Text(stringResource(R.string.filter_tags), style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.allTags.forEach { tag ->
                    FilterChip(
                        selected = tag.id in uiState.filter.selectedTagIds,
                        onClick = { onToggleTag(tag.id) },
                        label = { Text(tag.name) },
                    )
                }
            }
        }

        Text(stringResource(R.string.filter_rating), style = MaterialTheme.typography.titleSmall)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Ratings are stored as half-star units (1 = 0.5★ ... 10 = 5★),
            // which also covers the legacy 3-tier values 1/2/3.
            (1..10).forEach { stars ->
                FilterChip(
                    selected = stars in uiState.filter.selectedRatings,
                    onClick = { onToggleRating(stars) },
                    label = { Text("${AppRating.starsText(stars)}★") },
                )
            }
        }

        TextButton(onClick = onClearFilters) {
            Text(stringResource(R.string.clear_filters))
        }
    }
}
