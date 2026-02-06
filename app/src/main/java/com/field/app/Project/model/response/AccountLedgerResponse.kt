package com.field.app.Project.model.response

data class AccountLedgerResponse(
    val status: Boolean,
    val message: String,
    val account_ledger: List<AccountLedgerData>?
)

data class AccountLedgerData(
    val passedFrom: String?,
    val VoucherID: String?,
    val Transdate: String?,
    val Narration: String?,
    val debit: Any?,   // API sends Int + String
    val credit: Any?,
    val Amount: Any?
)
