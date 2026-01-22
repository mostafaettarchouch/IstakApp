package com.ofppt.istak.ui.screens.formateur

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowLeft
import androidx.compose.material.icons.filled.ArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ofppt.istak.viewmodel.FormateurUiState
import com.ofppt.istak.viewmodel.FormateurViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun FormateurDashboardScreen(
    viewModel: FormateurViewModel = hiltViewModel(),
    onNavigateToAbsenceEntry: () -> Unit // Kept for compatibility but unused if logic is here
) {
    val uiState by viewModel.uiState.collectAsState()
    val groups by viewModel.groups.collectAsState()
    val seances by viewModel.seances.collectAsState()
    val students by viewModel.students.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val selectedWeekStart by viewModel.selectedWeekStart.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(16.dp)
    ) {
        // 1. Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Espace Formateur",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Gestion des Absences",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Surface(
                shape = CircleShape,
                color = Color(0xFF2563EB),
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    modifier = Modifier.padding(8.dp),
                    tint = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Week Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { viewModel.onWeekSelected(selectedWeekStart.minusWeeks(1)) }) {
                    Icon(Icons.Default.ArrowLeft, contentDescription = "Previous Week")
                }
                Text(
                    text = viewModel.getWeekLabel(selectedWeekStart),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
                IconButton(onClick = { viewModel.onWeekSelected(selectedWeekStart.plusWeeks(1)) }) {
                    Icon(Icons.Default.ArrowRight, contentDescription = "Next Week")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. Day Selector (Horizontal Scroll)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(6) { i -> // Mon-Sat
                val date = selectedWeekStart.plusDays(i.toLong())
                val isSelected = date == selectedDate
                val dayName = date.format(DateTimeFormatter.ofPattern("EEE", Locale.FRENCH)).replace(".", "")
                val dayNum = date.format(DateTimeFormatter.ofPattern("dd"))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFF2563EB) else Color.White
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .width(60.dp)
                        .clickable { viewModel.onDateSelected(date) }
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = dayName.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color.Gray
                        )
                        Text(
                            text = dayNum,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 4. Group Selector
        var expandedGroup by remember { mutableStateOf(false) }
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = viewModel.selectedGroup?.nom ?: "Sélectionner un groupe",
                onValueChange = {},
                label = { Text("Groupe") },
                readOnly = true,
                trailingIcon = { 
                    Icon(Icons.Default.ArrowDropDown, "Select", 
                        Modifier.clickable { expandedGroup = true }) 
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                )
            )
            DropdownMenu(
                expanded = expandedGroup, 
                onDismissRequest = { expandedGroup = false },
                modifier = Modifier.fillMaxWidth()
            ) {
                groups.forEach { group ->
                    DropdownMenuItem(
                        text = { Text(group.nom) },
                        onClick = {
                            viewModel.onGroupSelected(group)
                            expandedGroup = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 5. Seance/Class List
        if (viewModel.selectedGroup == null) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text("Veuillez sélectionner un groupe", color = Color.Gray)
            }
        } else if (seances.isEmpty()) {
             Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text("Aucune séance prévue ce jour", color = Color.Gray)
            }
        } else {
            // Seance Selector (if multiple seances in a day, maybe Tabs or List?)
            // For now, let's assume we select one seance to mark absences
            var expandedSeance by remember { mutableStateOf(false) }
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = viewModel.selectedSeance?.let { "${it.start_time} - ${it.end_time} (${it.module})" } ?: "Sélectionner une séance",
                    onValueChange = {},
                    label = { Text("Séance") },
                    readOnly = true,
                    trailingIcon = { 
                        Icon(Icons.Default.ArrowDropDown, "Select", 
                            Modifier.clickable { expandedSeance = true }) 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    )
                )
                DropdownMenu(expanded = expandedSeance, onDismissRequest = { expandedSeance = false }) {
                    seances.forEach { seance ->
                        DropdownMenuItem(
                            text = { Text("${seance.start_time} - ${seance.end_time} (${seance.module})") },
                            onClick = {
                                viewModel.onSeanceSelected(seance)
                                expandedSeance = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // Student List
            if (students.isNotEmpty() && viewModel.selectedSeance != null) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(students) { student ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    student.is_blocked -> Color(0xFFFFEBEE) // Light Red for Blocked
                                    student.isAbsent -> Color(0xFFFFEBEE) // Also Light Red if absent (or maybe darker?)
                                    else -> Color.White
                                }
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().clickable { viewModel.toggleStudentAbsence(student.cef) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = student.isAbsent,
                                    onCheckedChange = { viewModel.toggleStudentAbsence(student.cef) },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFFD32F2F))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "${student.nom} ${student.prenom}",
                                        fontWeight = FontWeight.Bold,
                                        color = if (student.is_blocked) Color(0xFFB71C1C) else Color.Black
                                    )
                                    Text(
                                        text = student.cef,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                    
                                    // Status Message (Sanction/Authorization)
                                    if (!student.status_message.isNullOrEmpty()) {
                                        val colorHex = student.status_color ?: "#000000"
                                        val color = try {
                                            Color(android.graphics.Color.parseColor(colorHex))
                                        } catch (e: Exception) {
                                            Color.Black
                                        }
                                        
                                        Text(
                                            text = student.status_message,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = color,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Button(
                    onClick = { viewModel.submitAbsences() },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = uiState !is FormateurUiState.Loading
                ) {
                    if (uiState is FormateurUiState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Valider les Absences", fontSize = 16.sp)
                    }
                }
            }
        }
    }

    // 6. Success/Error Handling
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(uiState) {
        when (uiState) {
            is FormateurUiState.Success -> {
                android.widget.Toast.makeText(context, (uiState as FormateurUiState.Success).message, android.widget.Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
            }
            is FormateurUiState.Error -> {
                android.widget.Toast.makeText(context, (uiState as FormateurUiState.Error).message, android.widget.Toast.LENGTH_LONG).show()
                viewModel.resetUiState()
            }
            else -> {}
        }
    }

    // Floating Action Button
    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomEnd) {
        FloatingActionButton(
            onClick = { /* TODO: Add extra feature */ },
            containerColor = Color(0xFF2563EB),
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }
}
