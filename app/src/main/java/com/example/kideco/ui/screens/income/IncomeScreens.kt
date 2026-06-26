package com.example.kideco.ui.screens.income

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.domain.model.IncomeCategory
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.CategoryChip
import com.example.kideco.ui.components.ConfirmDeleteDialog
import com.example.kideco.ui.components.DatePickerButton
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.MoneyInputField
import com.example.kideco.ui.viewmodel.IncomeViewModel
import com.example.kideco.utils.DateUtils
import java.util.Locale

@Composable
fun IncomeListScreen(
    viewModel: IncomeViewModel,
    onAddIncome: () -> Unit,
    onEditIncome: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<IncomeEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Ingresos",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
            action = {
                IconButton(onClick = onAddIncome) { Icon(Icons.Default.Add, contentDescription = "Agregar ingreso") }
            }
        )
        if (incomes.isEmpty()) {
            EmptyState(
                "Tu primer ingreso te espera",
                "Registra una mesada, regalo o premio para comenzar.",
                Modifier.padding(16.dp),
                actionLabel = "Agregar ingreso",
                onAction = onAddIncome,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(incomes) { income ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(income.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(income.category, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(String.format(Locale.getDefault(), "%.0f", income.amount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(DateUtils.formatDate(income.date), style = MaterialTheme.typography.bodySmall)
                            income.note?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onEditIncome(income.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { deleteTarget = income }) {
                                    Icon(Icons.Default.Delete, contentDescription = null)
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    deleteTarget?.let { target ->
        ConfirmDeleteDialog(
            title = "Eliminar ingreso",
            message = "¿Quieres eliminar este ingreso?",
            onConfirm = {
                viewModel.delete(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun AddEditIncomeScreen(
    viewModel: IncomeViewModel,
    incomeId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val existingIncome by viewModel.incomeById(incomeId ?: -1).collectAsStateWithLifecycle(initialValue = null)
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(IncomeCategory.Allowance.label) }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(existingIncome) {
        existingIncome?.let {
            title = it.title
            amount = it.amount.toString()
            category = it.category
            note = it.note.orEmpty()
            date = it.date
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (incomeId == null) "Nuevo ingreso" else "Editar ingreso",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Título") }, modifier = Modifier.fillMaxWidth(), isError = showError && title.isBlank())
            MoneyInputField(value = amount, onValueChange = { amount = it }, label = "Monto", isError = showError && amount.toDoubleOrNull().let { it == null || it <= 0 })
            Text("Categoría", style = MaterialTheme.typography.labelLarge)
            @OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                IncomeCategory.entries.forEach { item ->
                    CategoryChip(label = item.label, selected = category == item.label, onClick = { category = item.label })
                }
            }
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota opcional") }, modifier = Modifier.fillMaxWidth())
            DatePickerButton(label = "Fecha", value = date, onValueChange = { selected -> selected?.let { date = it } })
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (title.isBlank() || amountValue == null || amountValue <= 0) {
                        showError = true
                    } else {
                        viewModel.save(
                            IncomeEntity(
                                id = existingIncome?.id ?: 0,
                                amount = amountValue,
                                title = title.trim(),
                                category = category,
                                date = date,
                                note = note.takeIf { it.isNotBlank() }
                            )
                        )
                        onSaved()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
            if (showError) {
                Text("Revisa título y monto.", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
