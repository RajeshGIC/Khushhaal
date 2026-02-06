package com.field.app.Project.Screen

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.field.app.Project.Utils.DeviceUtil
import com.field.app.Project.api.ApiClient
import com.field.app.Project.model.request.LoginRequest
import com.field.app.Project.model.response.LoginResponse
import com.field.app.R
import com.field.app.Project.ui.theme.FieldAppTheme
import com.field.app.Project.Utils.PrefManager

class LoginScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge() // removes top bar gap
        setContent {
            FieldAppTheme {
                LoginUI()
            }
        }
    }
}

@Composable
fun LoginUI() {
    val context = LocalContext.current
    var mobile by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0D1B3E), // Deep Navy Blue (matches top of logo)
                        Color(0xFF1B3B70), // Mid Blue
                        Color(0xFF2E5B9A)  // Lighter Blue at the bottom
                    )
                )
            )
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            // LOGO
            Image(
                painter = painterResource(id = R.drawable.salelogo),
                contentDescription = "Logo",
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(12.dp)
            )
            Spacer(modifier = Modifier.height(42.dp))

            Text(
                text = "Khushhaal Sales App",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(32.dp))

            // MOBILE NUMBER WITH FLAG
            OutlinedTextField(
                value = mobile,
                onValueChange = {
                    if (it.length <= 10 && it.all { char -> char.isDigit() }) {
                        mobile = it
                    }
                },
                placeholder = { Text("Mobile Number") },
                leadingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.flag),
                            contentDescription = "India",
                            modifier = Modifier
                                .size(34.dp)
                                .padding(start = 10.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("+91")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )


            Spacer(modifier = Modifier.height(16.dp))

            // PASSWORD FIELD WITH ICON
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Password") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible)
                                Icons.Default.Visibility
                            else
                                Icons.Default.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                visualTransformation = if (passwordVisible)
                    VisualTransformation.None
                else
                    PasswordVisualTransformation(),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp)),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {

                    if (mobile.length != 10 || password.isEmpty()) {
                        Toast.makeText(
                            context,
                            "Enter valid mobile & password",
                            Toast.LENGTH_SHORT
                        ).show()
                        return@Button
                    }

                    val imei = DeviceUtil.getDeviceIMEI(context)

                    val request = LoginRequest(
                        mobile = mobile,
                        password = password,
                        staff = "true",
                        IMEI = imei
                    )

                    isLoading = true   // 👈 START LOADER

                    ApiClient.apiService.login(request)
                        .enqueue(object : retrofit2.Callback<LoginResponse> {

                            override fun onResponse(
                                call: retrofit2.Call<LoginResponse>,
                                response: retrofit2.Response<LoginResponse>
                            ) {
                                isLoading = false

                                if (response.isSuccessful && response.body()?.status == true) {

                                    val user = response.body()!!.user_data


                                    if (user != null) {
                                        PrefManager.saveLogin(
                                            context = context,
                                            loginToken = user.login_token,
                                            userName = user.name,
                                            mobile = user.mobile,
                                            userid = user.userId,
                                            userCity = user.city ?: "",
                                            AccountID = user.AccountID
                                        )
                                    }

                                    Toast.makeText(
                                        context,
                                        "Login Successful",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    context.startActivity(
                                        Intent(context, HomeScreen::class.java)
                                    )
                                    (context as ComponentActivity).finish()

                                } else {
                                    Toast.makeText(
                                        context,
                                        response.body()?.message ?: "Login failed",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: retrofit2.Call<LoginResponse>,
                                t: Throwable
                            ) {
                                isLoading = false
                                Toast.makeText(
                                    context,
                                    "Error: ${t.localizedMessage}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        })
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD32F2F)
                )
            ) {
                Text("LOGIN", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            if (isLoading) {
                Spacer(modifier = Modifier.height(16.dp))
                CircularProgressIndicator(color = Color.White)
            }





            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Forgot Password?",
                color = Color.White,
                fontSize = 14.sp
            )
        }
    }
}
