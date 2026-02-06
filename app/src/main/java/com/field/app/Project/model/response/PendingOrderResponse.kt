package com.field.app.Project.model.response

data class PendingOrderResponse(
    val status: Boolean,
    val message: String,
    val PendingOrderList: List<PendingOrderItem>?
)

data class PendingOrderItem(
    val OrderID: String?,
    val ChallanID: String?,
    val Transdate: String?,
    val OrderAmt: String?,
    val Crates: String?,
    val Cases: String?,
    val company: String?
)

