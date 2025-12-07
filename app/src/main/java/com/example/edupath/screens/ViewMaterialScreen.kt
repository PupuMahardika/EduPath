package com.example.edupath.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.rememberAsyncImagePainter
import com.example.edupath.datastore.PreferencesManager
import com.example.edupath.model.MaterialProgress
import com.example.edupath.ui.theme.PrimaryBlue
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewMaterialScreen(
    materialId: String,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    val scope = rememberCoroutineScope()

    var material by remember { mutableStateOf<com.example.edupath.model.Material?>(null) }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    var materialProgress by remember { mutableStateOf<MaterialProgress?>(null) }

    LaunchedEffect(materialId) {
        material = preferencesManager.getMaterialById(materialId).first()
        val session = preferencesManager.getCurrentSession().first()
        currentUserId = session?.userId

        if (currentUserId != null) {
            materialProgress = preferencesManager.getMaterialProgress(materialId, currentUserId!!).first()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = material?.title ?: "Material",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1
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
        material?.let { mat ->
            when (mat.fileType) {
                "pdf" -> PdfViewer(
                    material = mat,
                    materialProgress = materialProgress,
                    userId = currentUserId ?: "",
                    preferencesManager = preferencesManager,
                    modifier = Modifier.padding(paddingValues)
                )
                "video" -> VideoViewer(
                    material = mat,
                    materialProgress = materialProgress,
                    userId = currentUserId ?: "",
                    preferencesManager = preferencesManager,
                    modifier = Modifier.padding(paddingValues)
                )
                "image" -> ImageViewer(
                    material = mat,
                    modifier = Modifier.padding(paddingValues)
                )
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Unsupported file type")
                    }
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        }
    }
}

@Composable
fun PdfViewer(
    material: com.example.edupath.model.Material,
    materialProgress: MaterialProgress?,
    userId: String,
    preferencesManager: PreferencesManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentPage by remember { mutableStateOf(materialProgress?.currentPage ?: 0) }
    var totalPages by remember { mutableStateOf(material.totalPages) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var pdfRenderer by remember { mutableStateOf<PdfRenderer?>(null) }

    val scrollState = rememberScrollState()

    LaunchedEffect(material.fileUri) {
        try {
            val uri = Uri.parse(material.fileUri)
            val fileDescriptor = context.contentResolver.openFileDescriptor(uri, "r")

            fileDescriptor?.let { fd ->
                pdfRenderer = PdfRenderer(fd)
                totalPages = pdfRenderer?.pageCount ?: 0

                // Render first page or saved page
                renderPage(pdfRenderer, currentPage) { bitmap ->
                    currentBitmap = bitmap
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            currentBitmap?.recycle()
            pdfRenderer?.close()
        }
    }

    // Auto-save progress
    LaunchedEffect(currentPage) {
        delay(2000)
        if (userId.isNotEmpty()) {
            val progress = if (totalPages > 0) currentPage.toFloat() / totalPages else 0f
            val newProgress = MaterialProgress(
                materialId = material.id,
                userId = userId,
                currentPage = currentPage,
                progress = progress,
                completed = currentPage >= totalPages - 1
            )
            preferencesManager.saveMaterialProgress(newProgress)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // PDF Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(Color(0xFFF5F5F5))
                .verticalScroll(scrollState),
            contentAlignment = Alignment.Center
        ) {
            currentBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "PDF Page",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentScale = ContentScale.FillWidth
                )
            } ?: run {
                CircularProgressIndicator(color = PrimaryBlue)
            }
        }

        // Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            // Page info and progress
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Page ${currentPage + 1} of $totalPages",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "${((currentPage + 1).toFloat() / totalPages * 100).roundToInt()}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = if (totalPages > 0) (currentPage + 1).toFloat() / totalPages else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBlue,
                trackColor = Color(0xFFE0E0E0)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Button(
                    onClick = {
                        if (currentPage > 0) {
                            currentPage--
                            renderPage(pdfRenderer, currentPage) { bitmap ->
                                currentBitmap?.recycle()
                                currentBitmap = bitmap
                            }
                        }
                    },
                    enabled = currentPage > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    Icon(Icons.Default.ArrowBack, "Previous")
                    Spacer(Modifier.width(8.dp))
                    Text("Previous")
                }

                Button(
                    onClick = {
                        if (currentPage < totalPages - 1) {
                            currentPage++
                            renderPage(pdfRenderer, currentPage) { bitmap ->
                                currentBitmap?.recycle()
                                currentBitmap = bitmap
                            }
                        }
                    },
                    enabled = currentPage < totalPages - 1,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryBlue
                    )
                ) {
                    Text("Next")
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, "Next")
                }
            }
        }
    }
}

