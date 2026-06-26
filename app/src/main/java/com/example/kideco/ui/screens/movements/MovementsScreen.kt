package com.example.kideco.ui.screens.movements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kideco.ui.components.ActionTile
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.SoftCard
import com.example.kideco.ui.theme.ExpenseCoral
import com.example.kideco.ui.theme.IncomeGreen
import com.example.kideco.ui.theme.PendingAmber

@Composable
fun MovementsScreen(
    onOpenIncomes: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenDebts: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Mi dinero")
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text("Todo en un solo lugar", style = MaterialTheme.typography.titleLarge)
                    Text("Registra, revisa y entiende qué está pasando con tu dinero.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionTile("Ingresos", "Lo que recibes", Icons.Default.ArrowDownward, IncomeGreen, onOpenIncomes, Modifier.weight(1f))
                    ActionTile("Gastos", "Lo que usas", Icons.Default.ArrowUpward, ExpenseCoral, onOpenExpenses, Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionTile("Por cobrar", "Lo que te deben", Icons.Default.Handshake, PendingAmber, onOpenDebts, Modifier.weight(1f))
                    ActionTile("Historial", "Todos tus registros", Icons.Default.History, MaterialTheme.colorScheme.primary, onOpenHistory, Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}
