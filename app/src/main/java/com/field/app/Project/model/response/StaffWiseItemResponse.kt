package com.field.app.Project.model.response

data class StaffWiseItemResponse(
    val status: Boolean,
    val message: String,
    val item_data: List<CategoryData>
)

data class CategoryData(
    val id: String,
    val name: String,
    val ItemList: List<ItemData>
)

data class ItemData(
    val item_code: String,
    val description: String,

    // 🔹 Added missing fields
    val hsn_code: String? = null,
    val tax: String? = null,
    val unit: String? = null,
    val case_qty: String? = null,
    val crate_qty: String? = null,
    val case_weight: String? = null,
    val local_supply_in: String? = null,
    val taxrate: String? = null,
    val rate: String? = null,
    val CatID: String? = null,

    // 🔹 App-side field (NOT from API)
    var qty: Int = 0
)
