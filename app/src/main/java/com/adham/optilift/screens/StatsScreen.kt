package com.adham.optilift.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adham.optilift.R
import java.text.DecimalFormat

@Composable
fun StatsScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: StatsViewModel? = if (LocalInspectionMode.current) null else viewModel<StatsViewModel>()
) {
    val isPreview = LocalInspectionMode.current
    
    val dummyStatsUiState = remember { kotlinx.coroutines.flow.MutableStateFlow(StatsUiState(isLoading = false, streakCount = 3)) }
    val uiState by (viewModel?.uiState ?: dummyStatsUiState).collectAsState()

    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel?.refreshData()
    }

    Scaffold(
        containerColor = Color(0xFFFAFAFA)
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(scrollState)
            ) {
                if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1A6BFF))
                }
                return@Scaffold
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Page Title
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Text(
                    text = "PERFORMANCE ANALYTICS",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 20.sp,
                    color = Color(0xFF0B1221),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "PROGRESSIVE OVERLOAD TRACKING",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = Color(0xFF8E99AF),
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TOTAL VOLUME LIFTED Card
            TotalVolumeCard(
                volume = uiState.totalVolumeLifted,
                percentIncrease = uiState.volumeIncreasePercent
            )

            Spacer(modifier = Modifier.height(24.dp))

            // DAILY VOLUME Chart
            DailyVolumeCard(dailyVolumes = uiState.dailyVolume)

            Spacer(modifier = Modifier.height(24.dp))

            // RECOVERY INDEX Chart
            RecoveryIndexCard(recoveryIndexes = uiState.recoveryIndex)

            Spacer(modifier = Modifier.height(32.dp))

            // MONTHLY GOALS Section
            MonthlyGoalsSection(uiState = uiState)

            Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun TotalVolumeCard(volume: Int, percentIncrease: Double) {
    val df = DecimalFormat("#,###")
    val volumeFormatted = df.format(volume)
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0B1221))
    ) {
        // Decorative background bars on the right
        Canvas(modifier = Modifier.matchParentSize()) {
            val barWidth = 16.dp.toPx()
            val space = 8.dp.toPx()
            var startX = size.width - 24.dp.toPx()
            
            // Draw 3 faded bars ending near the bottom right
            val heights = listOf(size.height * 0.7f, size.height * 0.5f, size.height * 0.3f)
            val barColor = Color(0xFF1E293B).copy(alpha = 0.6f)
            
            for (h in heights) {
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(startX, size.height - h),
                    size = Size(barWidth, h),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                startX -= (barWidth + space)
            }
        }

        Column(modifier = Modifier.padding(24.dp)) {
            Text(
                text = "TOTAL VOLUME LIFTED",
                fontWeight = FontWeight.Black,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8),
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            
            val formattedString = buildAnnotatedString {
                withStyle(style = SpanStyle(fontSize = 32.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic, color = Color.White)) {
                    append(volumeFormatted)
                }
                withStyle(style = SpanStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF94A3B8))) {
                    append(" KG / WEEK")
                }
            }
            Text(text = formattedString)
        }
    }
}

