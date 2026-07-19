package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MedicineEntity
import com.example.ui.MedicineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BirthControlScreen(
    viewModel: MedicineViewModel,
    onNavigateToAddBirthControl: () -> Unit,
    onNavigateToEditMedicine: (Int) -> Unit
) {
    val medicines by viewModel.medicines.collectAsState()
    val birthControlMeds = medicines.filter { it.category == "Anticoncepcional" && it.birthControlMode != "NONE" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Favorite,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Meu Ciclo 💖",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = onNavigateToAddBirthControl,
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                modifier = Modifier
                    .padding(8.dp)
                    .testTag("add_birth_control_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Adicionar Anticoncepcional", modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Nova Cartela", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Info Banner
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                "Controle de Ciclo Exclusivo",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                "Cadastre suas cartelas de anticoncepcionais separadamente e acompanhe seu ciclo diário de pílulas sem misturar com outros medicamentos.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            if (birthControlMeds.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 80.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Outlined.FavoriteBorder,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Nenhum anticoncepcional cadastrado",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Comece a monitorar seu ciclo! Adicione sua primeira cartela tocando no botão abaixo.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = onNavigateToAddBirthControl,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("register_first_contraceptive_btn")
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Adicionar Cartela", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                items(birthControlMeds) { med ->
                    Column {
                        // Title of Cartela clickable to edit
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToEditMedicine(med.id) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = med.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Editar Cartela",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    softWrap = false
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Editar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        BirthControlCalendarCard(
                            medicine = med,
                            onUpdateDay = { newDay ->
                                viewModel.updateMedicine(med.copy(currentPackDay = newDay))
                            }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}

@Composable
fun BirthControlCalendarCard(
    medicine: MedicineEntity,
    onUpdateDay: (Int) -> Unit
) {
    var showDialog by remember { mutableStateOf<Int?>(null) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.25f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header with heart and medicine name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cartela: ${medicine.name}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                
                val modeLabel = when (medicine.birthControlMode) {
                    "CONTINUOUS" -> "Uso Contínuo"
                    "PACK_21_7" -> "21 + 7 Dias"
                    "PACK_24_4" -> "24 + 4 Dias"
                    "PACK_28" -> "28 Dias"
                    else -> "Personalizado"
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        text = modeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Description of how it works
            Text(
                text = "Cada vez que você confirma a dose diária no app, o dia da cartela avança. No calendário abaixo, veja as pílulas tomadas (✓), a de hoje (marcada) e as próximas. Toque em qualquer pílula para alterar o dia manualmente.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.8f),
                lineHeight = 16.sp
            )

            val totalPills = when (medicine.birthControlMode) {
                "PACK_21_7" -> 21
                "PACK_24_4" -> 24
                "PACK_28" -> 28
                "CONTINUOUS" -> 28 // Default to 28 days for continuous standard view
                else -> 21
            }

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val takenCount = (medicine.currentPackDay - 1).coerceAtLeast(0)
                val remainingCount = (totalPills - takenCount).coerceAtLeast(0)
                
                Text(
                    text = "Tomadas: $takenCount / $totalPills",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = "Restantes: $remainingCount pílulas",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            // The Visual Pill Grid! 7 columns represent days of a week row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Days header: D1, D2, D3, D4, D5, D6, D7
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    for (i in 1..7) {
                        Text(
                            text = "D$i",
                            modifier = Modifier.weight(1f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                // Grid rows
                val rowCount = (totalPills + 6) / 7
                for (rowIndex in 0 until rowCount) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (colIndex in 0 until 7) {
                            val pillNum = rowIndex * 7 + colIndex + 1
                            if (pillNum <= totalPills) {
                                val isTaken = pillNum < medicine.currentPackDay
                                val isToday = pillNum == medicine.currentPackDay
                                val isFuture = pillNum > medicine.currentPackDay

                                val pillColor = when {
                                    isToday -> MaterialTheme.colorScheme.tertiary
                                    isTaken -> MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
                                    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                                }

                                val contentColor = when {
                                    isToday -> MaterialTheme.colorScheme.onTertiary
                                    isTaken -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(pillColor)
                                        .border(
                                            width = if (isToday) 2.dp else 0.dp,
                                            color = if (isToday) MaterialTheme.colorScheme.onTertiaryContainer else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { showDialog = pillNum },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isTaken) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Tomada",
                                            tint = contentColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(
                                            text = "$pillNum",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = contentColor
                                        )
                                    }
                                }
                            } else {
                                // Empty placeholder matching grid shape to prevent misalignment/cutoff
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
            
            // Pauses info and guidelines
            if (medicine.birthControlMode == "PACK_21_7" || medicine.birthControlMode == "PACK_24_4") {
                val pauseDays = if (medicine.birthControlMode == "PACK_21_7") 7 else 4
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Próxima Pausa Programada 🗓️",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val remainingToPause = (totalPills - medicine.currentPackDay + 1).coerceAtLeast(0)
                        val pauseText = if (remainingToPause == 0) {
                            "Você está no último dia da cartela! Amanhã se inicia o período de pausa de $pauseDays dias."
                        } else {
                            "Faltam $remainingToPause dias de pílulas ativas. Depois, você fará uma pausa de $pauseDays dias sem tomar pílulas antes de iniciar a próxima cartela."
                        }
                        Text(
                            text = pauseText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    // Confirmation dialog to change currentPackDay manually
    if (showDialog != null) {
        val targetDay = showDialog!!
        AlertDialog(
            onDismissRequest = { showDialog = null },
            title = { Text("Alterar Dia da Cartela") },
            text = { Text("Deseja alterar o dia atual da cartela de ${medicine.name} para o Dia $targetDay? Isso atualizará o controle de pílulas tomadas.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDay(targetDay)
                        showDialog = null
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
