package com.field.app.Project.model.request

data class PendingOrderRequest(
    val staff_id: String,
    val PlantID: String,
    val AccountID: String,
    val login_token: String
)
