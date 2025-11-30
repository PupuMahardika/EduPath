package com.example.edupath.data

data class UploadedMaterial(
    val id: String,
    val title: String,
    val category: String,
    val fileUri: String,
    val fileType: String, // "camera", "gallery", "document"
    val userId: String,
    val uploadedAt: Long = System.currentTimeMillis()
)