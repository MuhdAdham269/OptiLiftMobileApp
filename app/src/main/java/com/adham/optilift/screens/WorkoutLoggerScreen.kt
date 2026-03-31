package com.adham.optilift.screens

import android.media.RingtoneManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.R
import com.adham.optilift.data.data_files.PlanExercise

@Composable
fun WorkoutLoggerScreen(
    onCloseClick: () -> Unit,
    onLogCompletionClick: () -> Unit,
    viewModel: WorkoutLoggerViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    WorkoutLoggerContent(
        uiState = uiState,
        onCloseClick = onCloseClick,
        onLogCompletionClick = {
            viewModel.logCompletion(onLogCompletionClick)
        },
        onSetWeightChange = { exId, setId, newWeight ->
            viewModel.updateSet(exId, setId, newWeight, uiState.exercises.find { it.planExercise.exerciseId == exId }?.sets?.find { it.setId == setId }?.reps ?: 0)
        },
        onSetRepsChange = { exId, setId, newReps ->
            viewModel.updateSet(exId, setId, uiState.exercises.find { it.planExercise.exerciseId == exId }?.sets?.find { it.setId == setId }?.weight ?: 0.0, newReps)
        },
        onToggleSetComplete = { exId, setId, restTime ->
            viewModel.toggleSetComplete(exId, setId, context, restTime)
        },
        onAddSet = { exId ->
            viewModel.addSet(exId)
        },
        onSkipTimer = {
            viewModel.skipTimer()
        }
    )
}

