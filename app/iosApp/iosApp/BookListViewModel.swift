//
//  BookListViewModel.swift
//  iosApp
//
//  Created by ade on 16.11.2026.
//

import Foundation
import Observation
import SharedLogic

enum BookListState {
    case loading
    case loaded([CoreBook])
    case failed(message: String)
}

@MainActor
@Observable
final class BookListViewModel {
    private(set) var state: BookListState = .loading
    private let repository: BookRepository

    init(repository: BookRepository) {
        self.repository = repository
    }

    func load() async {
        state = .loading

        do {
            let result = try await repository.list(cursor: nil, limit: nil)

            switch result {
            case let success as BookResultSuccess<CoreBookPage>:
                if let page = success.value {
                    state = .loaded(page.items)
                } else {
                    state = .failed(message: "Unable to load books list")
                }
            case let failure as BookResultFailure:
                state = .failed(message: failure.message)
            default:
                state = .failed(message: "Something went wrong. Please try again.")
            }
        } catch {
            state = .failed(message: error.localizedDescription)
        }
    }
}
