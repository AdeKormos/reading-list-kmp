package com.adelina.readinglist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.adelina.readinglist.books.BookListScreen
import com.adelina.readinglist.books.BookListViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val repository = (application as ReadingListApplication).repository

        setContent {
            val viewModel: BookListViewModel = viewModel { BookListViewModel(repository) }
            MaterialTheme {
                BookListScreen(viewModel)
            }
        }
    }
}