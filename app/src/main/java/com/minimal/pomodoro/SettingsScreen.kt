package com.minimal.pomodoro

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimal.pomodoro.ui.theme.BackgroundWhite
import com.minimal.pomodoro.ui.theme.ButtonGray
import com.minimal.pomodoro.ui.theme.CardWhite
import com.minimal.pomodoro.ui.theme.NavyBlue

@Composable
fun SettingsScreen(
    onBackClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val storedPomodoro by viewModel.pomodoroDuration.collectAsState()
    val storedShortBreak by viewModel.shortBreakDuration.collectAsState()
    val storedLongBreak by viewModel.longBreakDuration.collectAsState()

    var localPomodoro by remember(storedPomodoro) { mutableStateOf(storedPomodoro) }
    var localShortBreak by remember(storedShortBreak) { mutableStateOf(storedShortBreak) }
    var localLongBreak by remember(storedLongBreak) { mutableStateOf(storedLongBreak) }

    val hasChanges = localPomodoro != storedPomodoro || 
                     localShortBreak != storedShortBreak || 
                     localLongBreak != storedLongBreak

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundWhite
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            SettingsTopBar(onBackClick = onBackClick)
            Spacer(modifier = Modifier.height(32.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    SettingItem(
                        title = "Odak Süresi",
                        value = localPomodoro,
                        onIncrease = { localPomodoro++ },
                        onDecrease = { if (localPomodoro > 1) localPomodoro-- }
                    )

                    HorizontalDivider(color = ButtonGray)

                    SettingItem(
                        title = "Kısa Mola",
                        value = localShortBreak,
                        onIncrease = { localShortBreak++ },
                        onDecrease = { if (localShortBreak > 1) localShortBreak-- }
                    )

                    HorizontalDivider(color = ButtonGray)

                    SettingItem(
                        title = "Uzun Mola",
                        value = localLongBreak,
                        onIncrease = { localLongBreak++ },
                        onDecrease = { if (localLongBreak > 1) localLongBreak-- }
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = {
                    viewModel.updatePomodoroDuration(localPomodoro)
                    viewModel.updateShortBreakDuration(localShortBreak)
                    viewModel.updateLongBreakDuration(localLongBreak)
                },
                enabled = hasChanges,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyBlue,
                    disabledContainerColor = ButtonGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "DEĞİŞİKLİKLERİ UYGULA",
                    color = if (hasChanges) Color.White else NavyBlue,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            val authViewModel: com.minimal.pomodoro.ui.auth.AuthViewModel = viewModel()
            OutlinedButton(
                onClick = { authViewModel.logout(onLogout) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red)
            ) {
                Text(
                    text = "ÇIKIŞ YAP",
                    color = Color.Red,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SettingsTopBar(onBackClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ButtonGray)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = NavyBlue
            )
        }

        Text(
            text = "Ayarlar",
            color = NavyBlue,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        // Empty box to balance the Row properly
        Box(modifier = Modifier.size(40.dp))
    }
}

@Composable
fun SettingItem(
    title: String,
    value: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = NavyBlue,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ButtonGray)
                    .clickable { onDecrease() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "-",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = NavyBlue
                )
            }

            Text(
                text = "${value} dk",
                color = NavyBlue,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.widthIn(min = 48.dp)
            )

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ButtonGray)
                    .clickable { onIncrease() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = NavyBlue
                )
            }
        }
    }
}
