package com.field.app.Project.Screen

import SaleOrderResponse
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowInsetsControllerCompat
import com.field.app.Project.Utils.PrefManager
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.request.DistributorRequest
import com.field.app.Project.model.request.ItemsNotBilledRequest
import com.field.app.Project.model.request.LogoutRequest
import com.field.app.Project.model.request.LogoutResponse
import com.field.app.Project.model.request.PartiesNotBilledRequest
import com.field.app.Project.model.request.PendingOrderRequest
import com.field.app.Project.model.request.SaleOrderRequest
import com.field.app.Project.model.response.DistributorResponse
import com.field.app.Project.model.response.ItemsNotBilledResponse
import com.field.app.Project.model.response.PartiesNotBilledResponse
import com.field.app.Project.model.response.PendingOrderResponse
import com.field.app.Project.ui.theme.FieldAppTheme
import kotlinx.coroutines.launch
import java.lang.reflect.Array.set
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.*


class HomeScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FieldAppTheme {
                HomeScreenUI()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenUI() {
    val view = LocalView.current
    val context = view.context
    val window = (view.context as ComponentActivity).window
    var showLogoutDialog by remember { mutableStateOf(false) }
    var distributorCount by remember { mutableStateOf(0) }
    var pendingOrderCount by remember { mutableStateOf(0) }
    var saleOrderCount by remember { mutableStateOf(0) }
    var partiesNotBilledCount by remember { mutableStateOf(0) }
    var itemsNotBilledCount by remember { mutableStateOf(0) }

    var isLoadingParties by remember { mutableStateOf(true) }
    var isLoadingItems by remember { mutableStateOf(true) }


    var isLoadingDistributor by remember { mutableStateOf(true) }
    var isLoadingPending by remember { mutableStateOf(true) }
    var isLoadingSale by remember { mutableStateOf(true) }

    val apiFormat = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }


