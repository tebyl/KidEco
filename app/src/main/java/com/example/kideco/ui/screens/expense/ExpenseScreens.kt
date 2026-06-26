package com.example.kideco.ui.screens.expense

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.domain.model.ExpenseCategory
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.CategoryChip
import com.example.kideco.ui.components.ConfirmDeleteDialog
import com.example.kideco.ui.components.DatePickerButton
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.MoneyInputField
import com.example.kideco.ui.viewmodel.ExpenseViewModel
import com.example.kideco.utils.DateUtils
import java.util.Locale

@Composable
fun ExpenseListScreen(
    viewModel: ExpenseViewModel,
    onAddExpense: () -> Unit,
    onEditExpense: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    var deleteTarget by remember { mutableStateOf<ExpenseEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Gastos",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
            action = {
                IconButton(onClick = onAddExpense) { Icon(Icons.Default.Add, contentDescription = "Agregar gasto") }
            }
        )
        if (expenses.isEmpty()) {
            EmptyState(
                "Todavía no hay gastos",
                "Cuando compres algo, anótalo aquí y mantén tu saldo al día.",
                Modifier.padding(16.dp),
                actionLabel = "Agregar gasto",
                onAction = onAddExpense,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(expenses) { expense ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(expense.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                    Text(expense.category, style = MaterialTheme.typography.bodySmall)
                                }
                                Text(String.format(Locale.getDefault(), "%.0f", expense.amount), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(DateUtils.formatDate(expense.date), style = MaterialTheme.typography.bodySmall)
                            expense.note?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onEditExpense(expense.id) }) {
                                    Icon(Icons.Default.Edit, contentDescription = null)
                                    Text("Editar")
                                }
                                OutlinedButton(onClick = { deleteTarget = expense }) {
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
            title = "Eliminar gasto",
            message = "¿Quieres eliminar este gasto?",
            onConfirm = {
                viewModel.delete(target)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun AddEditExpenseScreen(
    viewModel: ExpenseViewModel,
    expenseId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
) {
    val existingExpense by viewModel.expenseById(expenseId ?: -1).collectAsStateWithLifecycle(initialValue = null)
    var title by rememberSaveable { mutableStateOf("") }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(ExpenseCategory.Food.label) }
    var note by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var showError by remember { mutableStateOf(false) }

    LaunchedEffect(existingExpense) {
        existingExpense?.let {
            title = it.title
            amount = it.amount.toString()
            category = it.category
            note = it.note.orEmpty()
            date = it.date
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (expenseId == null) "Nuevo gasto" else "Editar gasto",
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
                ExpenseCategory.entries.forEach { item ->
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
                            ExpenseEntity(
                                id = existingExpense?.id ?: 0,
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
