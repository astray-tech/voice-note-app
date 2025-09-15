package com.anoweb.voice2notes.presentation.ui.library

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.data.model.TemplateType
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.bottomSheet.AddFolderBottomSheet
import com.anoweb.voice2notes.presentation.ui.bottomSheet.DeleteBottomSheet
import com.anoweb.voice2notes.presentation.ui.bottomSheet.ExportBottomSheet
import com.anoweb.voice2notes.presentation.ui.bottomSheet.MoveToFolderBottomSheet
import com.anoweb.voice2notes.presentation.ui.bottomSheet.RenameBottomSheet
import com.anoweb.voice2notes.presentation.ui.bottomSheet.TemplateExportBottomSheet
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.BottomBarViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Author: Mahmood Ahmad
 */

data class FolderItem(
    val id: Int,
    val name: String,
    val dateCreated: String,
    val time: String,
)

data class TemplateItem(
    val id: Int,
    val name: String,
    val dateCreated: String,
    val time: String,
)

data class FileItem(
    val id: Long, // Changed from Int to Long to match AudioRecording
    val name: String,
    val dateCreated: String,
    val time: String,
    val duration: Long = 0L, // Add duration for audio files
    val filePath: String = "", // Add file path
    val isImportant: Boolean = false // Add importance flag
)

fun AudioRecording.toFileItem(): FileItem {
    return FileItem(
        id = this.id,
        name = this.title,
        dateCreated = this.recordingDate,
        time = this.recordingTime,
        duration = this.duration,
        filePath = this.filePath,
        isImportant = this.isImportant
    )
}