@Composable
fun WorkoutLoggerContent(
    uiState: WorkoutLoggerUiState,
    onCloseClick: () -> Unit,
    onLogCompletionClick: () -> Unit,
    onSetWeightChange: (String, String, Double) -> Unit,
    onSetRepsChange: (String, String, Int) -> Unit,
    onToggleSetComplete: (String, String, String) -> Unit,
    onAddSet: (String) -> Unit,
    onSkipTimer: () -> Unit
) {
    if (uiState.isRestDay) {
        Box(modifier = Modifier.fillMaxSize().background(Color.White), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Rest Day Today", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0B1221))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Come back later!", fontSize = 16.sp, color = Color(0xFF8E99AF))
                Spacer(modifier = Modifier.height(32.dp))
                Button(onClick = onCloseClick, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))) {
                    Text("Go Back")
                }
            }
        }
        return
    }

    val dayName = uiState.today?.dayName?.uppercase() ?: "PUSH DAY"
    val dayOfWeekInt = uiState.today?.dayOfWeek ?: 1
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

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Button(
                    onClick = onLogCompletionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))
                ) {
                    Text(
                        text = "LOG COMPLETION",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Outlined.CheckCircleOutline,
                        contentDescription = "Log",
                        tint = Color.White
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAFBFC))
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            // Main Top Bar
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

                // Header Top Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp)
                ) {
                    IconButton(
                        onClick = onCloseClick,
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color(0xFF8E99AF)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.Center)
                    ) {
                        Text(
                            text = "$dayName ($dayOfWeekStr)",
                            fontWeight = FontWeight.Black,
                            fontStyle = FontStyle.Italic,
                            fontSize = 18.sp,
                            color = Color(0xFF0B1221)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFE5EDFF),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Text(
                                text = "RECORDING...",
                                color = Color(0xFF1A6BFF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

            // Optional Timer Banner
            if (uiState.isTimerRunning) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFF6B00)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = "Timer",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (uiState.activeRestSeconds > 0) "REST: ${uiState.activeRestSeconds}S REMAINING" else "REST COMPLETED",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 14.sp
                            )
                        }

                        Text(
                            text = if (uiState.activeRestSeconds > 0) "SKIP" else "CONTINUE",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier.clickable { onSkipTimer() }
                        )
                    }
                }
            }

            // Exercises List
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                itemsIndexed(uiState.exercises) { index, loggerExercise ->
                    LoggerExerciseCard(
                        index = index + 1,
                        exercise = loggerExercise,
                        onWeightChange = { setId, weight ->
                            onSetWeightChange(loggerExercise.planExercise.exerciseId, setId, weight)
                        },
                        onRepsChange = { setId, reps ->
                            onSetRepsChange(loggerExercise.planExercise.exerciseId, setId, reps)
                        },
                        onToggleSet = { setId ->
                            onToggleSetComplete(
                                loggerExercise.planExercise.exerciseId,
                                setId,
                                loggerExercise.planExercise.restTime
                            )
                        },
                        onAddSetClick = {
                            onAddSet(loggerExercise.planExercise.exerciseId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun LoggerExerciseCard(
    index: Int,
    exercise: LoggerExerciseState,
    onWeightChange: (String, Double) -> Unit,
    onRepsChange: (String, Int) -> Unit,
    onToggleSet: (String) -> Unit,
    onAddSetClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFE5EDFF)),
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
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = exercise.planExercise.exerciseName,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = Color(0xFF0B1221)
                    )
                    Text(
                        text = "${exercise.planExercise.restTime.uppercase()} REST  •  PREV: ${exercise.planExercise.targetWeight}KG",
                        color = Color(0xFF8E99AF),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Table Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET",
                    color = Color(0xFF8E99AF),
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.width(30.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.weight(0.2f))
                Text(
                    text = "WEIGHT",
                    color = Color(0xFF8E99AF),
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.weight(0.1f))
                Text(
                    text = "REPS",
                    color = Color(0xFF8E99AF),
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(44.dp)) // space for check button
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Iterating Sets
            exercise.sets.forEach { setNode ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Set Number
                    Text(
                        text = "${setNode.setNumber}",
                        color = Color(0xFF8E99AF),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        modifier = Modifier.width(30.dp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.weight(0.2f))

                    // Weight Input
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (setNode.isCompleted) Color(0xFFF8F9FA) else Color.Transparent,
                        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        BasicTextField(
                            value = if (setNode.weight % 1 == 0.0) setNode.weight.toInt().toString() else setNode.weight.toString(),
                            onValueChange = { newVal ->
                                val w = newVal.toDoubleOrNull() ?: 0.0
                                onWeightChange(setNode.setId, w)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF0B1221)
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .wrapContentHeight(Alignment.CenterVertically),
                            enabled = !setNode.isCompleted
                        )
                    }

                    Spacer(modifier = Modifier.weight(0.1f))

                    // Reps Input
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (setNode.isCompleted) Color(0xFFF8F9FA) else Color.Transparent,
                        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        BasicTextField(
                            value = setNode.reps.toString(),
                            onValueChange = { newVal ->
                                val r = newVal.toIntOrNull() ?: 0
                                onRepsChange(setNode.setId, r)
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF0B1221)
                            ),
                            modifier = Modifier
                                .fillMaxSize()
                                .wrapContentHeight(Alignment.CenterVertically),
                            enabled = !setNode.isCompleted
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Check Button
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (setNode.isCompleted) Color(0xFF00B359) else Color(0xFFF0F2F5)
                            )
                            .clickable { onToggleSet(setNode.setId) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Complete Set",
                            tint = if (setNode.isCompleted) Color.White else Color(0xFF8E99AF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ADD SET Button
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFFAFBFC),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAddSetClick() }
            ) {
                Text(
                    text = "+  ADD SET",
                    color = Color(0xFF8E99AF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(vertical = 14.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WorkoutLoggerPreview() {
    WorkoutLoggerContent(
        uiState = WorkoutLoggerUiState(
            isLoading = false,
            streakCount = 3,
            today = com.adham.optilift.data.data_files.WorkoutDay("", "Push Day", 1),
            exercises = listOf(
                LoggerExerciseState(
                    planExercise = PlanExercise("", "Barbell Bench Press", 3, 10, 85.0, "90s"),
                    sets = listOf(
                        LoggerSetState("", "", 1, 85.0, 10, true),
                        LoggerSetState("", "", 2, 85.0, 10, false),
                        LoggerSetState("", "", 3, 85.0, 10, false)
                    )
                ),
                LoggerExerciseState(
                    planExercise = PlanExercise("", "Overhead Press", 3, 8, 52.5, "90s"),
                    sets = listOf(
                        LoggerSetState("", "", 1, 52.5, 8, false),
                        LoggerSetState("", "", 2, 52.5, 8, false),
                        LoggerSetState("", "", 3, 52.5, 8, false)
                    )
                )
            ),
            isTimerRunning = true,
            activeRestSeconds = 90
        ),
        onCloseClick = {},
        onLogCompletionClick = {},
        onSetWeightChange = { _, _, _ -> },
        onSetRepsChange = { _, _, _ -> },
        onToggleSetComplete = { _, _, _ -> },
        onAddSet = {},
        onSkipTimer = {}
    )
}
