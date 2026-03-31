package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.R
import com.adham.optilift.data.data_files.PlanExercise
import com.adham.optilift.data.data_files.WorkoutDay

@Composable
fun WorkoutPreviewScreen(
    onNavigateBack: () -> Unit,
    onStartWorkout: () -> Unit,
    viewModel: WorkoutPreviewViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    WorkoutPreviewContent(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onStartWorkout = onStartWorkout
    )
}

@Composable
fun WorkoutPreviewContent(
    uiState: WorkoutPreviewUiState,
    onNavigateBack: () -> Unit,
    onStartWorkout: () -> Unit
) {

    val isRestDay = !uiState.isLoading && uiState.today == null

    val currentCalendar = java.util.Calendar.getInstance()
    val currentDayOfWeekAndroid = currentCalendar.get(java.util.Calendar.DAY_OF_WEEK)
    // Convert Android Calendar day to 1=Mon...7=Sun
    val currentDayOfWeek = if (currentDayOfWeekAndroid == java.util.Calendar.SUNDAY) 7 else currentDayOfWeekAndroid - 1

    val dayName = uiState.today?.dayName?.uppercase() ?: if (isRestDay) "REST DAY" else "WORKOUT DAY"
    val dayOfWeekInt = uiState.today?.dayOfWeek ?: currentDayOfWeek
    val dayOfWeekStr = when (dayOfWeekInt) {
        1 -> "MONDAY"
        2 -> "TUESDAY"
        3 -> "WEDNESDAY"
        4 -> "THURSDAY"
        5 -> "FRIDAY"
        6 -> "SATURDAY"
        7 -> "SUNDAY"
        else -> "MONDAY"
    }

    val exercisesToDisplay = uiState.exercises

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

        // Screen Body with Light Background
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFBFC))
        ) {
            // Day Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF0B1221)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "$dayName ($dayOfWeekStr)",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        color = Color(0xFF0B1221)
                    )
                    if (!isRestDay && uiState.today != null) {
                        Text(
                            text = "TODAY'S WORKOUT",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF8E99AF),
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            if (isRestDay) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No workout for today",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF8E99AF),
                        modifier = Modifier.padding(horizontal = 32.dp),
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            } else {
                // Scrollable Content
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "EXERCISE DETAILS",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Color(0xFF8E99AF),
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    itemsIndexed(exercisesToDisplay) { index, exercise ->
                        ExerciseDetailCard(index = index + 1, exercise = exercise)
                    }

                    item {
                        ProTipCard()
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = onStartWorkout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "START SESSION NOW",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(80.dp)) // padding for bottom nav
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseDetailCard(index: Int, exercise: PlanExercise) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number Circle
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF0F5FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = index.toString(),
                    color = Color(0xFF1A6BFF),
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details
            Column {
                Text(
                    text = exercise.exerciseName.uppercase(),
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 15.sp,
                    color = Color(0xFF0B1221)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${exercise.targetSets} sets of ${exercise.targetReps}",
                        color = Color(0xFF1A6BFF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = " • ",
                        color = Color(0xFF8E99AF),
                        fontSize = 12.sp
                    )
                    Text(
                        text = "${if (exercise.targetWeight % 1 == 0.0) exercise.targetWeight.toInt() else exercise.targetWeight}kg",
                        color = Color(0xFF1A6BFF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = " • ",
                        color = Color(0xFF8E99AF),
                        fontSize = 12.sp
                    )
                    // Clock icon approximation using a generic small circle or text if icon not available
                    Icon(
                        imageVector = Icons.Default.PlayArrow, // Fallback icon, or if you have a clock use another
                        contentDescription = "Rest",
                        modifier = Modifier.size(12.dp),
                        tint = Color(0xFF8E99AF)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "${exercise.restTime} rest",
                        color = Color(0xFF8E99AF),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ProTipCard() {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF0F5FF),
        border = BorderStroke(1.dp, Color(0xFFD6E4FF)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            // Inner Target Icon logic
            Surface(
                shape = CircleShape,
                color = Color.White,
                modifier = Modifier.size(40.dp),
                border = BorderStroke(1.dp, Color(0xFFD6E4FF))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.activity), // Replace with your target icon if available
                        contentDescription = "Pro Tip",
                        tint = Color(0xFF1A6BFF),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "PRO TIP",
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF1A6BFF)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Focus on tempo today. Controlled negatives (3s down) will increase time under tension and maximize muscle fiber recruitment.",
                    color = Color(0xFF1A6BFF),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutPreviewScreenPreview() {
    WorkoutPreviewContent(
        uiState = WorkoutPreviewUiState(
            isLoading = false,
            today = WorkoutDay("1", "Push Day", 1),
            exercises = listOf(
                PlanExercise("1", "BARBELL BENCH PRESS", 3, 10, 85.0, "90s"),
                PlanExercise("2", "OVERHEAD PRESS", 3, 8, 52.5, "90s"),
                PlanExercise("3", "TRICEP PUSHDOWNS", 3, 12, 22.5, "60s"),
                PlanExercise("4", "LATERAL RAISES", 4, 15, 10.0, "60s")
            )
        ),
        onNavigateBack = {},
        onStartWorkout = {}
    )
}
