//
//  ContentView.swift
//  iosApp
//
//  Created by ade on 16.11.2026.
//

import SwiftUI
import SharedLogic

struct ContentView: View {
    let text = Greeting().greet()
    var body: some View {
        VStack {
            Image(systemName: "globe")
                .imageScale(.large)
                .foregroundStyle(.tint)
            Text(text)
        }
        .padding()
    }
}

#Preview {
    ContentView()
}
