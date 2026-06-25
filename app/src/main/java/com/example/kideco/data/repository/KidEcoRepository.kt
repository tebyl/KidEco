package com.example.kideco.data.repository

import com.example.kideco.data.local.dao.DebtDao
import com.example.kideco.data.local.dao.ExpenseDao
import com.example.kideco.data.local.dao.GoalContributionDao
import com.example.kideco.data.local.dao.IncomeDao
import com.example.kideco.data.local.dao.SavingGoalDao
import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.data.local.entity.SavingGoalEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class KidEcoRepository(
    private val incomeDao: IncomeDao,
    private val expenseDao: ExpenseDao,
    private val debtDao: DebtDao,
    private val savingGoalDao: SavingGoalDao,
    private val goalContributionDao: GoalContributionDao
) {
    val incomes: Flow<List<IncomeEntity>> = incomeDao.observeAll()
    val expenses: Flow<List<ExpenseEntity>> = expenseDao.observeAll()
    val debts: Flow<List<DebtEntity>> = debtDao.observeAll()
    val savingGoals: Flow<List<SavingGoalEntity>> = savingGoalDao.observeAll()
    val goalContributions: Flow<List<GoalContributionEntity>> = goalContributionDao.observeAll()

    fun incomeById(id: Long): Flow<IncomeEntity?> = incomeDao.observeById(id)
    fun expenseById(id: Long): Flow<ExpenseEntity?> = expenseDao.observeById(id)
    fun debtById(id: Long): Flow<DebtEntity?> = debtDao.observeById(id)
    fun savingGoalById(id: Long): Flow<SavingGoalEntity?> = savingGoalDao.observeById(id)
    fun goalContributionsByGoalId(goalId: Long): Flow<List<GoalContributionEntity>> = goalContributionDao.observeByGoalId(goalId)

    suspend fun saveIncome(income: IncomeEntity) {
        if (income.id == 0L) {
            incomeDao.insert(income)
        } else {
            incomeDao.update(income)
        }
    }

    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.delete(income)

    suspend fun saveExpense(expense: ExpenseEntity) {
        if (expense.id == 0L) {
            expenseDao.insert(expense)
        } else {
            expenseDao.update(expense)
        }
    }

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.delete(expense)

    suspend fun saveDebt(debt: DebtEntity) {
        if (debt.id == 0L) {
            debtDao.insert(debt)
        } else {
            debtDao.update(debt)
        }
    }

    suspend fun deleteDebt(debt: DebtEntity) = debtDao.delete(debt)

    suspend fun saveSavingGoal(goal: SavingGoalEntity) {
        if (goal.id == 0L) {
            savingGoalDao.insert(goal)
        } else {
            savingGoalDao.update(goal)
        }
    }

    suspend fun deleteSavingGoal(goal: SavingGoalEntity) {
        goalContributionDao.deleteByGoalId(goal.id)
        savingGoalDao.delete(goal)
    }

    suspend fun addContribution(goalId: Long, amount: Double, date: Long, note: String?) {
        val goal = savingGoalDao.observeById(goalId).first() ?: return
        goalContributionDao.insert(
            GoalContributionEntity(
                goalId = goalId,
                amount = amount,
                date = date,
                note = note
            )
        )
        savingGoalDao.update(goal.copy(currentAmount = goal.currentAmount + amount))
    }

    suspend fun clearAllData() {
        goalContributionDao.deleteAll()
        savingGoalDao.deleteAll()
        debtDao.deleteAll()
        expenseDao.deleteAll()
        incomeDao.deleteAll()
    }
}
