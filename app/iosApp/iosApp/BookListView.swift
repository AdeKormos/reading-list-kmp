//
//  BookListView.swift
//  iosApp
//
//  Created by ade on 16.11.2026.
//

import SwiftUI
import SharedLogic

@MainActor
struct BookListView: View {
    let viewModel: BookListViewModel      // passed in by the app (step 5c)
    
    var body: some View {
        NavigationStack {
            content
                .navigationTitle("Reading list")
        }
        .task { await viewModel.load() }
    }
    
    @ViewBuilder
    private var content: some View {
        switch viewModel.state {
        case .loading:
            ProgressView()
        case .loaded(let books):
            if books.isEmpty {
                ContentUnavailableView {
                    Label("No books yet", systemImage: "books.vertical")
                }
            } else {
                List(books, id: \.id) { book in
                    VStack(alignment: .leading) {
                        Text(book.title).font(.headline)
                        Text(book.author).font(.subheadline).foregroundStyle(.secondary)
                        Text(book.status.name)
                    }
                }
                
            }
        case .failed(let message):
            ContentUnavailableView {
                Label("Couldn't load books", systemImage: "exclamationmark.triangle")
            } description: {
                Text(message).font(.body)
            } actions: {
                Button("Try again") {
                    Task { await viewModel.load() }
                }
            }
        }
    }
}
