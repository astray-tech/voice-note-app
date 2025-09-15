package com.anoweb.voice2notes.presentation.ui.feedback

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.UUID
/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendFeedbackScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    // State holders for the input fields
    var feedbackText by remember { mutableStateOf("") }
    var emailText by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showErrorDialog by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Firebase instances
    val storage = FirebaseStorage.getInstance()
    val firestore = FirebaseFirestore.getInstance()
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isNotEmpty()) {
            val remainingSlots = 9 - selectedImages.size
            val newImages = uris.take(remainingSlots)
            selectedImages = selectedImages + newImages
        }
    }
    // Permission launcher for different Android versions
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            imagePickerLauncher.launch("image/*")
        } else {
            errorMessage = "Storage permission is required to select images"
            showErrorDialog = true
        }
    }
    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF4EA8DE),
                Color(0xFF5E60CE),
                Color(0xFF7A43D1),
            )
        )
    }
    // Image picker launcher


    // Function to check and request permissions based on Android version
    fun checkAndRequestPermissions() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                // Android 13+ (API 33+) - READ_MEDIA_IMAGES
                val permission = Manifest.permission.READ_MEDIA_IMAGES
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    imagePickerLauncher.launch("image/*")
                } else {
                    permissionLauncher.launch(arrayOf(permission))
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                // Android 10-12 (API 29-32) - READ_EXTERNAL_STORAGE
                val permission = Manifest.permission.READ_EXTERNAL_STORAGE
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    imagePickerLauncher.launch("image/*")
                } else {
                    permissionLauncher.launch(arrayOf(permission))
                }
            }
            else -> {
                // Android 7-9 (API 24-28) - READ_EXTERNAL_STORAGE
                val permission = Manifest.permission.READ_EXTERNAL_STORAGE
                if (ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED) {
                    imagePickerLauncher.launch("image/*")
                } else {
                    permissionLauncher.launch(arrayOf(permission))
                }
            }
        }
    }

    // Function to upload images to Firebase Storage
    suspend fun uploadImages(feedbackId: String): List<String> {
        val imageUrls = mutableListOf<String>()

        selectedImages.forEachIndexed { index, uri ->
            try {
                val imageRef = storage.reference
                    .child("feedback_images")
                    .child(feedbackId)
                    .child("image_$index.jpg")

                val uploadTask = imageRef.putFile(uri).await()
                val downloadUrl = uploadTask.storage.downloadUrl.await()
                imageUrls.add(downloadUrl.toString())
            } catch (e: Exception) {
                throw e
            }
        }

        return imageUrls
    }

    // Function to save feedback to Firestore
    suspend fun saveFeedbackToFirestore(feedbackId: String, imageUrls: List<String>) {
        val feedbackData = hashMapOf(
            "feedbackId" to feedbackId,
            "feedbackText" to feedbackText.trim(),
            "email" to emailText.trim(),
            "imageUrls" to imageUrls,
            "timestamp" to FieldValue.serverTimestamp(),
            "status" to "submitted"
        )

        firestore.collection("feedback")
            .document(feedbackId)
            .set(feedbackData)
            .await()
    }

    // Function to handle send feedback
    fun sendFeedback() {
        if (feedbackText.trim().isEmpty()) {
            errorMessage = "Please enter your feedback"
            showErrorDialog = true
            return
        }

        if (emailText.trim().isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(emailText.trim()).matches()) {
            errorMessage = "Please enter a valid email address"
            showErrorDialog = true
            return
        }

        isUploading = true
        val feedbackId = UUID.randomUUID().toString()

        coroutineScope.launch {
            try {
                // Upload images first (if any)
                val imageUrls = if (selectedImages.isNotEmpty()) {
                    uploadImages(feedbackId)
                } else {
                    emptyList()
                }

                // Save feedback to Firestore
                saveFeedbackToFirestore(feedbackId, imageUrls)

                isUploading = false
                showSuccessDialog = true

                // Reset form
                feedbackText = ""
                emailText = ""
                selectedImages = emptyList()

            } catch (e: Exception) {
                isUploading = false
                errorMessage = "Failed to send feedback: ${e.message}"
                showErrorDialog = true
            }
        }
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
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "Send Feedback",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                navController.navigateUp()
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_back),
                                    contentDescription = "Back",
                                    tint = localTheme.headingText
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                containerColor = Color.Transparent
            ) { contentPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(contentPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

                        // 2. Feedback Section
                        Text(
                            text = "Feedback",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = localTheme.headingText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box {
                            TextField(
                                value = feedbackText,
                                onValueChange = { if (it.length <= 1000) feedbackText = it },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                placeholder = {
                                    Text(
                                        "Tell us a bit more about your questions or suggestions.",
                                        style = TextStyle(
                                            fontSize = 14.sp
                                        ),
                                        color = localTheme.text400,
                                        modifier = Modifier.padding(top = 3.dp),
                                        lineHeight = 20.sp
                                    )
                                },
                                textStyle = TextStyle(
                                    fontSize = 14.sp
                                ),
                                shape = RoundedCornerShape(12.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                    cursorColor = localTheme.cursorColor,
                                    unfocusedContainerColor = localTheme.textFieldBg,
                                    focusedContainerColor = localTheme.textFieldBg
                                )
                            )
                            Text(
                                text = "${feedbackText.length}/1000",
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(12.dp),
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // 3. Email Section
                        Text(
                            text = "Email",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = localTheme.headingText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        TextField(
                            value = emailText,
                            onValueChange = { emailText = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = {
                                Text(
                                    "Email",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(12.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                cursorColor = localTheme.cursorColor,
                                unfocusedContainerColor = localTheme.textFieldBg,
                                focusedContainerColor = localTheme.textFieldBg
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // 4. Photos Section
                        Text(
                            text = "Photos ${selectedImages.size}/9",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = localTheme.headingText
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .background(localTheme.textFieldBg, RoundedCornerShape(12.dp))
                                .clickable {
                                    if (selectedImages.size < 9) {
                                        checkAndRequestPermissions()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selectedImages.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(localTheme.textFieldBg, RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${selectedImages.size} / 9",
                                        color = localTheme.headingText,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Icon(
                                painter = painterResource(R.drawable.add_image_from_gallery),
                                contentDescription = "Add photo",
                                tint = localTheme.headingText
                            )
                        }

                        Spacer(modifier = Modifier.height(48.dp))

                        // 5. Send Button
                        Button(
                            onClick = { sendFeedback() },
                            enabled = !isUploading && feedbackText.trim().isNotEmpty() && emailText.trim().isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .background(
                                brush = gradientBrush,
                                shape = RoundedCornerShape(8.dp)
                            )
                            ,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor =
                                    Color.Transparent ,
                                contentColor =
                                    Color.White
                            )
                        ) {
                            if (isUploading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Sending...",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            } else {
                                Text(
                                    text = "Send",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }

        // Success Dialog
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                title = { Text("Success") },
                text = { Text("Your feedback has been sent successfully!") },
                confirmButton = {
                    TextButton(onClick = {
                        showSuccessDialog = false
                        navController.navigateUp()
                    }) {
                        Text("OK")
                    }
                }
            )
        }

        // Error Dialog
        if (showErrorDialog) {
            AlertDialog(
                onDismissRequest = { showErrorDialog = false },
                title = { Text("Error") },
                text = { Text(errorMessage) },
                confirmButton = {
                    TextButton(onClick = { showErrorDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }
    }
}