// Update your LibraryScreen to integrate folder functionality
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AudioRecordingViewModel = hiltViewModel(),
    bottomBarViewModel: BottomBarViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Files", "Folders", "Templates")
    val onItemClick = { recordingId: Long ->
        navController.navigate("${Screens.VoiceNotesScreen.route}/$recordingId")
    }
    var templateToRename by remember { mutableStateOf<Template?>(null) }
    // Bottom Sheet States
    var showDeleteBottomSheet by remember { mutableStateOf(false) }
    var showExportBottomSheet by remember { mutableStateOf(false) }
    var showRenameBottomSheet by remember { mutableStateOf(false) }
    var showAddFolderBottomSheet by remember { mutableStateOf(false) }
    var showMoveToFolderBottomSheet by remember { mutableStateOf(false) }

    // Collect state from ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val folders by viewModel.folders.collectAsState()
    val selectedFolderId by viewModel.selectedFolderId.collectAsState()
    val isLoadingFiles by viewModel.isLoadingFiles.collectAsState()

    // Add templates state
    val templates by templateViewModel.templates.collectAsState()
    val isLoadingTemplates by templateViewModel.isLoading.collectAsState()

    // Add loading state for recordings
    var isLoadingRecordings by remember { mutableStateOf(true) }

    // Get recordings based on selected folder
    val audioRecordings by if (selectedFolderId != null) {
        viewModel.getRecordingsByFolder(selectedFolderId!!)
            .collectAsState(initial = emptyList())
    } else {
        viewModel.getRecordingsByFolder(folders.find { it.isDefault }?.id ?: 1L)
            .collectAsState(initial = emptyList())
    }

    // Track loading state based on recordings and folders
    LaunchedEffect(selectedFolderId, audioRecordings, folders) {
        if (selectedFolderId != null && folders.isNotEmpty()) {
            isLoadingRecordings = false
        }
    }

    // Set loading when folder changes
    LaunchedEffect(selectedFolderId) {
        if (selectedFolderId != null) {
            isLoadingRecordings = true
        }
    }

    // Ensure a default folder is selected when none is selected
    LaunchedEffect(folders, selectedFolderId) {
        if (folders.isNotEmpty() && selectedFolderId == null) {
            val defaultFolder = folders.find { it.isDefault } ?: folders.first()
            viewModel.selectFolder(defaultFolder.id)
        }
    }

    // Convert AudioRecording to FileItem
    val fileItems = audioRecordings.map { it.toFileItem() }

    // Convert Template to TemplateItem
    val templateItems = templates.map { template ->
        TemplateItem(
            id = template.id.toInt(),
            name = template.title,
            dateCreated = formatDate(template.createdAt),
            time = formatTime(template.createdAt)
        )
    }

    // Selection state
    var selectedItems by remember { mutableStateOf(setOf<Long>()) }
    var isSelectionMode by remember { mutableStateOf(false) }

    // State for rename operation
    var recordingToRename by remember { mutableStateOf<AudioRecording?>(null) }
    var pendingDeleteItems by remember { mutableStateOf<Set<Long>>(emptySet()) }

    // Update bottom bar visibility when selection mode changes
    LaunchedEffect(isSelectionMode) {
        bottomBarViewModel.setBottomBarVisibility(isSelectionMode)
    }

    // Clear selection when folder changes or tab changes
    LaunchedEffect(selectedFolderId, selectedTab) {
        if (selectedItems.isNotEmpty()) {
            selectedItems = emptySet()
            isSelectionMode = false
        }
    }

    val onItemLongClick = { itemId: Long ->
        isSelectionMode = true
        selectedItems = selectedItems + itemId
    }

    val onItemSelect = { itemId: Long ->
        selectedItems = if (selectedItems.contains(itemId)) {
            selectedItems - itemId
        } else {
            selectedItems + itemId
        }

        if (selectedItems.isEmpty()) {
            isSelectionMode = false
        }
    }

    val onSelectAll = {
        val currentItems = when (selectedTab) {
            0 -> fileItems.map { it.id }.toSet()
            2 -> templateItems.map { it.id.toLong() }.toSet()
            else -> emptySet()
        }

        selectedItems = if (selectedItems.size == currentItems.size) {
            emptySet()
        } else {
            currentItems
        }
    }

    val onClearSelection = {
        selectedItems = emptySet()
        isSelectionMode = false
    }

    val onDeleteSelected = {
        when (selectedTab) {
            0, 2 -> {
                pendingDeleteItems = selectedItems
                showDeleteBottomSheet = true
            }
        }
    }

    val onRenameSelected = {
        val itemId = selectedItems.firstOrNull()
        when (selectedTab) {
            0 -> {
                recordingToRename = audioRecordings.find { it.id == itemId }
                showRenameBottomSheet = true
            }

            2 -> {
                // Handle template rename
                templateToRename = templates.find { it.id == itemId }
                showRenameBottomSheet = true
            }
        }
        onClearSelection()
    }

    val onExportSelected = {
        when (selectedTab) {
            0 -> {
                showExportBottomSheet = true

            }

            2 -> {
                showExportBottomSheet = true
            }
        }

    }

    val onMoveToFolderSelected = {
        showMoveToFolderBottomSheet = true
    }

    // Share functionality
    val onShareSelected = {
        when (selectedTab) {
            0 -> {
                viewModel.shareRecordings(selectedItems.toList(), context)
                onClearSelection()
            }

            2 -> {
                // Share templates as TXT files
                templateViewModel.shareTemplates(selectedItems.toList(), context)
                onClearSelection()
            }
        }
    }

    // Keep folder items as before
    val folderItems = folders.map { folder ->
        FolderItem(
            id = folder.id.toInt(),
            name = folder.name,
            dateCreated = folder.dateCreated,
            time = folder.timeCreated
        )
    }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "bg_image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                // Top App Bar
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Library",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                        }
                    },
