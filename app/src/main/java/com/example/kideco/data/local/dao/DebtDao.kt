package com.example.kideco.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.kideco.data.local.entity.DebtEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts ORDER BY promisedDate DESC")
    fun observeAll(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE isPaid = 0 ORDER BY promisedDate DESC")
    fun observePending(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE isPaid = 1 ORDER BY COALESCE(paidAt, promisedDate) DESC")
    fun observePaid(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<DebtEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(debt: DebtEntity): Long

    @Update
    suspend fun update(debt: DebtEntity): Int

    @Query("SELECT COUNT(*) FROM debts")
    suspend fun count(): Int

    @Query("SELECT * FROM debts ORDER BY id")
    suspend fun getAllOnce(): List<DebtEntity>

    @Query(
        """
        DELETE FROM debts
        WHERE id NOT IN (
            SELECT MIN(id)
            FROM debts
            GROUP BY personName, amount, reason, promisedDate, isPaid, paidAt, note
        )
        """
    )
    suspend fun deleteExactDuplicates(): Int

    @Delete
    suspend fun delete(debt: DebtEntity)

    @Query("DELETE FROM debts")
    suspend fun deleteAll()
}
