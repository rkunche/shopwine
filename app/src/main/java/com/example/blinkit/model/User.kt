package com.example.blinkit.model

data class User(
    val userId: String,
    val email: String,
    val name: String,
    val phone: String = "",
    val loginType: String, // "gmail" or "phone"
    val profilePicUrl: String = "",
    val lastLoginTime: Long = System.currentTimeMillis()
)

