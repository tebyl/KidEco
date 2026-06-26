package com.example.kideco.ui.screens.debt

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.ConfirmDeleteDialog
import com.example.kideco.ui.components.DatePickerButton
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.MoneyInputField
import com.example.kideco.ui.viewmodel.DebtViewModel
import com.example.kideco.utils.DateUtils
import java.util.Locale

@Composable
fun DebtListScreen(
    viewModel: DebtViewModel,
    onAddDebt: () -> Unit,
    onEditDebt: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showPaid by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<DebtEntity?>(null) }

    val filtered = if (showPaid) uiState.paid else uiState.pending

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Por cobrar",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
            action = {
                IconButton(onClick = onAddDebt) { Icon(Icons.Default.Add, contentDescription = null) }
            }
        )
        Row(modifier = Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !showPaid, onClick = { showPaid = false }, label = { Text("Pendientes") })
            FilterChip(selected = showPaid, onClick = { showPaid = true }, label = { Text("Pagadas") })
        }
        if (filtered.isEmpty()) {
            EmptyState(
                title = if (showPaid) "Aún no hay pagos recibidos" else "No tienes nada por cobrar",
                message = if (showPaid) "Cuando recibas un pago, aparecerá aquí." else "Anota una promesa de pago o un préstamo pendiente.",
                modifier = Modifier.padding(16.dp),
                actionLabel = if (showPaid) null else "Agregar pendiente",
                onAction = if (showPaid) null else onAddDebt,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filtered, key = { debt -> debt.id }) { debt ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(debt.personName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(debt.reason, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(String.format(Locale.getDefault(), "%.0f", debt.amount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Prometida: ${DateUtils.formatDate(debt.promisedDate)}", style = MaterialTheme.typography.bodySmall)
                            Text(if (debt.isPaid) "Estado: pagada" else "Estado: pendiente", style = MaterialTheme.typography.bodySmall)
                            debt.note?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!debt.isPaid) {
                                    OutlinedButton(
                                        onClick = { viewModel.markPaid(debt) },
                                        enabled = !uiState.isSaving,
                                    ) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                                        Text("Marcar pagada")
                                    }
                                }
                                OutlinedButton(onClick = { onEditDebt(debt.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { deleteTarget = debt }) {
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
            title = "Eliminar pendiente",
            message = "¿Quieres eliminar este registro?",
            onConfirm = {
                viewModel.delete(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun AddEditDebtScreen(
    viewModel: DebtViewModel,
    debtId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val existingDebt by viewModel.debtById(debtId ?: -1).collectAsStateWithLifecycle(initialValue = null)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var personName by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var reason by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var showError by remember { mutableStateOf(false) }
    val isExistingDebtReady = debtId == null || existingDebt != null

    LaunchedEffect(existingDebt) {
        existingDebt?.let {
            personName = it.personName
            amount = it.amount.toString()
            reason = it.reason
            note = it.note.orEmpty()
            date = it.promisedDate
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (debtId == null) "Nuevo pendiente" else "Editar pendiente",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
        )
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = personName, onValueChange = { personName = it }, label = { Text("Persona") }, modifier = Modifier.fillMaxWidth(), isError = showError && personName.isBlank())
            OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Motivo") }, modifier = Modifier.fillMaxWidth(), isError = showError && reason.isBlank())
            MoneyInputField(value = amount, onValueChange = { amount = it }, label = "Monto", isError = showError && amount.toDoubleOrNull().let { it == null || it <= 0 })
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota opcional") }, modifier = Modifier.fillMaxWidth())
            DatePickerButton(label = "Fecha prometida", value = date, onValueChange = { selected -> selected?.let { date = it } })
            Button(
                onClick = {
                    val amountValue = amount.toDoubleOrNull()
                    if (personName.isBlank() || reason.isBlank() || amountValue == null || amountValue <= 0) {
                        showError = true
                    } else {
                        viewModel.save(
                            DebtEntity(
                                id = existingDebt?.id ?: 0,
                                personName = personName.trim(),
                                amount = amountValue,
                                reason = reason.trim(),
                                promisedDate = date,
                                isPaid = existingDebt?.isPaid ?: false,
                                paidAt = existingDebt?.paidAt,
                                note = note.takeIf { it.isNotBlank() }
                            ),
                            onSaved = onSaved,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !uiState.isSaving && isExistingDebtReady,
            ) {
                Text(
                    when {
                        uiState.isSaving -> "Guardando…"
                        !isExistingDebtReady -> "Cargando…"
                        else -> "Guardar"
                    }
                )
            }
            if (showError) Text("Revisa los campos requeridos.", color = MaterialTheme.colorScheme.error)
        }
    }
}
