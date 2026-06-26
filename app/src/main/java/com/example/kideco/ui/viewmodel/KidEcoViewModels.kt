package com.example.kideco.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.local.entity.ExpenseEntity
import com.example.kideco.data.local.entity.GoalContributionEntity
import com.example.kideco.data.local.entity.IncomeEntity
import com.example.kideco.data.local.entity.SavingGoalEntity
import com.example.kideco.data.preferences.UserPreferencesRepository
import com.example.kideco.data.repository.KidEcoRepository
import com.example.kideco.data.repository.DebtRepository
import com.example.kideco.domain.model.AchievementUiModel
import com.example.kideco.domain.model.DashboardSummary
import com.example.kideco.domain.model.GoalWithProgress
import com.example.kideco.domain.model.HistoryEntry
import com.example.kideco.domain.model.OnboardingProfile
import com.example.kideco.domain.model.UserPreferences
import com.example.kideco.domain.usecase.ObserveDashboardSummaryUseCase
import com.example.kideco.domain.usecase.ObserveHistoryEntriesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KidEcoViewModelFactory(
    private val repository: KidEcoRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repository, preferencesRepository) as T
            modelClass.isAssignableFrom(IncomeViewModel::class.java) -> IncomeViewModel(repository) as T
            modelClass.isAssignableFrom(ExpenseViewModel::class.java) -> ExpenseViewModel(repository) as T
            modelClass.isAssignableFrom(DebtViewModel::class.java) -> DebtViewModel(repository) as T
            modelClass.isAssignableFrom(GoalsViewModel::class.java) -> GoalsViewModel(repository) as T
            modelClass.isAssignableFrom(HistoryViewModel::class.java) -> HistoryViewModel(repository) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) -> SettingsViewModel(repository, preferencesRepository) as T
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> OnboardingViewModel(repository, preferencesRepository) as T
            modelClass.isAssignableFrom(TipsViewModel::class.java) -> TipsViewModel(preferencesRepository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class ${modelClass.name}")
        }
    }
}

