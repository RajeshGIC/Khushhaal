package com.field.app.Project.Screen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import com.field.app.Project.model.request.PendingOrderRequest
import com.field.app.Project.model.response.PendingOrderItem
import com.field.app.Project.model.response.PendingOrderResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Locale

class PendingOrders : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                PendingOrdersMainUI { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PendingOrdersMainUI(onBack: () -> Unit) {

    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    var isLoading by remember { mutableStateOf(true) }
    var orderList by remember { mutableStateOf<List<PendingOrderItem>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = orderList.filter {
        it.company?.contains(searchQuery, true) == true ||
                it.OrderID?.contains(searchQuery, true) == true
    }

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    LaunchedEffect(Unit) {
        val request = PendingOrderRequest(
            staff_id = PrefManager.getUserid(context),
            PlantID = "1",
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context)
        )

        ApiClient.apiService.getPendingOrders(request)
            .enqueue(object : Callback<PendingOrderResponse> {

                override fun onResponse(
                    call: Call<PendingOrderResponse>,
                    response: Response<PendingOrderResponse>
                ) {
                    isLoading = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        val sortedList = response.body()
                            ?.PendingOrderList
                            ?.sortedBy { parsePendingOrderDate(it.Transdate) }
                            ?: emptyList()

                        orderList = sortedList

                    } else {
                        Toast.makeText(context, "No pending orders", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<PendingOrderResponse>, t: Throwable) {
                    isLoading = false
                    Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
                }
            })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Pending Orders", color = Color.White, fontWeight = FontWeight.Bold)
                },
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

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                placeholder = { Text("Search by Order ID or Company") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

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
                            PendingOrderCardUI(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingOrderCardUI(item: PendingOrderItem) {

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

            // 🔹 Order ID + Date (with background kept)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3EAFD)
                ) {
                    Text(
                        text = " ${item.OrderID ?: "-"}",
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        ),
                        fontSize = 12.sp
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFE3EAFD)
                ) {
                    Text(
                        text = formatPendingOrderDate(item.Transdate),
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 4.dp
                        ),
                        fontSize = 12.sp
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

            // 🔹 Divider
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
                    text = "₹ ${item.OrderAmt ?: "0"}",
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


@Composable
fun PendingMetricItem(label: String, value: String?, icon: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value ?: "-", fontWeight = FontWeight.Bold)
        Text(text = label, fontSize = 12.sp, color = Color.Gray)
    }
}

fun formatPendingOrderDate(dateTime: String?): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSSSSS", Locale.getDefault())
        val output = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        output.format(input.parse(dateTime ?: "")!!)
    } catch (e: Exception) {
        "-"
    }
}
fun parsePendingOrderDate(dateTime: String?): Long {
    return try {
        val sdf = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss.SSSSSS",
            Locale.getDefault()
        )
        sdf.parse(dateTime ?: "")?.time ?: 0L
    } catch (e: Exception) {
        0L
    }
}
