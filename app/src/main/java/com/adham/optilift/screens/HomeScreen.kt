package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adham.optilift.R

@Composable
fun HomeScreen(
    onStartTraining: () -> Unit,
    onReadinessCheck: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    // Hoist the state from the ViewModel to allow the Composable to be previewed
    // without instantiating the ViewModel, which triggers Firebase initialization.
    val uiState by viewModel.uiState.collectAsState()
    
    HomeScreenContent(
        uiState = uiState,
        onStartTraining = onStartTraining,
        onReadinessCheck = onReadinessCheck,
        onNavigateToStats = onNavigateToStats,
        onNavigateToHistory = onNavigateToHistory
    )
}

@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onStartTraining: () -> Unit,
    onReadinessCheck: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Side: Logo + Text
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.logo2),
                        contentDescription = "Logo",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "OPTILIFT",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Normal,
                        fontSize = 20.sp,
                        color = Color(0xFF0B1221)
                    )
                }

                // Right Side: Streak Counter
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFFFF5EC)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.flame),
                            contentDescription = "Streak icon",
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${uiState.streakCount}",
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFF8A00),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = 1.dp,
            color = Color(0xFFF1F4F9)
        )

        // --- SCROLLABLE CONTENT ---
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. STREAK CARD
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                listOf(
                                    Color(0xFF0B1221),
                                    Color(0xFF1A2A47)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = R.drawable.flame),
                            contentDescription = "Streak icon",
                            modifier = Modifier.size(100.dp)
                        )
                        Text(
                            "CURRENT STREAK",
                            color = Color(0xFF8E99AF),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "${uiState.streakCount}",
                                color = Color.White,
                                fontSize = 64.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Normal
                            )
                            Text(
                                " DAYS",
                                color = Color(0xFF8E99AF),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }
                    }
                }
            }

            // 3. START TRAINING BUTTON
            item {
                Button(
                    onClick = onStartTraining,
                    modifier = Modifier.fillMaxWidth().height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6BFF))
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "START TRAINING",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Normal,
                        color = Color.White
                    )
                }
            }

            // 4. DAILY READINESS CHECK
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(2.dp, Color(0xFFdfe2e8)),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onReadinessCheck)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF0F5FF),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.dailycheck),
                                contentDescription = "Streak icon",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "DAILY READINESS CHECK",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.Black
                            )
                            Text("Biometrics assessment", color = Color.Gray, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
                    }
                }
            }

            // 5. WEEKLY PLAN
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("WEEKLY PLAN", fontWeight = FontWeight.Black, fontSize = 16.sp, color = Color.Black)
                        // Displays whatever split is in the database
                        Text(
                            text = uiState.userWorkoutSplit.uppercase(),
                            color = Color(0xFF1A6BFF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold

                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val daysOfWeek = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

                        daysOfWeek.forEach { day ->
                            val isActiveDay = uiState.selectedTrainingDays.contains(day)

                            DayCircle(
                                day = day,
                                isWorkoutDay = isActiveDay
                            )
                        }
                    }
                }
            }

            // 6. NOTICE SECTION
            item {
                if (uiState.noticeTitle != null && uiState.noticeMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (uiState.noticeTitle == "LOWER INTENSITY") Color(0xFFFFF0F0) else Color(0xFFF0FFF0),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Notice",
                                    tint = if (uiState.noticeTitle == "LOWER INTENSITY") Color(0xFFE53935) else Color(0xFF4CAF50)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    uiState.noticeTitle!!, 
                                    fontWeight = FontWeight.Black, 
                                    fontSize = 16.sp,
                                    color = if (uiState.noticeTitle == "LOWER INTENSITY") Color(0xFFE53935) else Color(0xFF4CAF50)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                uiState.noticeMessage!!, 
                                color = Color.DarkGray, 
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFD),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Notice",
                                    tint = Color(0xFF8E99AF)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "PROGRESSION NOTICE", 
                                    fontWeight = FontWeight.Black, 
                                    fontSize = 16.sp,
                                    color = Color(0xFF0B1221)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No notice yet. Complete your daily readiness checks consistently for 5 days.", 
                                color = Color.Gray, 
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(80.dp)) } // Padding for nav bar
        }
    }
}

@Composable
fun DayCircle(day: String, isWorkoutDay: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(day, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier.size(40.dp).background(
                color = if (isWorkoutDay) Color(0xFFF0F5FF) else Color(0xFFF8FAFD),
                shape = RoundedCornerShape(15.dp)
            ).then(if(isWorkoutDay) Modifier.border(1.dp, Color(0xFF1A6BFF), RoundedCornerShape(15.dp)) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (isWorkoutDay) Image(
                painter = painterResource(id = R.drawable.dumbbell),
                contentDescription = "Logo",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun QuickActionCard(title: String, subtitle: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8FAFD),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(shape = RoundedCornerShape(8.dp), color = color.copy(alpha = 0.1f)) {
                Icon(icon, null, tint = color, modifier = Modifier.padding(8.dp).size(30.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, fontWeight = FontWeight.Black, color = Color.Black, fontSize = 14.sp)
            Text(subtitle, color = Color.Gray, fontSize = 11.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    // Use the stateless Content version for the Preview to avoid ViewModel initialization issues
    HomeScreenContent(
        uiState = HomeUiState(
            streakCount = 3,
            userWorkoutSplit = "Push Pull Legs",
            selectedTrainingDays = listOf("MON", "WED", "FRI"),
            isLoading = false
        ),
        onStartTraining = {},
        onReadinessCheck = {},
        onNavigateToStats = {},
        onNavigateToHistory = {}
    )
}
