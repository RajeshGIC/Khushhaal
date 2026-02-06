package com.field.app.Project.model.request

data class SaleOrderRequest(
    val staff_id: String,
    val AccountID: String,
    val login_token: String,
    val PlantID: String,
    val from_date: String,
    val to_date: String
)