private fun renderPage(
    pdfRenderer: PdfRenderer?,
    pageIndex: Int,
    onBitmapReady: (Bitmap) -> Unit
) {
    pdfRenderer?.let { renderer ->
        if (pageIndex >= 0 && pageIndex < renderer.pageCount) {
            val page = renderer.openPage(pageIndex)
            val bitmap = Bitmap.createBitmap(
                page.width * 2,
                page.height * 2,
                Bitmap.Config.ARGB_8888
            )
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            onBitmapReady(bitmap)
        }
    }
}

@Composable
fun VideoViewer(
    material: com.example.edupath.model.Material,
    materialProgress: MaterialProgress?,
    userId: String,
    preferencesManager: PreferencesManager,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var exoPlayer by remember { mutableStateOf<ExoPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var duration by remember { mutableStateOf(0L) }

    DisposableEffect(material.fileUri) {
        val player = ExoPlayer.Builder(context).build().apply {
            val mediaItem = MediaItem.fromUri(Uri.parse(material.fileUri))
            setMediaItem(mediaItem)
            prepare()

            // Seek to saved position
            if (materialProgress != null && materialProgress.currentPosition > 0) {
                seekTo(materialProgress.currentPosition)
            }

            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_READY) {
                        duration = this@apply.duration
                    }
                }

                override fun onIsPlayingChanged(playing: Boolean) {
                    isPlaying = playing
                }
            })
        }

        exoPlayer = player

        onDispose {
            player.release()
        }
    }

    // Update progress periodically
    LaunchedEffect(exoPlayer) {
        while (true) {
            exoPlayer?.let { player ->
                currentPosition = player.currentPosition

                // Auto-save progress every 5 seconds
                if (userId.isNotEmpty() && duration > 0) {
                    val progress = currentPosition.toFloat() / duration
                    val newProgress = MaterialProgress(
                        materialId = material.id,
                        userId = userId,
                        currentPosition = currentPosition,
                        progress = progress,
                        completed = progress >= 0.95f
                    )
                    preferencesManager.saveMaterialProgress(newProgress)
                }
            }
            delay(1000)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Video Player
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Progress Info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDuration(currentPosition),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(
                    text = "${((currentPosition.toFloat() / duration * 100).takeIf { !it.isNaN() } ?: 0f).roundToInt()}%",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryBlue
                )
                Text(
                    text = formatDuration(duration),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = if (duration > 0) currentPosition.toFloat() / duration else 0f,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = PrimaryBlue,
                trackColor = Color(0xFFE0E0E0)
            )
        }
    }
}

private fun formatDuration(millis: Long): String {
    val seconds = millis / 1000
    val minutes = seconds / 60
    val hours = minutes / 60

    return when {
        hours > 0 -> String.format("%d:%02d:%02d", hours, minutes % 60, seconds % 60)
        else -> String.format("%d:%02d", minutes, seconds % 60)
    }
}

@Composable
fun ImageViewer(
    material: com.example.edupath.model.Material,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = rememberAsyncImagePainter(Uri.parse(material.fileUri)),
                contentDescription = material.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}