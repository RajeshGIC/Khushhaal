package com.field.app.Project.model.request

data class AddTourRequest(
    val PlantID: String,
    val staff_id: String,
    val login_token: String,
    val cust_ID: String?,
    val purpose: String,
    val start_date: String,
    val end_date: String,
    val state: String,
    val city: String,
    val area: String,
    val remark: String
)

