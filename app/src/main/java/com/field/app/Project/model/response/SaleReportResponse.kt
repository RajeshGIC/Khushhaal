package com.field.app.Project.model.response

data class SaleReportResponse(
    val status: Boolean,
    val message: String,
    val SaleReport: List<SaleReportData>?
)

data class SaleReportData(
    val AccountID: String?,
    val company: String?,
    val StationName: String?,
    val SalesID: String?,
    val BillAmt: String?,
    val Transdate: String?
)
