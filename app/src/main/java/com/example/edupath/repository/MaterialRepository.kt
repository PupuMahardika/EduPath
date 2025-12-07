package com.example.edupath.repository

import com.example.edupath.api.ApiConfig
import com.example.edupath.api.response.*
import com.example.edupath.model.Material
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class MaterialRepository {

    private val apiService = ApiConfig.getApiService()

    // Mendapatkan daftar materi dari server (JSON Array)
    suspend fun getMaterialsFromServer(): Result<List<MaterialApiResponse>> {
        return try {
            val response = apiService.getMaterials()

            if (response.isSuccessful) {
                val materials = response.body() ?: emptyList()
                Result.success(materials)
            } else {
                Result.failure(Exception("Failed to fetch materials: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Mendapatkan detail materi berdasarkan ID
    suspend fun getMaterialDetail(materialId: Int): Result<MaterialApiResponse> {
        return try {
            val response = apiService.getMaterialDetail(materialId)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch material detail: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Upload materi ke server
    suspend fun uploadMaterial(
        title: String,
        category: String,
        userId: String,
        file: File?
    ): Result<UploadResponse> {
        return try {
            val titleBody = title.toRequestBody("text/plain".toMediaTypeOrNull())
            val categoryBody = category.toRequestBody("text/plain".toMediaTypeOrNull())
            val userIdBody = userId.toRequestBody("text/plain".toMediaTypeOrNull())

            val filePart = file?.let {
                val requestFile = it.asRequestBody("multipart/form-data".toMediaTypeOrNull())
                MultipartBody.Part.createFormData("file", it.name, requestFile)
            }

            val response = apiService.uploadMaterial(
                title = titleBody,
                category = categoryBody,
                userId = userIdBody,
                file = filePart
            )

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to upload material: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Update progress pembelajaran
    suspend fun updateProgress(
        materialId: Int,
        progressRequest: ProgressRequest
    ): Result<ProgressResponse> {
        return try {
            val response = apiService.updateProgress(materialId, progressRequest)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to update progress: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Mendapatkan thumbnail dari server (Binary Image)
    suspend fun getThumbnail(photoId: Int): Result<ThumbnailResponse> {
        return try {
            val response = apiService.getThumbnail(photoId)

            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Failed to fetch thumbnail: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Download gambar
    suspend fun downloadImage(imageUrl: String): Result<ByteArray> {
        return try {
            val response = apiService.downloadImage(imageUrl)

            if (response.isSuccessful && response.body() != null) {
                val bytes = response.body()!!.bytes()
                Result.success(bytes)
            } else {
                Result.failure(Exception("Failed to download image: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Mendapatkan progress user
    suspend fun getUserProgress(userId: String): Result<List<ProgressResponse>> {
        return try {
            val response = apiService.getUserProgress(userId)

            if (response.isSuccessful) {
                val progressList = response.body() ?: emptyList()
                Result.success(progressList)
            } else {
                Result.failure(Exception("Failed to fetch user progress: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}