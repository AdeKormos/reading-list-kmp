//
//  iosAppApp.swift
//  iosApp
//
//  Created by ade on 16.11.2026.
//

import SwiftUI
import SharedLogic

@MainActor
@main
struct iosAppApp: App {
    
    @State private var viewModel = BookListViewModel(repository: Self.makeRepository())
    
    var body: some Scene {
        WindowGroup {
            BookListView(viewModel: viewModel)
        }
    }
    
    static func makeRepository() -> BookRepository {
        let client = BookApiKt.createHttpClient()
        let api = BookApi(client: client, baseUrl: "http://localhost:8080")
        return BookRepository(api: api)
    }
    
}