    val startDate = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
        }.time
    }

    val endDate = remember { Date() }


    LaunchedEffect(Unit) {

        val request = PendingOrderRequest(
            staff_id = PrefManager.getUserid(context),
            PlantID = "1",
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context)
        )

        ApiClient.apiService.getPendingOrders(request)
            .enqueue(object : retrofit2.Callback<PendingOrderResponse> {

                override fun onResponse(
                    call: retrofit2.Call<PendingOrderResponse>,
                    response: retrofit2.Response<PendingOrderResponse>
                ) {
                    isLoadingPending = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        pendingOrderCount =
                            response.body()?.PendingOrderList?.size ?: 0
                    } else {
                        pendingOrderCount = 0
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<PendingOrderResponse>,
                    t: Throwable
                ) {
                    isLoadingPending = false
                    pendingOrderCount = 0
                }
            })
    }
    LaunchedEffect(Unit) {

        val request = SaleOrderRequest(
            staff_id = PrefManager.getUserid(context),
            AccountID = PrefManager.getAccountID(context),
            login_token = PrefManager.getLoginToken(context),
            PlantID = "1",
            from_date = getMonthStartDate(),
            to_date = getTodayDate()
        )

        ApiClient.apiService.getSaleOrderList(request)
            .enqueue(object : retrofit2.Callback<SaleOrderResponse> {

                override fun onResponse(
                    call: retrofit2.Call<SaleOrderResponse>,
                    response: retrofit2.Response<SaleOrderResponse>
                ) {
                    isLoadingSale = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        saleOrderCount =
                            response.body()?.SaleOrderList?.size ?: 0
                    } else {
                        saleOrderCount = 0
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<SaleOrderResponse>,
                    t: Throwable
                ) {
                    isLoadingSale = false
                    saleOrderCount = 0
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

        ApiClient.apiService.getDistributors(request)
            .enqueue(object : retrofit2.Callback<DistributorResponse> {

                override fun onResponse(
                    call: retrofit2.Call<DistributorResponse>,
                    response: retrofit2.Response<DistributorResponse>
                ) {
                    isLoadingDistributor = false   // ✅ FIX HERE

                    if (response.isSuccessful && response.body()?.status == true) {
                        distributorCount =
                            response.body()?.customer_data?.size ?: 0
                    } else {
                        distributorCount = 0
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<DistributorResponse>,
                    t: Throwable
                ) {
                    isLoadingDistributor = false   // ✅ FIX HERE
                    distributorCount = 0
                }
            })
    }

    LaunchedEffect(Unit) {

        val request = PartiesNotBilledRequest(
            PlantID = "1",
            AccountID = PrefManager.getAccountID(context),
            staff_id = PrefManager.getUserid(context),
            login_token = PrefManager.getLoginToken(context),
            from_date = apiFormat.format(startDate),
            to_date = apiFormat.format(endDate)
        )

        ApiClient.apiService.getPartiesNotBilled(request)
            .enqueue(object : retrofit2.Callback<PartiesNotBilledResponse> {

                override fun onResponse(
                    call: retrofit2.Call<PartiesNotBilledResponse>,
                    response: retrofit2.Response<PartiesNotBilledResponse>
                ) {
                    isLoadingParties = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        partiesNotBilledCount =
                            response.body()?.NotBilledParties?.size ?: 0
                    } else {
                        partiesNotBilledCount = 0
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<PartiesNotBilledResponse>,
                    t: Throwable
                ) {
                    isLoadingParties = false
                    partiesNotBilledCount = 0
                }
            })
    }

    LaunchedEffect(Unit) {

        val request = ItemsNotBilledRequest(
            PlantID = "1",
            AccountID = PrefManager.getAccountID(context),
            staff_id = PrefManager.getUserid(context),
            login_token = PrefManager.getLoginToken(context),
            from_date = apiFormat.format(startDate),
            to_date = apiFormat.format(endDate)
        )

        ApiClient.apiService.getItemsNotBilled(request)
            .enqueue(object : retrofit2.Callback<ItemsNotBilledResponse> {

                override fun onResponse(
                    call: retrofit2.Call<ItemsNotBilledResponse>,
                    response: retrofit2.Response<ItemsNotBilledResponse>
                ) {
                    isLoadingItems = false
                    if (response.isSuccessful && response.body()?.status == true) {
                        itemsNotBilledCount =
                            response.body()?.ItemsNotBill?.size ?: 0
                    } else {
                        itemsNotBilledCount = 0
                    }
                }

                override fun onFailure(
                    call: retrofit2.Call<ItemsNotBilledResponse>,
                    t: Throwable
                ) {
                    isLoadingItems = false
                    itemsNotBilledCount = 0
                }
            })
    }


    SideEffect {
        window.statusBarColor = Color(0xFF0D1B3E).toArgb()
        WindowInsetsControllerCompat(window, view).isAppearanceLightStatusBars = false
    }

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val dashboardItems = listOf(
        DashboardItem(
            "Distributors",
            Icons.Default.Store,
            if (isLoadingDistributor) "…" else distributorCount.toString()
        ),
        DashboardItem(
            "Pending Orders",
            Icons.Default.HourglassBottom,
            if (isLoadingPending) "…" else pendingOrderCount.toString()
        ),
        DashboardItem(
            "Sale List",
            Icons.Default.PlaylistAddCheck,
            if (isLoadingSale) "…" else saleOrderCount.toString()
        ),
        DashboardItem(
            "Parties Not Billed",
            Icons.Default.Receipt,
            if (isLoadingParties) "…" else partiesNotBilledCount.toString()
        ),
        DashboardItem(
            "Items Not Billed",
            Icons.Default.Inventory,
            if (isLoadingItems) "…" else itemsNotBilledCount.toString()
        ),
        DashboardItem("My Team", Icons.Default.Groups, "0")
    )




    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawer { clickedItem ->
                scope.launch { drawerState.close() }

                when (clickedItem) {

                    "Distributors" -> {
                        val context = view.context
                        context.startActivity(
                            Intent(context, DistributorListScreen::class.java)
                        )
                    }

                    "Reports" -> {
                        val context = view.context
                        context.startActivity(
                            Intent(context, SaleReportScreen::class.java)
                        )
                    }

                    "Order List" -> {
                        val context = view.context
                        context.startActivity(
                            Intent(context, PendingOrders::class.java)
                        )
                    }

                    "Logout" -> {
                        showLogoutDialog = true
                    }

                    "My Profile" -> {
                        val context = view.context
                        context.startActivity(
                            Intent(context, MyProfileScreen::class.java)
                        )
                    }

                    else -> {
                        Toast.makeText(
                            view.context,
                            "Clicked $clickedItem",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

            }
        }

    ) {

        Scaffold(
            containerColor = Color(0xFFF4F6FA),

            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0D1B3E),
                                    Color(0xFF1B3B70)
                                )
                            )
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                scope.launch { drawerState.open() }
                            }
                        ) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            "Khushhaal Sales App",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },

            bottomBar = {
                NavigationBar(
                    modifier = Modifier.height(56.dp),
                    containerColor = Color.White
                ) {


                    BottomNavItem(
                        Icons.Default.List,
                        "Price List",
                        false
                    ) {}

                    BottomNavItem(
                        Icons.Default.AddCircle,
                        "Add Tour",
                        false
                    ) {
                        context.startActivity(
                            Intent(context, AddTourScreen::class.java)
                        )
                    }

                    BottomNavItem(
                        Icons.Default.ShoppingCart,
                        "Order",
                        false
                    ) {
                        context.startActivity(
                            Intent(context, PlaceOrderScreen::class.java)
                        )
                    }
                    BottomNavItem(
                        Icons.Default.SupportAgent,
                        "Enquiry",
                        true
                    ) {}
                }
            }


        ) { innerPadding ->

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 16.dp)
            ) {
                items(dashboardItems) { item ->
                    DashboardCard(item) {
                        if (item.title == "Distributors") {
                            val context = view.context
                            context.startActivity(
                                Intent(context, DistributorListScreen::class.java)
                            )
                        }

                        if (item.title == "Pending Orders") {
                            val context = view.context
                            context.startActivity(
                                Intent(context, PendingOrders::class.java)
                            )
                        }

                        if (item.title == "Sale List") {
                            val context = view.context
                            context.startActivity(
                                Intent(context, SaleListScreen::class.java)
                            )
                        }

                        if (item.title == "Parties Not Billed") {
                            val context = view.context
                            context.startActivity(
                                Intent(context, PartiesNotBilledScreen::class.java)
                            )
                        }

                        if(item.title == "Items Not Billed")
                        {
                            val context = view.context
                            context.startActivity(
                                Intent(context,ItemsNotBilledScreen::class.java)
                            )
                        }
                    }
                }

            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text("Logout")
            },
            text = {
                Text("Are you sure you want to logout?")
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        showLogoutDialog = false
                        val context = view.context

                        val request = LogoutRequest(
                            mobile = PrefManager.getMobile(context),
                            AccountID = PrefManager.getAccountID(context),
                            login_tokan = PrefManager.getLoginToken(context)
                        )

                        Log.d("mobile",PrefManager.getMobile(context))
                        Log.d("mobile",PrefManager.getAccountID(context))
                        Log.d("mobile",PrefManager.getLoginToken(context))

                        ApiClient.apiService.logout(request)
                            .enqueue(object : retrofit2.Callback<LogoutResponse> {

                                override fun onResponse(
                                    call: retrofit2.Call<LogoutResponse>,
                                    response: retrofit2.Response<LogoutResponse>
                                ) {

                                    if (response.isSuccessful && response.body()?.status == true) {

                                        Toast.makeText(
                                            context,
                                            response.body()?.message ?: "Logout successful",
                                            Toast.LENGTH_SHORT
                                        ).show()

                                        // Clear local session
                                        PrefManager.clear(context)

                                        // Navigate to LoginScreen
                                        context.startActivity(
                                            Intent(context, LoginScreen::class.java)
                                        )
                                        (context as ComponentActivity).finish()

                                    } else {
                                        Toast.makeText(
                                            context,
                                            response.body()?.message ?: "Logout failed",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }

                                override fun onFailure(
                                    call: retrofit2.Call<LogoutResponse>,
                                    t: Throwable
                                ) {
                                    Toast.makeText(
                                        context,
                                        "Error: ${t.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            })
                    }
                ) {
                    Text("Yes")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("No")
                }
            }
        )
    }

}

@Composable
fun DashboardCard(item: DashboardItem,
                  onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(Color.White),
        elevation = CardDefaults.cardElevation(4.dp)
    )
    {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color(0xFFE7EDF7), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    item.icon,
                    contentDescription = null,
                    tint = Color(0xFF1B3B70),
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                item.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (item.value.isNotEmpty()) {
                Text(
                    item.value,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD32F2F)
                )
            }
        }
    }
}

