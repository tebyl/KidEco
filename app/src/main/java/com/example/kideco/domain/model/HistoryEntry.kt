package com.example.kideco.domain.model

enum class HistoryType(val label: String) {
    Income("Ingreso"),
    Expense("Gasto"),
    DebtPaid("Pago recibido"),
    GoalContribution("Aporte a meta")
}

data class HistoryEntry(
    val id: Long,
    val type: HistoryType,
    val title: String,
    val amount: Double,
    val date: Long,
    val note: String? = null,
    val subtitle: String? = null
)
