package com.example.kideco.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.kideco.di.AppContainer
import com.example.kideco.ui.components.BottomNavigationBar
import com.example.kideco.ui.screens.dashboard.DashboardScreen
import com.example.kideco.ui.screens.debt.AddEditDebtScreen
import com.example.kideco.ui.screens.debt.DebtListScreen
import com.example.kideco.ui.screens.expense.AddEditExpenseScreen
import com.example.kideco.ui.screens.expense.ExpenseListScreen
import com.example.kideco.ui.screens.goals.AddEditSavingGoalScreen
import com.example.kideco.ui.screens.goals.SavingGoalsScreen
import com.example.kideco.ui.screens.history.HistoryScreen
import com.example.kideco.ui.screens.income.AddEditIncomeScreen
import com.example.kideco.ui.screens.income.IncomeListScreen
import com.example.kideco.ui.screens.movements.MovementsScreen
import com.example.kideco.ui.screens.onboarding.OnboardingScreen
import com.example.kideco.ui.screens.settings.SettingsScreen
import com.example.kideco.ui.screens.tips.TipsScreen
import com.example.kideco.ui.viewmodel.DashboardViewModel
import com.example.kideco.ui.viewmodel.DebtViewModel
import com.example.kideco.ui.viewmodel.ExpenseViewModel
import com.example.kideco.ui.viewmodel.GoalsViewModel
import com.example.kideco.ui.viewmodel.HistoryViewModel
import com.example.kideco.ui.viewmodel.IncomeViewModel
import com.example.kideco.ui.viewmodel.OnboardingViewModel
import com.example.kideco.ui.viewmodel.SettingsViewModel
import com.example.kideco.ui.viewmodel.TipsViewModel
import kotlinx.coroutines.launch

val LocalAppContainer = staticCompositionLocalOf<AppContainer> {
    error("AppContainer no provisto")
}

object Routes {
    const val Dashboard = "dashboard"
    const val Movements = "movements"
    const val Debts = "debts"
    const val Goals = "goals"
    const val Tips = "tips"
    const val History = "history"
    const val Settings = "settings"
    const val IncomeList = "income_list"
    const val ExpenseList = "expense_list"
    const val IncomeForm = "income_form"
    const val ExpenseForm = "expense_form"
    const val DebtForm = "debt_form"
    const val GoalForm = "goal_form"
    const val Onboarding = "onboarding"
}

data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val bottomNavItems = listOf(
    BottomNavItem(Routes.Dashboard, "Inicio", Icons.Default.Home),
    BottomNavItem(Routes.Movements, "Mi dinero", Icons.Default.AccountBalanceWallet),
    BottomNavItem(Routes.Goals, "Metas", Icons.Default.EmojiEvents),
    BottomNavItem(Routes.Tips, "Aprende", Icons.Default.School),
)

