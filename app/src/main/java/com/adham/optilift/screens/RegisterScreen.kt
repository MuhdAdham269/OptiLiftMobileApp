package com.adham.optilift.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import android.widget.Toast
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    viewModel: AuthViewModel? = if (LocalInspectionMode.current) null else viewModel<AuthViewModel>()
) {
    // 1. State Variables
    val dummyState = remember { kotlinx.coroutines.flow.MutableStateFlow<AuthState>(AuthState.Idle) }
    val authState by (viewModel?.authState ?: dummyState).collectAsState()
    val context = LocalContext.current

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                viewModel?.resetState()
                onRegisterSuccess()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel?.resetState()
            }
            else -> {}
        }
    }

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passVisible by remember { mutableStateOf(false) }
    var confirmPassVisible by remember { mutableStateOf(false) }
    var age by remember { mutableStateOf("") }

    // Dropdown States
    var trainingExpanded by remember { mutableStateOf(false) }
    var selectedTraining by remember { mutableStateOf("Beginner(1-2years)") }

    var splitExpanded by remember { mutableStateOf(false) }
    var selectedSplit by remember { mutableStateOf("Full-body") }

    var daysExpanded by remember { mutableStateOf(false) }
    var selectedDaysPerWeek by remember { mutableStateOf("3 Days per week") }
    
    val selectedDays = remember { mutableStateListOf(true, false, true, false, true, false, false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState) // Makes the whole page scrollable
            .padding(24.dp)
    ) {
        // BACK Button
        TextButton(onClick = onNavigateBack, contentPadding = PaddingValues(0.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color(0xFF8E99AF), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("BACK TO LOGIN", color = Color(0xFF8E99AF), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        Text("JOIN US", fontSize = 36.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, color = Color(0xFF0B1221))
        Text("START YOUR OPTIMIZED JOURNEY", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E99AF))

        Spacer(modifier = Modifier.height(32.dp))

        // --- NAME ---
        Text("NAME", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("Name", color = Color(0xFF8E99AF)) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF8E99AF)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = dropdownColors()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- EMAIL ADDRESS ---
        Text("EMAIL ADDRESS", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("name@example.com", color = Color(0xFF8E99AF)) },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF8E99AF)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = dropdownColors() // Using the same light-blue background style
        )

        Spacer(modifier = Modifier.height(24.dp))

// --- CREATE PASSWORD ---
        Text("CREATE PASSWORD", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("••••••••", color = Color(0xFF8E99AF)) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8E99AF)) },
            trailingIcon = {
                IconButton(onClick = { passVisible = !passVisible }) {
                    Icon(
                        imageVector = if (passVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color(0xFF8E99AF)
                    )
                }
            },
            visualTransformation = if (passVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = dropdownColors()
        )

        Spacer(modifier = Modifier.height(24.dp))

// --- CONFIRM PASSWORD ---
        Text("CONFIRM PASSWORD", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = { Text("••••••••", color = Color(0xFF8E99AF)) },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF8E99AF)) },
            trailingIcon = {
                IconButton(onClick = { confirmPassVisible = !confirmPassVisible }) {
                    Icon(
                        imageVector = if (confirmPassVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = Color(0xFF8E99AF)
                    )
                }
            },
            visualTransformation = if (confirmPassVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = dropdownColors()
        )

        Spacer(modifier = Modifier.height(32.dp))
        Text("PROFILE QUESTIONNAIRE", color = Color(0xFF1A6BFF), fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)


        // --- AGE ---
        Spacer(modifier = Modifier.height(24.dp))
        Text("AGE", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = age,
            onValueChange = { if (it.all { char -> char.isDigit() }) age = it }, // Only allow numbers
            placeholder = { Text("25", color = Color(0xFF8E99AF)) },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF8E99AF)) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = dropdownColors()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // --- TRAINING EXPERIENCE DROP DOWN ---
        Text("TRAINING EXPERIENCE", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        ExposedDropdownMenuBox(
            expanded = trainingExpanded,
            onExpandedChange = { trainingExpanded = !trainingExpanded }
        ) {
            OutlinedTextField(
                value = selectedTraining,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = trainingExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = dropdownColors()
            )
            ExposedDropdownMenu(expanded = trainingExpanded, onDismissRequest = { trainingExpanded = false }) {
                listOf("Beginner(1-2years)", "Intermediate(3-5years)", "Advance(5+years)").forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = { selectedTraining = option; trainingExpanded = false })
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- WORKOUT SPLIT DROP DOWN ---
        Text("WORKOUT SPLIT", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF8E99AF))
        ExposedDropdownMenuBox(
            expanded = splitExpanded,
            onExpandedChange = { splitExpanded = !splitExpanded }
        ) {
            OutlinedTextField(
                value = selectedSplit,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = splitExpanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = dropdownColors()
            )
            ExposedDropdownMenu(expanded = splitExpanded, onDismissRequest = { splitExpanded = false }) {
                listOf("Full-body", "Upper-Lower", "Push-Pull-Legs").forEach { option ->
                    DropdownMenuItem(text = { Text(option) }, onClick = {
                        selectedSplit = option
                        // Reset daysPerWeek selection when split changes
                        selectedDaysPerWeek = when(option) {
                            "Full-body" -> "3 Days per week"
                            "Upper-Lower" -> "4 Days per week"
                            else -> "3 Days per week"
                        }
                        splitExpanded = false
                    })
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

        // --- SELECT TRAINING DAYS ---
        Text(
            text = androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.select_training_days),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF8E99AF)
        )
        Spacer(modifier = Modifier.height(8.dp))
        
        val daysInitials = listOf(
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_mon),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_tue),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_wed),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_thu),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_fri),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_sat),
            androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.day_sun)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            daysInitials.forEachIndexed { index, initial ->
                val isSelected = selectedDays[index]
                Surface(
                    shape = RoundedCornerShape(12.dp),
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
            text = androidx.compose.ui.res.stringResource(com.adham.optilift.R.string.days_selected, selectedDays.count { it }),
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            color = Color(0xFF94A3B8),
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        Button(
            onClick = {
                if (password == confirmPassword) {
                    viewModel?.registerWithEmail(name, email, password, age, selectedTraining, selectedSplit, selectedDaysPerWeek, selectedDays.toList())
                } else {
                    Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                }
            },
            enabled = authState != AuthState.Loading,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A6BFF))
        ) {
            if (authState == AuthState.Loading) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
            } else {
                Text("REGISTER", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun dropdownColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.Black,
    unfocusedTextColor = Color.Black,
    unfocusedContainerColor = Color(0xFFF8FAFD),
    focusedContainerColor = Color(0xFFF8FAFD),
    unfocusedBorderColor = Color.Transparent,
    focusedBorderColor = Color(0xFF1A6BFF)
)
@Preview(showBackground = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(
        onNavigateBack = {},
        onRegisterSuccess = {},
        viewModel = null
    )
}
