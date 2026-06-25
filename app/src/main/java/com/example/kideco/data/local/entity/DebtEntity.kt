package com.example.kideco.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val personName: String,
    val amount: Double,
    val reason: String,
    val promisedDate: Long,
    val isPaid: Boolean = false,
    val paidAt: Long? = null,
    val note: String? = null
)
