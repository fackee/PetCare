//
//  AppCoordinator.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import Combine

@MainActor
class AppCoordinator: ObservableObject {
    @Published var currentView: AppView = .onboarding
    
    private let authService = AuthService.shared
    private var cancellables = Set<AnyCancellable>()
    
    init() {
        // 监听认证状态变化
        authService.$isAuthenticated
            .sink { [weak self] isAuthenticated in
                if isAuthenticated {
                    self?.currentView = .main
                } else {
                    self?.currentView = .onboarding
                }
            }
            .store(in: &cancellables)
        
        // 检查是否已完成引导和认证
        checkInitialState()
    }
    
    private func checkInitialState() {
        let hasCompletedOnboarding = UserDefaults.standard.bool(forKey: "hasCompletedOnboarding")
        let isAuthenticated = authService.isAuthenticated
        
        if hasCompletedOnboarding && isAuthenticated {
            currentView = .main
        } else {
            currentView = .onboarding
        }
    }
    
    enum AppView {
        case onboarding
        case main
        case chat
    }
    
    func showOnboarding() {
        currentView = .onboarding
    }
    
    func showMain() {
        currentView = .main
    }
    
    func completeOnboarding() {
        // 保存引导完成状态
        UserDefaults.standard.set(true, forKey: "hasCompletedOnboarding")
        // 认证状态变化会自动触发视图切换
    }
    
    func showChat() {
        currentView = .chat
    }
}
