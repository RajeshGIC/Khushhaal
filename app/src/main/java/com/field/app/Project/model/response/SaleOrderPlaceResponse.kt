package com.field.app.Project.model.response

data class SaleOrderPlaceResponse(
    val status: Boolean,
    val message: String,
    val data: SaleOrderData?
)

data class SaleOrderData(
    val PlantID: String,
    val FY: Int,
    val OrderID: String,
    val AccountID: String,
    val AccountID2: String,
    val OrderStatus: String,
    val order_type: String,
    val Transdate: String,
    val UserID: String,
    val GSTNO: String
)

