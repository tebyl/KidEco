package com.example.kideco.ui.screens.tips

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.SectionTitle
import com.example.kideco.ui.components.SoftCard
import com.example.kideco.ui.theme.GoalsBlue
import com.example.kideco.ui.theme.IncomeGreen
import com.example.kideco.ui.theme.PendingAmber
import com.example.kideco.ui.viewmodel.TipsViewModel

@Composable
fun TipsScreen(viewModel: TipsViewModel) {
    var answer by remember { mutableStateOf<Boolean?>(null) }
    Column(Modifier.fillMaxSize()) {
        AppTopBar("Aprende")
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SoftCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text("Consejo del día", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Dale un trabajo a cada parte de tu dinero: gastar, ahorrar o compartir.", style = MaterialTheme.typography.titleMedium)
                }
            }
            item {
                SectionTitle("Una historia corta")
                SoftCard {
                    Text("🎧 El concierto de Nico", style = MaterialTheme.typography.titleMedium)
                    Text("Nico guardó una parte de cuatro mesadas. Cuando anunciaron entradas, no tuvo que pedir todo el dinero: ya había avanzado hacia su meta.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Text("Idea clave: empezar pequeño también cuenta.", color = GoalsBlue, fontWeight = FontWeight.SemiBold)
                }
            }
            item {
                SectionTitle("Pregunta rápida")
                SoftCard {
                    Text("Si algo está en oferta, ¿siempre conviene comprarlo?", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { answer = false }, modifier = Modifier.weight(1f)) { Text("Sí") }
                        Button(onClick = { answer = true }, modifier = Modifier.weight(1f)) { Text("No") }
                    }
                    AnimatedVisibility(answer != null) {
                        Text(
                            if (answer == true) "¡Exacto! Solo ahorras si ya lo necesitabas." else "Casi. Una oferta no ayuda si compras algo que no necesitabas.",
                            modifier = Modifier.padding(top = 12.dp),
                            color = if (answer == true) IncomeGreen else PendingAmber,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            item {
                SectionTitle("Desafío")
                SoftCard {
                    Text("🔎 Detective de gastos", style = MaterialTheme.typography.titleMedium)
                    Text("Anota todos tus gastos durante tres días. Al final, encuentra uno que podrías cambiar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                SectionTitle("Logros y medallas")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Medal("🌱", "Primer registro", Modifier.weight(1f))
                    Medal("🎯", "Primera meta", Modifier.weight(1f))
                    Medal("🔥", "3 días seguidos", Modifier.weight(1f))
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun Medal(icon: String, title: String, modifier: Modifier) {
    SoftCard(modifier) {
        Text(icon, style = MaterialTheme.typography.headlineMedium)
        Text(title, style = MaterialTheme.typography.labelLarge)
    }
}
