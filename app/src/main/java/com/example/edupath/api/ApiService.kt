package com.example.edupath.api

import com.example.edupath.api.response.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // GET: Mendapatkan daftar materi (JSON Array)
    @GET("posts")
    suspend fun getMaterials(): Response<List<MaterialApiResponse>>

    // GET: Mendapatkan detail materi berdasarkan ID
    @GET("posts/{id}")
    suspend fun getMaterialDetail(
        @Path("id") materialId: Int
    ): Response<MaterialApiResponse>

    // POST: Upload materi baru
    @Multipart
    @POST("posts")
    suspend fun uploadMaterial(
        @Part("title") title: RequestBody,
        @Part("category") category: RequestBody,
        @Part("userId") userId: RequestBody,
        @Part file: MultipartBody.Part?
    ): Response<UploadResponse>

    // PUT: Update progress materi
    @PUT("posts/{id}")
    @Headers("Content-Type: application/json")
    suspend fun updateProgress(
        @Path("id") materialId: Int,
        @Body progressRequest: ProgressRequest
    ): Response<ProgressResponse>

    // GET: Mendapatkan gambar thumbnail
    @GET("photos/{id}")
    suspend fun getThumbnail(
        @Path("id") photoId: Int
    ): Response<ThumbnailResponse>

    // GET: Download gambar
    @Streaming
    @GET
    suspend fun downloadImage(@Url imageUrl: String): Response<ResponseBody>

    // GET: Mendapatkan progress user untuk material tertentu
    @GET("posts")
    suspend fun getUserProgress(
        @Query("userId") userId: String
    ): Response<List<ProgressResponse>>
}