package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.R
import com.adham.optilift.data.data_files.User

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onEditProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    streakCount: Int = 3,
    viewModel: ProfileViewModel? = if (LocalInspectionMode.current) null else viewModel<ProfileViewModel>()
) {
    val isPreview = LocalInspectionMode.current

    val dummyUser = remember { kotlinx.coroutines.flow.MutableStateFlow(
        User(
            name = "USER", 
            email = "user@example.com", 
            currentSplit = "Push-Pull-Legs", 
            daysPerWeek = "3 Days (Mon, Wed, Fri)"
        )) 
    }
    val user by (viewModel?.user ?: dummyUser).collectAsState()

    val dummyDate = remember { kotlinx.coroutines.flow.MutableStateFlow("February 3, 2026") }
    val joinedDate by (viewModel?.joinedDate ?: dummyDate).collectAsState()
    
    val dummyLoading = remember { kotlinx.coroutines.flow.MutableStateFlow(false) }
    val isLoading by (viewModel?.isLoading ?: dummyLoading).collectAsState()

    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color(0xFFFAFAFA),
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
                                text = "${user?.streak ?: streakCount}",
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
            
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
            // MY PROFILE Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF0B1221),
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onNavigateBack() }
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = stringResource(R.string.my_profile),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 22.sp,
                        color = Color(0xFF0B1221)
                    )
                    Text(
                        text = stringResource(R.string.manage_your_info),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color(0xFF8E99AF),
                        letterSpacing = 1.sp
                    )
                }
            }

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1A6BFF))
                }
                return@Scaffold
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Account Details
            Text(
                text = stringResource(R.string.account_details),
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column {
                    ProfileRowItem(
                        icon = Icons.Default.PersonOutline,
                        label = stringResource(R.string.name_label),
                        value = user?.name ?: "USER"
                    )
                    HorizontalDivider(color = Color(0xFFF1F4F9), thickness = 1.dp)
                    ProfileRowItem(
                        icon = Icons.Default.Email,
                        label = stringResource(R.string.email_label),
                        value = user?.email ?: "user@example.com"
                    )
                    HorizontalDivider(color = Color(0xFFF1F4F9), thickness = 1.dp)
                    ProfileRowItem(
                        icon = Icons.Default.Lock,
                        label = stringResource(R.string.password_label),
                        value = "••••••••••••..."
                    )
                    HorizontalDivider(color = Color(0xFFF1F4F9), thickness = 1.dp)
                    ProfileRowItem(
                        icon = Icons.Default.DateRange, // Or an implicit clock icon
                        label = stringResource(R.string.joined_label),
                        value = joinedDate
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Training Preferences
            Text(
                text = stringResource(R.string.training_preferences),
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column {
                    ProfileRowItem(
                        icon = painterResource(id = R.drawable.dumbbell),
                        label = stringResource(R.string.workout_split),
                        value = user?.currentSplit ?: "Push-Pull-Legs"
                    )
                    HorizontalDivider(color = Color(0xFFF1F4F9), thickness = 1.dp)
                    ProfileRowItem(
                        icon = Icons.Default.DateRange,
                        label = stringResource(R.string.training_days_label),
                        value = user?.daysPerWeek ?: "3 Days (Mon, Wed, Fri)"
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
            
            // Action Buttons
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = onEditProfileClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0B1221))
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Profile",
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.edit_profile),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 16.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                Button(
                    onClick = {
                        if (!isPreview) {
                            viewModel?.logout()
                        }
                        onLogoutClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE50000))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout icon",
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.logout_account),
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        fontSize = 16.sp,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun ProfileRowItem(icon: Any, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            when (icon) {
                is androidx.compose.ui.graphics.vector.ImageVector -> {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }
                is androidx.compose.ui.graphics.painter.Painter -> {
                    Icon(
                        painter = icon,
                        contentDescription = label,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = label.uppercase(),
                    fontWeight = FontWeight.Black,
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = Color(0xFF0B1221)
                )
            }
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Forward",
            tint = Color(0xFFE2E8F0),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    ProfileScreen(
        onNavigateBack = {},
        onEditProfileClick = {},
        onLogoutClick = {},
        viewModel = null
    )
}
