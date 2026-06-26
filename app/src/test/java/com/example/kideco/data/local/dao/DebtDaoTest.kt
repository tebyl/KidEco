package com.example.kideco.data.local.dao

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.kideco.data.local.AppDatabase
import com.example.kideco.data.local.entity.DebtEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DebtDaoTest {
    private lateinit var database: AppDatabase
    private lateinit var dao: DebtDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = database.debtDao()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun insertUpdateAndQueriesKeepOneRow() = runBlocking {
        val originalId = dao.insert(sampleDebt())
        val original = dao.getAllOnce().single()

        assertEquals(originalId, original.id)
        assertEquals(listOf(originalId), dao.observePending().first().map { it.id })
        assertEquals(emptyList<Long>(), dao.observePaid().first().map { it.id })

        assertEquals(1, dao.update(original.copy(isPaid = true, paidAt = 123L)))

        assertEquals(1, dao.count())
        assertEquals(emptyList<Long>(), dao.observePending().first().map { it.id })
        assertEquals(listOf(originalId), dao.observePaid().first().map { it.id })
    }

    @Test
    fun editingPreservesIdAndDoesNotInsertAnotherRow() = runBlocking {
        val id = dao.insert(sampleDebt())
        val stored = dao.getAllOnce().single()

        assertEquals(1, dao.update(stored.copy(reason = "Motivo editado")))

        assertEquals(1, dao.count())
        assertEquals(id, dao.getAllOnce().single().id)
        assertEquals("Motivo editado", dao.getAllOnce().single().reason)
    }

    @Test
    fun cleanupRemovesOnlyExactDuplicateRows() = runBlocking {
        dao.insert(sampleDebt())
        dao.insert(sampleDebt())
        dao.insert(sampleDebt(reason = "Otro motivo"))

        assertEquals(3, dao.count())
        assertEquals(1, dao.deleteExactDuplicates())
        assertEquals(2, dao.count())
    }

    private fun sampleDebt(reason: String = "Mesada") = DebtEntity(
        personName = "Alex",
        amount = 5_000.0,
        reason = reason,
        promisedDate = 1_000L,
        note = "Prueba",
    )
}
