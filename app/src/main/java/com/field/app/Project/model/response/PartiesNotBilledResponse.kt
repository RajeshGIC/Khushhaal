package com.field.app.Project.model.response

data class PartiesNotBilledResponse(
    val status: Boolean,
    val message: String,
    val NotBilledParties: List<NotBilledPartyItem>?
)

data class NotBilledPartyItem(
    val AccountID: String?,
    val PartyName: String?,
    val StationName: String?,
    val state: String?,
    val city_name: String?
)