//                    navigationIcon = {
//                        IconButton(onClick = { navController.popBackStack() }) {
//                            Icon(
//                                painter = painterResource(R.drawable.ic_back),
//                                contentDescription = "Back",
//                                tint = localTheme.headingText
//                            )
//                        }
//                    },
                    actions = {
                        if (isSelectionMode) {
                            IconButton(onClick = onSelectAll) {
                                val currentItemsSize = when (selectedTab) {
                                    0 -> fileItems.size
                                    2 -> templateItems.size
                                    else -> 0
                                }
                                RadioButton(
                                    selected = selectedItems.size == currentItemsSize && currentItemsSize > 0,
                                    onClick = onSelectAll,
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = Color(0xFF6930C3),
                                        unselectedColor = localTheme.checkBoxUnselected
                                    )
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                // Tab Row
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    containerColor = Color.Transparent,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF5E60CE),
                            height = 3.dp
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = {
                                selectedTab = index
                                if (selectedItems.isNotEmpty()) {
                                    onClearSelection()
                                }
                            },
                            text = {
                                Text(
                                    text = title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selectedTab == index) Color(0xFF5E60CE) else localTheme.tabUnselected
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedTab) {
                    0 -> FilesContent(
                        fileItems = fileItems,
                        selectedItems = selectedItems,
                        isSelectionMode = isSelectionMode,
                        onItemLongClick = onItemLongClick,
                        onItemSelect = onItemSelect,
                        modifier = Modifier.weight(1f),
                        onSearchClick = {
                            navController.navigate(Screens.SearchScreen.createRoute("files"))
                        },
                        onItemClick = onItemClick,
                        folders = folders,
                        selectedFolderId = selectedFolderId,
                        onFolderSelect = { folderId ->
                            viewModel.selectFolder(folderId)
                        },
                        // Multiple loading states combined
                        isLoading = uiState.isLoading || isLoadingFiles || isLoadingRecordings || folders.isEmpty(),
                        themeViewModel = themeViewModel // ✅ Pass here
                    )

                    1 -> FolderContent(
                        fileItems = folderItems,
                        onSearchClick = {
                            navController.navigate(Screens.SearchScreen.route)
                        },
                        onAddFolderClick = {
                            showAddFolderBottomSheet = true
                        },
                        onFolderClick = { folderId ->
                            viewModel.selectFolder(folderId.toLong())
                        },
                        selectedTab = selectedTab,
                        onTabChange = { tabIndex -> selectedTab = tabIndex },
                        themeViewModel = themeViewModel // ✅ Pass here
                    )

                    2 -> TemplateContent(
                        fileItems = templateItems,
                        selectedItems = selectedItems,
                        isSelectionMode = isSelectionMode,
                        onItemLongClick = onItemLongClick,
                        onItemSelect = onItemSelect,
                        onSearchClick = {
                            navController.navigate(Screens.SearchScreen.createRoute("templates"))
                        },
                        isLoading = isLoadingTemplates,
                        onTemplateClick = { templateId ->
                            val template = templates.find { it.id == templateId }
                            when (template?.templateType) {
                                TemplateType.LECTURE -> {
                                    navController.navigate(
                                        Screens.LectureTemplateScreen.createRoute(templateId)
                                    )
                                }

                                TemplateType.MEETING -> {
                                    navController.navigate(
                                        Screens.MeetingTemplateScreen.createRoute(templateId)
                                    )
                                }

                                TemplateType.JOURNAL -> {
                                    navController.navigate(
                                        Screens.JournalTemplateScreen.createRoute(templateId)
                                    )
                                }

                                TemplateType.TASK -> {
                                    navController.navigate(
                                        Screens.NewTaskTemplateScreen.createRoute(templateId)
                                    )
                                }

                                TemplateType.IDEA -> {
                                    navController.navigate(
                                        Screens.IdeaTemplateScreen.createRoute(templateId)
                                    )
                                }

                                else -> {
                                    // Handle unknown template type
                                }
                            }
                        },
                        themeViewModel = themeViewModel // ✅ Pass here
                    )
                }

            }

            // Selection Action Bar
            if (isSelectionMode && selectedItems.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 16.dp, end = 16.dp, bottom = 24.dp, top = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = localTheme.textFieldBg
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 4.dp
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Show different actions based on selected tab
                        when (selectedTab) {
                            0 -> {
                                // Files actions
                                ActionButton(
                                    icon = R.drawable.ic_share,
                                    text = "Share",
                                    onClick = onShareSelected,
                                    themeViewModel = themeViewModel // ✅ pass here
                                )
                                ActionButton(
                                    icon = R.drawable.ic_move_to,
                                    text = "Move to",
                                    onClick = onMoveToFolderSelected,
                                    themeViewModel = themeViewModel
                                )
                                if (selectedItems.size == 1) {
                                    ActionButton(
                                        icon = R.drawable.ic_rename_edit,
                                        text = "Rename",
                                        onClick = onRenameSelected,
                                        themeViewModel = themeViewModel
                                    )
                                }
                                ActionButton(
                                    icon = R.drawable.ic_export,
                                    text = "Export",
                                    onClick = onExportSelected,
                                    themeViewModel = themeViewModel
                                )
                                ActionButton(
                                    icon = R.drawable.ic_delete,
                                    text = "Delete",
                                    onClick = onDeleteSelected,
                                    themeViewModel = themeViewModel
                                )
                            }

                            2 -> {
                                // Templates actions
                                ActionButton(
                                    icon = R.drawable.ic_share,
                                    text = "Share",
                                    onClick = onShareSelected,
                                    themeViewModel = themeViewModel
                                )
                                if (selectedItems.size == 1) {
                                    ActionButton(
                                        icon = R.drawable.ic_rename_edit,
                                        text = "Rename",
                                        onClick = onRenameSelected,
                                        themeViewModel = themeViewModel
                                    )
                                }
                                ActionButton(
                                    icon = R.drawable.ic_export,
                                    text = "Export",
                                    onClick = onExportSelected,
                                    themeViewModel = themeViewModel
                                )
                                ActionButton(
                                    icon = R.drawable.ic_delete,
                                    text = "Delete",
                                    onClick = onDeleteSelected,
                                    themeViewModel = themeViewModel
                                )
                            }
                        }

                    }
                }
            }
        }

        // Bottom sheets (unchanged)
        if (showAddFolderBottomSheet) {
            AddFolderBottomSheet(
                onDismissRequest = { showAddFolderBottomSheet = false },
                onConfirm = { folderName ->
                    viewModel.createFolder(folderName)
                    showAddFolderBottomSheet = false
                }
            )
        }

        if (showMoveToFolderBottomSheet && selectedTab == 0) {
            MoveToFolderBottomSheet(
                onDismissRequest = { showMoveToFolderBottomSheet = false },
                onMoveToFolder = { folderId ->
                    viewModel.moveRecordingsToFolder(selectedItems.toList(), folderId)
                    showMoveToFolderBottomSheet = false
                    onClearSelection()
                },
                folders = folders,
                currentFolderId = selectedFolderId,
                selectedRecordingsCount = selectedItems.size
            )
        }

        if (showDeleteBottomSheet) {
            DeleteBottomSheet(
                onDismissRequest = {
                    showDeleteBottomSheet = false
                    pendingDeleteItems = emptySet()
                },
                onDelete = {
                    when (selectedTab) {
                        0 -> {
                            pendingDeleteItems.forEach { recordingId ->
                                val recording = audioRecordings.find { it.id == recordingId }
                                recording?.let { viewModel.deleteRecording(it) }
                            }
                        }

                        2 -> {
                            pendingDeleteItems.forEach { templateId ->
                                val template = templates.find { it.id == templateId }
                                template?.let { templateViewModel.deleteTemplate(it) }
                            }
                        }
                    }
                    showDeleteBottomSheet = false
                    pendingDeleteItems = emptySet()
                    onClearSelection()
                }
            )
        }

        if (showRenameBottomSheet && (recordingToRename != null || templateToRename != null)) {
            RenameBottomSheet(
                currentName = when (selectedTab) {
                    0 -> recordingToRename?.title ?: ""
                    2 -> templateToRename?.title ?: ""
                    else -> ""
                },
                onDismissRequest = {
                    showRenameBottomSheet = false
                    recordingToRename = null
                    templateToRename = null
                },
                onRenameClick = { newName ->
                    when (selectedTab) {
                        0 -> {
                            recordingToRename?.let { recording ->
                                viewModel.renameRecording(recording.id, newName)
                            }
                        }

                        2 -> {
                            templateToRename?.let { template ->
                                templateViewModel.renameTemplate(template.id, newName)
                            }
                        }
                    }
                    showRenameBottomSheet = false
                    recordingToRename = null
                    templateToRename = null
                }
            )
        }

        if (showExportBottomSheet && selectedTab == 0) {
            ExportBottomSheet(
                onDismissRequest = { showExportBottomSheet = false },
                onExport = { exportType ->
                    // Export audio recordings with transcriptions
                    viewModel.exportRecordings(selectedItems.toList(), exportType, context)
                    showExportBottomSheet = false
                    onClearSelection()

                    // Show success message
                    Toast.makeText(
                        context,
                        "Audio transcriptions exported successfully to Downloads folder",
                        Toast.LENGTH_LONG
                    ).show()
                },
                selectedRecordingIds = selectedItems.toList()
            )
        }

        if (
            showExportBottomSheet && selectedTab == 2
        ) {
            TemplateExportBottomSheet(
                onDismissRequest = { showExportBottomSheet = false },
                onExport = { exportType ->
                    showExportBottomSheet = false
                    // Show success message
                    Toast.makeText(
                        context,
                        "Templates exported successfully to Downloads folder",
                        Toast.LENGTH_LONG
                    ).show()
                },
                selectedTemplateIds = selectedItems.toList()
            )
        }
    }
}

