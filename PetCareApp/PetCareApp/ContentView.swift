//
//  ContentView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

struct ContentView: View {
    @StateObject private var coordinator = AppCoordinator()
    
    var body: some View {
        Group {
            switch coordinator.currentView {
            case .onboarding:
                OnboardingView()
            case .main:
                MainTabView()
            case .chat:
                AIVetChatView()
            }
        }
        .environmentObject(coordinator)
    }
}

#Preview {
    ContentView()
}
