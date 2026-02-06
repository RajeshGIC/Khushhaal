package com.field.app.Project.Screen

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.field.app.R
import com.field.app.Project.ui.theme.FieldAppTheme
import com.field.app.Project.Utils.PrefManager
import kotlinx.coroutines.delay

class SplashScreen : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldAppTheme {
                val nextScreen =
                    if (PrefManager.isLoggedIn(this)) {
                        HomeScreen::class.java
                    } else {
                        LoginScreen::class.java
                    }

                startActivity(Intent(this, nextScreen))
                finish()
            }
        }
    }
}

@Composable
fun SplashUi(onNavigate: () -> Unit) {
    val scale = remember { Animatable(1.5f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1000)
        )
        delay(2000)
        onNavigate()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.salelogo),
            contentDescription = "logo",
            modifier = Modifier
                .size(180.dp)
                .scale(scale.value)
        )
    }
}


@Preview(
    showBackground = true,
    device = "id:pixel_5"
)
@Composable
fun SplashUiPreview() {
    FieldAppTheme {
        SplashUi(
            onNavigate = {}
        )

    }
}