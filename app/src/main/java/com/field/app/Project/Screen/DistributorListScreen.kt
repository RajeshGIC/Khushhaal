package com.field.app.Project.Screen

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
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
import com.field.app.Project.model.request.DistributorRequest
import com.field.app.Project.model.response.DistributorData
import com.field.app.Project.model.response.DistributorResponse
import com.field.app.Project.ui.theme.FieldAppTheme

class DistributorListScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                DistributorListUI { finish() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributorListUI(onBack: () -> Unit) {

    val context = LocalContext.current
    val view = LocalView.current
    val window = (view.context as ComponentActivity).window

    var isLoading by remember { mutableStateOf(true) }
    var allList by remember { mutableStateOf<List<DistributorData>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredList = allList.filter {
        it.company?.contains(searchQuery, ignoreCase = true) == true
    }

    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view)
            .isAppearanceLightStatusBars = false
    }

    LaunchedEffect(Unit) {
        val request = DistributorRequest(
            plant_id = "1",
            staff_id = PrefManager.getUserid(context),
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context)
        )

        ApiClient.apiService.getDistributors(request)
            .enqueue(object : retrofit2.Callback<DistributorResponse> {

                override fun onResponse(
                    call: retrofit2.Call<DistributorResponse>,
                    response: retrofit2.Response<DistributorResponse>
                ) {
                    isLoading = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        allList = response.body()?.customer_data ?: emptyList()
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
                        "Distributors",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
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
                placeholder = { Text("Search distributor") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = {
                    Icon(Icons.Default.Search, null)
                }
            )

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                filteredList.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No distributors found", color = Color.Gray)
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp)
                    ) {
                        items(filteredList) { item ->
                            DistributorCard(item) {
                                val intent = Intent(
                                    context,
                                    PlaceOrderScreen::class.java
                                )
                                intent.putExtra("selected_distributor", item)
                                context.startActivity(intent)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DistributorCard(
    item: DistributorData,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            /** 🔹 DISTRIBUTOR NAME **/
            Text(
                text = item.company ?: "Unknown Distributor",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0D1B3E),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(6.dp))

            /** 🔹 DIVIDER **/
            Divider(
                color = Color(0xFFE0E0E0),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            /** 🔹 CITY / LOCATION **/
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📍", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = item.city_new ?: "-",
                    fontSize = 13.sp,
                    color = Color.DarkGray,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            /** 🔹 MOBILE + GROUP **/
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                /** CALL ACTION **/
                Row(
                    modifier = Modifier
                        .clickable {
                            item.phonenumber?.let {
                                val intent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:$it")
                                )
                                context.startActivity(intent)
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = "Call",
                        tint = Color(0xFF0D1B3E),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.phonenumber ?: "-",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0D1B3E)
                    )
                }

                /** CUSTOMER GROUP **/
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFEAF0FF)
                ) {
                    Text(
                        text = item.customerGroups ?: "-",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        color = Color(0xFF0D1B3E),
                        fontWeight = FontWeight.Medium
                    )
                }
            }


            Spacer(modifier = Modifier.height(6.dp))
            Divider(
                color = Color(0xFFE0E0E0),
                thickness = 1.dp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row (modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically){

                Button(onClick = {
                    val intent = Intent(
                        context,
                        PlaceOrderScreen::class.java
                    )
                    intent.putExtra("selected_distributor", item)
                    context.startActivity(intent)
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF182D62)
                    )) {
                    Text(
                        text = "Place Order",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }

                Button(onClick = {
                    val intent = Intent(
                        context,
                        AccountLedgerScreen::class.java
                    )
                    intent.putExtra("PartyID", item.AccountID)
                    context.startActivity(intent)
                },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF182D62)
                    )) {
                    Text(
                        text = "View Ledger",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}


