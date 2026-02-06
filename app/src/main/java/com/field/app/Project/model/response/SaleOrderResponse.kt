data class SaleOrderResponse(
    val status: Boolean,
    val message: String,
    val SaleOrderList: List<SaleOrderItem>?
)


data class SaleOrderItem(
    val OrderID: String?,
    val ChallanID: String?,
    val Transdate: String?,
    val OrderAmt: String?,
    val Crates: String?,
    val Cases: String?,
    val company: String?
)
