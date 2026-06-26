package com.example.kideco.domain.model

import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.data.local.entity.SavingGoalEntity

enum class IncomeCategory(val label: String) {
    Allowance("Mesada"),
    Gift("Regalo"),
    Prize("Premio"),
    FamilyHelp("Ayuda familiar"),
    Sale("Venta"),
    Other("Otro")
}

enum class ExpenseCategory(val label: String) {
    Food("Comida"),
    Games("Juegos"),
    Transport("Transporte"),
    Clothes("Ropa"),
    School("Colegio"),
    Savings("Ahorro"),
    Other("Otro")
}

enum class DebtStatus(val label: String) {
    Pending("Pendiente"),
    Paid("Pagada")
}

enum class HistoryFilter(val label: String) {
    All("Todo"),
    Incomes("Ingresos"),
    Expenses("Gastos"),
    Debts("Por cobrar"),
    Goals("Metas")
}

enum class MovementKind(val label: String) {
    Income("Ingreso"),
    Expense("Gasto"),
    DebtPaid("Pago recibido"),
    GoalContribution("Aporte a meta")
}

data class UserSettings(
    val userName: String = "",
    val currencyCode: String = "CLP",
    val educationMode: Boolean = true,
    val onboardingCompleted: Boolean = false,
)

data class AchievementUiModel(
    val title: String,
    val description: String,
    val unlocked: Boolean,
)

data class AppTip(
    val title: String,
    val description: String,
)

data class HistoryItem(
    val kind: MovementKind,
    val title: String,
    val amount: Double,
    val date: Long,
    val note: String? = null,
)

data class GoalWithProgress(
    val goal: SavingGoalEntity,
    val contributions: List<GoalContributionEntity> = emptyList(),
) {
    val progressPercent: Int
        get() = if (goal.targetAmount <= 0.0) 0 else ((goal.currentAmount / goal.targetAmount) * 100).toInt().coerceIn(0, 100)
}

data class DebtWithState(
    val debt: DebtEntity,
    val isOverdue: Boolean,
)

data class IncomeExpenseDraft(
    val title: String = "",
    val amount: String = "",
    val category: String = "",
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
)
