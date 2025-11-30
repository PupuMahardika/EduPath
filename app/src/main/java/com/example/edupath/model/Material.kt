package com.example.edupath.model

data class Material(
    val id: String,
    val icon: String,
    val title: String,
    val category: String,
    val rating: String,
    val duration: String,
    val description: String,
    val imageRes: Int? = null  // Resource ID untuk gambar lokal
)

data class MyMaterial(
    val id: String,
    val icon: String,
    val title: String,
    val category: String,
    val progress: Float,  // 0.0 to 1.0
    val duration: String,
    val description: String,
    val imageRes: Int? = null,  // Resource ID untuk gambar
    val lastAccessed: String  // Timestamp
)