package com.anoweb.voice2notes.presentation.ui.bottomSheet

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme

/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoveToFolderBottomSheet(
    modifier: Modifier = Modifier,
    onDismissRequest: () -> Unit,
    onMoveToFolder: (Long) -> Unit,
    folders: List<Folder>,
    currentFolderId: Long? = null,
    selectedRecordingsCount: Int = 1,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        ModalBottomSheet(
            containerColor = localTheme.textFieldBg,
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp),
            dragHandle = {
                Image(
                    painter = painterResource(R.drawable.drag_handle),
                    contentDescription = null,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = if (selectedRecordingsCount == 1) {
                        "Move recording to folder"
                    } else {
                        "Move $selectedRecordingsCount recordings to folder"
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = localTheme.headingText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Folders List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(folders) { folder ->
                        FolderSelectionItem(
                            folder = folder,
                            isSelected = folder.id == currentFolderId,
                            onFolderClick = {
                                if (folder.id != currentFolderId) {
                                    onMoveToFolder(folder.id)
                                }
                            },
                            themeViewModel = themeViewModel
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Cancel Button
                Button(
                    onClick = onDismissRequest,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = localTheme.bottomSheetItemBg
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "Cancel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF565C67)
                    )
                }
            }
        }
    }
}

@Composable
fun FolderSelectionItem(
    folder: Folder,
    isSelected: Boolean,
    onFolderClick: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF5E60CE) else localTheme.borderColor
            ),
            colors = CardDefaults.cardColors(
                containerColor = if (isSelected) Color(0xFF5E60CE).copy(alpha = 0.1f) else localTheme.textFieldBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable {
                    if (!isSelected) {
                        onFolderClick()
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Folder Icon
                Icon(
                    painter = painterResource(
                        if (folder.isDefault) R.drawable.ic_folder else R.drawable.ic_folder
                    ),
                    contentDescription = "Folder",
                    tint = if (isSelected) Color(0xFF5E60CE) else Color(0xFF4EA8DE),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                // Folder Info
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = folder.name,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color(0xFF5E60CE) else localTheme.headingText
                        )

                        if (folder.isDefault) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Default",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF4EA8DE),
                                modifier = Modifier
                                    .background(
                                        Color(0xFF4EA8DE).copy(alpha = 0.1f),
                                        RoundedCornerShape(4.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${folder.recordingCount} recording${if (folder.recordingCount != 1) "s" else ""} • ${folder.dateCreated}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.textSecondaryMain
                    )
                }

                if (isSelected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_cloud_arrow_up), // You'll need a check icon
                        contentDescription = "Selected",
                        tint = Color(0xFF5E60CE),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
