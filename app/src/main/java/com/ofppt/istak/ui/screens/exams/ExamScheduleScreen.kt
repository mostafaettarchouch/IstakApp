package com.ofppt.istak.ui.screens.exams

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ofppt.istak.data.model.DaySchedule
import com.ofppt.istak.data.model.Session
import com.ofppt.istak.viewmodel.ExamScheduleViewModel
import com.ofppt.istak.viewmodel.ScheduleUiState

@Composable
fun ExamScheduleScreen(
    viewModel: ExamScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(16.dp)
    ) {
        Text(
            text = "Calendrier des Examens",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        when (uiState) {
            is ScheduleUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ScheduleUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = (uiState as ScheduleUiState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is ScheduleUiState.Success -> {
                val data = (uiState as ScheduleUiState.Success).data
                
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Groupe: ${data.group_name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Semaine du: ${data.week_start}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray
                        )
                    }
                }

                ExamScheduleList(schedule = data.schedule)
            }
        }
    }
}

@Composable
fun ExamScheduleList(schedule: List<DaySchedule>) {
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        contentPadding = PaddingValues(bottom = 80.dp)
    ) {
        items(schedule) { daySchedule ->
            DayExamGridItem(daySchedule)
        }
    }
}

@Composable
fun DayExamGridItem(daySchedule: DaySchedule) {
    Column {
        // Day Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Surface(
                color = Color(0xFFD32F2F), // Red for Exams
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.size(width = 4.dp, height = 24.dp)
            ) {}
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${daySchedule.day} ${daySchedule.date}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        }

        // Grid of Sessions (2x2)
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: S1 & S2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val s1 = daySchedule.sessions.find { it.creneau_id == 1 }
                val s2 = daySchedule.sessions.find { it.creneau_id == 2 }
                
                Box(modifier = Modifier.weight(1f)) {
                    ExamSessionCard(session = s1, label = "S1", time = "08:30 - 11:00")
                }
                Box(modifier = Modifier.weight(1f)) {
                    ExamSessionCard(session = s2, label = "S2", time = "11:00 - 13:30")
                }
            }

            // Row 2: S3 & S4
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val s3 = daySchedule.sessions.find { it.creneau_id == 3 }
                val s4 = daySchedule.sessions.find { it.creneau_id == 4 }
                
                Box(modifier = Modifier.weight(1f)) {
                    ExamSessionCard(session = s3, label = "S3", time = "13:30 - 16:00")
                }
                Box(modifier = Modifier.weight(1f)) {
                    ExamSessionCard(session = s4, label = "S4", time = "16:00 - 18:30")
                }
            }
        }
    }
}

@Composable
fun ExamSessionCard(session: Session?, label: String, time: String) {
    val isExam = session != null && session.module != null
    // Red accent for exams
    val containerColor = if (isExam) Color(0xFFFFEBEE) else Color(0xFFF3F4F6)
    val borderColor = if (isExam) Color(0xFFEF9A9A) else Color.Transparent
    val textColor = if (isExam) Color(0xFFB71C1C) else Color(0xFF111827)
    
    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isExam) 2.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header: Label + Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray
                )
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray,
                    fontSize = 10.sp
                )
            }

            if (isExam) {
                Column {
                    Surface(
                        color = Color(0xFFFFCDD2),
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                         Text(
                            text = "Examen",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFB71C1C),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    
                    Text(
                        text = session?.module ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color.White,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = session?.salle ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "-",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}
