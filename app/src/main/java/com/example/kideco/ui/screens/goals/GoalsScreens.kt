package com.example.kideco.ui.screens.goals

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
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
import com.example.kideco.data.local.entity.SavingGoalEntity
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.ConfirmDeleteDialog
import com.example.kideco.ui.components.DatePickerButton
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.MoneyInputField
import com.example.kideco.ui.components.ProgressGoalCard
import com.example.kideco.ui.viewmodel.GoalsViewModel
import com.example.kideco.utils.DateUtils
import java.util.Locale

@Composable
fun SavingGoalsScreen(
    viewModel: GoalsViewModel,
    onAddGoal: () -> Unit,
    onEditGoal: (Long) -> Unit,
) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<SavingGoalEntity?>(null) }
    var contributionTarget by remember { mutableStateOf<SavingGoalEntity?>(null) }
    var contributionAmount by rememberSaveable { mutableStateOf("") }
    var contributionNote by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Metas",
            action = {
                OutlinedButton(onClick = onAddGoal) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("Crear")
                }
            }
        )
        if (goals.isEmpty()) {
            EmptyState(
                "¿Qué te gustaría conseguir?",
                "Crea una meta y avanza poco a poco, sin presión.",
                Modifier.padding(16.dp),
                actionLabel = "Crear primera meta",
                onAction = onAddGoal,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(goals) { goal ->
                    val progress = if (goal.targetAmount <= 0) 0 else ((goal.currentAmount / goal.targetAmount) * 100).toInt().coerceIn(0, 100)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            ProgressGoalCard(
                                title = goal.name,
                                progress = progress,
                                current = String.format(Locale.getDefault(), "%.0f", goal.currentAmount),
                                target = String.format(Locale.getDefault(), "%.0f", goal.targetAmount),
                                onAddMoney = { contributionTarget = goal }
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Objetivo: ${String.format(Locale.getDefault(), "%.0f", goal.targetAmount)}", style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                            goal.note?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onEditGoal(goal.id) }) {
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { deleteTarget = goal }) {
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
            title = "Eliminar meta",
            message = "¿Quieres eliminar esta meta?",
            onConfirm = {
                viewModel.delete(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }

    contributionTarget?.let { goal ->
        AlertDialog(
            onDismissRequest = { contributionTarget = null },
            title = { Text("Aportar a meta") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(goal.name)
                    MoneyInputField(value = contributionAmount, onValueChange = { contributionAmount = it }, label = "Monto")
                    OutlinedTextField(value = contributionNote, onValueChange = { contributionNote = it }, label = { Text("Nota opcional") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amountValue = contributionAmount.toDoubleOrNull()
                    if (amountValue != null && amountValue > 0) {
                        viewModel.addContribution(goal.id, amountValue, contributionNote.takeIf { it.isNotBlank() })
                        contributionTarget = null
                        contributionAmount = ""
                        contributionNote = ""
                    }
                }) { Text("Guardar") }
            },
            dismissButton = {
                TextButton(onClick = { contributionTarget = null }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
fun AddEditSavingGoalScreen(
    viewModel: GoalsViewModel,
    goalId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val existingGoal by viewModel.goalById(goalId ?: -1).collectAsStateWithLifecycle(initialValue = null)
    var name by rememberSaveable { mutableStateOf("") }
    var targetAmount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf<Long?>(null) }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(existingGoal) {
        existingGoal?.let {
            name = it.name
            targetAmount = it.targetAmount.toString()
            note = it.note.orEmpty()
            date = it.targetDate
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (goalId == null) "Nueva meta" else "Editar meta",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
        )
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), isError = showError && name.isBlank())
            MoneyInputField(value = targetAmount, onValueChange = { targetAmount = it }, label = "Monto objetivo", isError = showError && targetAmount.toDoubleOrNull().let { it == null || it <= 0 })
            OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Nota opcional") }, modifier = Modifier.fillMaxWidth())
            DatePickerButton(label = "Fecha objetivo", value = date, onValueChange = { date = it }, optional = true)
            Button(
                onClick = {
                    val amountValue = targetAmount.toDoubleOrNull()
                    if (name.isBlank() || amountValue == null || amountValue <= 0) {
                        showError = true
                    } else {
                        viewModel.save(
                            SavingGoalEntity(
                                id = existingGoal?.id ?: 0,
                                name = name.trim(),
                                targetAmount = amountValue,
                                currentAmount = existingGoal?.currentAmount ?: 0.0,
                                targetDate = date,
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
            if (showError) Text("Revisa los campos requeridos.", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
        }
    }
}
