package com.field.app.Project.model.response

data class DivisionResponse(
    val status: Boolean,
    val message: String,
    val DivisionList: List<DivisionData>?
)

data class DivisionData(
    val DivisionID: String,
    val DivisionName: String
)
