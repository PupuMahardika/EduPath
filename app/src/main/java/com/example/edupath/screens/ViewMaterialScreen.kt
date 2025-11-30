package com.example.edupath.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.edupath.repository.MaterialRepository
import com.example.edupath.ui.theme.PrimaryBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewMaterialScreen(
    materialId: String,
    onNavigateBack: () -> Unit
) {
    // Fetch material data
    val material = remember(materialId) {
        MaterialRepository.getMyMaterialById(materialId)
            ?: MaterialRepository.getMaterialById(materialId)
    }

    // Progress state
    var currentProgress by remember {
        mutableStateOf(
            (material as? com.example.edupath.model.MyMaterial)?.progress ?: 0f
        )
    }

    // Scroll state untuk track progress
    val scrollState = rememberScrollState()

    // Track scroll dan update progress
    LaunchedEffect(scrollState.value) {
        if (scrollState.maxValue > 0) {
            val scrollProgress = scrollState.value.toFloat() / scrollState.maxValue.toFloat()
            currentProgress = scrollProgress.coerceIn(0f, 1f)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = material?.let {
                            when (it) {
                                is com.example.edupath.model.MyMaterial -> it.title
                                is com.example.edupath.model.Material -> it.title
                                else -> "Material"
                            }
                        } ?: "Material",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        maxLines = 1
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        // Save progress before leaving
                        if (material is com.example.edupath.model.MyMaterial) {
                            MaterialRepository.updateProgress(materialId, currentProgress)
                        }
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .size(40.dp)
                            .background(PrimaryBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "P",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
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
            // Content Area with Scroll
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFF5F5F5))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(20.dp)
                ) {
                    // Material Icon/Image
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(PrimaryBlue.copy(alpha = 0.1f))
                            .align(Alignment.CenterHorizontally),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (material) {
                                is com.example.edupath.model.MyMaterial -> material.icon
                                is com.example.edupath.model.Material -> material.icon
                                else -> "📦"
                            },
                            fontSize = 60.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Material Info
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Description",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = when (material) {
                                    is com.example.edupath.model.MyMaterial -> material.description
                                    is com.example.edupath.model.Material -> material.description
                                    else -> "No description available"
                                },
                                fontSize = 14.sp,
                                color = Color.Gray,
                                lineHeight = 22.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Sample Content
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Course Content",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Sample lessons
                            repeat(10) { index ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (index * 10 < currentProgress * 100)
                                            Icons.Default.CheckCircle
                                        else
                                            Icons.Default.PlayCircle,
                                        contentDescription = null,
                                        tint = if (index * 10 < currentProgress * 100)
                                            PrimaryBlue
                                        else
                                            Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Lesson ${index + 1}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.Black
                                        )
                                        Text(
                                            text = "${(index + 1) * 5} minutes",
                                            fontSize = 12.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }

                                if (index < 9) {
                                    Divider(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        color = Color.LightGray.copy(alpha = 0.3f)
                                    )
                                }
                            }
                        }
                    }

                    // Extra space at bottom
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }

            // Progress Bar Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Progress",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "${(currentProgress * 100).toInt()}%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = currentProgress,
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
}