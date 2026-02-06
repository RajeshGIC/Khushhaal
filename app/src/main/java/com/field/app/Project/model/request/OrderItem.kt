package com.field.app.Project.model.order

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class OrderItem(
    val itemId: String,
    val description: String,
    val packQty: String,
    val orderQty: Int,
    val basicRate: String,
    val taxRate: String
) : Parcelable
