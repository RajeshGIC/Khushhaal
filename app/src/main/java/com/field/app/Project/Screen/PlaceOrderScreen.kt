package com.field.app.Project.Screen

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.field.app.Project.Utils.PrefManager
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.order.OrderItem
import com.field.app.Project.model.request.DistributorRequest
import com.field.app.Project.model.request.DivisionRequest
import com.field.app.Project.model.request.StaffWiseItemRequest
import com.field.app.Project.model.response.*
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PlaceOrderScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                PlaceOrderUI { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceOrderUI(onBack: () -> Unit) {

    val context = LocalContext.current
    val activity = context as ComponentActivity
    val view = LocalView.current
    val window = activity.window

    /* ---------------- STATE ---------------- */

    var distributorList by remember { mutableStateOf<List<DistributorData>>(emptyList()) }
    var selectedDistributor by remember {
        mutableStateOf<DistributorData?>(
            activity.intent.getParcelableExtra("selected_distributor")
        )
    }

    var divisionList by remember { mutableStateOf<List<DivisionData>>(emptyList()) }
    var selectedDivision by remember { mutableStateOf<DivisionData?>(null) }

    var categoryList by remember { mutableStateOf<List<CategoryData>>(emptyList()) }
    var selectedItems by remember { mutableStateOf<List<OrderItem>>(emptyList()) }

    var distributorSearch by remember { mutableStateOf("") }
    var itemSearch by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf("ALL") }

    var distributorExpanded by remember { mutableStateOf(false) }
    var divisionExpanded by remember { mutableStateOf(false) }

    /* ---------------- STATUS BAR ---------------- */

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    /* ---------------- TOTAL ---------------- */

    val totalAmount by remember(selectedItems) {
        derivedStateOf {
            selectedItems.sumOf {
                (it.basicRate.toDoubleOrNull() ?: 0.0) * it.orderQty
            }

        }
    }

    /* ---------------- LOAD DISTRIBUTORS ---------------- */

    LaunchedEffect(Unit) {
        ApiClient.apiService.getDistributors(
            DistributorRequest(
                plant_id = "1",
                staff_id = PrefManager.getUserid(context),
                AccountID = PrefManager.getAccountID(context),
                login_token = PrefManager.getLoginToken(context)
            )
        ).enqueue(object : Callback<DistributorResponse> {
            override fun onResponse(
                call: Call<DistributorResponse>,
                response: Response<DistributorResponse>
            ) {
                distributorList = response.body()?.customer_data ?: emptyList()
            }

            override fun onFailure(call: Call<DistributorResponse>, t: Throwable) {}
        })
    }

    /* ---------------- LOAD DIVISIONS ---------------- */

    LaunchedEffect(Unit) {
        ApiClient.apiService.getStaffItemDivisionList(
            DivisionRequest(
                PlantID = "1",
                staff_id = PrefManager.getUserid(context),
                AccountID = "",
                login_token = PrefManager.getLoginToken(context)
            )
        ).enqueue(object : Callback<DivisionResponse> {
            override fun onResponse(
                call: Call<DivisionResponse>,
                response: Response<DivisionResponse>
            ) {
                divisionList = response.body()?.DivisionList ?: emptyList()
            }

            override fun onFailure(call: Call<DivisionResponse>, t: Throwable) {}
        })
    }

    /* ---------------- LOAD ITEMS (ONLY WHEN BOTH SELECTED) ---------------- */

    LaunchedEffect(selectedDistributor, selectedDivision) {

        if (selectedDistributor == null || selectedDivision == null) {
            categoryList = emptyList()
            selectedItems = emptyList()
            return@LaunchedEffect
        }

        ApiClient.apiService.getStaffWiseItemList(
            StaffWiseItemRequest(
                plant_id = selectedDistributor?.PlantID ?: "1",
                staff_id = PrefManager.getUserid(context),
                login_token = PrefManager.getLoginToken(context),
                dist_type = selectedDistributor?.DistributorType ?: "",
                dist_state_id = selectedDistributor?.state ?: "",
                DivisionID = selectedDivision!!.DivisionID
            )
        ).enqueue(object : Callback<StaffWiseItemResponse> {
            override fun onResponse(
                call: Call<StaffWiseItemResponse>,
                response: Response<StaffWiseItemResponse>
            ) {
                categoryList = response.body()?.item_data ?: emptyList()
                selectedItems = emptyList()
                itemSearch = ""
                selectedCategoryId = "ALL"
            }

            override fun onFailure(call: Call<StaffWiseItemResponse>, t: Throwable) {}
        })
    }

    val visibleCategories = categoryList.filter { it.ItemList.isNotEmpty() }

    val baseItems =
        if (selectedCategoryId == "ALL")
            visibleCategories.flatMap { it.ItemList }
        else
            visibleCategories.find { it.id == selectedCategoryId }?.ItemList ?: emptyList()

    val displayedItems =
        baseItems
            .filter {
                it.description?.contains(itemSearch, true) == true
            }


    /* ---------------- UI ---------------- */

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { Text("Place Order", color = Color.White, fontWeight = FontWeight.Bold) },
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
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Total: ₹${"%.2f".format(totalAmount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )

                Button(
                    enabled = selectedDistributor != null &&
                            selectedDivision != null &&
                            selectedItems.isNotEmpty(),
                    onClick = {
                        val intent = Intent(context, ConfirmOrderScreen::class.java)
                        intent.putParcelableArrayListExtra(
                            "order_items",
                            ArrayList(selectedItems)
                        )
                        intent.putExtra("plant_id", selectedDistributor?.PlantID)
                        intent.putExtra("party_id", selectedDistributor?.AccountID)
                        intent.putExtra("party_state", selectedDistributor?.state)
                        intent.putExtra("division_id", selectedDivision?.DivisionID)
                        context.startActivity(intent)
                    }
                ) {
                    Text("Confirm")
                }
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(12.dp)
        ) {

            /* ---------- DISTRIBUTOR DROPDOWN ---------- */

            ExposedDropdownMenuBox(
                expanded = distributorExpanded,
                onExpandedChange = { distributorExpanded = !distributorExpanded }
            ) {
                OutlinedTextField(
                    value = distributorSearch.ifEmpty { selectedDistributor?.company ?: "" },
                    onValueChange = {
                        distributorSearch = it
                        distributorExpanded = true
                    },
                    label = { Text("Search Distributor") },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    trailingIcon = { Icon(Icons.Default.Search, null) }
                )

                ExposedDropdownMenu(
                    expanded = distributorExpanded,
                    onDismissRequest = { distributorExpanded = false }
                ) {
                    distributorList.filter {
                        it.company?.contains(distributorSearch, true) == true
                    }.forEach {
                        DropdownMenuItem(
                            text = { Text(it.company ?: "") },
                            onClick = {
                                selectedDistributor = it
                                selectedDivision = null
                                categoryList = emptyList()
                                selectedItems = emptyList()
                                distributorSearch = ""
                                distributorExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            /* ---------- DIVISION DROPDOWN ---------- */

            ExposedDropdownMenuBox(
                expanded = divisionExpanded,
                onExpandedChange = {
                    if (selectedDistributor != null) divisionExpanded = !divisionExpanded
                }
            ) {
                OutlinedTextField(
                    value = selectedDivision?.DivisionName ?: "",
                    onValueChange = {},
                    readOnly = true,
                    enabled = selectedDistributor != null,
                    label = { Text("Select Division") },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(divisionExpanded) }
                )

                ExposedDropdownMenu(
                    expanded = divisionExpanded,
                    onDismissRequest = { divisionExpanded = false }
                ) {
                    divisionList.forEach {
                        DropdownMenuItem(
                            text = { Text(it.DivisionName) },
                            onClick = {
                                selectedDivision = it
                                categoryList = emptyList()
                                selectedItems = emptyList()
                                divisionExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))



            if (selectedDistributor != null && selectedDivision != null) {

                LazyRow {
                    item {
                        FilterChip(
                            selected = selectedCategoryId == "ALL",
                            onClick = { selectedCategoryId = "ALL" },
                            label = { Text("All") },
                            modifier = Modifier.padding(end = 8.dp) // ✅ spacing
                        )
                    }

                    items(visibleCategories) {
                        FilterChip(
                            selected = it.id == selectedCategoryId,
                            onClick = { selectedCategoryId = it.id },
                            label = { Text(it.name ?: "") },
                            modifier = Modifier.padding(end = 8.dp) // ✅ spacing
                        )
                    }
                }


                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = itemSearch,
                    onValueChange = { itemSearch = it },
                    label = { Text("Search Item") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn {
                    items(displayedItems, key = { it.item_code }) { item ->
                        ItemRow(item) { qty ->

                            // 🚫 RATE NOT ASSIGNED
                            val rateValue = item.rate?.toDoubleOrNull() ?: 0.0
                            if (rateValue <= 0.0) {
                                Toast.makeText(
                                    context,
                                    "Rate not assigned",
                                    Toast.LENGTH_SHORT
                                ).show()

                                // reset qty back to 0
                                categoryList = categoryList.map { cat ->
                                    cat.copy(
                                        ItemList = cat.ItemList.map {
                                            if (it.item_code == item.item_code)
                                                it.copy(qty = 0)
                                            else it
                                        }
                                    )
                                }
                                return@ItemRow
                            }

                            // ✅ VALID RATE → ALLOW QTY
                            categoryList = categoryList.map { cat ->
                                cat.copy(
                                    ItemList = cat.ItemList.map {
                                        if (it.item_code == item.item_code)
                                            it.copy(qty = qty)
                                        else it
                                    }
                                )
                            }

                            // ✅ BUILD SELECTED ITEMS
                            selectedItems = categoryList
                                .flatMap { it.ItemList }
                                .filter { it.qty > 0 && (it.rate?.toDoubleOrNull() ?: 0.0) > 0 }
                                .map {
                                    OrderItem(
                                        itemId = it.item_code,
                                        description = it.description,
                                        packQty = it.case_qty ?: "0",
                                        orderQty = it.qty,
                                        basicRate = it.rate ?: "0",
                                        taxRate = it.taxrate ?: "0"
                                    )
                                }
                        }
                    }
                }

            }
        }
    }
}

@Composable
fun ItemRow(
    item: ItemData,
    onQtyChange: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 3.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {

            Text(
                text = item.description.orEmpty(),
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

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("₹", fontSize = 13.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = item.rate ?: "N/A",
                        fontSize = 13.sp,
                        color = if (item.rate == null) Color.Red else Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = "GST ${item.taxrate ?: "0"}%",
                        fontSize = 12.sp,
                        color = Color(0xFF2E7D32)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Qty", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.width(6.dp))

                    Box(
                        modifier = Modifier
                            .width(80.dp)
                            .height(35.dp)
                            .border(
                                1.dp,
                                Color.LightGray,
                                RoundedCornerShape(6.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        BasicTextField(
                            value = if (item.qty == 0) "" else item.qty.toString(),
                            onValueChange = { value ->
                                if (value.all { it.isDigit() }) {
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
                            )
                        )
                    }
                }
            }
        }
    }
}