@Composable
fun KidEcoApp(container: AppContainer = LocalAppContainer.current) {
    val navController = rememberNavController()
    val onboardingViewModel: OnboardingViewModel = viewModel(factory = container.viewModelFactory)
    val settingsViewModel: SettingsViewModel = viewModel(factory = container.viewModelFactory)
    val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
    val snackbarHostState = SnackbarHostState()
    val scope = rememberCoroutineScope()

    fun showMessage(message: String) {
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }

    if (!settings.onboardingCompleted || settings.userName.isBlank()) {
        OnboardingScreen(
            onComplete = onboardingViewModel::complete,
        )
        return
    }

    val dashboardViewModel: DashboardViewModel = viewModel(factory = container.viewModelFactory)
    val incomeViewModel: IncomeViewModel = viewModel(factory = container.viewModelFactory)
    val expenseViewModel: ExpenseViewModel = viewModel(factory = container.viewModelFactory)
    val debtViewModel: DebtViewModel = viewModel(factory = container.viewModelFactory)
    val goalsViewModel: GoalsViewModel = viewModel(factory = container.viewModelFactory)
    val historyViewModel: HistoryViewModel = viewModel(factory = container.viewModelFactory)
    val tipsViewModel: TipsViewModel = viewModel(factory = container.viewModelFactory)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination
            val selected = bottomNavItems.any { item -> currentDestination?.hierarchy?.any { it.route == item.route } == true }
            if (selected) {
                BottomNavigationBar(
                    items = bottomNavItems,
                    currentRoute = currentDestination?.route,
                    onItemClick = { route -> navController.navigateSingleTopTo(route) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Dashboard,
            modifier = Modifier.padding(padding)
        ) {
            composable(Routes.Dashboard) {
                DashboardScreen(
                    viewModel = dashboardViewModel,
                    onOpenHistory = { navController.navigate(Routes.History) },
                    onOpenSettings = { navController.navigate(Routes.Settings) },
                    onAddIncome = { navController.navigate(Routes.IncomeForm) },
                    onAddExpense = { navController.navigate(Routes.ExpenseForm) },
                    onAddDebt = { navController.navigate(Routes.DebtForm) },
                    onAddGoal = { navController.navigate(Routes.GoalForm) },
                )
            }
            composable(Routes.Movements) {
                MovementsScreen(
                    onOpenIncomes = { navController.navigate(Routes.IncomeList) },
                    onOpenExpenses = { navController.navigate(Routes.ExpenseList) },
                    onOpenDebts = { navController.navigate(Routes.Debts) },
                    onOpenHistory = { navController.navigate(Routes.History) },
                )
            }
            composable(Routes.Debts) {
                DebtListScreen(
                    viewModel = debtViewModel,
                    onAddDebt = { navController.navigate(Routes.DebtForm) },
                    onEditDebt = { debtId -> navController.navigate("${Routes.DebtForm}/$debtId") },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.Goals) {
                SavingGoalsScreen(
                    viewModel = goalsViewModel,
                    onAddGoal = { navController.navigate(Routes.GoalForm) },
                    onEditGoal = { goalId -> navController.navigate("${Routes.GoalForm}/$goalId") },
                )
            }
            composable(Routes.Tips) {
                TipsScreen(viewModel = tipsViewModel)
            }
            composable(Routes.History) {
                HistoryScreen(viewModel = historyViewModel, onBack = { navController.popBackStack() })
            }
            composable(Routes.Settings) {
                SettingsScreen(viewModel = settingsViewModel, onBack = { navController.popBackStack() })
            }
            composable(Routes.IncomeList) {
                IncomeListScreen(
                    viewModel = incomeViewModel,
                    onAddIncome = { navController.navigate(Routes.IncomeForm) },
                    onEditIncome = { incomeId -> navController.navigate("${Routes.IncomeForm}/$incomeId") },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.ExpenseList) {
                ExpenseListScreen(
                    viewModel = expenseViewModel,
                    onAddExpense = { navController.navigate(Routes.ExpenseForm) },
                    onEditExpense = { expenseId -> navController.navigate("${Routes.ExpenseForm}/$expenseId") },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.IncomeForm) {
                AddEditIncomeScreen(
                    viewModel = incomeViewModel,
                    incomeId = null,
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Ingreso agregado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("${Routes.IncomeForm}/{incomeId}") { backStackEntry ->
                AddEditIncomeScreen(
                    viewModel = incomeViewModel,
                    incomeId = backStackEntry.arguments?.getString("incomeId")?.toLongOrNull(),
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Ingreso actualizado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.ExpenseForm) {
                AddEditExpenseScreen(
                    viewModel = expenseViewModel,
                    expenseId = null,
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Gasto agregado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("${Routes.ExpenseForm}/{expenseId}") { backStackEntry ->
                AddEditExpenseScreen(
                    viewModel = expenseViewModel,
                    expenseId = backStackEntry.arguments?.getString("expenseId")?.toLongOrNull(),
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Gasto actualizado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.DebtForm) {
                AddEditDebtScreen(
                    viewModel = debtViewModel,
                    debtId = null,
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Pendiente agregado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("${Routes.DebtForm}/{debtId}") { backStackEntry ->
                AddEditDebtScreen(
                    viewModel = debtViewModel,
                    debtId = backStackEntry.arguments?.getString("debtId")?.toLongOrNull(),
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Pendiente actualizado")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.GoalForm) {
                AddEditSavingGoalScreen(
                    viewModel = goalsViewModel,
                    goalId = null,
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Meta creada")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
            composable("${Routes.GoalForm}/{goalId}") { backStackEntry ->
                AddEditSavingGoalScreen(
                    viewModel = goalsViewModel,
                    goalId = backStackEntry.arguments?.getString("goalId")?.toLongOrNull(),
                    onSaved = {
                        navController.popBackStack()
                        showMessage("Meta actualizada")
                    },
                    onBack = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun NavHostController.navigateSingleTopTo(route: String) {
    navigate(route) {
        launchSingleTop = true
        restoreState = true
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
    }
}

