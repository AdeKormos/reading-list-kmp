package com.adelina.readinglist.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adelina.readinglist.model.Book
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface BookListUiState {
    data object Loading : BookListUiState
    data class Loaded(val books: List<Book>) : BookListUiState
    data class Failed(val message: String) : BookListUiState
}

class BookListViewModel(private val repository: BookRepository) : ViewModel() {

    private val _state = MutableStateFlow<BookListUiState>(BookListUiState.Loading)
    val state: StateFlow<BookListUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _state.value = BookListUiState.Loading
            _state.value = when (val result = repository.list()) {
                is BookResult.Success ->  BookListUiState.Loaded(result.value.items)
                is BookResult.Failure ->  BookListUiState.Failed(result.message)
                is BookResult.Invalid ->  BookListUiState.Failed("Something went wrong. Please try again.")
            }
        }
    }
}