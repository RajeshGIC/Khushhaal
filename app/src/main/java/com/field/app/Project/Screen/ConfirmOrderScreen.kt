package com.field.app.Project.Screen

import android.content.ContentValues.TAG
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.field.app.Project.Screen.ui.theme.FieldAppTheme
import com.field.app.Project.Utils.PrefManager
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.order.OrderItem
import com.field.app.Project.model.request.SaleOrderItemRequest
import com.field.app.Project.model.request.SaleOrderPlaceRequest
import com.field.app.Project.model.response.SaleOrderPlaceResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ConfirmOrderScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val items =
            intent.getParcelableArrayListExtra<OrderItem>("order_items") ?: arrayListOf()

        val plantId = intent.getStringExtra("plant_id") ?: ""
        val partyId = intent.getStringExtra("party_id") ?: ""
        val partyState = intent.getStringExtra("party_state") ?: ""
        val division_id = intent.getStringExtra("division_id") ?: ""
        Log.d(TAG, "Received PlantID: $plantId")
        Log.d(TAG, "Received PartyID: $partyId")
        Log.d(TAG, "Received PartyState: $partyState")
        setContent {
            FieldAppTheme {
                ConfirmOrderUI(
                    initialItems = items,
                    plantId = plantId,
                    partyId = partyId,
                    partyState = partyState,
                    division_id = division_id,
                    onBack = { finish() }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmOrderUI(
    initialItems: List<OrderItem>,
    plantId: String,
    partyId: String,
    partyState: String,
    division_id : String,
    onBack: () -> Unit
) {

    val context = LocalContext.current
    var items by remember { mutableStateOf(initialItems) }
    var isPlacingOrder by remember { mutableStateOf(false) }

    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    /** ================= TOTAL CALCULATION (LIKE JAVA) ================= */

    val summary by remember(items, partyState) {
        derivedStateOf {

            var totalAmount = 0.0
            var totalTax = 0.0
            var cgst = 0.0
            var sgst = 0.0
            var igst = 0.0

            items.forEach { item ->

                val rate = item.basicRate.toDoubleOrNull() ?: 0.0
                val qty = item.orderQty
                val taxRate = item.taxRate.toDoubleOrNull() ?: 0.0

                val orderAmt = rate * qty
                val taxAmt = orderAmt * (taxRate / 100)

                totalAmount += orderAmt

                if (partyState == "UP") {
                    cgst += taxAmt / 2
                    sgst += taxAmt / 2
                } else {
                    igst += taxAmt
                }
            }

            totalTax = cgst + sgst + igst
            val payable = totalAmount + totalTax

            Log.d("CONFIRM_CALC", "TotalAmount=$totalAmount")
            Log.d("CONFIRM_CALC", "CGST=$cgst SGST=$sgst IGST=$igst")
            Log.d("CONFIRM_CALC", "TotalTax=$totalTax Payable=$payable")

            OrderSummary(
                totalAmount = totalAmount,
                totalTax = totalTax,
                cgst = cgst,
                sgst = sgst,
                igst = igst,
                payable = payable
            )
        }
    }

    /** ================= UI ================= */

    Scaffold(
        containerColor = Color(0xFFF4F6FA),

        topBar = {
            TopAppBar(
                title = { Text("Confirm Order", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0D1B3E)
                )
            )
        },

        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {

                SummaryRow("Amount", summary.totalAmount)
                SummaryRow("CGST", summary.cgst, visible = partyState == "UP")
                SummaryRow("SGST", summary.sgst, visible = partyState == "UP")
                SummaryRow("IGST", summary.igst, visible = partyState != "UP")
              //  SummaryRow("Tax", summary.totalTax)

                Divider(Modifier.padding(vertical = 6.dp))

                SummaryRow(
                    title = "Payable",
                    value = summary.payable,
                    bold = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0D1B3E),
                        disabledContainerColor = Color(0xFF0D1B3E).copy(alpha = 0.4f)
                    ),
                    enabled = items.isNotEmpty() && !isPlacingOrder,
                    onClick = {

                        isPlacingOrder = true

                        val request = SaleOrderPlaceRequest(
                            staff_id = PrefManager.getUserid(context),
                            AccountID = PrefManager.getAccountID(context),
                            login_token = PrefManager.getLoginToken(context),
                            PlantID = plantId,
                            PartyID = partyId,
                            PartyState = partyState,
                            DivisionID = division_id,
                            ItemDetails = items.map {
                                SaleOrderItemRequest(
                                    ItemID = it.itemId,
                                    PackQty = it.packQty,
                                    OrderQty = it.orderQty.toString(),
                                    BasicRate = it.basicRate,
                                    TaxRate = it.taxRate
                                )
                            }
                        )

                        ApiClient.apiService.placeSaleOrder(request)
                            .enqueue(object : Callback<SaleOrderPlaceResponse> {

                                override fun onResponse(
                                    call: Call<SaleOrderPlaceResponse>,
                                    response: Response<SaleOrderPlaceResponse>
                                ) {
                                    isPlacingOrder = false

                                    if (response.isSuccessful && response.body()?.status == true) {
                                        Toast.makeText(
                                            context,
                                            "Order Placed: ${response.body()?.data?.OrderID}",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        (context as ComponentActivity).finish()
                                        context.startActivity(
                                            Intent(context, HomeScreen::class.java).apply {
                                                flags =
                                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                            }
                                        )
                                    } else {
                                        Toast.makeText(
                                            context,
                                            response.body()?.message ?: "Order failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                override fun onFailure(
                                    call: Call<SaleOrderPlaceResponse>,
                                    t: Throwable
                                ) {
                                    isPlacingOrder = false
                                    Toast.makeText(context, "Network error", Toast.LENGTH_SHORT).show()
                                }
                            })
                    }
                ) {
                    Text(if (isPlacingOrder) "Placing..." else "Place Order")
                }
            }
        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
        ) {
            items(items, key = { it.itemId }) { item ->
                ConfirmItemRowCompact(
                    item = item,
                    onQtyChange = { newQty ->
                        items = items.map {
                            if (it.itemId == item.itemId)
                                it.copy(orderQty = newQty)
                            else it
                        }
                    },
                    onRemove = {
                        items = items.filterNot { it.itemId == item.itemId }
                    }
                )
            }
        }
    }
}
@Composable
fun SummaryRow(
    title: String,
    value: Double,
    visible: Boolean = true,
    bold: Boolean = false
) {
    if (!visible) return

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontSize = 14.sp)
        Text(
            text = "₹ ${"%.2f".format(value)}",
            fontSize = 14.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun ConfirmItemRowCompact(
    item: OrderItem,
    onQtyChange: (Int) -> Unit,
    onRemove: () -> Unit
) {

    var qty by remember {
        mutableStateOf(
            if (item.orderQty == 0) "" else item.orderQty.toString()
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {

            Text(
                text = item.description,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {

                /** Rate */
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("₹", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = item.basicRate,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // ✅ GST %
                    Text(
                        text = "GST ${item.taxRate}%",
                        fontSize = 12.sp,
                        color = Color(0xFF2E7D32), // green (optional)
                        fontWeight = FontWeight.Medium
                    )
                }


                /** Qty */
                Row(verticalAlignment = Alignment.CenterVertically) {

                    Text("Qty", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .width(70.dp)
                            .height(32.dp)
                            .border(1.dp, Color.LightGray, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = qty,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() }) {
                                    qty = value
                                    onQtyChange(value.toIntOrNull() ?: 0)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            ),
                            decorationBox = { inner ->
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (qty.isEmpty()) {
                                        Text("0", fontSize = 13.sp, color = Color.LightGray)
                                    }
                                    inner()
                                }
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color.Red
                        )
                    }
                }
            }
        }
    }
}
data class OrderSummary(
    val totalAmount: Double,
    val totalTax: Double,
    val cgst: Double,
    val sgst: Double,
    val igst: Double,
    val payable: Double
)
