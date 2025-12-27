package com.finly.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.finly.app.domain.model.Category
import com.finly.app.domain.model.TransactionType

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val type: String, // Saved as "INCOME" or "EXPENSE"
    val isDefault: Boolean = false,
    val sortOrder: Int = 0
)

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        type = TransactionType.valueOf(type),
        isDefault = isDefault,
        sortOrder = sortOrder
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        type = type.name,
        isDefault = isDefault,
        sortOrder = sortOrder
    )
}