package com.field.app.Project.model.request

data class SaleOrderPlaceRequest(
    val staff_id: String,
    val AccountID: String,
    val login_token: String,
    val PlantID: String,
    val PartyID: String,
    val PartyState: String,
    val DivisionID: String,
    val ItemDetails: List<SaleOrderItemRequest>
)

data class SaleOrderItemRequest(
    val ItemID: String,
    val PackQty: String,
    val OrderQty: String,
    val BasicRate: String,
    val TaxRate: String
)
