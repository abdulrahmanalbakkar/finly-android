package com.finly.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val date: Long,
    val type: String, // Stored as String (e.g., "INCOME")
    val category: String
)

// Extension functions to map data between layers easily

fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = TransactionType.valueOf(type),
        category = category
    )
}

fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = type.name,
        category = category
    )
}