package com.field.app.Project.Screen

import android.content.Context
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.field.app.Project.Utils.PrefManager
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.request.ItemsNotBilledRequest
import com.field.app.Project.model.response.ItemNotBilled
import com.field.app.Project.model.response.ItemsNotBilledResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class ItemsNotBilledScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                ItemsNotBilledContent { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemsNotBilledContent(onBack: () -> Unit) {

    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    val displayFormat = remember {
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    }
    val apiFormat = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    var startDate by remember { mutableStateOf<Date?>(null) }
    var endDate by remember { mutableStateOf<Date?>(null) }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var itemList by remember { mutableStateOf<List<ItemNotBilled>>(emptyList()) }

    /** DEFAULT DATES + INITIAL API CALL **/
    LaunchedEffect(Unit) {
        val cal = Calendar.getInstance()
        endDate = cal.time
        cal.set(Calendar.DAY_OF_MONTH, 1)
        startDate = cal.time

        callItemsNotBilledApi(
            context,
            startDate!!,
            endDate!!,
            apiFormat,
            { isLoading = it },
            { itemList = it }
        )
    }

    /** FROM DATE PICKER **/
    if (showStartPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = startDate?.time
        )

        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        startDate = Date(it)
                        if (endDate != null) {
                            callItemsNotBilledApi(
                                context,
                                startDate!!,
                                endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { itemList = it }
                            )
                        }
                    }
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    /** TO DATE PICKER **/
    if (showEndPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = endDate?.time
        )

        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        endDate = Date(it)
                        if (startDate != null) {
                            callItemsNotBilledApi(
                                context,
                                startDate!!,
                                endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { itemList = it }
                            )
                        }
                    }
                    showEndPicker = false
                }) { Text("OK") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Items Not Billed", color = Color.White, fontWeight = FontWeight.Bold)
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
                .padding(12.dp)
                .background(Color(0xFFF4F6FA))
        ) {

            /** DATE FILTER **/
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
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.clickable {
                                    showStartPicker = true
                                }
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
                    )


                    OutlinedTextField(
                        value = endDate?.let { displayFormat.format(it) } ?: "",
                        onValueChange = {},
                        modifier = Modifier.weight(1f),
                        label = { Text("To Date") },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.clickable {
                                    showEndPicker = true
                                }
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black
                        )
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

                itemList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No Data Found!", color = Color.Gray)
                    }
                }

                else -> {
                    LazyColumn {
                        items(itemList) { item ->
                            ItemNotBilledCard(item)
                        }
                    }
                }
            }
        }
    }
}

/** ITEM CARD **/
@Composable
fun ItemNotBilledCard(item: ItemNotBilled) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text(
                text = item.ItemName ?: "-",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoText("HSN", item.hsn_code)
                InfoText("Unit", item.unit)
                InfoText("Tax", "${item.taxrate ?: "-"}%")
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                if (!item.CategoryName.isNullOrEmpty()) {
                    CategoryChip(item.CategoryName)
                }

                Row(horizontalArrangement = Arrangement.End) {
                    Text("Supply In  ", fontSize = 11.sp, color = Color.Gray)
                    Text(
                        item.local_supply_in+"    " ?: "-",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoText(label: String, value: String?) {
    Column {
        Text(label, fontSize = 11.sp, color = Color.Gray)
        Text(value ?: "-", fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun CategoryChip(category: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFFF1F3FF), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            category,
            fontSize = 11.sp,
            color = Color(0xFF3F51B5),
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** API CALL **/
private fun callItemsNotBilledApi(
    context: Context,
    startDate: Date,
    endDate: Date,
    apiFormat: SimpleDateFormat,
    onLoading: (Boolean) -> Unit,
    onResult: (List<ItemNotBilled>) -> Unit
) {
    onLoading(true)

    val request = ItemsNotBilledRequest(
        PlantID = "1",
        AccountID = PrefManager.getAccountID(context),
        staff_id = PrefManager.getUserid(context),
        login_token = PrefManager.getLoginToken(context),
        from_date = apiFormat.format(startDate),
        to_date = apiFormat.format(endDate)
    )
    Log.d("request",request.toString())

    ApiClient.apiService.getItemsNotBilled(request)
        .enqueue(object : Callback<ItemsNotBilledResponse> {
            override fun onResponse(
                call: Call<ItemsNotBilledResponse>,
                response: Response<ItemsNotBilledResponse>
            ) {
                onLoading(false)
                if (response.isSuccessful && response.body()?.status == true) {
                    onResult(response.body()?.ItemsNotBill ?: emptyList())
                } else {
                    onResult(emptyList())
                }
            }

            override fun onFailure(call: Call<ItemsNotBilledResponse>, t: Throwable) {
                onLoading(false)
                Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
            }
        })
}
