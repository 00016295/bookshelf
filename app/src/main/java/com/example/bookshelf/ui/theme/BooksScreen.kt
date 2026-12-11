package com.example.bookshelf.ui.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bookshelf.domain.Book
import com.example.bookshelf.domain.SortOrder
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete

@Composable
fun BooksRoute(viewModel: BooksViewModel = hiltViewModel()){
    val state by viewModel.state.collectAsStateWithLifecycle()
    BooksScreen(state = state , onIntent = viewModel::onIntent)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BooksScreen(state: BookState, onIntent: (BooksIntent) -> Unit){
    Scaffold(topBar = { TopAppBar(title = {Text("BookShelf")}) }) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AddBookForm(onAdd = {title,author -> onIntent(BooksIntent.AddBook(title,author)) })
            SettingsBar(state,onIntent)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(state.books, key = {it.id }) {book -> BookRow(book,onIntent) }
            }
        }
    }
}

@Composable
private fun AddBookForm(onAdd: (String, String)-> Unit){
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = title, onValueChange = {title = it },
            label = {Text("title *")} , singleLine = true , modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = author, onValueChange = {author = it},
            label = {Text ("author *")} , singleLine = true, modifier = Modifier.fillMaxWidth())
        Button(onClick = {onAdd(title , author);title = "";author = ""},
            enabled = title.isNotBlank()) { Text("Add")}
    }
}
@Composable
private fun SettingsBar(state: BookState,onIntent: (BooksIntent) -> Unit){
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.settings.sortOrder == SortOrder.BY_TITLE,
                onClick = {onIntent(BooksIntent.ChangeSort(SortOrder.BY_TITLE))},
                label = {Text("By Label")})
            FilterChip(selected = state.settings.sortOrder == SortOrder.BY_DATE,
                onClick = {onIntent(BooksIntent.ChangeSort(SortOrder.BY_DATE))},
                label = {Text("By Date")})
        }
        Row(verticalAlignment = Alignment.CenterVertically ) {
            Text("Hide read" , modifier = Modifier.weight(1f))
            Switch(checked = state.settings.hideRead,
                onCheckedChange = {onIntent(BooksIntent.ToggleHideRead(it))})
        }
    }
}
@Composable
private fun BookRow(book: Book , onIntent: (BooksIntent)->Unit ){
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = book.isRead,
            onCheckedChange = {onIntent(BooksIntent.ToggleRead(book.id,it))})
        Column(modifier = Modifier.weight(1f)) {
            Text(text = book.title,
                textDecoration = if(book.isRead) TextDecoration.LineThrough else null)
            if (book.author.isNotBlank()) Text(book.author)
        }
        IconButton(onClick = {onIntent(BooksIntent.DeleteBook(book.id)) }) {
            Icon(Icons.Default.Delete , contentDescription = "Delete")
        }
    }
}