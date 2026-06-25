package com.example.kideco.domain.model

data class DashboardSummary(
    val availableBalance: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val pendingDebt: Double = 0.0,
    val totalSaved: Double = 0.0,
    val goalContributionTotal: Double = 0.0,
    val paidDebtIncome: Double = 0.0,
    val quote: String = "Antes de gastar, piensa si también quieres ahorrar.",
    val achievements: List<Achievement> = emptyList()
)
