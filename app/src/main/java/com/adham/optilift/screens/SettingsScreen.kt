package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.adham.optilift.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.data.data_files.PlanExercise
import com.adham.optilift.data.data_files.WorkoutDay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    streakCount: Int = 3,
    onUserClick: () -> Unit = {},
    viewModel: SettingsViewModel? = if (LocalInspectionMode.current) null else viewModel<SettingsViewModel>()
) {
    val isPreview = LocalInspectionMode.current
    val context = androidx.compose.ui.platform.LocalContext.current
    
    val dummyUiStateList = remember { kotlinx.coroutines.flow.MutableStateFlow(emptyList<WorkoutDayUiState>()) }
    val uiStateList by (viewModel?.uiState ?: dummyUiStateList).collectAsState()
    
    val dummyIsLoading = remember { kotlinx.coroutines.flow.MutableStateFlow(false) }
    val isLoading by (viewModel?.isLoading ?: dummyIsLoading).collectAsState()
    
    val dummyVmUserName = remember { kotlinx.coroutines.flow.MutableStateFlow("USER") }
    val vmUserName by (viewModel?.userName ?: dummyVmUserName).collectAsState()

    val dummyStreak = remember { kotlinx.coroutines.flow.MutableStateFlow(0) }
    val vmStreak by (viewModel?.streakCount ?: dummyStreak).collectAsState()

    val userName = if (isPreview) "USER" else vmUserName
    val actualStreak = if (isPreview) streakCount else vmStreak
    
    var showBottomSheet by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    
    var mockData by remember {
        mutableStateOf(
            listOf(
                WorkoutDayUiState(
                    day = WorkoutDay(dayId = "day_1", dayName = "Push Day (Monday)", dayOfWeek = 1),
                    exercises = listOf(
                        PlanExercise(exerciseId = "1", exerciseName = "BARBELL BENCH PRESS", targetSets = 3, targetReps = 10, targetWeight = 85.0, restTime = "90s"),
                        PlanExercise(exerciseId = "2", exerciseName = "OVERHEAD PRESS", targetSets = 3, targetReps = 8, targetWeight = 52.5, restTime = "90s"),
                        PlanExercise(exerciseId = "3", exerciseName = "TRICEP PUSHDOWNS", targetSets = 3, targetReps = 12, targetWeight = 22.5, restTime = "60s"),
                        PlanExercise(exerciseId = "4", exerciseName = "LATERAL RAISES", targetSets = 4, targetReps = 15, targetWeight = 10.0, restTime = "60s")
                    ),
                    isExpanded = false
                ),
                WorkoutDayUiState(
                    day = WorkoutDay(dayId = "day_2", dayName = "Pull Day (Wednesday)", dayOfWeek = 3),
                    exercises = listOf(
                        PlanExercise(exerciseId = "5", exerciseName = "PULL UP", targetSets = 3, targetReps = 10, targetWeight = 0.0, restTime = "90s"),
                        PlanExercise(exerciseId = "6", exerciseName = "BARBELL ROW", targetSets = 3, targetReps = 10, targetWeight = 60.0, restTime = "90s"),
                        PlanExercise(exerciseId = "7", exerciseName = "BICEP CURL", targetSets = 3, targetReps = 12, targetWeight = 15.0, restTime = "60s"),
                        PlanExercise(exerciseId = "8", exerciseName = "FACE PULL", targetSets = 4, targetReps = 15, targetWeight = 20.0, restTime = "60s")
                    ),
                    isExpanded = false
                ),
                WorkoutDayUiState(
                    day = WorkoutDay(dayId = "day_3", dayName = "Leg Day (Friday)", dayOfWeek = 5),
                    exercises = listOf(
                        PlanExercise(exerciseId = "9", exerciseName = "SQUAT", targetSets = 3, targetReps = 8, targetWeight = 100.0, restTime = "120s"),
                        PlanExercise(exerciseId = "10", exerciseName = "LEG PRESS", targetSets = 3, targetReps = 10, targetWeight = 150.0, restTime = "90s"),
                        PlanExercise(exerciseId = "11", exerciseName = "LEG EXTENSION", targetSets = 3, targetReps = 15, targetWeight = 50.0, restTime = "60s"),
                        PlanExercise(exerciseId = "12", exerciseName = "CALF RAISE", targetSets = 4, targetReps = 15, targetWeight = 25.0, restTime = "60s")
                    ),
                    isExpanded = false
                )
            )
        )
    }

    val workoutDays = (if (isPreview) mockData else uiStateList).sortedBy { it.day.dayOfWeek % 7 }

    val saveChanges = {
        if (!isPreview) {
            viewModel?.saveChanges()
            android.widget.Toast.makeText(context, "Changes saved successfully", android.widget.Toast.LENGTH_SHORT).show()
        }
    }


    Scaffold(
        containerColor = Color(0xFFFAFAFA),
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = saveChanges,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))
                ) {
                    Icon(
                        Icons.Default.Save,
                        contentDescription = "Save",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.save_changes),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 16.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
                Button(
                    onClick = { showBottomSheet = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6BFF))
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.dumbbell),
                        contentDescription = "Start New Plan",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        stringResource(R.string.start_new_plan),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 16.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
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
                                text = "$actualStreak",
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

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // User Button & Section Title
                item {
                    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                        // User Button
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                        color = Color.White,
                        onClick = onUserClick,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                                    color = Color.White,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PersonOutline,
                                        contentDescription = "User",
                                        tint = Color(0xFF1A6BFF),
                                        modifier = Modifier.padding(8.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = userName.ifEmpty { "USER" },
                                    fontWeight = FontWeight.Black,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 16.sp,
                                    color = Color(0xFF0B1221)
                                )
                            }
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = "Go",
                                tint = Color(0xFFCBD5E1),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Section Title
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "PROGRAM SETTINGS",
                                fontWeight = FontWeight.Black,
                                fontStyle = FontStyle.Italic,
                                fontSize = 22.sp,
                                color = Color(0xFF0B1221)
                            )
                            Text(
                                text = "CUSTOMIZE YOUR SPLIT",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Color(0xFF8E99AF),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }

            // Dropdowns for Workout Days
            if (isLoading) {
                item {
                    CircularProgressIndicator(modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally))
                }
            } else {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        workoutDays.forEach { day ->
                            WorkoutDayCard(
                                uiState = day,
                                onToggleExpand = { 
                                    if (isPreview) {
                                        mockData = mockData.map { if (it.day.dayId == day.day.dayId) it.copy(isExpanded = !it.isExpanded) else it }
                                    } else {
                                        viewModel?.toggleExpand(day.day.dayId)
                                    }
                                },
                                onDayNameUpdate = { newName ->
                                    if (isPreview) {
                                        mockData = mockData.map { uistate ->
                                            if (uistate.day.dayId == day.day.dayId) uistate.copy(day = uistate.day.copy(dayName = newName)) else uistate
                                        }
                                    } else {
                                        viewModel?.updateDayName(day.day.dayId, newName)
                                    }
                                },
                                onExerciseUpdate = { updatedExercise ->
                                    if (isPreview) {
                                        mockData = mockData.map { uistate ->
                                            if (uistate.day.dayId == day.day.dayId) {
                                                uistate.copy(exercises = uistate.exercises.map { if (it.exerciseId == updatedExercise.exerciseId) updatedExercise else it })
                                            } else uistate
                                        }
                                    } else {
                                        viewModel?.updateExercise(day.day.dayId, updatedExercise.exerciseId, updatedExercise)
                                    }
                                },
                                onAddExercise = { 
                                    if (isPreview) {
                                        mockData = mockData.map { uistate ->
                                            if (uistate.day.dayId == day.day.dayId) {
                                                uistate.copy(exercises = uistate.exercises + PlanExercise(exerciseId = UUID.randomUUID().toString(), exerciseName = "NEW EXERCISE"))
                                            } else uistate
                                        }
                                    } else {
                                        viewModel?.addExercise(day.day.dayId) 
                                    }
                                },
                                onDeleteExercise = { exerciseId ->
                                    if (isPreview) {
                                        mockData = mockData.map { uistate ->
                                            if (uistate.day.dayId == day.day.dayId) {
                                                uistate.copy(exercises = uistate.exercises.filter { it.exerciseId != exerciseId })
                                            } else uistate
                                        }
                                    } else {
                                        viewModel?.deleteExercise(day.day.dayId, exerciseId)
                                    }
                                }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
        }
    }

    var pendingNewPlanSplit by remember { mutableStateOf("Full-body") }
    var pendingNewPlanDaysPerWeek by remember { mutableStateOf("3 Days per week") }
    var pendingNewPlanDays by remember { mutableStateOf<List<Boolean>>(emptyList()) }

    if (showBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
        ) {
            StartNewPlanBottomSheetContent(
                onClose = { showBottomSheet = false },
                onConfirm = { split, daysPerWeek, days -> 
                    pendingNewPlanSplit = split
                    pendingNewPlanDaysPerWeek = daysPerWeek
                    pendingNewPlanDays = days
                    showBottomSheet = false 
                    showConfirmDialog = true
                }
            )
        }
    }

    if (showConfirmDialog) {
        Dialog(onDismissRequest = { showConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.are_you_sure_title),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 20.sp,
                        color = Color(0xFF0B1221),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.are_you_sure_message),
                        fontSize = 14.sp,
                        color = Color(0xFF8E99AF),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showConfirmDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F4F9))
                        ) {
                            Text(
                                text = stringResource(R.string.cancel),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFF0B1221)
                            )
                        }
                        Button(
                            onClick = { 
                                showConfirmDialog = false
                                if (!isPreview) {
                                    viewModel?.startNewPlan(pendingNewPlanSplit, pendingNewPlanDaysPerWeek, pendingNewPlanDays)
                                }
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50000))
                        ) {
                            Text(
                                text = stringResource(R.string.confirm),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartNewPlanBottomSheetContent(
    onClose: () -> Unit,
    onConfirm: (split: String, daysPerWeek: String, days: List<Boolean>) -> Unit
) {
    var selectedSplit by remember { mutableStateOf("Full-body") }
    var splitExpanded by remember { mutableStateOf(false) }
    
    val selectedDays = remember { mutableStateListOf(true, false, true, false, true, false, false) }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = stringResource(R.string.start_new_plan),
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 22.sp,
                    color = Color(0xFF0B1221)
                )
                Text(
                    text = stringResource(R.string.configure_training),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color(0xFF8E99AF),
                    letterSpacing = 1.sp
                )
            }
            Surface(
                shape = CircleShape,
                color = Color(0xFFF1F4F9),
                modifier = Modifier.size(32.dp),
                onClick = onClose
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    modifier = Modifier.padding(6.dp),
                    tint = Color(0xFF0B1221)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Workout Split
        Text(
            text = stringResource(R.string.workout_split),
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExposedDropdownMenuBox(
            expanded = splitExpanded,
            onExpandedChange = { splitExpanded = !splitExpanded }
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                color = Color(0xFFFAFAFA),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.dumbbell),
                            contentDescription = "Workout Split",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = selectedSplit,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Color(0xFF0B1221)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Select",
                        tint = Color(0xFF94A3B8)
                    )
                }
            }
            ExposedDropdownMenu(
                expanded = splitExpanded,
                onDismissRequest = { splitExpanded = false }
            ) {
                listOf("Full-body", "Upper-Lower", "Push-Pull-Legs").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedSplit = option
                            splitExpanded = false
                        }
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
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
                Column {
                    Text(
                        text = "RECOMMENDED SPLITS",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = Color(0xFF1A6BFF)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Full-body 2-5 days\nUpper-lower 2/4/6 days\nPush-pull-legs 3/6 days",
                        color = Color(0xFF1A6BFF),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        
        // Select Training Days
        Text(
            text = stringResource(R.string.select_training_days),
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        val daysInitials = listOf(
            stringResource(R.string.day_mon),
            stringResource(R.string.day_tue),
            stringResource(R.string.day_wed),
            stringResource(R.string.day_thu),
            stringResource(R.string.day_fri),
            stringResource(R.string.day_sat),
            stringResource(R.string.day_sun)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysInitials.forEachIndexed { index, initial ->
                val isSelected = selectedDays[index]
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) Color(0xFF1A6BFF) else Color.White,
                    border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFF1F4F9)),
                    modifier = Modifier.size(40.dp).clickable { selectedDays[index] = !isSelected }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = initial,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = if (isSelected) Color.White else Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.days_selected, selectedDays.count { it }),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = { 
                val daysCount = selectedDays.count { it }
                val computedDaysPerWeek = if (daysCount == 1) "1 Day per week" else "$daysCount Days per week"
                onConfirm(selectedSplit, computedDaysPerWeek, selectedDays.toList()) 
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(bottom = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6BFF))
        ) {
            Text(
                stringResource(R.string.confirm),
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 16.sp,
                color = Color.White,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun WorkoutDayCard(
    uiState: WorkoutDayUiState,
    onToggleExpand: () -> Unit,
    onDayNameUpdate: (String) -> Unit,
    onExerciseUpdate: (PlanExercise) -> Unit,
    onAddExercise: () -> Unit,
    onDeleteExercise: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Header (Always Visible)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFF1F4F9),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.dumbbell),
                            contentDescription = "Workout",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        androidx.compose.foundation.text.BasicTextField(
                            value = uiState.day.dayName,
                            onValueChange = onDayNameUpdate,
                            textStyle = androidx.compose.ui.text.TextStyle(
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = Color(0xFF0B1221)
                            ),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${uiState.exercises.size} EXERCISES",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                    }
                }
                Icon(
                    imageVector = if (uiState.isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = Color(0xFFCBD5E1)
                )
            }

            // Expanded Content
            if (uiState.isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    // List of Exercises
                    uiState.exercises.forEach { exercise ->
                        ExerciseEditCard(
                            exercise = exercise,
                            onUpdate = { onExerciseUpdate(it) },
                            onDelete = { onDeleteExercise(exercise.exerciseId) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Add Exercise Button (Dashed Outline)
                    val stroke = Stroke(
                        width = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f)
                    )
                    val colorOuter = Color(0xFFE2E8F0)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .drawBehind {
                                drawRoundRect(
                                    color = colorOuter,
                                    style = stroke,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(12.dp.toPx())
                                )
                            }
                            .clickable(onClick = onAddExercise),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Add, 
                                contentDescription = "Add", 
                                tint = Color(0xFF94A3B8), 
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "ADD EXERCISE",
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExerciseEditCard(
    exercise: PlanExercise,
    onUpdate: (PlanExercise) -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    if (showDeleteConfirmDialog) {
        Dialog(onDismissRequest = { showDeleteConfirmDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DELETE EXERCISE",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 20.sp,
                        color = Color(0xFF0B1221),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Are you sure you want to delete ${exercise.exerciseName}? This action cannot be undone.",
                        fontSize = 14.sp,
                        color = Color(0xFF8E99AF),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { showDeleteConfirmDialog = false },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F4F9))
                        ) {
                            Text(
                                text = stringResource(R.string.cancel),
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color(0xFF0B1221)
                            )
                        }
                        Button(
                            onClick = { 
                                showDeleteConfirmDialog = false
                                onDelete() 
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50000))
                        ) {
                            Text(
                                text = "DELETE",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
    Surface(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header (Name + Delete)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.text.BasicTextField(
                    value = exercise.exerciseName,
                    onValueChange = { onUpdate(exercise.copy(exerciseName = it)) },
                    textStyle = LocalTextStyle.current.copy(
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 14.sp,
                        color = Color(0xFF0B1221)
                    ),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { showDeleteConfirmDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Metrics
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricInput("SETS", exercise.targetSets.toString()) { 
                    it.toIntOrNull()?.let { v -> onUpdate(exercise.copy(targetSets = v)) } 
                }
                MetricInput("REPS", exercise.targetReps.toString()) { 
                    it.toIntOrNull()?.let { v -> onUpdate(exercise.copy(targetReps = v)) } 
                }
                MetricInput("KG", exercise.targetWeight.toString().removeSuffix(".0")) { 
                    it.toDoubleOrNull()?.let { v -> onUpdate(exercise.copy(targetWeight = v)) } 
                }
                MetricInput("REST (S)", exercise.restTime.removeSuffix("s")) { 
                    val value = it.filter { char -> char.isDigit() }
                    onUpdate(exercise.copy(restTime = value + "s")) 
                }
            }
        }
    }
}

@Composable
fun RowScope.MetricInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier
            .weight(1f)
            .padding(horizontal = 4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 10.dp)
        ) {
            Text(
                text = label,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp,
                color = Color(0xFF94A3B8)
            )
            Spacer(modifier = Modifier.height(4.dp))
            androidx.compose.foundation.text.BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = LocalTextStyle.current.copy(
                    color = Color(0xFF1A6BFF),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                ),
                singleLine = true
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    SettingsScreen()
}
