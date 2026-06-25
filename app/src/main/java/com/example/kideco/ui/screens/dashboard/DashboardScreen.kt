package com.example.kideco.ui.screens.dashboard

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.MoneyCard
import com.example.kideco.ui.components.SummaryCard
import com.example.kideco.ui.viewmodel.DashboardViewModel
import com.example.kideco.utils.MoneyUtils

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddDebt: () -> Unit,
    onAddGoal: () -> Unit,
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val goals by viewModel.goalProgress.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {
        AppTopBar(
            title = if (settings.userName.isNotBlank()) "Hola, ${settings.userName}" else "Mi Mesada",
            action = {
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                }
            }
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                MoneyCard(
                    title = "Saldo disponible",
                    amount = summary.availableBalance,
                    currencyCode = settings.currencyCode,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(
                        title = "Ingresos del mes",
                        amount = MoneyUtils.format(summary.monthlyIncome, settings.currencyCode),
                        subtitle = "Lo que recibiste",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Gastos del mes",
                        amount = MoneyUtils.format(summary.monthlyExpense, settings.currencyCode),
                        subtitle = "Lo que gastaste",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(
                        title = "Por cobrar",
                        amount = MoneyUtils.format(summary.pendingDebt, settings.currencyCode),
                        subtitle = "Pendiente",
                        modifier = Modifier.weight(1f)
                    )
                    SummaryCard(
                        title = "Ahorrado",
                        amount = MoneyUtils.format(summary.totalSaved, settings.currencyCode),
                        subtitle = "Metas",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (settings.educationMode) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Consejo del día", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(6.dp))
                            Text(summary.quote, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Acciones rápidas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onAddIncome, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Agregar ingreso")
                        }
                        Button(onClick = onAddExpense, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Agregar gasto")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(onClick = onAddDebt, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Agregar deuda")
                        }
                        Button(onClick = onAddGoal, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Text("Crear meta")
                        }
                    }
                }
            }
            item {
                FilledTonalButton(onClick = onOpenHistory, modifier = Modifier.fillMaxWidth()) {
                    Text("Ver historial completo")
                }
            }
            if (goals.isNotEmpty()) {
                item {
                    Text("Metas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(goals) { goal ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(goal.goal.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(4.dp))
                            Text("${goal.progressPercent}% completado")
                            androidx.compose.material3.LinearProgressIndicator(progress = { goal.progressPercent / 100f }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            if (summary.achievements.isNotEmpty()) {
                item {
                    Text("Logros", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(summary.achievements) { achievement ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(achievement.title, fontWeight = FontWeight.SemiBold)
                            Text(achievement.description, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
