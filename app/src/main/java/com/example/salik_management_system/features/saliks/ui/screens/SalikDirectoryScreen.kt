package com.example.salik_management_system.features.saliks.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PeopleOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.salik_management_system.features.saliks.domain.model.ApprovalStatus
import com.example.salik_management_system.features.saliks.domain.model.Salik
import com.example.salik_management_system.features.saliks.domain.model.SalikListFormatting
import com.example.salik_management_system.features.saliks.ui.viewmodel.SalikListViewModel
import com.example.salik_management_system.ui.components.AppListRow
import com.example.salik_management_system.ui.components.BrandTopBarActionButton
import com.example.salik_management_system.ui.components.EmptyState
import com.example.salik_management_system.ui.components.IosGroupedCard
import com.example.salik_management_system.ui.components.rememberHaptic
import com.example.salik_management_system.ui.components.shimmerLoadingAnimation
import com.example.salik_management_system.ui.theme.Brand
import com.example.salik_management_system.ui.theme.Dimens
import com.example.salik_management_system.ui.theme.brandFilterChipBorder
import com.example.salik_management_system.ui.theme.brandFilterChipColors
import com.example.salik_management_system.ui.theme.brandTopAppBarColors
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalikDirectoryScreen(
    onOpenProfile: (String) -> Unit = {},
    onEditSalik: (String) -> Unit = {},
    onAdd: () -> Unit = {},
    onOpenPending: () -> Unit = {},
    onOpenDuplicates: () -> Unit = {},
    onOpenMessageQueue: () -> Unit = {},
    viewModel: SalikListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var menuExpanded by remember { mutableStateOf(false) }
    var bazamMenu by remember { mutableStateOf(false) }
    var areaMenu by remember { mutableStateOf(false) }
    var showMessageDialog by remember { mutableStateOf(false) }
    var pendingMessage by remember { mutableStateOf("") }
    var showAddedRangePicker by remember { mutableStateOf(false) }

    val areas = remember(state.areas, state.filters.bazamId) {
        state.areas.filter {
            state.filters.bazamId == null || it.bazamId == state.filters.bazamId
        }
    }

    val bazamLabel = remember(state.bazams, state.filters.bazamId) {
        state.bazams.firstOrNull { it.bazamId == state.filters.bazamId }?.bazamName ?: "Bazam"
    }

    val areaLabel = remember(areas, state.filters.areaId) {
        areas.firstOrNull { it.areaId == state.filters.areaId }?.areaName ?: "Area"
    }

    val rangeStart = if (state.totalCount == 0) 0 else (state.page - 1) * state.pageSize + 1
    val rangeEnd = minOf(state.page * state.pageSize, state.totalCount)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Dimens.sm),
            ) {
                TopAppBar(
                    modifier = Modifier.padding(horizontal = Dimens.xs),
                    title = {
                        if (state.isSelectionMode) {
                            Text("${state.selectedIds.size} selected")
                        } else {
                            Text(
                                "Saliks",
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = Dimens.xxs),
                            )
                        }
                    },
                    navigationIcon = {
                        if (state.isSelectionMode) {
                            IconButton(onClick = viewModel::toggleSelectionMode) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel")
                            }
                        }
                    },
                    actions = {
                        if (state.isSelectionMode) {
                            IconButton(
                                onClick = { showMessageDialog = true },
                                enabled = state.selectedIds.isNotEmpty(),
                            ) {
                                Icon(Icons.Filled.Chat, contentDescription = "Message")
                            }
                            IconButton(
                                onClick = {
                                    viewModel.exportSelected { csv ->
                                        context.startActivity(
                                            com.example.salik_management_system.core.export.CsvShare.intent(
                                                context, csv
                                            ),
                                        )
                                    }
                                },
                                enabled = state.selectedIds.isNotEmpty(),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = "Export")
                            }
                        } else {
                            if (state.canCreate) {
                                BrandTopBarActionButton(
                                    text = "Add Salik",
                                    onClick = onAdd,
                                    modifier = Modifier.padding(end = Dimens.xxs),
                                )
                            }
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Filled.MoreVert, contentDescription = "More")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Export / Select") },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.toggleSelectionMode()
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Pending Filter") },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.setStatus(ApprovalStatus.Pending)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Rejected Filter") },
                                    onClick = {
                                        menuExpanded = false
                                        viewModel.setStatus(ApprovalStatus.Rejected)
                                    },
                                )
                                DropdownMenuItem(
                                    text = { Text("Go to Pending") },
                                    onClick = { menuExpanded = false; onOpenPending() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Duplicates") },
                                    onClick = { menuExpanded = false; onOpenDuplicates() },
                                )
                                DropdownMenuItem(
                                    text = { Text("Message queue") },
                                    onClick = { menuExpanded = false; onOpenMessageQueue() },
                                )
                            }
                        }
                    },
                    colors = brandTopAppBarColors(),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = Dimens.screenPadding),
        ) {
            // Top: search + chip filters
            Column(modifier = Modifier.padding(top = Dimens.lg, bottom = Dimens.md)) {
                OutlinedTextField(
                    value = state.filters.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search name, mobile, area, bazam, baith") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
                Spacer(modifier = Modifier.height(Dimens.sm))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusFilterChip(
                        label = "All",
                        selected = state.filters.gender == null && state.filters.status == null && !state.filters.nafiOnly && !state.filters.sahibOnly,
                        onClick = { viewModel.clearTypeFilters() },
                    )
                    StatusFilterChip(
                        label = "Nafi Asbat",
                        selected = state.filters.nafiOnly,
                        onClick = { viewModel.setNafiOnly(!state.filters.nafiOnly) },
                    )
                    StatusFilterChip(
                        label = "Sahib-e-Mehfil",
                        selected = state.filters.sahibOnly,
                        onClick = { viewModel.setSahibOnly(!state.filters.sahibOnly) },
                    )
                    if (state.canViewAllGenders) {
                        StatusFilterChip(
                            label = "Male",
                            selected = state.filters.gender == "Male",
                            onClick = { viewModel.setGender("Male") },
                        )
                        StatusFilterChip(
                            label = "Female",
                            selected = state.filters.gender == "Female",
                            onClick = { viewModel.setGender("Female") },
                        )
                    } else if (state.filters.gender != null) {
                        StatusFilterChip(
                            label = state.filters.gender!!,
                            selected = true,
                            onClick = { viewModel.clearTypeFilters() },
                        )
                    }
                    if (state.filters.status != null) {
                        StatusFilterChip(
                            label = state.filters.status!!.name,
                            selected = true,
                            onClick = { viewModel.setStatus(null) },
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    FilterChipWithMenu(
                        label = bazamLabel,
                        selected = state.filters.bazamId != null,
                        expanded = bazamMenu,
                        onExpandedChange = { bazamMenu = it },
                        onClear = { viewModel.setBazam(null) },
                        options = listOf(null to "All bazams") + state.bazams.map { it.bazamId to it.bazamName },
                        onSelect = { id -> viewModel.setBazam(id) },
                    )
                    if (state.filters.bazamId != null) {
                        FilterChipWithMenu(
                            label = areaLabel,
                            selected = state.filters.areaId != null,
                            expanded = areaMenu,
                            onExpandedChange = { areaMenu = it },
                            onClear = { viewModel.setArea(null) },
                            options = listOf(null to "All areas") + areas.map { it.areaId to it.areaName },
                            onSelect = { id -> viewModel.setArea(id) },
                        )
                    }
                    val addedFrom = state.filters.addedFrom
                    val addedTo = state.filters.addedTo
                    val rangeSelected = addedFrom != null || addedTo != null
                    FilterChip(
                        selected = rangeSelected,
                        onClick = { showAddedRangePicker = true },
                        label = {
                            Text(
                                text = if (rangeSelected) {
                                    "${addedFrom?.format(chipDateFormatter) ?: "…"} – ${addedTo?.format(chipDateFormatter) ?: "…"}"
                                } else {
                                    "Date added"
                                },
                                maxLines = 1,
                            )
                        },
                        trailingIcon = {
                            Icon(
                                Icons.Filled.ArrowDropDown,
                                contentDescription = null,
                                modifier = Modifier.width(18.dp),
                            )
                        },
                        colors = brandFilterChipColors(),
                        border = brandFilterChipBorder(rangeSelected),
                    )
                }
            }

            if (showAddedRangePicker) {
                AddedDateRangeDialog(
                    initialFrom = state.filters.addedFrom,
                    initialTo = state.filters.addedTo,
                    onDismiss = { showAddedRangePicker = false },
                    onApply = { from, to ->
                        viewModel.setAddedRange(from, to)
                        showAddedRangePicker = false
                    },
                )
            }

            Text(
                text = if (state.totalCount == 0) "0 saliks found" else "Showing $rangeStart–$rangeEnd of ${state.totalCount}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, bottom = Dimens.xs),
            )

            state.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // Middle: page data
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Dimens.xs)
            ) {
                if (state.isLoading) {
                    items(10) {
                        IosGroupedCard {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(72.dp)
                                    .shimmerLoadingAnimation()
                            )
                        }
                    }
                } else {
                    items(state.pageItems, key = { it.salikId }) { salik ->
                        SalikSwipeableRow(
                            salik = salik,
                            isSelected = salik.salikId in state.selectedIds,
                            isSelectionMode = state.isSelectionMode,
                            onSelect = { viewModel.toggleSelection(salik.salikId) },
                            onClick = { onOpenProfile(salik.salikId) },
                            onEdit = { onEditSalik(salik.salikId) },
                            onCall = {
                                com.example.salik_management_system.core.utils.ContactLauncher.callIntent(
                                    salik.mobileNumber
                                )?.let { context.startActivity(it) }
                            },
                            areaName = state.areas.firstOrNull { it.areaId == salik.areaId }?.areaName.orEmpty(),
                            bazams = state.bazams
                        )
                    }

                    if (state.pageItems.isEmpty()) {
                        item {
                            IosGroupedCard {
                                EmptyState(
                                    title = "No saliks yet",
                                    subtitle = "Sync to pull data, or tap Add to create one.",
                                    icon = Icons.Filled.PeopleOutline,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(Dimens.sm))

            PaginationBar(
                page = state.page,
                totalPages = state.totalPages,
                totalCount = state.totalCount,
                canPrev = state.page > 1,
                canNext = state.page < state.totalPages,
                onPrev = viewModel::prevPage,
                onNext = viewModel::nextPage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.sm),
            )
        }
    }

    if (showMessageDialog) {
        AlertDialog(
            onDismissRequest = { showMessageDialog = false },
            title = { Text("Send Message") },
            text = {
                Column {
                    Text(
                        "Sending to ${state.selectedIds.size} saliks",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = pendingMessage,
                        onValueChange = { pendingMessage = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Type your message here...") },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val phones = viewModel.getSelectedPhones()
                        if (phones.isNotEmpty()) {
                            val uri = Uri.parse("smsto:${phones.joinToString(";")}")
                            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                                putExtra("sms_body", pendingMessage)
                            }
                            context.startActivity(Intent.createChooser(intent, "Send Message"))
                        }
                        showMessageDialog = false
                        pendingMessage = ""
                    }, enabled = pendingMessage.isNotBlank()
                ) {
                    Text("Send")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showMessageDialog = false
                    pendingMessage = ""
                }) {
                    Text("Cancel")
                }
            })
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SalikSwipeableRow(
    salik: Salik,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onSelect: () -> Unit,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onCall: () -> Unit,
    areaName: String,
    bazams: List<com.example.salik_management_system.features.saliks.domain.model.Bazam>
) {
    val haptic = rememberHaptic()

    val bazamName = bazams
        .firstOrNull { it.bazamId == salik.bazamId }
        ?.bazamName

    val subtitle = SalikListFormatting.directorySubtitle(
        salik = salik,
        areaName = areaName,
        bazamName = bazamName
    )

    val initials = salik.name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "S" }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptic()
                    onCall()
                    false
                }

                SwipeToDismissBoxValue.EndToStart -> {
                    haptic()
                    onEdit()
                    false
                }

                else -> false
            }
        }
    )

    val swipeColor by animateColorAsState(
        targetValue = when (dismissState.targetValue) {
            SwipeToDismissBoxValue.StartToEnd -> Brand.Green
            SwipeToDismissBoxValue.EndToStart -> Brand.Gold
            else -> Color.Transparent
        },
        label = "salikSwipeColor"
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(22.dp))
                    .background(swipeColor)
                    .padding(horizontal = 24.dp),
                contentAlignment = when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.StartToEnd ->
                        Alignment.CenterStart

                    else -> Alignment.CenterEnd
                }
            ) {
                Icon(
                    imageVector = when (dismissState.targetValue) {
                        SwipeToDismissBoxValue.StartToEnd ->
                            Icons.Default.Call

                        else -> Icons.Default.Edit
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        },
        content = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable {
                        if (isSelectionMode) {
                            onSelect()
                        } else {
                            onClick()
                        }
                    },
                shape = RoundedCornerShape(22.dp),
                color = if (isSelected) {
                    Brand.Green.copy(alpha = 0.08f)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = if (isSelected) 1.5.dp else 0.7.dp,
                    color = if (isSelected) {
                        Brand.Green.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                            .copy(alpha = 0.45f)
                    }
                ),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 16.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Brand.Green,
                                        Brand.Green.copy(alpha = 0.72f),
                                        Brand.Gold.copy(alpha = 0.75f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Spacer(Modifier.width(14.dp))

                    // Name and details
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = salik.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 17.sp
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    // Selection indicator or contact menu
                    if (isSelectionMode) {
                        Icon(
                            imageVector = if (isSelected) {
                                Icons.Default.CheckCircle
                            } else {
                                Icons.Default.RadioButtonUnchecked
                            },
                            contentDescription = if (isSelected) {
                                "Selected"
                            } else {
                                "Not selected"
                            },
                            tint = if (isSelected) {
                                Brand.Green
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            modifier = Modifier.size(25.dp)
                        )
                    } else {
                        ContactActionMenu(salik)
                    }
                }
            }
        }
    )
}


