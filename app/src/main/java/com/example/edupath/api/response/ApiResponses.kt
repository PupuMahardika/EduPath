package com.example.edupath.api.response

import com.google.gson.annotations.SerializedName

// Response untuk daftar materi (JSON Array)
data class MaterialApiResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String
)

// Response untuk upload materi
data class UploadResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("success")
    val success: Boolean = true
)

// Request untuk update progress
data class ProgressRequest(
    @SerializedName("materialId")
    val materialId: String,

    @SerializedName("userId")
    val userId: String,

    @SerializedName("currentPage")
    val currentPage: Int = 0,

    @SerializedName("currentPosition")
    val currentPosition: Long = 0L,

    @SerializedName("progress")
    val progress: Float = 0f,

    @SerializedName("completed")
    val completed: Boolean = false
)

// Response untuk progress
data class ProgressResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("userId")
    val userId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("body")
    val body: String,

    @SerializedName("progress")
    val progress: Float = 0f,

    @SerializedName("completed")
    val completed: Boolean = false
)

// Response untuk thumbnail/gambar
data class ThumbnailResponse(
    @SerializedName("albumId")
    val albumId: Int,

    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("url")
    val url: String,

    @SerializedName("thumbnailUrl")
    val thumbnailUrl: String
)

// Generic API Response wrapper
data class ApiResponse<T>(
    @SerializedName("status")
    val status: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: T?
)