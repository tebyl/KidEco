package com.example.kideco.ui.preview

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kideco.ui.components.MoneyCard
import com.example.kideco.ui.components.EmptyState
import com.example.kideco.ui.components.ProgressGoalCard
import com.example.kideco.ui.theme.KidEcoTheme

@Preview(showBackground = true)
@Composable
fun MoneyCardPreview() {
    KidEcoTheme {
        MoneyCard(title = "Saldo disponible", amount = 18450.0, currencyCode = "CLP", modifier = Modifier.fillMaxWidth().padding(16.dp))
    }
}

@Preview(showBackground = true)
@Composable
fun GoalCardPreview() {
    KidEcoTheme {
        Column {
            ProgressGoalCard(
                title = "Bicicleta",
                progress = 42,
                current = "4200",
                target = "10000",
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
            Text("Ejemplo de preview", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EmptyStatePreview() {
    KidEcoTheme {
        EmptyState(
            title = "Tu primera meta te espera",
            message = "Elige algo que te motive y avanza poco a poco.",
            actionLabel = "Crear meta",
            onAction = {},
            modifier = Modifier.padding(16.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CompletedGoalPreview() {
    KidEcoTheme {
        ProgressGoalCard(
            title = "Audífonos",
            progress = 100,
            current = "\$35.000",
            target = "\$35.000",
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
    }
}
