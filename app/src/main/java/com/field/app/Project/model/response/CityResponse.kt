package com.field.app.Project.model.response

data class CityResponse(
    val status: Boolean,
    val message: String,
    val city_data: List<CityData>?
)

data class CityData(
    val id: String,
    val city_name: String,
    val state_id: String,
    val status: String
)
