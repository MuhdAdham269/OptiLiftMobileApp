package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.R
import java.util.Locale

@Composable
fun ReadinessCheckScreen(
    onNavigateBack: () -> Unit,
    onProceedToWorkout: () -> Unit,
    onConfirmRest: () -> Unit,
    viewModel: ReadinessCheckViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.status == ReadinessStatus.INPUT) {
        ReadinessInputContent(
            uiState = uiState,
            onSleepChanged = { viewModel.updateSleep(it) },
            onFatigueChanged = { viewModel.updateFatigue(it) },
            onMentalChanged = { viewModel.updateMental(it) },
            onAnalyze = { viewModel.analyzeReadiness() },
            onNavigateBack = onNavigateBack
        )
    } else {
        ReadinessResultContent(
            uiState = uiState,
            onProceedToWorkout = onProceedToWorkout,
            onConfirmRest = onConfirmRest,
            viewModel = viewModel,
            onNavigateBack = onNavigateBack
        )
    }
}

@Composable
fun ReadinessInputContent(
    uiState: ReadinessUiState,
    onSleepChanged: (Float) -> Unit,
    onFatigueChanged: (Float) -> Unit,
    onMentalChanged: (Float) -> Unit,
    onAnalyze: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Simple Top Bar similar to other screens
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
                    text = "READINESS CHECK",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 18.sp,
                    color = Color(0xFF0B1221)
                )
                Text(
                    text = "MORNING ASSESSMENT",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF8E99AF),
                    letterSpacing = 1.sp
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            item {
                SliderInputItem(
                    title = "Hours of Sleep",
                    icon = { // Custom Image Drawable
                        Icon(
                            painter = painterResource(id = R.drawable.moon),
                            contentDescription = null,
                            tint = Color(0xFF5942F6),
                            modifier = Modifier.padding(10.dp)
                        )
                    },
                    color = Color(0xFF5942F6),
                    value = uiState.sleepHours,
                    onValueChange = onSleepChanged,
                    valueRange = 1f..10f,
                    steps = 8,
                    valueText = "${uiState.sleepHours.toInt()}h",
                    leftLabel = "1 HOUR",
                    rightLabel = "10+ HOURS"
                )
            }

            item {
                SliderInputItem(
                    title = "Perceived Fatigue",
                    icon = { // Custom Image Drawable
                        Icon(
                            painter = painterResource(id = R.drawable.zap),
                            contentDescription = null,
                            tint = Color(0xFFFF5722),
                            modifier = Modifier.padding(10.dp)
                        )
                    },
                    color = Color(0xFFFF5722),
                    value = uiState.fatigueScore,
                    onValueChange = onFatigueChanged,
                    valueRange = 1f..10f,
                    steps = 8,
                    valueText = "${uiState.fatigueScore.toInt()}/10",
                    leftLabel = "FRESH",
                    rightLabel = "EXHAUSTED"
                )
            }

            item {
                SliderInputItem(
                    title = "Mental Readiness",
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Face,
                            contentDescription = null,
                            tint = Color(0xFF00A651),
                            modifier = Modifier.padding(10.dp)
                        )
                    },
                    color = Color(0xFF00A651),
                    value = uiState.mentalScore,
                    onValueChange = onMentalChanged,
                    valueRange = 1f..10f,
                    steps = 8,
                    valueText = "${uiState.mentalScore.toInt()}/10",
                    leftLabel = "BRAIN FOG",
                    rightLabel = "LOCKED IN"
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFF8FAFD),
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Info",
                            tint = Color(0xFF8E99AF),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "The Rule-Based Decision Engine analyzes these inputs to prevent Overtraining Syndrome and optimize your recovery windows.",
                            color = Color(0xFF505A70),
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = onAnalyze,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))
                ) {
                    Text(
                        text = "Analyze Readiness",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun SliderInputItem(
    title: String,
    icon: @Composable () -> Unit,
    color: Color,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueText: String,
    leftLabel: String,
    rightLabel: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = color.copy(alpha = 0.1f),
                    modifier = Modifier.size(40.dp)
                ) {
                    icon()
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = Color(0xFF0B1221)
                )
            }
            Text(
                text = valueText,
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 20.sp,
                color = color
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = color,
                activeTrackColor = color,
                inactiveTrackColor = Color(0xFFF1F4F9)
            ),
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = leftLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E99AF))
            Text(text = rightLabel, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E99AF))
        }
    }
}

@Composable
fun ReadinessResultContent(
    uiState: ReadinessUiState,
    onProceedToWorkout: () -> Unit,
    onConfirmRest: () -> Unit,
    viewModel: ReadinessCheckViewModel,
    onNavigateBack: () -> Unit
) {
    val isReady = uiState.status == ReadinessStatus.READY_TO_TRAIN
    val isExtended = uiState.status == ReadinessStatus.EXTENDED_REST

    val titleColor = Color(0xFF0B1221)
    val scoreStr = String.format(Locale.US, "%.1f", uiState.finalScore)

    val iconBgColor = when {
        isReady -> Color(0xFFE6F8ED)
        isExtended -> Color(0xFFFFEBEA)
        else -> Color(0xFFE4EDFF)
    }
    val mainColor = when {
        isReady -> Color(0xFF00A651)
        isExtended -> Color(0xFFFF5722)
        else -> Color(0xFF1A6BFF)
    }
    
    val titleText = when {
        isReady -> "Ready to Train"
        isExtended -> "Extended Rest Required"
        else -> "Rest Recommended"
    }
    
    val descText = when {
        isReady -> "Your biological indicators are strong today. Let's get moving!"
        isExtended -> "Your readiness score is critically low. Take a week off to fully rest and prevent injury."
        else -> "Your body needs recovery to prevent overtraining. We've excused your training session for today."
    }
    
    val btnText = when {
        isReady -> "Proceed to Workout"
        isExtended -> "Confirm Rest Week"
        else -> "Confirm Rest Day"
    }

    val btnColor = if (isReady) Color(0xFF1A6BFF) else Color(0xFF0B1221)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Circular Icon
        Surface(
            shape = CircleShape,
            color = iconBgColor,
            modifier = Modifier.size(100.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.CheckCircle, // Placeholder icon
                    contentDescription = null,
                    tint = mainColor,
                    modifier = Modifier.size(48.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = titleText,
            fontWeight = FontWeight.Black,
            fontSize = 22.sp,
            color = titleColor,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = descText,
            fontSize = 14.sp,
            color = Color(0xFF505A70),
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Score Box
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFD),
            border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "READINESS SCORE",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF8E99AF),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = scoreStr,
                        fontWeight = FontWeight.Black,
                        fontSize = 32.sp,
                        color = mainColor
                    )
                    Text(
                        text = "/10",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = mainColor.copy(alpha = 0.5f),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
        }

        if (!isReady) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0F5FF),
                border = BorderStroke(1.dp, Color(0xFFD6E4FF)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "The streak is preserved! Rest is part of the process.",
                    color = Color(0xFF1A6BFF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        
        Button(
            onClick = {
                if (isReady) {
                    onProceedToWorkout()
                } else {
                    viewModel.markAsExcused(onConfirmRest)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = btnColor)
        ) {
            Text(
                text = btnText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = Color.White
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun ReadinessCheckScreenPreview() {
    ReadinessCheckScreen(onNavigateBack = {}, onProceedToWorkout = {}, onConfirmRest = {})
}
