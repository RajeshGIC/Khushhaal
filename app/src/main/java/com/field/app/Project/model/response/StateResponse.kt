package com.field.app.Project.model.response

data class StateResponse(
    val status: Boolean,
    val message: String,
    val state_data: List<StateData>?
)

data class StateData(
    val id: String,
    val country_id: String,
    val state_name: String,
    val status: String,
    val short_name: String,
    val state_code: String?
)
