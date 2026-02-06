package com.field.app.Project.model.request

data class AccountLedgerRequest(
    val PlantID: String,
    val AccountID: String,
    val staff_id: String,
    val login_token: String,
    val PartyID: String,
    val from_date: String,
    val to_date: String
)
