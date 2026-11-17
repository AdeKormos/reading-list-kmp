package com.adelina.readinglist.books

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookStatus

@Composable
fun BookListScreen(viewModel: BookListViewModel) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    BookListContent(state, viewModel::load)
}

@Composable
fun BookListContent(state: BookListUiState, onRetry: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Reading list") })
        },
    ) { innerPadding ->
        when (state) {
            is BookListUiState.Loading -> BookListLoading(modifier = Modifier.padding(innerPadding))
            is BookListUiState.Loaded -> BookListLoaded(state.books, innerPadding, modifier = Modifier.padding(innerPadding))
            is BookListUiState.Failed -> BookListError(state.message, onRetry, modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun BookListLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun BookListEmpty(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        Text("No books yet", modifier = Modifier.align(Alignment.Center), style = MaterialTheme.typography.headlineMedium)
    }
}

@Composable
fun BookListLoaded(books: List<Book>, innerPadding: PaddingValues, modifier: Modifier = Modifier) {
    if (books.isEmpty()) {
        BookListEmpty(modifier)
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = innerPadding) {
            items(books, key = { it.id }) { book ->
                ListItem(
                    headlineContent = { Text(book.title) },
                    supportingContent = { Text(book.author) },
                    trailingContent = { Text(book.status.name, style = MaterialTheme.typography.labelMedium) },
                )
                HorizontalDivider()
            }
        }
    }
}


@Composable
fun BookListError(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            message,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.headlineMedium
        )
        Button(onClick = onRetry) { Text("Try again") }
    }
}

@Preview
@Composable
fun PreviewBookLoadedScreen() {
    val books = listOf(
        Book(1, "Dune", "Herbert", BookStatus.TO_READ),
        Book(2, "Before the Coffee Gets Cold", "Toshikazu Kawaguchi", status = BookStatus.FINISHED)
    )
    BookListContent(BookListUiState.Loaded(books)) {}
}

@Preview
@Composable
fun PreviewBookErrorScreen() {
    BookListContent(BookListUiState.Failed("Something went wrong")) {}
}

@Preview
@Composable
fun PreviewBookListEmptyScreen() {
    BookListContent(BookListUiState.Loaded(emptyList())) {}
}

@Preview
@Composable
fun PreviewBookLoadingScreen() {
    BookListContent(BookListUiState.Loading) {}
}



