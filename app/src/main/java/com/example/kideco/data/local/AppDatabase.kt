package com.example.kideco.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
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

@Database(
    entities = [
        IncomeEntity::class,
        ExpenseEntity::class,
        DebtEntity::class,
        SavingGoalEntity::class,
        GoalContributionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun incomeDao(): IncomeDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun debtDao(): DebtDao
    abstract fun savingGoalDao(): SavingGoalDao
    abstract fun goalContributionDao(): GoalContributionDao
}
