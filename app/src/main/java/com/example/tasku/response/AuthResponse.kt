package com.example.tasku.response
data class AuthResponse(
    val pesan: String,
    val token: String?,
    val user: User?
)

data class User(
    val id: Int,
    val name: String,
    val email: String
)