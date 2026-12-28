package com.example.books.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.books.model.BooksSortOrder
import com.example.books.model.BooksUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(
    state: BooksUiState,
    onEvent: (BooksUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Bookshelf") },
                actions = {
                    TextButton(
                        enabled = !state.isSyncing && !state.isMutating,
                        onClick = { onEvent(BooksUiEvent.Refresh) },
                    ) { Text("Sync") }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onEvent(BooksUiEvent.OpenCreateDialog) }) {
                Text("+")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            if (state.isSyncing || state.isMutating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            state.errorMessage?.let { err ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(err, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onEvent(BooksUiEvent.Refresh) }) { Text("Повтор") }
                    TextButton(onClick = { onEvent(BooksUiEvent.ClearError) }) { Text("OK") }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = state.onlyUnread,
                    onClick = { onEvent(BooksUiEvent.ToggleOnlyUnread(!state.onlyUnread)) },
                    label = { Text("Непрочитанные") },
                )
                FilterChip(
                    selected = state.sortOrder == BooksSortOrder.TITLE_ASC,
                    onClick = {
                        val next = if (state.sortOrder == BooksSortOrder.TITLE_ASC) {
                            BooksSortOrder.CREATED_DESC
                        } else {
                            BooksSortOrder.TITLE_ASC
                        }
                        onEvent(BooksUiEvent.ChangeSortOrder(next))
                    },
                    label = { Text("По названию") },
                )
                FilterChip(
                    selected = state.sortOrder == BooksSortOrder.AUTHOR_ASC,
                    onClick = {
                        val next = if (state.sortOrder == BooksSortOrder.AUTHOR_ASC) {
                            BooksSortOrder.CREATED_DESC
                        } else {
                            BooksSortOrder.AUTHOR_ASC
                        }
                        onEvent(BooksUiEvent.ChangeSortOrder(next))
                    },
                    label = { Text("По автору") },
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.books, key = { it.localId }) { book ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = book.isRead,
                            enabled = !state.isMutating,
                            onCheckedChange = { onEvent(BooksUiEvent.ToggleRead(book)) },
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(book.title, style = MaterialTheme.typography.titleMedium)
                            Text(book.author, style = MaterialTheme.typography.bodyMedium)
                            if (book.isPendingSync) {
                                Text("Ожидает синк", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        IconButton(
                            enabled = !state.isMutating,
                            onClick = { onEvent(BooksUiEvent.OpenEditDialog(book)) },
                        ) { Text("Edit") }
                        IconButton(
                            enabled = !state.isMutating,
                            onClick = { onEvent(BooksUiEvent.DeleteBook(book)) },
                        ) { Text("Del") }
                    }
                }
            }
        }
    }

    if (state.isEditorOpen) {
        BookEditorDialog(
            initial = state.editingBook,
            isSaving = state.isMutating,
            onDismiss = { onEvent(BooksUiEvent.DismissDialog) },
            onSave = { title, author, isRead ->
                onEvent(BooksUiEvent.SaveBook(title, author, isRead))
            },
        )
    }
}
