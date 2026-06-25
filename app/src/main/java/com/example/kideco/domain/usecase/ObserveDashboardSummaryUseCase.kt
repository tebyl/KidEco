package com.example.kideco.domain.usecase

import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.data.local.entity.SavingGoalEntity
import com.example.kideco.domain.model.Achievement
import com.example.kideco.domain.model.DashboardSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar

class ObserveDashboardSummaryUseCase {
    operator fun invoke(
        incomes: Flow<List<IncomeEntity>>,
        expenses: Flow<List<ExpenseEntity>>,
        debts: Flow<List<DebtEntity>>,
        goals: Flow<List<SavingGoalEntity>>,
        contributions: Flow<List<GoalContributionEntity>>
    ): Flow<DashboardSummary> {
        return combine(incomes, expenses, debts, goals, contributions) { incomeList, expenseList, debtList, goalList, contributionList ->
            val currentMonth = Calendar.getInstance()
            val incomeMonthTotal = incomeList.filter { it.date.isInCurrentMonth(currentMonth) }.sumOf { it.amount }
            val expenseMonthTotal = expenseList.filter { it.date.isInCurrentMonth(currentMonth) }.sumOf { it.amount }
            val pendingDebt = debtList.filterNot { it.isPaid }.sumOf { it.amount }
            val paidDebtIncome = debtList.filter { it.isPaid }.sumOf { it.amount }
            val savingsTotal = goalList.sumOf { it.currentAmount }
            val contributionTotal = contributionList.sumOf { it.amount }
            val available = incomeList.sumOf { it.amount } - expenseList.sumOf { it.amount } - contributionTotal + paidDebtIncome

            DashboardSummary(
                availableBalance = available,
                monthlyIncome = incomeMonthTotal,
                monthlyExpense = expenseMonthTotal,
                pendingDebt = pendingDebt,
                totalSaved = savingsTotal,
                goalContributionTotal = contributionTotal,
                paidDebtIncome = paidDebtIncome,
                achievements = buildList {
                    if (incomeList.isNotEmpty()) {
                        add(Achievement("Primer ingreso registrado", "Ya comenzaste a controlar tu dinero."))
                    }
                    if (goalList.isNotEmpty()) {
                        add(Achievement("Primera meta creada", "Tienes una meta de ahorro activa."))
                    }
                    if (expenseList.size >= 7) {
                        add(Achievement("Una semana anotando gastos", "Llevas registro constante de tus salidas."))
                    }
                }
            )
        }
    }
}

private fun Long.isInCurrentMonth(calendar: Calendar): Boolean {
    val itemCalendar = Calendar.getInstance().apply { timeInMillis = this@isInCurrentMonth }
    return itemCalendar.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
        itemCalendar.get(Calendar.MONTH) == calendar.get(Calendar.MONTH)
}
