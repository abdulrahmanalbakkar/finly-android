package com.finly.app.common

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.finly.app.R

object CategoryLocalizationHelper {
    private val defaultCategoryMap = mapOf(
        // Expense
        "Food" to R.string.category_food,
        "Transport" to R.string.category_transport,
        "Rent" to R.string.category_rent,
        "Bills" to R.string.category_bills,
        "Entertainment" to R.string.category_entertainment,
        "Shopping" to R.string.category_shopping,
        "Health" to R.string.category_health,
        "Education" to R.string.category_education,
        "General" to R.string.category_general,

        // Income
        "Salary" to R.string.category_salary,
        "Freelance" to R.string.category_freelance,
        "Business" to R.string.category_business,
        "Investment" to R.string.category_investment,
        "Gift" to R.string.category_gift,
        "Other" to R.string.category_other
    )

    fun getLocalizedResource(originalName: String): Int? {
        return defaultCategoryMap[originalName]
    }
}

@Composable
fun getLocalizedCategoryName(originalName: String): String {
    val resId = CategoryLocalizationHelper.getLocalizedResource(originalName)
    return if (resId != null) {
        stringResource(resId)
    } else {
        originalName
    }
}
