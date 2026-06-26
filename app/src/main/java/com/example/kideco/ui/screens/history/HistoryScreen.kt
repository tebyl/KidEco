package com.example.kideco.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.domain.model.HistoryFilter
import com.example.kideco.domain.model.HistoryType
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.viewmodel.HistoryViewModel
import com.example.kideco.utils.DateUtils
import java.util.Locale

@Composable
fun HistoryScreen(viewModel: HistoryViewModel, onBack: () -> Unit) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(HistoryFilter.All) }

    val filtered = when (filter) {
        HistoryFilter.All -> entries
        HistoryFilter.Incomes -> entries.filter { it.type == HistoryType.Income }
        HistoryFilter.Expenses -> entries.filter { it.type == HistoryType.Expense }
        HistoryFilter.Debts -> entries.filter { it.type == HistoryType.DebtPaid }
        HistoryFilter.Goals -> entries.filter { it.type == HistoryType.GoalContribution }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = "Historial",
            navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
            onNavigateBack = onBack,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(HistoryFilter.entries) { item ->
                FilterChip(selected = filter == item, onClick = { filter = item }, label = { Text(item.label, maxLines = 1) })
            }
        }
        if (filtered.isEmpty()) {
            EmptyState("Sin movimientos", "Cuando registres ingresos, gastos o metas, aparecerán aquí.")
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filtered) { entry ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text(entry.type.label, style = MaterialTheme.typography.bodySmall)
                            Text(String.format(Locale.getDefault(), "%.0f", entry.amount), style = MaterialTheme.typography.titleLarge)
                            Text(DateUtils.formatDate(entry.date), style = MaterialTheme.typography.bodySmall)
                            entry.note?.takeIf { it.isNotBlank() }?.let {
                                Spacer(Modifier.height(4.dp))
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
