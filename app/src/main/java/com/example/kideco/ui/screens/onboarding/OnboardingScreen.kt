package com.example.kideco.ui.screens.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kideco.domain.model.OnboardingProfile
import com.example.kideco.ui.components.MoneyInputField
import com.example.kideco.ui.components.SoftCard
import com.example.kideco.ui.theme.GoalsBlue
import com.example.kideco.ui.theme.IncomeGreen
import com.example.kideco.ui.theme.KidPrimary
import com.example.kideco.ui.theme.PendingAmber

@Composable
fun OnboardingScreen(onComplete: (OnboardingProfile) -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var ageRange by rememberSaveable { mutableStateOf("10–12") }
    var avatar by rememberSaveable { mutableStateOf("🌱") }
    var profileColor by rememberSaveable { mutableStateOf("Violet") }
    var allowanceType by rememberSaveable { mutableStateOf("Mesada") }
    var allowanceFrequency by rememberSaveable { mutableStateOf("Semanal") }
    var goalName by rememberSaveable { mutableStateOf("") }
    var goalAmount by rememberSaveable { mutableStateOf("") }
    var initialBalance by rememberSaveable { mutableStateOf("") }

    fun finish() {
        onComplete(
            OnboardingProfile(
                name = name.ifBlank { "Explorador" },
                ageRange = ageRange,
                avatar = avatar,
                profileColor = profileColor,
                allowanceType = allowanceType,
                allowanceFrequency = allowanceFrequency,
                firstGoalName = goalName,
                firstGoalAmount = goalAmount.toDoubleOrNull(),
                initialBalance = initialBalance.toDoubleOrNull(),
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (step in 1..4) {
            LinearProgressIndicator(progress = { step / 5f }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
        AnimatedContent(targetState = step, transitionSpec = { fadeIn() togetherWith fadeOut() }, modifier = Modifier.weight(1f)) { current ->
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                when (current) {
                    0 -> WelcomeStep()
                    1 -> ProfileStep(name, { name = it }, ageRange, { ageRange = it }, avatar, { avatar = it }, profileColor, { profileColor = it })
                    2 -> AllowanceStep(allowanceType, { allowanceType = it }, allowanceFrequency, { allowanceFrequency = it })
                    3 -> GoalStep(goalName, { goalName = it }, goalAmount, { goalAmount = it })
                    4 -> BalanceStep(initialBalance, { initialBalance = it })
                    else -> CelebrationStep(name.ifBlank { "Explorador" }, avatar)
                }
            }
        }
        if (step < 5) {
            Button(onClick = { step++ }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text(if (step == 0) "Comenzar" else "Continuar")
            }
            if (step in 1..4) TextButton(onClick = { step++ }) { Text("Omitir por ahora") }
        } else {
            Button(onClick = ::finish, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Ir a mi inicio") }
        }
    }
}

@Composable
private fun WelcomeStep() {
    StepIcon(Icons.Default.Savings, KidPrimary)
    Spacer(Modifier.height(24.dp))
    Text("Tu dinero, tus decisiones", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Text("Aprende a organizar lo que recibes, gastas y ahorras. Sin notas largas ni cuentas difíciles.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun ProfileStep(name: String, onName: (String) -> Unit, age: String, onAge: (String) -> Unit, avatar: String, onAvatar: (String) -> Unit, color: String, onColor: (String) -> Unit) {
    StepHeading("Hagámoslo tuyo", "Elige cómo quieres aparecer en KidEco.")
    OutlinedTextField(name, onName, label = { Text("¿Cómo te llamamos?") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    Spacer(Modifier.height(16.dp))
    ChoiceRow(listOf("10–12", "13–14", "15–16"), age, onAge)
    Spacer(Modifier.height(16.dp))
    ChoiceRow(listOf("🌱", "🚀", "🎧", "⚽"), avatar, onAvatar)
    Spacer(Modifier.height(16.dp))
    ChoiceRow(listOf("Violet", "Green", "Blue", "Amber"), color, onColor)
}

@Composable
private fun AllowanceStep(type: String, onType: (String) -> Unit, frequency: String, onFrequency: (String) -> Unit) {
    StepHeading("¿Cómo recibes dinero?", "Esto nos ayuda a darte consejos más útiles.")
    ChoiceRow(listOf("Mesada", "Cuando necesito", "Por tareas"), type, onType)
    Spacer(Modifier.height(18.dp))
    Text("Frecuencia", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
    ChoiceRow(listOf("Semanal", "Quincenal", "Mensual"), frequency, onFrequency)
}

@Composable
private fun GoalStep(name: String, onName: (String) -> Unit, amount: String, onAmount: (String) -> Unit) {
    StepIcon(Icons.Default.Savings, GoalsBlue)
    StepHeading("Tu primera meta", "Opcional. Puede ser una bici, un juego o ese plan que tienes en mente.")
    OutlinedTextField(name, onName, label = { Text("Nombre de la meta") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
    Spacer(Modifier.height(12.dp))
    MoneyInputField(amount, onAmount, "Monto objetivo")
}

@Composable
private fun BalanceStep(balance: String, onBalance: (String) -> Unit) {
    StepIcon(Icons.Default.Savings, IncomeGreen)
    StepHeading("¿Ya tienes dinero guardado?", "Agrega tu saldo actual para comenzar desde el número correcto.")
    MoneyInputField(balance, onBalance, "Saldo inicial")
}

@Composable
private fun CelebrationStep(name: String, avatar: String) {
    StepIcon(Icons.Default.Celebration, PendingAmber)
    Spacer(Modifier.height(22.dp))
    Text("¡Todo listo, $name!", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Text("$avatar Tu espacio está preparado. El primer paso es mirar tu saldo y elegir una acción.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun StepHeading(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
    Spacer(Modifier.height(8.dp))
    Text(subtitle, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(24.dp))
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRow(options: List<String>, selected: String, onSelected: (String) -> Unit) {
    FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(selected = selected == option, onClick = { onSelected(option) }, label = { Text(option, maxLines = 1) })
        }
    }
}

@Composable
private fun StepIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color) {
    Box(Modifier.size(96.dp).background(color.copy(alpha = .14f), CircleShape), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(48.dp))
    }
}