@Composable
fun DailyVolumeCard(dailyVolumes: List<Float>) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(260.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.BarChart,
                    contentDescription = "Daily Volume",
                    tint = Color(0xFF1A6BFF),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DAILY VOLUME",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp,
                    color = Color(0xFF0B1221)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Chart Area
            Box(modifier = Modifier.fillMaxSize()) {
                val maxVolume = 6000f
                val ySteps = listOf(0, 1500, 3000, 4500, 6000)
                val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

                // Ensure data points match the days
                val safeVolumes = if (dailyVolumes.size == 7) dailyVolumes else List(7) { 0f }
                
                Canvas(modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 36.dp, bottom = 16.dp, top = 10.dp, end = 10.dp)) {
                    
                    val width = size.width
                    val height = size.height
                    
                    // Draw horizontal dashed lines
                    val dashPathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    
                    ySteps.forEach { step ->
                        val y = height - (step / maxVolume) * height
                        drawLine(
                            color = Color(0xFFF1F4F9),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 2f,
                            pathEffect = dashPathEffect
                        )
                    }
                    
                    // Precompute points for graph
                    val points = mutableListOf<Offset>()
                    val xStep = width / (days.size - 1)
                    
                    for (i in days.indices) {
                        val vol = safeVolumes[i]
                        val x = i * xStep
                        val y = height - (vol / maxVolume) * height
                        points.add(Offset(x, y))
                    }
                    
                    // Create Spline Path
                    val linePath = Path()
                    val fillPath = Path()
                    
                    if (points.isNotEmpty()) {
                        linePath.moveTo(points[0].x, points[0].y)
                        fillPath.moveTo(points[0].x, points[0].y)
                        
                        for (i in 0 until points.size - 1) {
                            val p1 = points[i]
                            val p2 = points[i + 1]
                            
                            val cp1x = (p1.x + p2.x) / 2f
                            val cp1y = p1.y
                            val cp2x = (p1.x + p2.x) / 2f
                            val cp2y = p2.y
                            
                            linePath.cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                            fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, p2.x, p2.y)
                        }
                        
                        // complete fill path
                        fillPath.lineTo(points.last().x, height)
                        fillPath.lineTo(points.first().x, height)
                        fillPath.close()
                    }
                    
                    // Draw gradient fill
                    val gradient = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF1A6BFF).copy(alpha = 0.15f),
                            Color(0xFF1A6BFF).copy(alpha = 0.0f)
                        ),
                        startY = 0f,
                        endY = height
                    )
                    
                    drawPath(path = fillPath, brush = gradient)
                    
                    // Draw Line
                    drawPath(
                        path = linePath,
                        color = Color(0xFF1A6BFF),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }

                // Y-axis labels
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(bottom = 16.dp, top = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ySteps.reversed().forEach { step ->
                        Text(
                            text = step.toString(),
                            color = Color(0xFF8E99AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.height(14.dp)
                        )
                    }
                }
                
                // X-axis labels
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 36.dp, end = 10.dp)
                        .offset(y = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    days.forEach { day ->
                        Text(
                            text = day,
                            color = Color(0xFF8E99AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecoveryIndexCard(recoveryIndexes: List<Float>) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
        color = Color.White,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(260.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Recovery Index",
                    tint = Color(0xFFFF5722),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RECOVERY INDEX",
                    fontWeight = FontWeight.Black,
                    fontStyle = FontStyle.Italic,
                    fontSize = 16.sp,
                    color = Color(0xFF0B1221)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Chart Area
            Box(modifier = Modifier.fillMaxSize()) {
                val maxScore = 10f
                val ySteps = listOf(0, 2, 4, 6, 8, 10)
                val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                val safeScores = if (recoveryIndexes.size == 7) recoveryIndexes else List(7) { 0f }

                Canvas(modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 24.dp, bottom = 16.dp, top = 10.dp, end = 10.dp)) {
                    
                    val width = size.width
                    val height = size.height
                    
                    // Bars logic
                    val barWidth = 24.dp.toPx()
                    val totalBarsToDraw = days.size
                    // Calculate exact spacing so first bar centers on 'Mon' correctly, etc.
                    val xStep = width / totalBarsToDraw
                    
                    for (i in days.indices) {
                        val score = safeScores[i]
                        val barHeight = (score / maxScore) * height
                        val startX = (i * xStep) + (xStep / 2) - (barWidth / 2)
                        
                        drawRoundRect(
                            color = Color(0xFFFF7A00), // Orange / Amber mix
                            topLeft = Offset(startX, height - barHeight),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                        )
                    }
                }

                // Y-axis labels
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(bottom = 16.dp, top = 6.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    ySteps.reversed().forEach { step ->
                        Text(
                            text = step.toString(),
                            color = Color(0xFF8E99AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.height(14.dp)
                        )
                    }
                }
                
                // X-axis labels (Centered under bars)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .padding(start = 24.dp, end = 10.dp)
                        .offset(y = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    days.forEach { day ->
                        Text(
                            text = day,
                            color = Color(0xFF8E99AF),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyGoalsSection(uiState: StatsUiState) {
    Column {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.TrackChanges,
                contentDescription = "Goals",
                tint = Color(0xFF1A6BFF),
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "MONTHLY GOALS",
                fontWeight = FontWeight.Black,
                fontStyle = FontStyle.Italic,
                fontSize = 16.sp,
                color = Color(0xFF0B1221)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // SESSIONS COMPLETED Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text(
                            text = "SESSIONS COMPLETED",
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val formatted = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Black, color = Color(0xFF0B1221), fontSize = 16.sp)) {
                                append("${uiState.sessionsCompleted} / ${uiState.sessionsTarget}")
                            }
                            withStyle(style = SpanStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E99AF))) {
                                append(" SESSIONS")
                            }
                        }
                        Text(text = formatted)
                    }
                    val pct = if (uiState.sessionsTarget > 0) (uiState.sessionsCompleted.toFloat() / uiState.sessionsTarget.toFloat() * 100).toInt() else 0
                    Text(
                        text = "$pct%",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF1A6BFF),
                        fontSize = 18.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                val progress = if (uiState.sessionsTarget > 0) uiState.sessionsCompleted.toFloat() / uiState.sessionsTarget.toFloat() else 0f
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFF1A6BFF),
                    trackColor = Color(0xFFE5EDFF)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // VOLUME TARGET Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFF1F4F9)),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text(
                            text = "VOLUME TARGET",
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val df = DecimalFormat("#,###")
                        val formatted = buildAnnotatedString {
                            withStyle(style = SpanStyle(fontWeight = FontWeight.Black, color = Color(0xFF0B1221), fontSize = 16.sp)) {
                                append("${df.format(uiState.volumeCompleted)} / ${df.format(uiState.volumeTarget)}")
                            }
                            withStyle(style = SpanStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8E99AF))) {
                                append(" KG")
                            }
                        }
                        Text(text = formatted)
                    }
                    val pct = if (uiState.volumeTarget > 0) (uiState.volumeCompleted.toFloat() / uiState.volumeTarget.toFloat() * 100).toInt() else 0
                    Text(
                        text = "$pct%",
                        fontWeight = FontWeight.Black,
                        fontStyle = FontStyle.Italic,
                        color = Color(0xFF1A6BFF),
                        fontSize = 18.sp
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                val progress = if (uiState.volumeTarget > 0) uiState.volumeCompleted.toFloat() / uiState.volumeTarget.toFloat() else 0f
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFF1A6BFF),
                    trackColor = Color(0xFFE5EDFF)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StatsScreenPreview() {
    StatsScreen()
}
