package com.field.app.Project.model.response

data class LoginResponse(
    val status: Boolean,
    val message: String,
    val user_data: UserData?
)
