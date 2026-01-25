package com.finly.app.presentation.home.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.Modifier
import com.finly.app.domain.model.Transaction
import com.finly.app.presentation.components.SwipeActions
import com.finly.app.presentation.components.SwipeHintDirection
import com.finly.app.presentation.components.SwipeableItemWrapper
import com.finly.app.presentation.components.TransactionCard

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.transactionListItems(
    transactions: List<Transaction>,
    onTransactionClick: (Int) -> Unit,
    onDeleteTransaction: ((Transaction) -> Unit)? = null,
    onEditTransaction: ((Int) -> Unit)? = null,
    itemModifier: Modifier = Modifier,
    showSwipeHint: Boolean = false,
    onSwipeHintShown: () -> Unit = {},
    isSelectionMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onLongClick: (Int) -> Unit = {},
    onSelectionToggle: (Int) -> Unit = {}
) {
    itemsIndexed(
        items = transactions,
        key = { _, transaction -> transaction.id }
    ) { index, transaction ->
        val isFirstItem = index == 0
        val isSelected = selectedIds.contains(transaction.id)
        
        // Disable swipe actions in selection mode
        val canSwipe = !isSelectionMode && (onDeleteTransaction != null || onEditTransaction != null)
        
        if (canSwipe) {
            Box(modifier = itemModifier.animateItem()) {
                SwipeableItemWrapper(
                    leftAction = onDeleteTransaction?.let {
                        SwipeActions.delete(
                            onDelete = { it(transaction) }
                        )
                    },
                    rightAction = onEditTransaction?.let {
                        SwipeActions.edit(
                            onEdit = { it(transaction.id) }
                        )
                    },
                    showSwipeHint = showSwipeHint && isFirstItem,
                    hintDirection = SwipeHintDirection.BOTH,
                    onHintShown = onSwipeHintShown
                ) {
                    TransactionCard(
                        transaction = transaction,
                        isSelected = isSelected,
                        onClick = { onTransactionClick(transaction.id) },
                        onLongClick = { onLongClick(transaction.id) }
                    )
                }
            }
        } else {
            Box(modifier = itemModifier.animateItem()) {
                TransactionCard(
                    transaction = transaction,
                    isSelected = isSelected,
                    onClick = { 
                        if (isSelectionMode) {
                            onSelectionToggle(transaction.id)
                        } else {
                            onTransactionClick(transaction.id)
                        }
                    },
                    onLongClick = { onLongClick(transaction.id) }
                )
            }
        }
    }
}
