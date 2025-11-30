package com.example.edupath.data

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val createdAt: Long = System.currentTimeMillis()
)