class DashboardViewModel(
    repository: KidEcoRepository,
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    private val summaryUseCase = ObserveDashboardSummaryUseCase()
    val userSettings: StateFlow<UserPreferences> = preferencesRepository.preferences.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        UserPreferences()
    )

    val summary: StateFlow<DashboardSummary> = summaryUseCase(
        repository.incomes,
        repository.expenses,
        repository.debts,
        repository.savingGoals,
        repository.goalContributions
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardSummary())

    val goalProgress: StateFlow<List<GoalWithProgress>> = combine(
        repository.savingGoals,
        repository.goalContributions
    ) { goals, contributions ->
        goals.map { goal ->
            GoalWithProgress(
                goal = goal,
                contributions = contributions.filter { it.goalId == goal.id }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentEntries: StateFlow<List<HistoryEntry>> = ObserveHistoryEntriesUseCase()(
        repository.incomes,
        repository.expenses,
        repository.debts,
        repository.goalContributions
    ).combine(repository.savingGoals) { entries, _ -> entries.take(4) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class IncomeViewModel(private val repository: KidEcoRepository) : ViewModel() {
    val incomes = repository.incomes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun incomeById(id: Long): Flow<IncomeEntity?> = repository.incomeById(id)

    fun save(income: IncomeEntity) = viewModelScope.launch { repository.saveIncome(income) }

    fun delete(income: IncomeEntity) = viewModelScope.launch { repository.deleteIncome(income) }
}

class ExpenseViewModel(private val repository: KidEcoRepository) : ViewModel() {
    val expenses = repository.expenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun expenseById(id: Long): Flow<ExpenseEntity?> = repository.expenseById(id)

    fun save(expense: ExpenseEntity) = viewModelScope.launch { repository.saveExpense(expense) }

    fun delete(expense: ExpenseEntity) = viewModelScope.launch { repository.deleteExpense(expense) }
}

data class DebtUiState(
    val pending: List<DebtEntity> = emptyList(),
    val paid: List<DebtEntity> = emptyList(),
    val isSaving: Boolean = false,
)

class DebtViewModel(private val repository: DebtRepository) : ViewModel() {
    private val saving = MutableStateFlow(false)

    val uiState: StateFlow<DebtUiState> = combine(
        repository.pendingDebts,
        repository.paidDebts,
        saving,
    ) { pending, paid, isSaving ->
        DebtUiState(pending = pending, paid = paid, isSaving = isSaving)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebtUiState())

    fun debtById(id: Long): Flow<DebtEntity?> = repository.debtById(id)

    fun save(debt: DebtEntity, onSaved: () -> Unit) {
        if (saving.value) return
        saving.value = true
        viewModelScope.launch {
            try {
                repository.saveDebt(debt)
                onSaved()
            } finally {
                saving.value = false
            }
        }
    }

    fun delete(debt: DebtEntity) = viewModelScope.launch { repository.deleteDebt(debt) }

    fun markPaid(debt: DebtEntity) {
        if (saving.value) return
        saving.value = true
        viewModelScope.launch {
            try {
                repository.markDebtPaid(debt)
            } finally {
                saving.value = false
            }
        }
    }
}

class GoalsViewModel(private val repository: KidEcoRepository) : ViewModel() {
    val goals = repository.savingGoals.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val contributions = repository.goalContributions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun goalById(id: Long): Flow<SavingGoalEntity?> = repository.savingGoalById(id)

    fun contributionsForGoal(id: Long): Flow<List<GoalContributionEntity>> = repository.goalContributionsByGoalId(id)

    fun save(goal: SavingGoalEntity) = viewModelScope.launch { repository.saveSavingGoal(goal) }

    fun delete(goal: SavingGoalEntity) = viewModelScope.launch { repository.deleteSavingGoal(goal) }

    fun addContribution(goalId: Long, amount: Double, note: String?) = viewModelScope.launch {
        repository.addContribution(goalId, amount, System.currentTimeMillis(), note)
    }
}

class HistoryViewModel(repository: KidEcoRepository) : ViewModel() {
    private val historyUseCase = ObserveHistoryEntriesUseCase()
    val entries = historyUseCase(
        repository.incomes,
        repository.expenses,
        repository.debts,
        repository.goalContributions
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}

class SettingsViewModel(
    private val repository: KidEcoRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    val settings = preferencesRepository.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    fun updateUserName(name: String) = viewModelScope.launch { preferencesRepository.setUserName(name) }

    fun updateCurrencyCode(currencyCode: String) = viewModelScope.launch { preferencesRepository.setCurrencyCode(currencyCode) }

    fun updateEducationMode(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setEducationMode(enabled) }

    fun updateDarkMode(enabled: Boolean) = viewModelScope.launch { preferencesRepository.setDarkMode(enabled) }

    fun repeatOnboarding() = viewModelScope.launch { preferencesRepository.setOnboardingCompleted(false) }

    fun completeOnboarding(name: String) = viewModelScope.launch {
        preferencesRepository.setUserName(name)
        preferencesRepository.setOnboardingCompleted(true)
    }

    fun clearAllData() = viewModelScope.launch {
        repository.clearAllData()
        preferencesRepository.reset()
    }
}

class OnboardingViewModel(
    private val repository: KidEcoRepository,
    private val preferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    fun complete(profile: OnboardingProfile) = viewModelScope.launch {
        preferencesRepository.saveProfile(
            name = profile.name,
            ageRange = profile.ageRange,
            avatar = profile.avatar,
            profileColor = profile.profileColor,
            allowanceType = profile.allowanceType,
            allowanceFrequency = profile.allowanceFrequency,
        )
        profile.initialBalance?.takeIf { it > 0 }?.let { amount ->
            repository.saveIncome(
                IncomeEntity(
                    amount = amount,
                    title = "Saldo inicial",
                    category = "Otro",
                    date = System.currentTimeMillis(),
                    note = "Agregado durante la bienvenida",
                )
            )
        }
        val goalAmount = profile.firstGoalAmount
        if (profile.firstGoalName.isNotBlank() && goalAmount != null && goalAmount > 0) {
            repository.saveSavingGoal(
                SavingGoalEntity(
                    name = profile.firstGoalName.trim(),
                    targetAmount = goalAmount,
                    currentAmount = 0.0,
                )
            )
        }
    }
}

class TipsViewModel(preferencesRepository: UserPreferencesRepository) : ViewModel() {
    val settings = preferencesRepository.preferences.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())
    val tips = MutableStateFlow(
        listOf(
            AchievementUiModel("Divide tu dinero", "Una parte para gastar, una para ahorrar y otra para compartir.", true),
            AchievementUiModel("No gastes todo", "Si esperas un poco, podrás decidir mejor.", true),
            AchievementUiModel("Una meta clara ayuda", "Ahorrar con un objetivo es más fácil.", true),
            AchievementUiModel("Anota tus gastos", "Verlos juntos te muestra en qué se va tu dinero.", true),
            AchievementUiModel("Ahorrar también es disfrutar", "Elegir bien te ayuda a comprar lo que realmente quieres.", true)
        )
    )
}
