package com.field.app.Project.model.request

data class LoginRequest(
    val mobile: String,
    val password: String,
    val staff: String,   // "true" (as String as per API)
    val IMEI: String
)
