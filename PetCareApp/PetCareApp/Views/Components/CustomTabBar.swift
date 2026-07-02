//
//  CustomTabBar.swift
//  PetCareApp
//
//  Created on 2025/12/11.
//

import SwiftUI

/// 底部导航栏选项
enum TabItem: Int, CaseIterable {
    case home = 0
    case diagnosis = 1
    case profile = 2
    
    var icon: String {
        switch self {
        case .home:
            return "square.grid.2x2.fill"
        case .diagnosis:
            return "stethoscope"
        case .profile:
            return "person.fill"
        }
    }
    
    var title: String {
        switch self {
        case .home:
            return "首页"
        case .diagnosis:
            return "问诊"
        case .profile:
            return "我的"
        }
    }
}

/// 自定义底部导航栏
struct CustomTabBar: View {
    @Binding var selectedTab: TabItem
    
    var body: some View {
        HStack(spacing: 0) {
            ForEach(TabItem.allCases, id: \.rawValue) { tab in
                TabBarButton(
                    tab: tab,
                    isSelected: selectedTab == tab
                ) {
                    withAnimation(.spring(response: 0.3, dampingFraction: 0.7)) {
                        selectedTab = tab
                    }
                }
            }
        }
        .frame(height: 42)
        .padding(.horizontal, 40)
        .padding(.top, 20)
        .padding(.bottom, 10)
        .background(
            RoundedRectangle(cornerRadius: 32)
                .fill(Color.appBackgroundSecondary)
                .ignoresSafeArea(edges: .bottom)
        )
    }
}

/// 单个 Tab 按钮
private struct TabBarButton: View {
    let tab: TabItem
    let isSelected: Bool
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            VStack(spacing: 4) {
                Image(systemName: tab.icon)
                    .font(.system(size: 24, weight: isSelected ? .semibold : .regular))
                    .foregroundColor(isSelected ? .white : .gray)
            }
            .frame(maxWidth: .infinity)
            .padding(.vertical, 8)
        }
        .buttonStyle(PlainButtonStyle())
    }
}

// MARK: - Preview
#Preview {
    struct PreviewWrapper: View {
        @State private var selectedTab: TabItem = .home
        
        var body: some View {
            VStack {
                Spacer()
                CustomTabBar(selectedTab: $selectedTab)
            }
            .background(Color.gray.opacity(0.1))
        }
    }
    
    return PreviewWrapper()
}
