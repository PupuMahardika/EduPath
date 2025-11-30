package com.example.edupath.data

data class UserSession(
    val userId: String,
    val userName: String,
    val userEmail: String,
    val isLoggedIn: Boolean = true,
    val loginTime: Long = System.currentTimeMillis()
)