package com.example.books.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.books.model.Book

@Composable
fun BookEditorDialog(
    initial: Book?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, author: String, isRead: Boolean) -> Unit,
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var author by remember(initial) { mutableStateOf(initial?.author.orEmpty()) }
    var isRead by remember(initial) { mutableStateOf(initial?.isRead ?: false) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text(if (initial == null) "Новая книга" else "Редактировать") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    enabled = !isSaving,
                    label = { Text("Название") },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    enabled = !isSaving,
                    label = { Text("Автор") },
                    singleLine = true,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isRead, enabled = !isSaving, onCheckedChange = { isRead = it })
                    Text("Прочитано")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSaving && title.isNotBlank() && author.isNotBlank(),
                onClick = { onSave(title, author, isRead) },
            ) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) { Text("Отмена") }
        },
    )
}
