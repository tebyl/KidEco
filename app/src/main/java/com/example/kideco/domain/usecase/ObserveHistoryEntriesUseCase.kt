package com.example.kideco.domain.usecase

import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.domain.model.HistoryEntry
import com.example.kideco.domain.model.HistoryType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class ObserveHistoryEntriesUseCase {
    operator fun invoke(
        incomes: Flow<List<IncomeEntity>>,
        expenses: Flow<List<ExpenseEntity>>,
        debts: Flow<List<DebtEntity>>,
        contributions: Flow<List<GoalContributionEntity>>
    ): Flow<List<HistoryEntry>> {
        return combine(incomes, expenses, debts, contributions) { incomeList, expenseList, debtList, contributionList ->
            buildList {
                incomeList.forEach { income ->
                    add(
                        HistoryEntry(
                            id = income.id,
                            type = HistoryType.Income,
                            title = income.title,
                            amount = income.amount,
                            date = income.date,
                            note = income.note,
                            subtitle = income.category
                        )
                    )
                }
                expenseList.forEach { expense ->
                    add(
                        HistoryEntry(
                            id = expense.id,
                            type = HistoryType.Expense,
                            title = expense.title,
                            amount = expense.amount,
                            date = expense.date,
                            note = expense.note,
                            subtitle = expense.category
                        )
                    )
                }
                debtList.filter { it.isPaid }.forEach { debt ->
                    add(
                        HistoryEntry(
                            id = debt.id,
                            type = HistoryType.DebtPaid,
                            title = debt.reason,
                            amount = debt.amount,
                            date = debt.promisedDate,
                            note = debt.note,
                            subtitle = debt.personName
                        )
                    )
                }
                contributionList.forEach { contribution ->
                    add(
                        HistoryEntry(
                            id = contribution.id,
                            type = HistoryType.GoalContribution,
                            title = "Aporte a meta",
                            amount = contribution.amount,
                            date = contribution.date,
                            note = contribution.note,
                            subtitle = "Meta #${contribution.goalId}"
                        )
                    )
                }
            }.sortedByDescending { it.date }
        }
    }
}
