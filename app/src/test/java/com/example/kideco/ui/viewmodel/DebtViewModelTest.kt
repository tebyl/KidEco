package com.example.kideco.ui.viewmodel

import com.example.kideco.data.local.entity.DebtEntity
import com.example.kideco.data.repository.DebtRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DebtViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun markingPaidMovesSameIdBetweenListsWithoutDuplication() = runTest(dispatcher) {
        val repository = FakeDebtRepository(listOf(sampleDebt(id = 7L)))
        val viewModel = DebtViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(listOf(7L), viewModel.uiState.value.pending.map { it.id })
        assertEquals(emptyList<Long>(), viewModel.uiState.value.paid.map { it.id })

        viewModel.markPaid(viewModel.uiState.value.pending.single())
        advanceUntilIdle()

        assertEquals(emptyList<Long>(), viewModel.uiState.value.pending.map { it.id })
        assertEquals(listOf(7L), viewModel.uiState.value.paid.map { it.id })
        assertEquals(1, repository.rows.value.size)
        val renderedIds = (viewModel.uiState.value.pending + viewModel.uiState.value.paid).map { it.id }
        assertEquals(renderedIds.distinct(), renderedIds)
    }

    @Test
    fun editingUsesUpdateWhenOriginalIdIsPresent() = runTest(dispatcher) {
        val repository = FakeDebtRepository(listOf(sampleDebt(id = 9L)))
        val viewModel = DebtViewModel(repository)
        var callbackCount = 0

        viewModel.save(sampleDebt(id = 9L, reason = "Editada")) { callbackCount++ }
        advanceUntilIdle()

        assertEquals(1, repository.rows.value.size)
        assertEquals(9L, repository.rows.value.single().id)
        assertEquals("Editada", repository.rows.value.single().reason)
        assertEquals(1, callbackCount)
    }

    @Test
    fun doubleSaveIsIgnoredWhileFirstOperationIsPending() = runTest(dispatcher) {
        val repository = FakeDebtRepository(emptyList())
        val viewModel = DebtViewModel(repository)
        var callbackCount = 0

        viewModel.save(sampleDebt(id = 0L)) { callbackCount++ }
        viewModel.save(sampleDebt(id = 0L)) { callbackCount++ }
        advanceUntilIdle()

        assertEquals(1, repository.saveCalls)
        assertEquals(1, repository.rows.value.size)
        assertEquals(1, callbackCount)
    }

    private fun sampleDebt(id: Long, reason: String = "Mesada") = DebtEntity(
        id = id,
        personName = "Alex",
        amount = 5_000.0,
        reason = reason,
        promisedDate = 1_000L,
    )
}

private class FakeDebtRepository(initial: List<DebtEntity>) : DebtRepository {
    val rows = MutableStateFlow(initial)
    var saveCalls = 0
    override val pendingDebts = rows.map { list -> list.filterNot { it.isPaid } }
    override val paidDebts = rows.map { list -> list.filter { it.isPaid } }

    override fun debtById(id: Long): Flow<DebtEntity?> = rows.map { list -> list.firstOrNull { it.id == id } }

    override suspend fun saveDebt(debt: DebtEntity) {
        saveCalls++
        rows.value = if (debt.id == 0L) {
            rows.value + debt.copy(id = (rows.value.maxOfOrNull { it.id } ?: 0L) + 1)
        } else {
            rows.value.map { current -> if (current.id == debt.id) debt else current }
        }
    }

    override suspend fun markDebtPaid(debt: DebtEntity) {
        rows.value = rows.value.map { current ->
            if (current.id == debt.id) current.copy(isPaid = true, paidAt = 2_000L) else current
        }
    }

    override suspend fun deleteDebt(debt: DebtEntity) {
        rows.value = rows.value.filterNot { it.id == debt.id }
    }
}