@Composable
fun TemplateContent(
    modifier: Modifier = Modifier,
    fileItems: List<TemplateItem>,
    selectedItems: Set<Long>,
    isSelectionMode: Boolean,
    onItemLongClick: (Long) -> Unit,
    onItemSelect: (Long) -> Unit,
    onSearchClick: () -> Unit,
    isLoading: Boolean,
    onTemplateClick: (Long) -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Sort and Search Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date Created",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        painter = painterResource(R.drawable.ic_filter),
                        contentDescription = "Filter",
                        tint = localTheme.headingText
                    )
                }

                Row {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = localTheme.headingText,
                        modifier = Modifier.clickable(onClick = onSearchClick)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Content based on loading state and data availability
            when {
                isLoading -> {
                    // Loading state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF5E60CE),
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Loading templates...",
                                fontSize = 16.sp,
                                color = localTheme.textSecondaryMain
                            )
                        }
                    }
                }

                fileItems.isEmpty() -> {
                    // Empty state
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_template), // You need to add this icon
                                contentDescription = "No Templates",
                                tint = localTheme.textSecondaryMain,
                                modifier = Modifier.size(80.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No Templates Yet",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Medium,
                                color = localTheme.headingText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Create your first template to get started",
                                fontSize = 14.sp,
                                color = localTheme.textSecondaryMain,
                                textAlign = TextAlign.Center
                            )

                        }
                    }
                }

                else -> {
                    // Templates list
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            fileItems,
                            key = { item -> item.id }
                        ) { item ->
                            TemplateItemCard(
                                item = item,
                                isSelected = selectedItems.contains(item.id.toLong()),
                                isSelectionMode = isSelectionMode,
                                onItemClick = {
                                    if (isSelectionMode) {
                                        onItemSelect(item.id.toLong())
                                    } else {
                                        onTemplateClick(item.id.toLong())
                                    }
                                },
                                onItemLongClick = { onItemLongClick(item.id.toLong()) },
                                themeViewModel = themeViewModel
                            )

                        }

                        // Add bottom spacing for selection bar
                        if (isSelectionMode && selectedItems.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(80.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TemplateItemCard(
    item: TemplateItem,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    onItemClick: () -> Unit = {},
    onItemLongClick: () -> Unit = {},
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.borderColor
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.textFieldBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = onItemClick,
                    onLongClick = onItemLongClick
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Selection checkbox


                // Template Icon
                Icon(
                    painter = painterResource(R.drawable.ic_file), // You need to add this icon
                    contentDescription = "Template",
                    tint = Color(0xFF4EA8DE),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Template Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.dateCreated}  ${item.time}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.textSecondaryMain
                    )
                }
                if (isSelectionMode) {
                    RadioButton(
                        selected = isSelected,
                        onClick = onItemClick,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF6930C3),
                            unselectedColor = localTheme.textSecondaryMain
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FilesContent(
    modifier: Modifier = Modifier,
    fileItems: List<FileItem>,
    selectedItems: Set<Long>,
    isSelectionMode: Boolean,
    onItemLongClick: (Long) -> Unit,
    onItemSelect: (Long) -> Unit,
    onSearchClick: () -> Unit,
    onItemClick: (Long) -> Unit = {},
    folders: List<Folder> = emptyList(),
    selectedFolderId: Long? = null,
    onFolderSelect: (Long) -> Unit = {},
    isLoading: Boolean = false,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Sort and Search Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date Created",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        painter = painterResource(R.drawable.ic_filter),
                        contentDescription = "Filter",
                        tint = localTheme.headingText,
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = "Search",
                    tint = localTheme.headingText,
                    modifier = Modifier.clickable(onClick = onSearchClick)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Show loading indicator or file list
            if (isLoading) {
                // Loading indicator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF5E60CE),
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading files...",
                            fontSize = 14.sp,
                            color = localTheme.textSecondaryMain
                        )
                    }
                }
            } else {
                // File List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        fileItems,
                        key = { item -> item.id }
                    ) { item ->
                        AudioFileItemCard(
                            item = item,
                            isSelected = selectedItems.contains(item.id),
                            isSelectionMode = isSelectionMode,
                            onLongClick = { onItemLongClick(item.id) },
                            onSelect = { onItemSelect(item.id) },
                            onItemClick = onItemClick,
                            themeViewModel = themeViewModel
                        )

                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AudioFileItemCard(
    item: FileItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onLongClick: () -> Unit,
    onSelect: () -> Unit,
    onItemClick: (Long) -> Unit = {},
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.borderColor
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.textFieldBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onSelect()
                        } else {
                            onItemClick(item.id)
                        }
                    },
                    onLongClick = {
                        if (!isSelectionMode) {
                            onLongClick()
                        }
                    }
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Audio File Icon with importance indicator
                Box {
                    Icon(
                        painter = painterResource(R.drawable.ic_file), // Consider using ic_audio or ic_microphone
                        contentDescription = "Audio File",
                        tint = Color(0xFF4EA8DE),
                        modifier = Modifier.size(24.dp)
                    )


                }

                Spacer(modifier = Modifier.width(16.dp))

                // File Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.dateCreated}  ${item.time}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = localTheme.textSecondaryMain
                        )

                        // Show duration if available
                        if (item.duration > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${formatDuration(item.duration)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = localTheme.textSecondaryMain
                            )
                        }
                    }
                }

                if (isSelectionMode) {
                    RadioButton(
                        selected = isSelected,
                        onClick = onSelect,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF6930C3),
                            unselectedColor = localTheme.textSecondaryMain
                        )
                    )
                }
            }
        }
    }
}

