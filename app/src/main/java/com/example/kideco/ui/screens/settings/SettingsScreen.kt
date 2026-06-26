package com.example.kideco.ui.screens.settings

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kideco.ui.components.AppTopBar
import com.example.kideco.ui.components.SoftCard
import com.example.kideco.ui.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var name by rememberSaveable(settings.userName) { mutableStateOf(settings.userName) }
    var expanded by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AppTopBar("Configuración", Icons.AutoMirrored.Filled.ArrowBack, onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SoftCard {
                    Text("${settings.avatar} Tu perfil", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = { if (name.isNotBlank()) viewModel.updateUserName(name) }) { Text("Guardar nombre") }
                    if (settings.ageRange.isNotBlank()) Text("Edad: ${settings.ageRange}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                SoftCard {
                    Text("Preferencias", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(12.dp))
                    ExposedDropdownMenuBox(expanded, { expanded = !expanded }) {
                        OutlinedTextField(
                            settings.currencyCode, {}, readOnly = true,
                            label = { Text("Moneda principal") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                        )
                        ExposedDropdownMenu(expanded, { expanded = false }) {
                            listOf("CLP", "USD", "EUR").forEach {
                                DropdownMenuItem({ Text(it) }, { viewModel.updateCurrencyCode(it); expanded = false })
                            }
                        }
                    }
                    SettingSwitch("Modo educativo", "Muestra consejos y desafíos", settings.educationMode, viewModel::updateEducationMode)
                    SettingSwitch("Modo oscuro", "Úsalo cuando prefieras menos brillo", settings.darkMode, viewModel::updateDarkMode)
                }
            }
            item {
                SoftCard {
                    Text("Volver a empezar", style = MaterialTheme.typography.titleLarge)
                    Text("Puedes repetir la bienvenida sin borrar tus movimientos.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = viewModel::repeatOnboarding, modifier = Modifier.fillMaxWidth()) { Text("Repetir onboarding") }
                }
            }
            item {
                OutlinedButton(onClick = { showClear = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Borrar todos los datos", color = MaterialTheme.colorScheme.error)
                }
            }
            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    if (showClear) {
        AlertDialog(
            onDismissRequest = { showClear = false },
            title = { Text("Borrar todos los datos") },
            text = { Text("Se eliminarán ingresos, gastos, pendientes y metas. Esta acción no se puede deshacer.") },
            confirmButton = { TextButton(onClick = { viewModel.clearAllData(); showClear = false }) { Text("Borrar", color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { showClear = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onChecked)
    }
}
