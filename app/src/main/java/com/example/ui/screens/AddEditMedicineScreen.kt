package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MedicineEntity
import com.example.ui.MedicineViewModel
import com.example.ui.theme.safeParseColor
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineScreen(
    viewModel: MedicineViewModel,
    medicineId: Int, // -1 means add new, otherwise edit
    isBirthControl: Boolean = false,
    onNavigateBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // State Variables
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var quantityPerDose by remember { mutableStateOf("1.0") }
    var category by remember { mutableStateOf("Medicamento") }
    var selectedColorHex by remember { mutableStateOf("0xFF3B82F6") }
    var notes by remember { mutableStateOf("") }
    
    var frequencyType by remember { mutableStateOf("QUICK") }
    var frequencyValue by remember { mutableStateOf("8") }
    
    var durationType by remember { mutableStateOf("CONTINUOUS") }
    var durationDays by remember { mutableStateOf("30") }
    
    // Anticoncepcional specifics
    var birthControlMode by remember { mutableStateOf("NONE") }
    
    // Stock Info
    var initialStock by remember { mutableStateOf("30.0") }
    var currentStock by remember { mutableStateOf("30.0") }
    var stockThreshold by remember { mutableStateOf("5.0") }
    
    // Prescription Expiry
    var hasPrescriptionExpiry by remember { mutableStateOf(false) }
    var prescriptionExpiryDays by remember { mutableStateOf("60") }
    
    // Food relation
    var foodRelation by remember { mutableStateOf("INDEPENDENT") }

    // Dropdown expanded states
    var categoryExpanded by remember { mutableStateOf(false) }
    var freqTypeExpanded by remember { mutableStateOf(false) }

    // Load data if editing
    LaunchedEffect(medicineId) {
        if (medicineId > 0) {
            val med = viewModel.medicines.value.find { it.id == medicineId }
            if (med != null) {
                name = med.name
                dosage = med.dosage
                quantityPerDose = med.quantityPerDose.toString()
                category = med.category
                selectedColorHex = med.colorHex
                notes = med.notes
                frequencyType = med.frequencyType
                frequencyValue = med.frequencyValue
                durationType = med.durationType
                durationDays = med.durationDays.toString()
                birthControlMode = med.birthControlMode
                initialStock = med.initialStock.toString()
                currentStock = med.currentStock.toString()
                stockThreshold = med.stockThreshold.toString()
                hasPrescriptionExpiry = med.prescriptionExpiryDate != null
                foodRelation = med.foodRelation
            }
        } else if (isBirthControl) {
            category = "Anticoncepcional"
            birthControlMode = "PACK_21_7"
            selectedColorHex = "0xFFEC4899"
            durationType = "CONTINUOUS"
            frequencyType = "QUICK"
            frequencyValue = "24"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val pageTitle = if (category == "Anticoncepcional") {
                        if (medicineId > 0) "Editar Cartela 💖" else "Nova Cartela 💖"
                    } else {
                        if (medicineId > 0) "Editar Medicamento 💊" else "Cadastrar Medicamento 💊"
                    }
                    Text(pageTitle)
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    if (medicineId > 0) {
                        IconButton(
                            onClick = {
                                val med = viewModel.medicines.value.find { it.id == medicineId }
                                if (med != null) {
                                    viewModel.deleteMedicine(med)
                                    onNavigateBack()
                                }
                            },
                            modifier = Modifier.testTag("delete_medicine_button")
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Excluir", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Info Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Informações Básicas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nome do Medicamento *") },
                            modifier = Modifier.fillMaxWidth().testTag("medicine_name_field"),
                            singleLine = true
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = dosage,
                                onValueChange = { dosage = it },
                                label = { Text("Dosagem (Ex: 500mg, 1 Comp)") },
                                modifier = Modifier.weight(1.5f).testTag("medicine_dosage_field"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = quantityPerDose,
                                onValueChange = { quantityPerDose = it },
                                label = { Text("Qtd por Dose") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("medicine_qty_field"),
                                singleLine = true
                            )
                        }

                        // Category Dropdown Selection
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = category,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Categoria") },
                                trailingIcon = {
                                    if (!isBirthControl) {
                                        IconButton(onClick = { categoryExpanded = true }) {
                                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Dropdown")
                                        }
                                    } else {
                                        Icon(
                                            Icons.Default.Favorite,
                                            contentDescription = "Protegido",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.padding(end = 12.dp)
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !isBirthControl) { categoryExpanded = true }
                                    .testTag("medicine_category_selector")
                            )

                            if (!isBirthControl) {
                                DropdownMenu(
                                    expanded = categoryExpanded,
                                    onDismissRequest = { categoryExpanded = false }
                                ) {
                                    listOf("Medicamento", "Antibiótico", "Anticoncepcional", "Vitamina", "Suplemento", "Outro").forEach { cat ->
                                        DropdownMenuItem(
                                            text = { Text(cat) },
                                            onClick = {
                                                category = cat
                                                categoryExpanded = false
                                                if (cat == "Anticoncepcional") {
                                                    birthControlMode = "PACK_21_7"
                                                    selectedColorHex = "0xFFEC4899" // pink automatically
                                                } else {
                                                    birthControlMode = "NONE"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Colors Picker
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Cor de Identificação", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("0xFFEF4444", "0xFFF97316", "0xFFF59E0B", "0xFF10B981", "0xFF3B82F6", "0xFF6366F1", "0xFF8B5CF6", "0xFFEC4899").forEach { hex ->
                                val colorObj = safeParseColor(hex)
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colorObj)
                                        .clickable { selectedColorHex = hex }
                                        .border(
                                            width = if (selectedColorHex == hex) 3.dp else 0.dp,
                                            color = if (selectedColorHex == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // Schedule & Frequency Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Frequência de Uso", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        // Quick Frequency Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("6" to "6/6h", "8" to "8/8h", "12" to "12/12h", "24" to "Diário").forEach { (valStr, label) ->
                                FilterChip(
                                    selected = frequencyType == "QUICK" && frequencyValue == valStr,
                                    onClick = {
                                        frequencyType = "QUICK"
                                        frequencyValue = valStr
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Specific custom hours option
                        OutlinedTextField(
                            value = frequencyValue,
                            onValueChange = { frequencyValue = it },
                            label = { Text("Valor Customizado (Horas ou Intervalo)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("medicine_custom_frequency_field")
                        )

                        // Food relationship buttons
                        Text("Relação com Refeições", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                "BEFORE_MEALS" to "Antes",
                                "DURING_MEALS" to "Durante",
                                "AFTER_MEALS" to "Depois",
                                "INDEPENDENT" to "Indiferente"
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = foodRelation == mode,
                                    onClick = { foodRelation = mode },
                                    label = { Text(label, fontSize = 12.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Anticoncepcionais Special Options (displays only if category is anticoncepcional)
            if (category == "Anticoncepcional") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Modo Especial Anticoncepcional 💖", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)

                            Column {
                                listOf(
                                    "CONTINUOUS" to "Uso Contínuo (Sem Pausas)",
                                    "PACK_21_7" to "Cartela 21+7 (21 Dias + 7 de Pausa)",
                                    "PACK_24_4" to "Cartela 24+4 (24 Dias + 4 de Pausa)",
                                    "PACK_28" to "Cartela 28 Dias"
                                ).forEach { (mode, label) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { birthControlMode = mode }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = birthControlMode == mode,
                                            onClick = { birthControlMode = mode }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(label, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Duration Details
            if (category != "Anticoncepcional") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Duração do Tratamento", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
    
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = durationType == "CONTINUOUS",
                                    onClick = { durationType = "CONTINUOUS" },
                                    label = { Text("Uso Contínuo") },
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = durationType == "DAYS",
                                    onClick = { durationType = "DAYS" },
                                    label = { Text("Durante X dias") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
    
                            if (durationType == "DAYS") {
                                OutlinedTextField(
                                    value = durationDays,
                                    onValueChange = { durationDays = it },
                                    label = { Text("Quantidade de Dias") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // Stock Control Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Controle de Estoque", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = currentStock,
                                onValueChange = { currentStock = it },
                                label = { Text("Estoque Atual") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("medicine_stock_current_field"),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = stockThreshold,
                                onValueChange = { stockThreshold = it },
                                label = { Text("Aviso de Limite Mínimo") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("medicine_stock_threshold_field"),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            // Prescription Expiry Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Vencimento de Receita", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                            Switch(
                                checked = hasPrescriptionExpiry,
                                onCheckedChange = { hasPrescriptionExpiry = it }
                            )
                        }

                        if (hasPrescriptionExpiry) {
                            OutlinedTextField(
                                value = prescriptionExpiryDays,
                                onValueChange = { prescriptionExpiryDays = it },
                                label = { Text("Dias até vencer a receita médica") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("medicine_recipe_expiry_field")
                            )
                        }
                    }
                }
            }

            // Observações Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Observações Extras", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Observação ou bula recomendada") },
                            modifier = Modifier.fillMaxWidth().height(100.dp).testTag("medicine_notes_field"),
                            maxLines = 4
                        )
                    }
                }
            }

            // Save Button
            item {
                Button(
                    onClick = {
                        if (name.isNotEmpty()) {
                            val now = System.currentTimeMillis()
                            val oneDay = 24 * 60 * 60 * 1000L
                            
                            val medicine = MedicineEntity(
                                id = if (medicineId > 0) medicineId else 0,
                                profileId = 1, // dynamically bound in VM
                                name = name,
                                dosage = dosage,
                                quantityPerDose = quantityPerDose.toFloatOrNull() ?: 1f,
                                category = category,
                                colorHex = selectedColorHex,
                                notes = notes,
                                frequencyType = frequencyType,
                                frequencyValue = frequencyValue,
                                durationType = durationType,
                                durationDays = durationDays.toIntOrNull() ?: 30,
                                startDate = now,
                                birthControlMode = birthControlMode,
                                initialStock = initialStock.toFloatOrNull() ?: 30f,
                                currentStock = currentStock.toFloatOrNull() ?: 30f,
                                stockThreshold = stockThreshold.toFloatOrNull() ?: 5f,
                                prescriptionExpiryDate = if (hasPrescriptionExpiry) now + ((prescriptionExpiryDays.toIntOrNull() ?: 60) * oneDay) else null,
                                foodRelation = foodRelation
                            )
                            viewModel.saveMedicine(medicine)
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("save_medicine_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (category == "Anticoncepcional") MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (category == "Anticoncepcional") "Salvar Cartela" else "Salvar Remédio",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}
