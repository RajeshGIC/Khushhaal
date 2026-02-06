package com.field.app.Project.Screen

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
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
import com.field.app.Project.model.request.AddTourRequest
import com.field.app.Project.model.request.CityRequest
import com.field.app.Project.model.request.DistributorRequest
import com.field.app.Project.model.request.StateRequest
import com.field.app.Project.model.response.CityData
import com.field.app.Project.model.response.CityResponse
import com.field.app.Project.model.response.CommonResponse
import com.field.app.Project.model.response.DistributorData
import com.field.app.Project.model.response.DistributorResponse
import com.field.app.Project.model.response.StateData
import com.field.app.Project.model.response.StateResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import java.text.SimpleDateFormat
import java.util.*

class AddTourScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                AddTourUI { finish() }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTourUI(onBack: () -> Unit) {

    val view = LocalView.current
    val window = (view.context as ComponentActivity).window
    val context = LocalContext.current
    var isLoading by remember { mutableStateOf(false) }
    var stateList by remember { mutableStateOf<List<StateData>>(emptyList()) }
    var cityList by remember { mutableStateOf<List<CityData>>(emptyList()) }
    var selectedState by remember { mutableStateOf("") }
    var selectedStateName by remember { mutableStateOf("") }
    var selectedStateShort by remember { mutableStateOf("") }
    var distributorList by remember { mutableStateOf<List<DistributorData>>(emptyList()) }
    var selectedDistributor by remember { mutableStateOf("") }
    var selectedDistributorData by remember { mutableStateOf<DistributorData?>(null) }
    var selectedPurpose by remember { mutableStateOf("") }
    var selectedCityId by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }

    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }
    LaunchedEffect(Unit) {

        val request = StateRequest(
            PlantID = "1",
            staff_id = "84" // you can replace with PrefManager.getUserId()
        )

        isLoading = true

        ApiClient.apiService.getStateList(request)
            .enqueue(object : retrofit2.Callback<StateResponse> {

                override fun onResponse(
                    call: retrofit2.Call<StateResponse>,
                    response: retrofit2.Response<StateResponse>
                ) {
                    isLoading = false

                    if (response.isSuccessful && response.body()?.status == true) {
                        stateList = response.body()?.state_data ?: emptyList()
                    } else {
                        Toast.makeText(
                            context,
                            response.body()?.message ?: "Failed to load states",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<StateResponse>,
                    t: Throwable
                ) {
                    isLoading = false
                    Toast.makeText(
                        context,
                        t.localizedMessage ?: "Network Error",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
    LaunchedEffect(Unit) {

        val request = DistributorRequest(
            plant_id = "1",
            staff_id = PrefManager.getUserid(context),
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context)
        )

        isLoading = true

        ApiClient.apiService.getDistributors(request)
            .enqueue(object : retrofit2.Callback<DistributorResponse> {

                override fun onResponse(
                    call: retrofit2.Call<DistributorResponse>,
                    response: retrofit2.Response<DistributorResponse>
                ) {
                    isLoading = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        distributorList = response.body()?.customer_data ?: emptyList()
                    } else {
                        Toast.makeText(
                            context,
                            response.body()?.message ?: "Failed to load distributors",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<DistributorResponse>,
                    t: Throwable
                ) {
                    isLoading = false
                    Toast.makeText(context, t.localizedMessage, Toast.LENGTH_LONG).show()
                }
            })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Add Tour",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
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
                .padding(16.dp)
                .background(Color(0xFFF4F6FA))
                .verticalScroll(rememberScrollState())
        ) {

            LabelText("Start Date")
            ClickableReadOnlyField(startDate, "Select Start Date") {
                showStartPicker = true
            }

            Spacer(Modifier.height(12.dp))

            LabelText("End Date")
            ClickableReadOnlyField(endDate, "Select End Date") {
                showEndPicker = true
            }

            Spacer(Modifier.height(16.dp))


            LabelText("Select Purpose")

            SimpleDropdown(
                items = listOf("New Visit", "New Meeting", "Regular Meeting"),
                selectedValue = selectedPurpose,
                hint = "Select Purpose",
                onSelected = {
                    selectedPurpose = it
                }
            )


            Spacer(Modifier.height(16.dp))

            LabelText("State")

            ApiDropdown(
                items = stateList,
                selectedValue = selectedStateName,
                hint = "Select State",
                onItemSelected = { state ->

                    selectedStateName = state.state_name
                    selectedStateShort = state.short_name   // 🔥 IMPORTANT
                    selectedCity = ""
                    cityList = emptyList()

                    // 🔥 CALL CITY API
                    fetchCityList(
                        context = context,
                        stateShort = state.short_name,
                        onResult = { list ->
                            cityList = list
                        },
                        onLoading = { isLoading = it }
                    )
                }
            )

            Spacer(Modifier.height(16.dp))

            LabelText("City")

            CityDropdown(
                items = cityList,
                selectedValue = selectedCity,
                hint = "Select City",
                onItemSelected = {
                    selectedCity = it.city_name
                    selectedCityId = it.id
                }
            )

            Spacer(Modifier.height(16.dp))

            LabelText("Select Distributor")

            DistributorDropdown(
                items = distributorList,
                selectedValue = selectedDistributor,
                hint = "Select Distributor",
                onItemSelected = { distributor ->
                    selectedDistributor = distributor.company ?: ""
                    selectedDistributorData = distributor
                }
            )


            Spacer(Modifier.height(16.dp))

            LabelText("Area")
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            LabelText("Remark")
            OutlinedTextField(
                value = remark,
                onValueChange = { remark = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
            )

            Spacer(Modifier.height(30.dp))

            Button(
                onClick = {

                    when {
                        startDate.isEmpty() ->
                            showToast(context, "Please select start date")

                        endDate.isEmpty() ->
                            showToast(context, "Please select end date")

                        selectedPurpose.isEmpty() ->
                            showToast(context, "Please select purpose")

                        selectedStateShort.isEmpty() ->
                            showToast(context, "Please select state")

                        selectedCityId.isEmpty() ->
                            showToast(context, "Please select city")

                        area.isEmpty() ->
                            showToast(context, "Please enter area")

                        remark.isEmpty() ->
                            showToast(context, "Please enter remark")

                        else -> {

                            val request = AddTourRequest(
                                PlantID = "1",
                                staff_id = PrefManager.getUserid(context),
                                login_token = PrefManager.getLoginToken(context),
                                cust_ID = selectedDistributorData?.userid, // optional
                                purpose = selectedPurpose,
                                start_date = startDate,
                                end_date = endDate,
                                state = selectedStateShort,
                                city = selectedCityId,
                                area = area,
                                remark = remark
                            )

                            isLoading = true

                            ApiClient.apiService.addTour(request)
                                .enqueue(object : retrofit2.Callback<CommonResponse> {

                                    override fun onResponse(
                                        call: retrofit2.Call<CommonResponse>,
                                        response: retrofit2.Response<CommonResponse>
                                    ) {
                                        isLoading = false

                                        if (response.isSuccessful && response.body()?.status == true) {
                                            Toast.makeText(
                                                context,
                                                response.body()?.message,
                                                Toast.LENGTH_LONG
                                            ).show()
                                            onBack()
                                        } else {
                                            Toast.makeText(
                                                context,
                                                response.body()?.message ?: "Failed to add tour",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }

                                    override fun onFailure(
                                        call: retrofit2.Call<CommonResponse>,
                                        t: Throwable
                                    ) {
                                        isLoading = false
                                        Toast.makeText(
                                            context,
                                            t.localizedMessage ?: "Network error",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                })
                        }
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally).fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0D1B3E),
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp
                )
            )


            {
                Text("Submit", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    // START DATE PICKER
    if (showStartPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        startDate = formatDate(it)
                    }
                    showStartPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    // END DATE PICKER
    if (showEndPicker) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        endDate = formatDate(it)
                    }
                    showEndPicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
fun LabelText(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun ClickableReadOnlyField(
    value: String,
    placeholder: String,
    onClick: () -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        readOnly = true,
        enabled = false, // IMPORTANT
        placeholder = { Text(placeholder) },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = Color.Gray
            )
        },
        colors = OutlinedTextFieldDefaults.colors(
            disabledTextColor = Color.Black,
            disabledBorderColor = MaterialTheme.colorScheme.outline,
            disabledPlaceholderColor = Color.Gray,
            disabledTrailingIconColor = Color.Gray
        )
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityDropdown(
    items: List<CityData>,
    selectedValue: String,
    hint: String,
    onItemSelected: (CityData) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(hint) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { city ->
                DropdownMenuItem(
                    text = { Text(city.city_name) },
                    onClick = {
                        onItemSelected(city)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiDropdown(
    items: List<StateData>,
    selectedValue: String,
    onItemSelected: (StateData) -> Unit,
    hint: String
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(hint) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.state_name) },
                    onClick = {
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun fetchCityList(
    context: android.content.Context,
    stateShort: String,
    onResult: (List<CityData>) -> Unit,
    onLoading: (Boolean) -> Unit
) {
    onLoading(true)

    val request = CityRequest(
        state_id = stateShort
    )

    ApiClient.apiService.getCityList(request)
        .enqueue(object : retrofit2.Callback<CityResponse> {

            override fun onResponse(
                call: retrofit2.Call<CityResponse>,
                response: retrofit2.Response<CityResponse>
            ) {
                onLoading(false)

                if (response.isSuccessful && response.body()?.status == true) {
                    onResult(response.body()?.city_data ?: emptyList())
                } else {
                    Toast.makeText(
                        context,
                        response.body()?.message ?: "Failed to load cities",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            override fun onFailure(
                call: retrofit2.Call<CityResponse>,
                t: Throwable
            ) {
                onLoading(false)
                Toast.makeText(
                    context,
                    t.localizedMessage ?: "Network Error",
                    Toast.LENGTH_LONG
                ).show()
            }
        })
}

fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date(millis))
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributorDropdown(
    items: List<DistributorData>,
    selectedValue: String,
    hint: String,
    onItemSelected: (DistributorData) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(hint) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { distributor ->
                DropdownMenuItem(
                    text = {
                        Text(distributor.company ?: "")
                    },
                    onClick = {
                        onItemSelected(distributor)
                        expanded = false
                    }
                )
            }
        }
    }
}

fun showToast(context: android.content.Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleDropdown(
    items: List<String>,
    selectedValue: String,
    hint: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedValue,
            onValueChange = {},
            readOnly = true,
            placeholder = { Text(hint) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded)
            }
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        onSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}
