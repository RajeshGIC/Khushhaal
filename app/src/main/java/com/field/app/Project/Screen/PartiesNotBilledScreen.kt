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
import com.field.app.Project.model.request.PartiesNotBilledRequest
import com.field.app.Project.model.response.NotBilledPartyItem
import com.field.app.Project.model.response.PartiesNotBilledResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.*

class PartiesNotBilledScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                PartiesNotBilledContent { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartiesNotBilledContent(onBack: () -> Unit) {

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
    var partyList by remember { mutableStateOf<List<NotBilledPartyItem>>(emptyList()) }

    /** DEFAULT DATES + INITIAL API **/
    LaunchedEffect(Unit) {
        val cal = Calendar.getInstance()
        endDate = cal.time
        cal.set(Calendar.DAY_OF_MONTH, 1)
        startDate = cal.time

        callPartiesApi(
            context,
            startDate!!,
            endDate!!,
            apiFormat,
            { isLoading = it },
            { partyList = it }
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
                            callPartiesApi(
                                context,
                                startDate!!,
                                endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { partyList = it }
                            )
                        }
                    }
                    showStartPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = state) }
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
                            callPartiesApi(
                                context,
                                startDate!!,
                                endDate!!,
                                apiFormat,
                                { isLoading = it },
                                { partyList = it }
                            )
                        }
                    }
                    showEndPicker = false
                }) { Text("OK") }
            }
        ) { DatePicker(state = state) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Parties Not Billed", color = Color.White, fontWeight = FontWeight.Bold)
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

                partyList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No Data Found!", color = Color.Gray)
                    }
                }

                else -> {
                    LazyColumn {
                        items(partyList) { item ->
                            PartyNotBilledCardUI(item)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartyNotBilledCardUI(item: NotBilledPartyItem) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = item.PartyName ?: "-",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))
            Divider(color = Color.LightGray)
            Spacer(modifier = Modifier.height(10.dp))

            Text("📍 ${item.StationName ?: "-"}", fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("🗺️ ${item.state ?: "-"}", fontSize = 13.sp)
                Text("🏙️ ${item.city_name ?: "-"}", fontSize = 13.sp)
            }
        }
    }
}

/** API **/
private fun callPartiesApi(
    context: android.content.Context,
    startDate: Date,
    endDate: Date,
    apiFormat: SimpleDateFormat,
    onLoading: (Boolean) -> Unit,
    onResult: (List<NotBilledPartyItem>) -> Unit
) {
    onLoading(true)

    val request = PartiesNotBilledRequest(
        PlantID = "1",
        AccountID = PrefManager.getAccountID(context),
        staff_id = PrefManager.getUserid(context),
        login_token = PrefManager.getLoginToken(context),
        from_date = apiFormat.format(startDate),
        to_date = apiFormat.format(endDate)
    )

    ApiClient.apiService.getPartiesNotBilled(request)
        .enqueue(object : Callback<PartiesNotBilledResponse> {

            override fun onResponse(
                call: Call<PartiesNotBilledResponse>,
                response: Response<PartiesNotBilledResponse>
            ) {
                onLoading(false)
                if (response.isSuccessful && response.body()?.status == true) {
                    onResult(response.body()?.NotBilledParties ?: emptyList())
                } else {
                    onResult(emptyList())
                }
            }

            override fun onFailure(call: Call<PartiesNotBilledResponse>, t: Throwable) {
                onLoading(false)
                Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
            }
        })
}
