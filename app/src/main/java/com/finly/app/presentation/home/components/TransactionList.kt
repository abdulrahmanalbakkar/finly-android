package com.finly.app.presentation.home.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.finly.app.domain.model.Transaction
import com.finly.app.presentation.components.DragValue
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
    onSelectionToggle: (Int) -> Unit = {},
    revealedTransactionId: Int? = null,
    revealedTransactionDirection: DragValue? = null,
    onRevealTransaction: (Int?, DragValue?) -> Unit = { _, _ -> }
) {
    itemsIndexed(
        items = transactions,
        key = { _, transaction -> transaction.id }
    ) { index, transaction ->
        val isFirstItem = index == 0
        val isSelected = selectedIds.contains(transaction.id)
        
        // Remember callback to avoid recreating on every recomposition
        val onRevealStateChanged = remember(transaction.id, revealedTransactionId) {
            { state: DragValue ->
                if (state == DragValue.Start || state == DragValue.End) {
                    onRevealTransaction(transaction.id, state)
                } else if (state == DragValue.Center && revealedTransactionId == transaction.id) {
                    onRevealTransaction(null, null)
                }
            }
        }
        
        // Shared transaction card composable to eliminate duplication
        val transactionCard = @Composable {
            TransactionCard(
                transaction = transaction,
                isSelected = isSelected,
                onClick = { 
                    if (revealedTransactionId != null) {
                        onRevealTransaction(null, null)
                    }
                    if (isSelectionMode) {
                        onSelectionToggle(transaction.id)
                    } else {
                        onTransactionClick(transaction.id)
                    }
                },
                onLongClick = { onLongClick(transaction.id) }
            )
        }
        
        Box(modifier = itemModifier.animateItem().padding(vertical = 4.dp)) {
            if (onDeleteTransaction != null || onEditTransaction != null) {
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
                    onHintShown = onSwipeHintShown,
                    onRevealStateChanged = onRevealStateChanged,
                    forceClose = revealedTransactionId != transaction.id,
                    initialState = if (revealedTransactionId == transaction.id && revealedTransactionDirection != null) revealedTransactionDirection else DragValue.Center,
                    enabled = !isSelectionMode
                ) {
                    transactionCard()
                }
            } else {
                transactionCard()
            }
        }
    }
}
