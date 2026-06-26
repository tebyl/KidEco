package com.example.kideco.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.domain.model.DashboardSummary
import com.example.kideco.domain.model.GoalWithProgress
import com.example.kideco.domain.model.HistoryEntry
import com.example.kideco.domain.model.HistoryType
import com.example.kideco.ui.components.ActionTile
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.MoneyCard
import com.example.kideco.ui.components.ProgressGoalCard
import com.example.kideco.ui.components.SectionTitle
import com.example.kideco.ui.components.SoftCard
import com.example.kideco.ui.theme.ExpenseCoral
import com.example.kideco.ui.theme.GoalsBlue
import com.example.kideco.ui.theme.IncomeGreen
import com.example.kideco.ui.theme.KidEcoTheme
import com.example.kideco.ui.theme.PendingAmber
import com.example.kideco.ui.viewmodel.DashboardViewModel
import com.example.kideco.utils.DateUtils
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
    val recent by viewModel.recentEntries.collectAsStateWithLifecycle()

    DashboardContent(
        userName = settings.userName,
        avatar = settings.avatar,
        currencyCode = settings.currencyCode,
        educationMode = settings.educationMode,
        summary = summary,
        activeGoal = goals.firstOrNull { it.progressPercent < 100 } ?: goals.firstOrNull(),
        recentEntries = recent,
        onOpenHistory = onOpenHistory,
        onOpenSettings = onOpenSettings,
        onAddIncome = onAddIncome,
        onAddExpense = onAddExpense,
        onAddDebt = onAddDebt,
        onAddGoal = onAddGoal,
    )
}

@Composable
private fun DashboardContent(
    userName: String,
    avatar: String,
    currencyCode: String,
    educationMode: Boolean,
    summary: DashboardSummary,
    activeGoal: GoalWithProgress?,
    recentEntries: List<HistoryEntry>,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onAddDebt: () -> Unit,
    onAddGoal: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar(
            title = "$avatar Hola, ${userName.ifBlank { "Explorador" }}",
            action = { IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, "Configuración") } },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { MoneyCard("Saldo disponible", summary.availableBalance, currencyCode, Modifier.fillMaxWidth()) }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile("Recibí dinero", "Suma un ingreso", Icons.Default.ArrowDownward, IncomeGreen, onAddIncome, Modifier.weight(1f))
                        ActionTile("Gasté dinero", "Anota una compra", Icons.Default.ArrowUpward, ExpenseCoral, onAddExpense, Modifier.weight(1f))
                    }
                    ActionTile("Me deben", "Guarda una promesa de pago o préstamo pendiente", Icons.Default.Handshake, PendingAmber, onAddDebt, Modifier.fillMaxWidth())
                }
            }
            if (activeGoal != null) {
                item {
                    SectionTitle("Tu meta activa")
                    ProgressGoalCard(
                        title = activeGoal.goal.name,
                        progress = activeGoal.progressPercent,
                        current = MoneyUtils.format(activeGoal.goal.currentAmount, currencyCode),
                        target = MoneyUtils.format(activeGoal.goal.targetAmount, currencyCode),
                    )
                }
            } else {
                item {
                    EmptyState(
                        title = "Elige algo que te motive",
                        message = "Una meta pequeña hace que ahorrar sea mucho más fácil.",
                        icon = Icons.Default.Savings,
                        actionLabel = "Crear mi primera meta",
                        onAction = onAddGoal,
                    )
                }
            }
            if (recentEntries.isNotEmpty()) {
                item { SectionTitle("Últimos movimientos", "Ver todos", onOpenHistory) }
                items(recentEntries, key = { "${it.type}-${it.id}" }) { entry -> RecentMovement(entry, currencyCode) }
            } else {
                item {
                    EmptyState(
                        title = "Tu historia empieza aquí",
                        message = "Registra lo que recibes o gastas y verás tus movimientos en este espacio.",
                        icon = Icons.Default.History,
                        actionLabel = "Registrar un ingreso",
                        onAction = onAddIncome,
                    )
                }
            }
            if (educationMode) {
                item {
                    SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text("Desafío de la semana", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(6.dp))
                        Text("Espera 24 horas antes de comprar algo que no planeabas.", style = MaterialTheme.typography.titleMedium)
                        Text("Si mañana todavía lo quieres, decide con calma.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun RecentMovement(entry: HistoryEntry, currencyCode: String) {
    val (color, icon) = when (entry.type) {
        HistoryType.Income -> IncomeGreen to Icons.Default.ArrowDownward
        HistoryType.Expense -> ExpenseCoral to Icons.Default.ArrowUpward
        HistoryType.DebtPaid -> PendingAmber to Icons.Default.Handshake
        HistoryType.GoalContribution -> GoalsBlue to Icons.Default.Savings
    }
    SoftCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(color.copy(alpha = .14f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = color)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(entry.title, fontWeight = FontWeight.SemiBold)
                Text(DateUtils.formatDate(entry.date), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(MoneyUtils.format(entry.amount, currencyCode), fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardEmptyPreview() {
    KidEcoTheme {
        DashboardContent("Sofi", "🚀", "CLP", true, DashboardSummary(), null, emptyList(), {}, {}, {}, {}, {}, {})
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardWithDataPreview() {
    KidEcoTheme {
        DashboardContent(
            "Sofi", "🚀", "CLP", true,
            DashboardSummary(availableBalance = 18_500.0),
            null,
            listOf(HistoryEntry(1, HistoryType.Income, "Mesada", 10_000.0, System.currentTimeMillis())),
            {}, {}, {}, {}, {}, {},
        )
    }
}
