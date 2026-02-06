package com.field.app.Project.model.request

data class PartiesNotBilledRequest(
    val PlantID: String,
    val AccountID: String,
    val staff_id: String,
    val login_token: String,
    val from_date: String,
    val to_date: String
)