@Composable
private fun PaginationBar(
    page: Int,
    totalPages: Int,
    totalCount: Int,
    canPrev: Boolean,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IosGroupedCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.xs, vertical = Dimens.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onPrev, enabled = canPrev) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous page",
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Page $page of $totalPages",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "$totalCount total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onNext, enabled = canNext) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next page",
                )
            }
        }
    }
}

@Composable
private fun ContactActionMenu(salik: com.example.salik_management_system.features.saliks.domain.model.Salik) {
    val context = LocalContext.current
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                imageVector = Icons.Default.Call,
                contentDescription = "Contact options",
                tint = Brand.Green
            )
        }
        DropdownMenu(
            expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text("Call") },
                leadingIcon = { Icon(Icons.Default.Call, contentDescription = null) },
                onClick = {
                    expanded = false
                    com.example.salik_management_system.core.utils.ContactLauncher.callIntent(salik.mobileNumber)
                        ?.let {
                            context.startActivity(it)
                        }
                })
            DropdownMenuItem(
                text = { Text("WhatsApp") },
                leadingIcon = { Icon(Icons.Default.Chat, contentDescription = null) },
                onClick = {
                    expanded = false
                    val phone = salik.whatsappNumber.ifEmpty { salik.mobileNumber }
                    com.example.salik_management_system.core.utils.ContactLauncher.whatsappIntent(
                        phone
                    )?.let { context.startActivity(it) }
                })
            DropdownMenuItem(
                text = { Text("Send SMS") },
                leadingIcon = { Icon(Icons.Default.Chat, contentDescription = null) },
                onClick = {
                    expanded = false
                    com.example.salik_management_system.core.utils.ContactLauncher.smsIntent(salik.mobileNumber)
                        ?.let { context.startActivity(it) }
                })
        }
    }
}

