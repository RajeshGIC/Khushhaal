package com.field.app.Project.model.response

data class UserData(
    val userId: String,
    val AccountID: String,
    val name: String,
    val email: String?,
    val mobile: String,
    val state: String?,
    val city: String?,
    val status: String,
    val SubActGroupID: String,
    val admin: String,
    val app_access: String,
    val login_token: String,
    val DeptData: List<DeptData>
)
