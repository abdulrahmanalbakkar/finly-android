package com.finly.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType

/**
 * Room entity representing a category in the database.
 *
 * This is the data layer representation. The [TransactionType] enum
 * is stored as a String for SQLite compatibility.
 *
 * @property id Auto-generated primary key.
 * @property name Display name of the category.
 * @property type Category type stored as "INCOME" or "EXPENSE".
 * @property isDefault True for system-provided categories that can't be deleted.
 * @property sortOrder Display order position (lower values first).
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String,
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

/**
 * Converts a database entity to a domain model.
 * Parses the type string back to [TransactionType] enum.
 */
fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        type = TransactionType.valueOf(type),
        isDefault = isDefault,
        sortOrder = sortOrder
    )
}

/**
 * Converts a domain model to a database entity.
 * Serializes the type enum to its string name.
 */
fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        type = type.name,
        isDefault = isDefault,
        sortOrder = sortOrder
    )
}