@Composable
private fun StatusFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = brandFilterChipColors(),
        border = brandFilterChipBorder(selected),
    )
}

private val chipDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

// DatePicker works in UTC-midnight millis, so convert with UTC to avoid off-by-one days.
private fun LocalDate.toPickerMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toPickerDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddedDateRangeDialog(
    initialFrom: LocalDate?,
    initialTo: LocalDate?,
    onDismiss: () -> Unit,
    onApply: (LocalDate?, LocalDate?) -> Unit,
) {
    val pickerState = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialFrom?.toPickerMillis(),
        initialSelectedEndDateMillis = initialTo?.toPickerMillis(),
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val from = pickerState.selectedStartDateMillis?.toPickerDate()
                    // Only a start date picked: treat it as a single-day range.
                    val to = pickerState.selectedEndDateMillis?.toPickerDate() ?: from
                    onApply(from, to)
                },
            ) { Text("OK") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onApply(null, null) }) { Text("Clear") }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    ) {
        DateRangePicker(
            state = pickerState,
            title = { Text("Date added", modifier = Modifier.padding(start = 24.dp, top = 16.dp)) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun FilterChipWithMenu(
    label: String,
    selected: Boolean,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onClear: () -> Unit,
    options: List<Pair<String?, String>>,
    onSelect: (String?) -> Unit,
) {
    Column {
        FilterChip(
            selected = selected,
            onClick = { onExpandedChange(true) },
            label = {
                Text(
                    text = label,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    contentDescription = null,
                    modifier = Modifier.width(18.dp),
                )
            },
            colors = brandFilterChipColors(),
            border = brandFilterChipBorder(selected),
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
        ) {
            options.forEach { (id, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        if (id == null) onClear() else onSelect(id)
                        onExpandedChange(false)
                    },
                )
            }
        }
    }
}
