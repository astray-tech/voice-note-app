package com.anoweb.voice2notes.presentation.ui.trash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.domain.mappers.toFileItem
import com.anoweb.voice2notes.domain.utils.TimeFormatter.formatDuration
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.bottomSheet.DeleteBottomSheet
import com.anoweb.voice2notes.presentation.ui.dialog.RestoreSuccessDialog
import com.anoweb.voice2notes.presentation.ui.library.FileItem
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel


/**
 * Author: Mahmood Ahmad
 */

val fileItems = listOf(
    FileItem(1, "New File", "6/19/2025", "16:39"),
    FileItem(2, "New File", "6/19/2025", "16:39"),
    FileItem(3, "New File", "6/19/2025", "16:39"),
    FileItem(4, "New File", "6/19/2025", "16:39")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen2(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    viewModel: AudioRecordingViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    // Collect deleted files from ViewModel
    val deletedFiles by viewModel.deletedFiles.collectAsState()
    val fileItems = deletedFiles.map { it.toFileItem() }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        // Selection state - Updated to use Long instead of Int
        var selectedItems by remember { mutableStateOf(setOf<Long>()) }
        var isSelectionMode by remember { mutableStateOf(false) }

        // Dialog State
        var showRestoreDialog by remember { mutableStateOf(false) }
        var showDeleteBottomSheet by remember { mutableStateOf(false) }

        // Functions to handle selection - Updated to use Long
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

            // Exit selection mode if no items selected
            if (selectedItems.isEmpty()) {
                isSelectionMode = false
            }
        }

        val onSelectAll = {
            selectedItems = if (selectedItems.size == fileItems.size) {
                emptySet()
            } else {
                fileItems.map { it.id }.toSet()
            }
        }

        val onClearSelection = {
            selectedItems = emptySet()
            isSelectionMode = false
        }

        // Update the restore and delete functions
        val onRestoreSelected = {
            selectedItems.forEach { itemId ->
                viewModel.restoreRecording(itemId)
            }
            showRestoreDialog = true
            onClearSelection()
        }

        val onDeleteSelected = {
            selectedItems.forEach { itemId ->
                viewModel.permanentlyDeleteRecording(itemId)
            }
            showDeleteBottomSheet = true
            onClearSelection()
        }

        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "bg_image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "Trash",
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText,
                                fontSize = 24.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                if (isSelectionMode) {
                                    onClearSelection()
                                } else {
                                    navController.navigateUp()
                                }
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_back),
                                    contentDescription = if (isSelectionMode) "Clear selection" else "Back",
                                    tint = localTheme.headingText
                                )
                            }
                        },
                        actions = {
                            if (isSelectionMode) {
                                IconButton(onClick = onSelectAll) {
                                    RadioButton(
                                        selected = selectedItems.size == fileItems.size,
                                        onClick = onSelectAll,
                                        colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF6930C3),
                                            unselectedColor = localTheme.checkBoxUnselected
                                        )
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                containerColor = Color.Transparent
            ) { paddingValues ->

                if (fileItems.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                            .padding(horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_trash),
                            contentDescription = "Trash Icon",
                            modifier = Modifier
                                .height(262.dp)
                                .width(213.dp)
                        )

                        Text(
                            text = "The Recycle bin is empty",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 24.sp,
                            lineHeight = 24.sp,
                            color = localTheme.headingText
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Files deleted within 30 days can be restored\n from the recycle bin",
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Normal,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = localTheme.text700
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        TrashContent(
                            fileItems = fileItems,
                            selectedItems = selectedItems,
                            isSelectionMode = isSelectionMode,
                            onItemLongClick = onItemLongClick,
                            onItemSelect = onItemSelect,
                            modifier = Modifier.weight(1f),
                            themeViewModel = themeViewModel
                        )
                    }
                }
            }

            // Bottom Action Bar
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
                        // Restore Button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onRestoreSelected)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_restore),
                                contentDescription = "Restore",
                                tint = localTheme.headingText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Restore",
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = localTheme.text700
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Delete Button
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onDeleteSelected)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = "Delete",
                                modifier = Modifier.size(24.dp),
                                tint = localTheme.headingText
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Delete",
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = localTheme.text700
                            )
                        }
                    }
                }
            }
        }

        if (showRestoreDialog) {
            RestoreSuccessDialog(
                onDismiss = { showRestoreDialog = false },
                onOpenClick = {
                    showRestoreDialog = false
                    navController.navigate(Screens.LibraryScreen.route)
                }
            )
        }

        if (showDeleteBottomSheet) {
            DeleteBottomSheet(
                onDismissRequest = { showDeleteBottomSheet = false },
                onDelete = { showDeleteBottomSheet = false }
            )
        }
    }
}

@Composable
fun TrashContent(
    modifier: Modifier = Modifier,
    fileItems: List<FileItem>,
    selectedItems: Set<Long>, // Changed from Set<Int> to Set<Long>
    isSelectionMode: Boolean,
    onItemLongClick: (Long) -> Unit, // Changed from (Int) -> Unit
    onItemSelect: (Long) -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            modifier = modifier.fillMaxSize()
        ) {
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
                    TrashItemCard(
                        item = item,
                        isSelected = selectedItems.contains(item.id),
                        isSelectionMode = isSelectionMode,
                        onLongClick = { onItemLongClick(item.id) },
                        onSelect = { onItemSelect(item.id) },
                        themeViewModel = themeViewModel
                    )
                }
            }
        }
    }
}


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TrashItemCard(
    item: FileItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onLongClick: () -> Unit,
    onSelect: () -> Unit,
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

                // Selection Radio Button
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
