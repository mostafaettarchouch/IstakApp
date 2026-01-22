package com.ofppt.istak.ui.screens.stagiaire

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.ofppt.istak.viewmodel.StagiaireUiState
import com.ofppt.istak.viewmodel.StagiaireViewModel

@Composable
fun StagiaireDashboardScreen(
    viewModel: StagiaireViewModel = hiltViewModel(),
    onNavigateToSchedule: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA)) // Light gray background
            .padding(16.dp)
    ) {
        when (uiState) {
            is StagiaireUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is StagiaireUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = (uiState as StagiaireUiState.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            is StagiaireUiState.Success -> {
                val data = (uiState as StagiaireUiState.Success).data

                // 1. Header (Bonjour, Name + Profile)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Bonjour, ${data.student.prenom}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        
                        // Group Switcher
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable(enabled = data.groups.size > 1) { expanded = true }
                            ) {
                                Text(
                                    text = "Groupe: ${data.student.groupe_nom}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.Gray
                                )
                                if (data.groups.size > 1) {
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = "Switch Group",
                                        tint = Color.Gray
                                    )
                                }
                            }
                            
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                data.groups.forEach { group ->
                                    DropdownMenuItem(
                                        text = { Text(group.nom) },
                                        onClick = {
                                            viewModel.switchGroup(group.id)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.LightGray,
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

                // 2. Total Absence Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF2563EB)) // Blue color
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Total d'absence:",
                            color = Color.White.copy(alpha = 0.8f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${data.stats.total_hours} H",
                            color = Color.White,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Progress Bar
                        LinearProgressIndicator(
                            progress = (data.stats.total_hours / 40.0).toFloat().coerceIn(0f, 1f), // Assuming 40h limit
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = Color.White,
                            trackColor = Color.White.copy(alpha = 0.3f)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Avertissement: Limite 40H", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
                            // Icon(Icons.Default.Info, contentDescription = null, tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                
                // 3. Access Status Card
                val isAuthorized = data.student.is_authorized_to_enter
                val statusColor = if (isAuthorized) Color(0xFF4CAF50) else Color(0xFFF44336)
                val statusText = if (isAuthorized) "Accès Autorisé" else "Accès Interdit"
                val statusDesc = if (isAuthorized) "Vous pouvez entrer en classe." else "Veuillez contacter l'administration."
                val statusIcon = if (isAuthorized) Icons.Default.CheckCircle else Icons.Default.Warning

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.1f))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusColor
                        )
                        Text(
                            text = statusDesc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = statusColor.copy(alpha = 0.8f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 4. Sanctions
                if (data.sanctions.isNotEmpty()) {
                    Text(
                        text = "Sanctions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF44336)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    data.sanctions.forEach { sanction ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFEBEE))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Sanction", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                                    Text("${sanction.start_date} -> ${sanction.end_date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                if (sanction.motif != null) {
                                    Text(sanction.motif, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // 5. Authorizations
                if (data.authorizations.isNotEmpty()) {
                    Text(
                        text = "Autorisations",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    data.authorizations.forEach { auth ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8F5E9))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Autorisation", fontWeight = FontWeight.Bold, color = Color(0xFF388E3C))
                                    Text("${auth.start_date} -> ${auth.end_date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                }
                                Text(auth.motif, style = MaterialTheme.typography.bodyMedium, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Activité Récente Title
                Text(
                    text = "Activité récente",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                // 4. Activity List
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(data.absences.take(5)) { absence -> // Show only last 5
                        ActivityItem(absence)
                    }
                }
            }
        }
    }
    
    // Floating Action Button (Optional, as in design)
    Box(modifier = Modifier.fillMaxSize()) {
        FloatingActionButton(
            onClick = { /* TODO: Add Justification */ },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = Color(0xFF2563EB),
            contentColor = Color.White
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add")
        }
    }
}

@Composable
fun ActivityItem(absence: com.ofppt.istak.data.model.Absence) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = absence.date_absence,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Absence", // Could be Subject name if available
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            
            // Calculate hours (each seance is 2.5h usually, but let's assume 2h for simplicity or count seances)
            val hours = listOf(absence.seance_1, absence.seance_2, absence.seance_3, absence.seance_4).count { it } * 2.5
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${hours}h",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (absence.motif != null) {
                    Text("(Justifié)", color = Color(0xFF4CAF50), style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("(Non justifié)", color = Color(0xFFF44336), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
