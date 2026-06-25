package com.example.kideco.domain.usecase

import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.data.local.entity.SavingGoalEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveDashboardSummaryUseCaseTest {
    @Test
    fun calculatesBalanceMonthlyTotalsAndPendingDebt() = runBlocking {
        val now = System.currentTimeMillis()
        val summary = ObserveDashboardSummaryUseCase().invoke(
            incomes = flowOf(
                listOf(IncomeEntity(amount = 20_000.0, title = "Mesada", category = "Mesada", date = now))
            ),
            expenses = flowOf(
                listOf(ExpenseEntity(amount = 4_000.0, title = "Colación", category = "Comida", date = now))
            ),
            debts = flowOf(
                listOf(
                    DebtEntity(personName = "Mamá", amount = 2_000.0, reason = "Promesa", promisedDate = now),
                    DebtEntity(personName = "Papá", amount = 3_000.0, reason = "Mesada", promisedDate = now, isPaid = true, paidAt = now)
                )
            ),
            goals = flowOf(
                listOf(SavingGoalEntity(name = "Bicicleta", targetAmount = 30_000.0, currentAmount = 5_000.0))
            ),
            contributions = flowOf(
                listOf(GoalContributionEntity(goalId = 1, amount = 5_000.0, date = now))
            )
        ).first()

        assertEquals(14_000.0, summary.availableBalance, 0.0)
        assertEquals(20_000.0, summary.monthlyIncome, 0.0)
        assertEquals(4_000.0, summary.monthlyExpense, 0.0)
        assertEquals(2_000.0, summary.pendingDebt, 0.0)
        assertEquals(5_000.0, summary.totalSaved, 0.0)
    }
}
