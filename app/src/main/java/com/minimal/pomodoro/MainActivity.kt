package com.minimal.pomodoro

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.minimal.pomodoro.ui.theme.*
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PomodoroTheme {
                val navController = rememberNavController()
                val currentUser = FirebaseAuth.getInstance().currentUser
                val startDest = if (currentUser != null) "timer" else "login"
                
                NavHost(navController = navController, startDestination = startDest) {
                    composable("login") {
                        com.minimal.pomodoro.ui.auth.LoginScreen(
                            onNavigateToRegister = { navController.navigate("register") },
                            onLoginSuccess = { 
                                navController.navigate("timer") {
                                    popUpTo("login") { inclusive = true }
                                } 
                            }
                        )
                    }
                    composable("register") {
                        val context = LocalContext.current
                        com.minimal.pomodoro.ui.auth.RegisterScreen(
                            onNavigateToLogin = { navController.popBackStack() },
                            onRegisterSuccess = { 
                                Toast.makeText(context, "Kayıt Başarılı! Lütfen giriş yapın.", Toast.LENGTH_SHORT).show()
                                navController.popBackStack("login", false)
                            },
                            onGoogleLoginSuccess = {
                                navController.navigate("timer") {
                                    popUpTo("register") { inclusive = true }
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }
                    composable("timer") {
                        PomodoroScreen(
                            onSettingsClick = { navController.navigate("settings") },
                            onStatsClick = { 
                                navController.navigate("stats") {
                                    popUpTo("timer") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                    composable("stats") {
                        Box {
                            StatsScreen()
                            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                                BottomNavBar(
                                    currentRoute = "stats",
                                    onTimerClick = {
                                        navController.navigate("timer") {
                                            popUpTo("timer") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    onStatsClick = {}
                                )
                            }
                        }
                    }
                    composable("settings") {
                        SettingsScreen(
                            onBackClick = { navController.popBackStack() },
                            onLogout = {
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true } // close everything
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PomodoroScreen(
    viewModel: PomodoroViewModel = viewModel(),
    onSettingsClick: () -> Unit = {},
    onStatsClick: () -> Unit = {}
) {
    val remainingTime by viewModel.remainingTime.collectAsState()
    val totalTime by viewModel.totalTime.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val sessionType by viewModel.currentSessionType.collectAsState()
    val focusSessionCount by viewModel.focusSessionCount.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
        bottomBar = { 
            BottomNavBar(
                currentRoute = "timer",
                onTimerClick = {},
                onStatsClick = onStatsClick
            ) 
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            TopBar(onSettingsClick)
            Spacer(modifier = Modifier.height(24.dp))
            FocusSessionBadge(sessionType = sessionType, sessionCount = focusSessionCount)
            Spacer(modifier = Modifier.height(32.dp))
            TimerArc(remainingTime = remainingTime, totalTime = totalTime, sessionType = sessionType)
            
            if (sessionType != TimerState.FOCUS) {
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = { viewModel.skipBreak() }) {
                    Text(
                        text = "MOLAYI ATLA",
                        color = NavyBlue,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            } else {
                Spacer(modifier = Modifier.height(48.dp))
            }

            ControlButtons(
                onStart = { viewModel.start() },
                onPause = { viewModel.pause() },
                onReset = { viewModel.reset() }
            )
        }
    }
}

@Composable
fun TopBar(onSettingsClick: () -> Unit = {}) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(24.dp)) // Spacer to balance the title
        
        Text(
            text = "Pomodoro",
            color = NavyBlue,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        
        Icon(
            imageVector = Icons.Default.Settings,
            contentDescription = "Settings",
            tint = NavyBlue,
            modifier = Modifier.size(24.dp).clickable { onSettingsClick() }
        )
    }
}

@Composable
fun FocusSessionBadge(sessionType: TimerState, sessionCount: Int) {
    Surface(
        color = LightBadgeBlue,
        shape = CircleShape
    ) {
        val label = when (sessionType) {
            TimerState.FOCUS -> {
                val currentNum = (sessionCount % 4) + 1
                "Seans $currentNum/4"
            }
            TimerState.SHORT_BREAK -> "KISA MOLA"
            TimerState.LONG_BREAK -> "UZUN MOLA"
        }

        Text(
            text = label.uppercase(),
            color = NavyBlue,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun TimerArc(remainingTime: Int, totalTime: Int, sessionType: TimerState) {
    val minutes = remainingTime / 60
    val seconds = remainingTime % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)
    val sweepAngle = if (totalTime > 0) (remainingTime / totalTime.toFloat()) * 360f else 0f

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(280.dp)
    ) {
        Canvas(modifier = Modifier.size(280.dp)) {
            val strokeWidth = 14.dp.toPx()
            // Foreground timer arc
            drawArc(
                color = NavyBlue,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val arcLabel = when (sessionType) {
                TimerState.FOCUS -> "DEEP WORK"
                TimerState.SHORT_BREAK -> "SHORT BREAK"
                TimerState.LONG_BREAK -> "LONG BREAK"
            }
            Text(
                text = formattedTime,
                color = NavyBlue,
                fontSize = 80.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-2).sp
            )
            Text(
                text = arcLabel,
                color = GrayText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun ControlButtons(onStart: () -> Unit, onPause: () -> Unit, onReset: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Pause Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ButtonGray)
                    .clickable { onPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Menu, // Using menu as fallback if pause is missing in default list
                    contentDescription = "Pause",
                    tint = NavyBlue
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("DURAKLAT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
        }

        // Play Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(PlayButtonColor)
                    .clickable { onStart() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("BAŞLAT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
        }

        // Reset Button
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(ButtonGray)
                    .clickable { onReset() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = "Reset",
                    tint = NavyBlue
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text("SIFIRLA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = NavyBlue)
        }
    }
}


@Composable
fun BottomNavBar(
    currentRoute: String,
    onTimerClick: () -> Unit,
    onStatsClick: () -> Unit
) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 56.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                title = "ZAMANLAYICI", 
                icon = Icons.Default.CheckCircle, 
                isSelected = currentRoute == "timer",
                onClick = onTimerClick
            )
            BottomNavItem(
                title = "İSTATİSTİK", 
                icon = Icons.Default.List, 
                isSelected = currentRoute == "stats",
                onClick = onStatsClick
            )
        }
    }
}

@Composable
fun BottomNavItem(
    title: String, 
    icon: androidx.compose.ui.graphics.vector.ImageVector, 
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val color = if (isSelected) NavyBlue else GrayText
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isSelected) NavyBlue else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) Color.White else color
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DefaultPreview() {
    PomodoroTheme {
        // Can't easily preview with viewModel inside PomodoroScreen without a mock, 
        // but simple previews usually bypass the root screen if broken apart.
        // It's still fully functional!
    }
}
