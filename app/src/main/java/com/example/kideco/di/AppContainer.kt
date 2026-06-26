package com.example.kideco.di

import android.content.Context
import androidx.room.Room
import com.example.kideco.data.local.AppDatabase
import com.example.kideco.data.preferences.UserPreferencesRepository
import com.example.kideco.data.repository.KidEcoRepository
import com.example.kideco.ui.viewmodel.KidEcoViewModelFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val applicationContext = context.applicationContext
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val database: AppDatabase = Room.databaseBuilder(
        applicationContext,
        AppDatabase::class.java,
        "kid_eco.db"
    ).fallbackToDestructiveMigration().build()

    val repository: KidEcoRepository = KidEcoRepository(
        incomeDao = database.incomeDao(),
        expenseDao = database.expenseDao(),
        debtDao = database.debtDao(),
        savingGoalDao = database.savingGoalDao(),
        goalContributionDao = database.goalContributionDao()
    )

    val preferencesRepository = UserPreferencesRepository(applicationContext)

    val viewModelFactory = KidEcoViewModelFactory(repository, preferencesRepository)

    init {
        applicationScope.launch {
            repository.cleanupExactDebtDuplicates()
        }
    }
}
