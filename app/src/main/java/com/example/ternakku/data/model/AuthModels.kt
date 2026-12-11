package com.example.ternakku.data.model

/** Body untuk POST /auth/login */
data class LoginRequest(
    val email: String,
    val password: String,
)

/** Body untuk POST /auth/register */
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null,
)

/** Response login: { message, token, user: { id, username } } */
data class LoginResponse(
    val message: String?,
    val token: String,
    val user: UserDto,
)

/** Response register: { message, data: { id, username, email, ... } } */
data class RegisterResponse(
    val message: String?,
    val data: UserDto?,
)
