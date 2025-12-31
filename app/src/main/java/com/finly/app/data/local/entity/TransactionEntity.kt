package com.finly.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.finly.app.domain.model.Transaction
import com.finly.app.domain.model.TransactionType

/**
 * Room entity representing a transaction in the database.
 *
 * This is the data layer representation. The [TransactionType] enum
 * is stored as a String for SQLite compatibility.
 *
 * @property id Auto-generated primary key.
 * @property title Transaction description/title.
 * @property amount Monetary value (always positive).
 * @property date Unix timestamp in milliseconds.
 * @property type Transaction type stored as "INCOME" or "EXPENSE".
 * @property category Category name this transaction belongs to.
 * @property currencyCode ISO 4217 currency code.
 * @property isDeleted Whether this transaction is soft-deleted (in trash).
 */
@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val date: Long,
    val type: String,
    val category: String,
    @ColumnInfo(name = "currency_code", defaultValue = "USD")
    val currencyCode: String = "USD",
    @ColumnInfo(name = "is_deleted", defaultValue = "0")
    val isDeleted: Boolean = false
)

/**
 * Converts a database entity to a domain model.
 * Parses the type string back to [TransactionType] enum.
 */
fun TransactionEntity.toDomain(): Transaction {
    return Transaction(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = TransactionType.valueOf(type),
        category = category,
        currencyCode = currencyCode,
        isDeleted = isDeleted
    )
}

/**
 * Converts a domain model to a database entity.
 * Serializes the type enum to its string name.
 */
fun Transaction.toEntity(): TransactionEntity {
    return TransactionEntity(
        id = id,
        title = title,
        amount = amount,
        date = date,
        type = type.name,
        category = category,
        currencyCode = currencyCode,
        isDeleted = isDeleted
    )
}