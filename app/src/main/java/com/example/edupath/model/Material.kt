package com.example.edupath.model

data class Material(
    val id: String,
    val title: String,
    val category: String,
    val fileUri: String,
    val fileType: String, // "image", "video", "pdf"
    val userId: String,
    val uploadedAt: Long = System.currentTimeMillis(),
    val fileSize: Long = 0L, // in bytes
    val duration: Long = 0L, // for video in milliseconds
    val totalPages: Int = 0, // for PDF
    val thumbnailUri: String? = null
)

data class MaterialProgress(
    val materialId: String,
    val userId: String,
    val currentPage: Int = 0, // for PDF
    val currentPosition: Long = 0L, // for video in milliseconds
    val progress: Float = 0f, // 0.0 to 1.0
    val lastAccessed: Long = System.currentTimeMillis(),
    val completed: Boolean = false
)