package com.field.app.Project.model.request

data class StaffWiseItemRequest(
    val plant_id: String,
    val staff_id: String,
    val login_token: String,
    val dist_type: String,
    val dist_state_id: String,
    val DivisionID: String
)