@Composable
fun AppDrawer(onItemClick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .width(280.dp)
            .background(Color.White)
            .padding(16.dp)
    ) {

        Text(
            "Menu",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        DrawerItem("Dashboard", Icons.Default.Dashboard, onItemClick)
        DrawerItem("Distributors", Icons.Default.Store, onItemClick)
        DrawerItem("Sales Report", Icons.Default.ShowChart, onItemClick)
        DrawerItem("Order List", Icons.Default.ShoppingCart, onItemClick)
        DrawerItem("Price List", Icons.Default.List, onItemClick)
        DrawerItem("My Team", Icons.Default.Groups, onItemClick)
        DrawerItem("Enquiry List", Icons.Default.QuestionAnswer, onItemClick)
        DrawerItem("Tour Plan", Icons.Default.Map, onItemClick)
        DrawerItem("Reports", Icons.Default.Assessment, onItemClick)
        DrawerItem("My Profile", Icons.Default.Person, onItemClick)
        DrawerItem("Add Expenses", Icons.Default.ReceiptLong, onItemClick)
        DrawerItem("Leave Application", Icons.Default.Event, onItemClick)
        DrawerItem("Logout", Icons.Default.Logout, onItemClick)
    }
}

@Composable
fun DrawerItem(
    title: String,
    icon: ImageVector,
    onItemClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick(title) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(16.dp))
        Text(title, fontSize = 15.sp)
    }
}


@Composable
fun RowScope.BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    NavigationBarItem(
        selected = selected,
        onClick = onClick,
        icon = {
            Icon(icon, null, modifier = Modifier.size(20.dp))
        },
        label = {
            Text(label, fontSize = 10.sp)
        }
    )
}


data class DashboardItem(
    val title: String,
    val icon: ImageVector,
    val value: String
)
