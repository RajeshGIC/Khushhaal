package com.field.app.Project.Screen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.field.app.Project.Utils.PrefManager
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.request.AccountLedgerRequest
import com.field.app.Project.model.response.AccountLedgerData
import com.field.app.Project.model.response.AccountLedgerResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class AccountLedgerScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val partyId = intent.getStringExtra("PartyID")

        setContent {
            FieldAppTheme {
                AccountLedgerUI(
                    partyId = partyId,
                    onBack = { finish() }
                )
            }
        }
    }
}
val DebitColor = Color(0xFFD32F2F)    // Red
val CreditColor = Color(0xFF388E3C)   // Green
val BalanceColor = Color(0xFF0D1B3E)  // Dark Blue
val LabelColor = Color(0xFF555555)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountLedgerUI(
    partyId: String?,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    val displayFormat = remember { SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()) }
    val apiFormat = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }

    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(true) }
    var ledgerList by remember { mutableStateOf<List<AccountLedgerData>>(emptyList()) }

    LaunchedEffect(partyId) {

        if (partyId.isNullOrEmpty()) {
            Toast.makeText(context, "Invalid Party ID", Toast.LENGTH_SHORT).show()
            isLoading = false
            return@LaunchedEffect
        }

        val cal = Calendar.getInstance()
        endDate = cal.time
        cal.set(Calendar.DAY_OF_MONTH, 1)
        startDate = cal.time

        fetchLedger(
            context,
            partyId,
            startDate!!,
            endDate!!,
            apiFormat,
            { isLoading = it },
            { ledgerList = it }
        )
    }

    /** DATE PICKERS **/
    if (showStartPicker) {
        val state = rememberDatePickerState(startDate?.time)
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        startDate = Date(it)
                        if (endDate != null) {
                            fetchLedger(
                                context, partyId!!,
                                startDate!!, endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { ledgerList = it }
                            )
                        }
                    }
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state) }
    }

    if (showEndPicker) {
        val state = rememberDatePickerState(endDate?.time)
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        endDate = Date(it)
                        if (startDate != null) {
                            fetchLedger(
                                context, partyId!!,
                                startDate!!, endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { ledgerList = it }
                            )
                        }
                    }
                    showEndPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Ledger", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D1B3E)
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
                .background(Color(0xFFF4F6FA))
        ) {

            /** DATE FILTER CARD **/
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = startDate?.let { displayFormat.format(it) } ?: "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("From Date") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.CalendarToday, null,
                                modifier = Modifier.clickable { showStartPicker = true })
                        }
                    )

                    OutlinedTextField(
                        value = endDate?.let { displayFormat.format(it) } ?: "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("To Date") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(Icons.Default.CalendarToday, null,
                                modifier = Modifier.clickable { showEndPicker = true })
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                ledgerList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No ledger data found", color = Color.Gray)
                    }
                }

                else -> {

                    val opening = ledgerList.openingBalance()
                    val closing = ledgerList.closingBalance()
                    val middleList = ledgerList.middleEntries()

                    LazyColumn {

                        /** OPENING BALANCE **/
                        opening?.let {
                            item {
                                BalanceHeaderCard(
                                    title = "Opening Balance",
                                    item = it
                                )
                            }
                        }

                        /** MIDDLE DATA – SINGLE VIEW **/
                        if (middleList.isNotEmpty()) {
                            item {
                                LedgerMiddleCombinedCard(middleList)
                            }
                        }

                        /** CLOSING BALANCE **/
                        closing?.let {
                            item {
                                BalanceHeaderCard(
                                    title = "Closing Balance",
                                    item = it
                                )
                            }
                        }
                    }
                }

            }
        }
    }
}

/** API **/
private fun fetchLedger(
    context: android.content.Context,
    partyId: String,
    startDate: Date,
    endDate: Date,
    apiFormat: SimpleDateFormat,
    onLoading: (Boolean) -> Unit,
    onResult: (List<AccountLedgerData>) -> Unit
) {
    onLoading(true)

    val request = AccountLedgerRequest(
        PlantID = "1",
        AccountID = PrefManager.getUserid(context),
        staff_id = PrefManager.getUserid(context),
        login_token = PrefManager.getLoginToken(context),
        PartyID = partyId,
        from_date = apiFormat.format(startDate),
        to_date = apiFormat.format(endDate)
    )

    ApiClient.apiService.getAccountLedger(request)
        .enqueue(object : Callback<AccountLedgerResponse> {
            override fun onResponse(
                call: Call<AccountLedgerResponse>,
                response: Response<AccountLedgerResponse>
            ) {
                onLoading(false)
                if (response.isSuccessful && response.body()?.status == true) {
                    onResult(response.body()?.account_ledger ?: emptyList())
                } else onResult(emptyList())
            }

            override fun onFailure(call: Call<AccountLedgerResponse>, t: Throwable) {
                onLoading(false)
                Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
            }
        })
}

private fun List<AccountLedgerData>.openingBalance() =
    firstOrNull { it.Narration.equals("Opening Balance", true) }

private fun List<AccountLedgerData>.closingBalance() =
    firstOrNull { it.Narration.equals("Closing Balance", true) }

private fun List<AccountLedgerData>.middleEntries() =
    filter {
        !it.Narration.equals("Opening Balance", true) &&
                !it.Narration.equals("Closing Balance", true)
    }
@Composable
fun BalanceHeaderCard(
    title: String,
    item: AccountLedgerData
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    formatApiDate(item.Transdate),
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }

            Spacer(Modifier.height(8.dp))
            Divider()
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Debit : ${item.debit ?: "-"}",
                    fontWeight = FontWeight.Medium,
                    color = DebitColor
                )
                Text(
                    text = "Credit : ${item.credit ?: "-"}",
                    fontWeight = FontWeight.Medium,
                    color = CreditColor
                )
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "Balance : ${item.Amount ?: "-"}",
                fontWeight = FontWeight.Medium,
                color = BalanceColor,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun LedgerMiddleCombinedCard(list: List<AccountLedgerData>) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {

        Column(modifier = Modifier.padding(12.dp)) {

            list.forEachIndexed { index, item ->

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.passedFrom ?: "-",
                        fontWeight = FontWeight.Bold,
                        color = BalanceColor
                    )
                    Text(
                        formatApiDate(item.Transdate),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }

                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Voucher ID : ${item.VoucherID ?: "-"}",
                    fontSize = 12.sp,
                    color = LabelColor
                )

                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Debit : ${item.debit ?: "-"}",
                        fontWeight = FontWeight.Medium,
                        color = DebitColor
                    )
                    Text(
                        text = "Credit : ${item.credit ?: "-"}",
                        fontWeight = FontWeight.Medium,
                        color = CreditColor
                    )
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Balance : ${item.Amount ?: "-"}",
                    fontWeight = FontWeight.Medium,
                    color = BalanceColor
                )

                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.Narration ?: "-",
                    fontSize = 12.sp,
                    color = Color.DarkGray
                )

                if (index != list.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                    Divider(color = Color(0xFFE0E0E0))
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}


fun formatApiDate(date: String?): String {
    return try {
        val apiFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        date?.let { displayFormat.format(apiFormat.parse(it)!!) } ?: "-"
    } catch (e: Exception) {
        "-"
    }
}
