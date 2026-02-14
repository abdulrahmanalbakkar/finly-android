package com.finly.app.presentation.deleted_items

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.finly.app.R
import com.finly.app.domain.model.Transaction
import com.finly.app.presentation.components.DragValue
import com.finly.app.presentation.components.SwipeActions
import com.finly.app.presentation.components.SwipeHintDirection
import com.finly.app.presentation.components.SwipeableItemWrapper
import com.finly.app.presentation.components.TransactionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeletedItemsScreen(
    onNavigateUp: () -> Unit,
    viewModel: DeletedItemsViewModel = hiltViewModel()
) {
    val deletedTransactions by viewModel.deletedTransactions.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val showSwipeRestoreHint by viewModel.showSwipeRestoreHint.collectAsState()
    val selectedTransactionIds by viewModel.selectedTransactionIds.collectAsState()
    val context = LocalContext.current

    var showEmptyTrashDialog by rememberSaveable { mutableStateOf(false) }
    var showRestoreAllDialog by rememberSaveable { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }
    var revealedTransactionId by rememberSaveable { mutableStateOf<Int?>(null) }
    
    // Derived state for selection mode
    val isSelectionMode = selectedTransactionIds.isNotEmpty()

    // Handle back press to clear selection
    androidx.activity.compose.BackHandler(enabled = isSelectionMode) {
        viewModel.clearSelection()
    }

    // Show toast for action messages
    LaunchedEffect(actionMessage) {
        actionMessage?.let { message ->
            val toastMessage = when (message) {
                "transaction_restored" -> context.getString(R.string.transaction_restored)
                "transaction_deleted_permanently" -> context.getString(R.string.transaction_deleted_permanently)
                "all_items_deleted" -> context.getString(R.string.all_items_deleted)
                "all_items_restored" -> context.getString(R.string.all_items_restored)
                else -> message
            }
            Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
            viewModel.clearActionMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                     Text(
                        if (isSelectionMode) "${selectedTransactionIds.size}" 
                        else stringResource(R.string.deleted_items_title)
                     ) 
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSelectionMode) {
                            viewModel.clearSelection()
                        } else {
                            onNavigateUp()
                        }
                    }) {
                        Icon(
                            imageVector = if (isSelectionMode) Icons.Default.Close else Icons.Default.ArrowBack,
                            contentDescription = stringResource(if (isSelectionMode) R.string.close else R.string.back),
                            modifier = if (isSelectionMode) Modifier else Modifier.scale(
                                if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f,
                                1f
                            )
                        )
                    }
                },
                actions = {
                    if (isSelectionMode) {
                        // Restore Selected button
                        IconButton(onClick = { showRestoreAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.restore)
                            )
                        }
                        // Delete Selected button
                        IconButton(onClick = { showEmptyTrashDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.delete_permanently)
                            )
                        }
                    } else if (deletedTransactions.isNotEmpty()) {
                        // Restore All button
                        IconButton(onClick = { showRestoreAllDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = stringResource(R.string.restore_all)
                            )
                        }
                        // Empty Trash button
                        IconButton(onClick = { showEmptyTrashDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = stringResource(R.string.empty_trash)
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (deletedTransactions.isEmpty()) {
                // Empty state
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.padding(bottom = 16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = stringResource(R.string.deleted_items_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 600.dp)
                        .padding(paddingValues)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item { Spacer(modifier = Modifier.height(8.dp)) }

                    itemsIndexed(
                        items = deletedTransactions,
                        key = { _, transaction -> transaction.id }
                    ) { index, transaction ->
                        val isFirstItem = index == 0
                        val isSelected = selectedTransactionIds.contains(transaction.id)

                        SwipeableItemWrapper(
                            modifier = Modifier.animateItem().padding(vertical = 4.dp),
                            rightAction = SwipeActions.restore(
                                onRestore = { viewModel.restoreTransaction(transaction) }
                            ),
                            leftAction = SwipeActions.delete(
                                onDelete = { transactionToDelete = transaction },
                                confirmDismiss = false // Show dialog first
                            ),
                            showSwipeHint = showSwipeRestoreHint && isFirstItem && !isSelectionMode,
                            hintDirection = SwipeHintDirection.BOTH,
                            onHintShown = viewModel::onSwipeRestoreHintShown,
                            onRevealStateChanged = { state ->
                                if (state == DragValue.Start || state == DragValue.End) {
                                     revealedTransactionId = transaction.id
                                } else if (state == DragValue.Center && revealedTransactionId == transaction.id) {
                                     revealedTransactionId = null
                                }
                            },
                            forceClose = (revealedTransactionId != null && revealedTransactionId != transaction.id) || isSelectionMode,
                            enabled = !isSelectionMode
                        ) {
                            TransactionCard(
                                transaction = transaction,
                                isSelected = isSelected,
                                onClick = {
                                    if (isSelectionMode) {
                                        viewModel.toggleSelection(transaction.id)
                                    }
                                },
                                onLongClick = {
                                    viewModel.toggleSelection(transaction.id)
                                }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    // Confirmation Dialogs
    
    // Empty Trash / Delete Selected Dialog
    if (showEmptyTrashDialog) {
        val isMultiSelect = selectedTransactionIds.isNotEmpty()
        AlertDialog(
            onDismissRequest = { showEmptyTrashDialog = false },
            title = { Text(stringResource(if (isMultiSelect) R.string.delete_permanently else R.string.empty_trash_confirm_title)) },
            text = { Text(stringResource(if (isMultiSelect) R.string.delete_selected_confirm_message else R.string.empty_trash_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isMultiSelect) {
                            viewModel.deleteSelectedPermanently()
                        } else {
                            viewModel.emptyTrash()
                        }
                        showEmptyTrashDialog = false
                    }
                ) {
                    Text(
                        stringResource(if (isMultiSelect) R.string.delete_permanently else R.string.empty_trash),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Restore All / Restore Selected Confirmation Dialog
    if (showRestoreAllDialog) {
        val isMultiSelect = selectedTransactionIds.isNotEmpty()
        AlertDialog(
            onDismissRequest = { showRestoreAllDialog = false },
            title = { Text(stringResource(if (isMultiSelect) R.string.restore else R.string.restore_all)) },
            text = { Text(stringResource(if (isMultiSelect) R.string.restore_selected_confirm_message else R.string.restore_all_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isMultiSelect) {
                            viewModel.restoreSelected()
                        } else {
                            viewModel.restoreAll()
                        }
                        showRestoreAllDialog = false
                    }
                ) {
                    Text(stringResource(if (isMultiSelect) R.string.restore else R.string.restore_all))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestoreAllDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    // Delete Permanently Confirmation Dialog (Single Item Swipe)
    transactionToDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text(stringResource(R.string.delete_permanently_confirm_title)) },
            text = { Text(stringResource(R.string.delete_permanently_confirm_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.permanentlyDeleteTransaction(transaction)
                        transactionToDelete = null
                    }
                ) {
                    Text(
                        stringResource(R.string.delete_permanently),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
