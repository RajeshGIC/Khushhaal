package com.field.app.Project.model.response

data class ItemsNotBilledResponse(
    val status: Boolean,
    val message: String,
    val ItemsNotBill: List<ItemNotBilled>?
)

data class ItemNotBilled(
    val ItemID: String?,
    val ItemName: String?,
    val hsn_code: String?,
    val unit: String?,
    val crate_qty: String?,
    val case_weight: String?,
    val local_supply_in: String?,
    val taxrate: String?,
    val CategoryName: String?
)

