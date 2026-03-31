package com.adham.optilift.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adham.optilift.R
import kotlinx.coroutines.delay

@Composable
fun LandingScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    LandingState(onNavigateToLogin, onNavigateToRegister)
}

@Composable
fun SplashState() {
    // Dark Navy Background from your first screenshot
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1221)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoComponent()
    }
}

@Composable
fun LandingState(onLogin: () -> Unit, onRegister: () -> Unit) {
    // White Background from your second screenshot
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        LogoComponent()

        Spacer(modifier = Modifier.height(60.dp))

        // Styled LOGIN Button with Arrow
        Button(
            onClick = onLogin,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6BFF))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("LOGIN", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null , tint = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Register Link
        Row(
            modifier = Modifier.fillMaxWidth(), // Fill width to allow centering
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center // This centers the whole group
        ) {
            Text(
                text = "Don't have an account? ",
                color = Color.Gray,
                fontSize = 14.sp // Slightly smaller to ensure it fits on one line
            )
            TextButton(
                onClick = { onRegister() }, // This triggers the navigation wire!
                contentPadding = PaddingValues(0.dp) // Removes extra internal padding
            ) {
                Text(
                    text = "REGISTER HERE",
                    color = Color(0xFF1A6BFF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun LogoComponent() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        // The blue dumbbell icon
        Surface(
            modifier = Modifier.size(100.dp),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF145CF9)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo1),
                contentDescription = "OptiLift Logo",
                modifier = Modifier.padding(15.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "OPTILIFT",
            fontSize = 45.sp,
            fontWeight = FontWeight.W900,
            fontStyle = FontStyle.Normal,
            color = Color(0xFF0B1221)
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun LandingScreenPreview() {
    LandingScreen(onNavigateToLogin = {}, onNavigateToRegister = {})
}