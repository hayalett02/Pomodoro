package com.minimal.pomodoro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.minimal.pomodoro.ui.theme.BackgroundWhite
import com.minimal.pomodoro.ui.theme.CardWhite
import com.minimal.pomodoro.ui.theme.GrayText
import com.minimal.pomodoro.ui.theme.NavyBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(viewModel: StatsViewModel = viewModel()) {
    val totalFocusTime by viewModel.todayTotalFocusMinutes.collectAsState()
    val allSessions by viewModel.allSessions.collectAsState()

    val dateFormatStr = "dd MMMM yyyy"
    val timeFormatStr = "HH:mm"

    val groupedSessions = remember(allSessions) {
        val dateFormat = SimpleDateFormat(dateFormatStr, Locale.getDefault())
        allSessions.groupBy { session ->
            dateFormat.format(Date(session.timestamp))
        }
    }

    val expandedDays = remember { mutableStateListOf<String>() }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = BackgroundWhite,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "İstatistikler",
                color = NavyBlue,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Today's Summary Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = NavyBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BUGÜN TOPLAM",
                        color = BackgroundWhite.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${totalFocusTime ?: 0} dk",
                        color = BackgroundWhite,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Son Seanslar",
                color = NavyBlue,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (groupedSessions.isEmpty()) {
                    item {
                        Text(
                            text = "Henüz tamamlanmış bir seansınız yok.",
                            color = GrayText,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                } else {
                    groupedSessions.entries.forEach { (dateStr, sessionsForDay) ->
                        val totalMinutesForDay = sessionsForDay.sumOf { it.durationMinutes }
                        val isExpanded = expandedDays.contains(dateStr)

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CardWhite,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isExpanded) expandedDays.remove(dateStr)
                                        else expandedDays.add(dateStr)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp)
                                ) {
                                    // Header
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = dateStr,
                                            color = NavyBlue,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${totalMinutesForDay} dk",
                                            color = GrayText,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Expanded content
                                    AnimatedVisibility(visible = isExpanded) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 16.dp)
                                        ) {
                                            HorizontalDivider(color = BackgroundWhite, thickness = 1.dp)
                                            Spacer(modifier = Modifier.height(12.dp))
                                            
                                            sessionsForDay.forEach { session ->
                                                val timeFormat = SimpleDateFormat(timeFormatStr, Locale.getDefault())
                                                val timeString = timeFormat.format(Date(session.timestamp))

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(vertical = 6.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = timeString,
                                                        color = GrayText,
                                                        fontSize = 14.sp
                                                    )
                                                    Text(
                                                        text = "+${session.durationMinutes} dk",
                                                        color = NavyBlue,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Spacer(modifier = Modifier.height(120.dp)) // padding for bottom nav
                }
            }
        }
    }
}
