package com.example.edupath.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.Material
import com.example.edupath.ui.theme.PrimaryBlue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    onNavigateBack: () -> Unit,
    onNavigateToCamera: () -> Unit,
    capturedImageUri: String? = null
) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    val scope = rememberCoroutineScope()

    var materialTitle by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Design") }
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileType by remember { mutableStateOf<String?>(null) }
    var isUploading by remember { mutableStateOf(false) }

    val categories = listOf("Design", "Programming", "UI/UX")
    val scrollState = rememberScrollState()

    LaunchedEffect(capturedImageUri) {
        if (capturedImageUri != null) {
            selectedFileUri = Uri.parse(capturedImageUri)
            selectedFileType = "image"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val type = context.contentResolver.getType(it)
            selectedFileUri = it
            selectedFileType = when {
                type?.startsWith("image/") == true -> "image"
                type?.startsWith("video/") == true -> "video"
                else -> "image"
            }
        }
    }

    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            selectedFileType = "pdf"
            context.contentResolver.takePersistableUriPermission(
                it,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Upload Material",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
        ) {
            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                // Title Input
                Text(
                    text = "Material Title",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryBlue,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = materialTitle,
                    onValueChange = { materialTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = {
                        Text(
                            text = "Enter material title",
                            color = Color.Gray
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryBlue,
                        unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Category Selection
                Text(
                    text = "Category",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryBlue,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = {
                                Text(
                                    text = category,
                                    fontSize = 14.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryBlue,
                                selectedLabelColor = Color.White,
                                containerColor = Color.Transparent,
                                labelColor = Color.Gray
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == category,
                                borderColor = if (selectedCategory == category) PrimaryBlue else Color.Gray.copy(
                                    alpha = 0.3f
                                )
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Preview selected file
                if (selectedFileUri != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF8F9FA)
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            when (selectedFileType) {
                                "image" -> {
                                    Image(
                                        painter = rememberAsyncImagePainter(selectedFileUri),
                                        contentDescription = "Selected Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                "video", "pdf" -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector = if (selectedFileType == "video")
                                                Icons.Default.VideoLibrary
                                            else
                                                Icons.Default.PictureAsPdf,
                                            contentDescription = null,
                                            tint = PrimaryBlue,
                                            modifier = Modifier.size(64.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "${selectedFileType?.uppercase()} Selected",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }

                            // Remove button
                            IconButton(
                                onClick = {
                                    selectedFileUri = null
                                    selectedFileType = null
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // Upload Options
                Text(
                    text = "Upload From",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = PrimaryBlue,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Camera Option
                UploadOptionCard(
                    icon = Icons.Default.CameraAlt,
                    title = "Camera",
                    subtitle = "Take a photo",
                    isSelected = selectedFileType == "image" && capturedImageUri != null,
                    onClick = onNavigateToCamera
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Gallery Option
                UploadOptionCard(
                    icon = Icons.Default.PhotoLibrary,
                    title = "Gallery",
                    subtitle = "Choose image or video",
                    isSelected = selectedFileType in listOf("image", "video") && capturedImageUri == null,
                    onClick = { galleryLauncher.launch("*/*") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // PDF Option
                UploadOptionCard(
                    icon = Icons.Default.InsertDriveFile,
                    title = "PDF Document",
                    subtitle = "Upload PDF file",
                    isSelected = selectedFileType == "pdf",
                    onClick = { documentLauncher.launch(arrayOf("application/pdf")) }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Fixed Submit Button at Bottom
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                ) {
                    Button(
                        onClick = {
                            if (materialTitle.isBlank()) {
                                Toast.makeText(context, "Please enter a title", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (selectedFileUri == null) {
                                Toast.makeText(context, "Please select a file", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            isUploading = true

                            scope.launch {
                                try {
                                    val session = preferencesManager.getCurrentSession().first()

                                    if (session != null) {
                                        val fileInfo = getFileInfo(context, selectedFileUri!!, selectedFileType!!)

                                        val material = Material(
                                            id = "material_${UUID.randomUUID()}",
                                            title = materialTitle,
                                            category = selectedCategory,
                                            fileUri = selectedFileUri.toString(),
                                            fileType = selectedFileType!!,
                                            userId = session.userId,
                                            fileSize = fileInfo.first,
                                            duration = fileInfo.second,
                                            totalPages = fileInfo.third
                                        )

                                        preferencesManager.saveMaterial(material)

                                        Toast.makeText(
                                            context,
                                            "Material uploaded successfully!",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        onNavigateBack()
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Please login first",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(
                                        context,
                                        "Upload failed: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } finally {
                                    isUploading = false
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue
                        ),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isUploading
                    ) {
                        if (isUploading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Text(
                                text = "SUBMIT",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadOptionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                PrimaryBlue.copy(alpha = 0.1f)
            else
                Color(0xFFF8F9FA)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(PrimaryBlue.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }
    }
}

private fun getFileInfo(context: Context, uri: Uri, fileType: String): Triple<Long, Long, Int> {
    var fileSize = 0L
    var duration = 0L
    var totalPages = 0

    try {
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            fileSize = pfd.statSize
        }

        when (fileType) {
            "video" -> {
                val retriever = android.media.MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    duration = retriever.extractMetadata(
                        android.media.MediaMetadataRetriever.METADATA_KEY_DURATION
                    )?.toLongOrNull() ?: 0L
                } finally {
                    retriever.release()
                }
            }
            "pdf" -> {
                totalPages = 10 // Default for now
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    return Triple(fileSize, duration, totalPages)
}