// Helper functions to format date and time
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}




@Composable
fun FolderContent(
    modifier: Modifier = Modifier,
    fileItems: List<FolderItem>,
    onSearchClick: () -> Unit,
    onAddFolderClick: () -> Unit,
    onFolderClick: (Int) -> Unit = {}, // Add folder click handler
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Sort and Search Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Date Created",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.width(6.dp))

                    Icon(
                        painter = painterResource(R.drawable.ic_filter),
                        contentDescription = "Filter",
                        tint = localTheme.headingText
                    )
                }

                Row {
                    Icon(
                        painter = painterResource(R.drawable.ic_search),
                        contentDescription = "Search",
                        tint = localTheme.headingText,
                        modifier = Modifier.clickable(onClick = onSearchClick)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_add_folder),
                        contentDescription = "Add Folder",
                        tint = localTheme.headingText,
                        modifier = Modifier.clickable(onClick = onAddFolderClick)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Folder List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    fileItems,
                    key = { item -> item.id }
                ) { item ->
                    FolderItemCard(
                        item = item,
                        onClick = {
                            onTabChange(0)
                            onFolderClick(item.id)
                        },
                        themeViewModel = themeViewModel
                    )

                }
            }
        }
    }
}


@Composable
fun FolderItemCard(
    item: FolderItem,
    onClick: () -> Unit = {},
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.borderColor
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.textFieldBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)

        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // File/Folder Icon
                Icon(
                    painter = painterResource(R.drawable.ic_folder),
                    contentDescription = "File",
                    tint = Color(0xFF4EA8DE),
                )

                Spacer(modifier = Modifier.width(16.dp))

                // File Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.dateCreated}  ${item.time}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.textSecondaryMain
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileItemCard(
    item: FileItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onLongClick: () -> Unit,
    onSelect: () -> Unit
) {

    val themeColor = if (isSystemInDarkTheme()) darkThemeColors else lightThemeColors
    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current


        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.borderColor
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.textFieldBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .combinedClickable(
                    onClick = {
                        if (isSelectionMode) {
                            onSelect()
                        } else {
                            // Handle regular item click
                        }
                    },
                    onLongClick = {
                        if (!isSelectionMode) {
                            onLongClick()
                        }
                    }
                ),

            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // File/Folder Icon
                Icon(
                    painter = painterResource(R.drawable.ic_file),
                    contentDescription = "File",
                    tint = Color(0xFF4EA8DE),
                )

                Spacer(modifier = Modifier.width(16.dp))

                // File Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${item.dateCreated}  ${item.time}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.textSecondaryMain
                    )
                }

                if (isSelectionMode) {
                    RadioButton(
                        selected = isSelected,
                        onClick = onSelect,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = Color(0xFF6930C3),
                            unselectedColor = localTheme.textSecondaryMain
                        )
                    )
                }
            }
        }
    }
}


private fun formatDuration(durationMs: Long): String {
    val seconds = (durationMs / 1000) % 60
    val minutes = (durationMs / (1000 * 60)) % 60
    val hours = (durationMs / (1000 * 60 * 60))

    return if (hours > 0) {
        String.format("%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}

@Composable
private fun ActionButton(
    icon: Int,
    text: String,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = text,
                modifier = Modifier.size(24.dp),
                tint = localTheme.headingText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = text,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = localTheme.text700
            )
        }
    }
}