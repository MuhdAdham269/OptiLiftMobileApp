package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adham.optilift.R
import java.time.LocalDate
import java.time.YearMonth
import androidx.compose.ui.platform.LocalInspectionMode

// Models for Activity History
data class ActivityHistory(
    val title: String,
    val date: String,
    val status: String = "COMPLETED"
)


@Composable
fun HistoryScreen(
    onBackClick: () -> Unit,
    viewModel: HistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    HistoryScreenContent(
        streakCount = uiState.streakCount,
        activities = uiState.recentActivities,
        dailyStatuses = uiState.dailyStatuses,
        selectedTrainingDays = uiState.selectedTrainingDays,
        onBackClick = onBackClick
    )
}

@Composable
fun HistoryScreenContent(
    streakCount: Int,
    activities: List<ActivityHistory>,
    dailyStatuses: List<com.adham.optilift.data.data_files.DailyStatus>,
    selectedTrainingDays: List<Int>,
    onBackClick: () -> Unit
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
                            text = "$streakCount",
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
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "HISTORY",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 22.sp,
                    color = Color(0xFF0B1221)
                )
                Text(
                    text = "CONSISTENCY TRACKING",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF8E99AF)
                )
            }
        }

        // Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                CalendarSection(dailyStatuses, selectedTrainingDays)
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "Recent Activity",
                        tint = Color(0xFF1A6BFF),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "RECENT ACTIVITY",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 18.sp,
                        color = Color(0xFF0B1221)
                    )
                }
            }

            if (activities.isEmpty()) {
                item {
                    Text(
                        text = "NO RECENT ACTIVITY",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF8E99AF),
                        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                items(activities) { activity ->
                    ActivityItem(activity)
                }
            }
        }
    }
}

@Composable
fun CalendarSection(dailyStatuses: List<com.adham.optilift.data.data_files.DailyStatus>, selectedTrainingDays: List<Int>) {
    val isPreview = LocalInspectionMode.current
    val currentDate = remember { LocalDate.now() }
    val currentYearMonthState = remember { mutableStateOf(YearMonth.from(currentDate)) }
    val currentYearMonth = currentYearMonthState.value
    val monthDisplayText = "${currentYearMonth.month.name} ${currentYearMonth.year}"

    Surface(
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Calendar Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0B1221))
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { currentYearMonthState.value = currentYearMonthState.value.minusMonths(1) }) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Previous Month",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = monthDisplayText,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp
                )
                IconButton(onClick = { currentYearMonthState.value = currentYearMonthState.value.plusMonths(1) }) {
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Next Month",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Calendar Body
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                // Days of week
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val daysOfWeek = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            color = Color(0xFF8E99AF),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(5.dp))

                val totalDays = currentYearMonth.lengthOfMonth()
                val firstDayOfMonth = currentYearMonth.atDay(1).dayOfWeek.value // 1 (Mon) to 7 (Sun)
                val startOffset = if (firstDayOfMonth == 7) 0 else firstDayOfMonth
                
                var planDays by remember { mutableStateOf(emptyList<Int>()) }
                var trainedDays by remember { mutableStateOf(emptyList<Int>()) }
                var excusedDays by remember { mutableStateOf(emptyList<Int>()) }

                LaunchedEffect(dailyStatuses, currentYearMonth) {
                    val parsedPlan = mutableListOf<Int>()
                    val parsedTrained = mutableListOf<Int>()
                    val parsedExcused = mutableListOf<Int>()

                    // Dynamically calculate training days for the displayed month
                    for (day in 1..currentYearMonth.lengthOfMonth()) {
                        val dayOfWeek = currentYearMonth.atDay(day).dayOfWeek.value
                        if (selectedTrainingDays.contains(dayOfWeek)) {
                            parsedPlan.add(day)
                        }
                    }

                    if (!isPreview) {
                        dailyStatuses.forEach { status ->
                            try {
                                val date = LocalDate.parse(status.date)
                                if (date.year == currentYearMonth.year && date.month == currentYearMonth.month) {
                                    val day = date.dayOfMonth
                                    when (status.statusType) {
                                        "COMPLETED" -> parsedTrained.add(day)
                                        "EXCUSED" -> parsedExcused.add(day)
                                    }
                                }
                            } catch (e: Exception) {
                                // Skip improperly formatted dates
                            }
                        }
                    }

                    planDays = parsedPlan
                    trainedDays = parsedTrained
                    excusedDays = parsedExcused
                }

                val selectedDay = currentDate.dayOfMonth

                val totalWeeks = (startOffset + totalDays + 6) / 7

                for (week in 0 until totalWeeks) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (dayOfWeek in 0 until 7) {
                            val cellIndex = week * 7 + dayOfWeek
                            val dayNumber = cellIndex - startOffset + 1
                            val isWithinMonth = dayNumber in 1..totalDays

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isWithinMonth) {
                                    val isPlanDay = planDays.contains(dayNumber)
                                    val isCurrentMonthAndYear = currentYearMonth.year == currentDate.year && currentYearMonth.month == currentDate.month
                                    val isSelected = isCurrentMonthAndYear && selectedDay == dayNumber
                                    val isTrained = trainedDays.contains(dayNumber)
                                    val isExcused = excusedDays.contains(dayNumber)
                                    
                                    // Draw selected ring
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .border(1.5.dp, Color(0xFF1A6BFF), RoundedCornerShape(12.dp))
                                        )
                                    }

                                    // Text Color logic
                                    val textColor = if (isTrained) {
                                        Color(0xFF00B359)
                                    } else if (isExcused) {
                                        Color(0xFF1A6BFF)
                                    } else if (isPlanDay) {
                                        Color(0xFFA855F7) // Purple
                                    } else {
                                        Color(0xFF0B1221) // Black
                                    }

                                    Text(
                                        text = dayNumber.toString(),
                                        color = textColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
                

                Spacer(modifier = Modifier.height(16.dp))
                
                // Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Trained Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF00B359), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TRAINED", fontWeight = FontWeight.Black, fontSize = 10.sp, color = Color(0xFF8E99AF))
                    }
                    
                    // Excused Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFF1A6BFF), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("EXCUSED", fontWeight = FontWeight.Black, fontSize = 10.sp, color = Color(0xFF8E99AF))
                    }

                    // Plan Legend
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFA855F7), CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PLAN", fontWeight = FontWeight.Black, fontSize = 10.sp, color = Color(0xFF8E99AF))
                    }
                }
            }
        }
    }
}

@Composable
fun ActivityItem(activity: ActivityHistory) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Box
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(Color(0xFF00A651), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo3),
                    contentDescription = "Activity Icon",
                    modifier = Modifier.size(46.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Texts
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activity.title,
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 14.sp,
                    color = Color(0xFF0B1221)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = activity.date,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFF8E99AF)
                )
            }
            
            // Status Badge
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFE6F8ED)
            ) {
                Text(
                    text = activity.status,
                    color = Color(0xFF00A651),
                    fontWeight = FontWeight.Black,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    HistoryScreenContent(
        streakCount = 3,
        activities = listOf(
            ActivityHistory("LEG DAY (FRIDAY)", "FRIDAY, JANUARY 30"),
            ActivityHistory("PULL DAY (WEDNESDAY)", "WEDNESDAY, JANUARY 28"),
            ActivityHistory("PUSH DAY (MONDAY)", "MONDAY, JANUARY 26")
        ),
        dailyStatuses = emptyList(),
        selectedTrainingDays = listOf(1, 3, 5),
        onBackClick = {}
    )
}
