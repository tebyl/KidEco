package com.example.kideco.data.repository

import com.example.kideco.data.local.entity.DebtEntity
import kotlinx.coroutines.flow.Flow

interface DebtRepository {
    val pendingDebts: Flow<List<DebtEntity>>
    val paidDebts: Flow<List<DebtEntity>>

    fun debtById(id: Long): Flow<DebtEntity?>
    suspend fun saveDebt(debt: DebtEntity)
    suspend fun markDebtPaid(debt: DebtEntity)
    suspend fun deleteDebt(debt: DebtEntity)
}
