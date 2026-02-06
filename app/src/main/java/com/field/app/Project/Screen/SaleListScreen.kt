package com.field.app.Project.Screen

import SaleOrderItem
import SaleOrderResponse
import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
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
import androidx.compose.material.icons.filled.Search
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
import com.field.app.Project.model.request.SaleOrderRequest
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class SaleListScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                SaleOrderMainUI { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaleOrderMainUI(onBack: () -> Unit) {

    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    var isLoading by remember { mutableStateOf(true) }
    var orderList by remember { mutableStateOf<List<SaleOrderItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    var fromDate by remember { mutableStateOf(getMonthStartDate()) }
    var toDate by remember { mutableStateOf(getTodayDate()) }

    val filteredList = orderList.filter {
        it.company?.contains(searchQuery, true) == true ||
                it.OrderID?.contains(searchQuery, true) == true
    }

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    LaunchedEffect(fromDate, toDate) {
        isLoading = true

        val request = SaleOrderRequest(
            staff_id = PrefManager.getUserid(context),
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context),
            PlantID = "1",
            from_date = fromDate,
            to_date = toDate
        )
        Log.d("SaleOrderRequest", request.toString())
        ApiClient.apiService.getSaleOrderList(request)
            .enqueue(object : Callback<SaleOrderResponse> {

                override fun onResponse(
                    call: Call<SaleOrderResponse>,
                    response: Response<SaleOrderResponse>
                ) {
                    isLoading = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        orderList = response.body()?.SaleOrderList ?: emptyList()
                    } else {
                        orderList = emptyList()
                        Toast.makeText(context, "No orders found", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<SaleOrderResponse>, t: Throwable) {
                    isLoading = false
                    Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
                }
            })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sale Orders", color = Color.White, fontWeight = FontWeight.Bold) },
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
                .background(Color(0xFFF4F6FA))
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateSelectorUI("From Date", fromDate) {
                    openDatePicker(context) { fromDate = it }
                }
                DateSelectorUI("To Date", toDate) {
                    openDatePicker(context) { toDate = it }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                placeholder = { Text("Search by Order ID or Company") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                filteredList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No orders found", color = Color.Gray)
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp)
                    ) {
                        items(filteredList) { item ->
                            SaleOrderCardUI(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.DateSelectorUI(
    label: String,
    date: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .background(Color.White, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(date, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SaleOrderCardUI(item: SaleOrderItem) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            // 🔹 Order ID + Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3EAFD)
                ) {
                    Text(
                        text = " ${item.OrderID ?: "-"}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3EAFD)
                ) {

                    Text(
                        text = formatOrderDate(item.Transdate),
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 🔹 Company Name
            Text(
                text = item.company ?: "-",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            // 🔹 Divider Line
            Divider(
                thickness = 1.dp,
                color = Color.LightGray
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Amount
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💰", fontSize = 18.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = " ₹ ${item.OrderAmt ?: "0"}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 🔹 Crates & Cases
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📦", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Crates : ${item.Crates ?: "0"}",
                        fontSize = 14.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🧾", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cases : ${item.Cases ?: "0"}",
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}


/* ---------------- HELPERS ---------------- */

fun openDatePicker(context: android.content.Context, onDateSelected: (String) -> Unit) {
    val cal = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, y, m, d ->
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            cal.set(y, m, d)
            onDateSelected(sdf.format(cal.time))
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

fun getTodayDate(): String =
    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

fun getMonthStartDate(): String {
    val cal = Calendar.getInstance()
    cal.set(Calendar.DAY_OF_MONTH, 1)
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(cal.time)
}

fun formatOrderDate(dateTime: String?): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSSSS", Locale.getDefault())
        val output = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        output.format(input.parse(dateTime ?: "")!!)
    } catch (e: Exception) {
        "-"
    }
}
