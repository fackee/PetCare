//
//  MainTabView.swift
//  PetCareApp
//
//  Created on 2025/12/11.
//

import SwiftUI

/// 主页面（包含底部导航栏）
struct MainTabView: View {
    @State private var selectedTab: TabItem = .home
    
    var body: some View {
        ZStack(alignment: .bottom) {
            // 内容区域
            Group {
                switch selectedTab {
                case .home:
                    HomeView()
                case .diagnosis:
                    AIVetChatView()
                case .profile:
                    PetProfileView()
                }
            }
            
            // 自定义底部导航栏
            CustomTabBar(selectedTab: $selectedTab)
        }
        .ignoresSafeArea(.keyboard)
    }
}

// MARK: - 搜索页面占位
struct SearchView: View {
    var body: some View {
        NavigationView {
            VStack(spacing: 20) {
                Image(systemName: "magnifyingglass")
                    .font(.system(size: 60))
                    .foregroundColor(.gray)
                
                Text("搜索")
                    .font(.title)
                    .fontWeight(.bold)
                
                Text("搜索功能开发中...")
                    .font(.body)
                    .foregroundColor(.gray)
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
            .background(Color.white)
            .navigationBarHidden(true)
        }
    }
}

// MARK: - Preview
#Preview {
    MainTabView()
}
