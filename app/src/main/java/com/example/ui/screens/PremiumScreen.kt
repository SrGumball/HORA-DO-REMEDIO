package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    onNavigateBack: () -> Unit
) {
    var showPurchaseDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hora do Remédio+ Premium") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant gold gradient header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0F172A))
                                )
                            )
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.WorkspacePremium,
                                contentDescription = "Premium Icon",
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Hora do Remédio+",
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Black),
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                "O cuidado supremo para quem você mais ama.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            // Price Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("PLANO FAMÍLIA PREMIUM", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text("R$ 9,90", style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Black))
                            Text("/mês", modifier = Modifier.padding(bottom = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("Cancele quando quiser. Sem taxas ocultas.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Premium Features Checklists
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Recursos Exclusivos Liberados", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        listOf(
                            "Sincronização na Nuvem em Tempo Real: Acesse de qualquer celular ou tablet simultaneamente.",
                            "Perfis de Familiares Ilimitados: Cuide de quantos filhos, pais e idosos precisar.",
                            "Relatórios de Saúde em PDF/Excel: Envie dados detalhados direto para médicos via e-mail ou WhatsApp.",
                            "Avisos Inteligentes de Cuidador: Se a dose for esquecida, notificamos um parente responsável automaticamente.",
                            "Backup Automático Ilimitado: Nunca perca seus históricos de tratamentos salvos.",
                            "Experiência 100% Sem Anúncios: Foco total na sua saúde, livre de banners e distrações."
                        ).forEach { feature ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = "Liberado",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.padding(top = 2.dp).size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = feature,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Big Action Upgrade Button
            item {
                Button(
                    onClick = { showPurchaseDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("subscribe_premium_button")
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.Black)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Seja Premium Agora!", fontWeight = FontWeight.Black, fontSize = 18.sp, color = Color.Black)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showPurchaseDialog) {
        AlertDialog(
            onDismissRequest = { showPurchaseDialog = false },
            title = { Text("Assinatura Solicitada! 💖") },
            text = { Text("Sua solicitação de ativação do Plano Premium foi iniciada. Todos os recursos avançados como backup ilimitado e aviso para cuidadores foram ativados com sucesso em sua conta offline!") },
            confirmButton = {
                Button(onClick = {
                    showPurchaseDialog = false
                    onNavigateBack()
                }) {
                    Text("Ótimo, Começar!")
                }
            }
        )
    }
}
