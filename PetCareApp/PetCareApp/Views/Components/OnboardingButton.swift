//
//  OnboardingButton.swift
//  PetCareApp
//
//  Created on 2025/12/11.
//

import SwiftUI

/// 引导页通用按钮组件
struct OnboardingButton: View {
    let title: String
    let action: () -> Void
    var isEnabled: Bool = true
    var isLoading: Bool = false
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 12) {
                // 左侧文字
                Text(title)
                    .font(.system(size: 20, weight: .semibold, design: .rounded))
                    .foregroundColor(.white)
                
                Spacer()
                
                // 右侧渐变箭头
                if isLoading {
                    ProgressView()
                        .progressViewStyle(CircularProgressViewStyle(tint: .white))
                        .scaleEffect(0.8)
                } else {
                    ArrowIndicator(isEnabled: isEnabled)
                }
            }
            .padding(.horizontal, 24)
            .frame(height: 82)
            .frame(maxWidth: .infinity)
            .background(isEnabled ? Color.appBackgroundSecondary : Color.loadingBackground)
            .cornerRadius(28)
        }
        .disabled(!isEnabled || isLoading)
    }
}

// MARK: - 箭头指示器（带动画）
private struct ArrowIndicator: View {
    var isEnabled: Bool = true
    @State private var animationPhase: Int = 0
    
    private let timer = Timer.publish(every: 0.4, on: .main, in: .common).autoconnect()
    
    var body: some View {
        HStack(spacing: 2) {
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(isEnabled ? Color.white.opacity(opacityForArrow(index: 0)) : Color.white.opacity(0.3))
            
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(isEnabled ? Color.white.opacity(opacityForArrow(index: 1)) : Color.white.opacity(0.3))
            
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(isEnabled ? Color.white.opacity(opacityForArrow(index: 2)) : Color.white.opacity(0.3))
        }
        .onReceive(timer) { _ in
            if isEnabled {
            withAnimation(.easeInOut(duration: 0.3)) {
                    animationPhase = (animationPhase + 1) % 4
                }
            }
        }
    }
    
    private func opacityForArrow(index: Int) -> Double {
        // 基础透明度
        let baseOpacity: [Double] = [0.3, 0.5, 0.7]
        // 高亮透明度
        let highlightOpacity: Double = 1.0
        
        // 当动画阶段与箭头索引匹配时高亮
        if animationPhase == index {
            return highlightOpacity
        } else if animationPhase == 3 {
            // 阶段3：全部恢复基础状态
            return baseOpacity[index]
        } else {
            return baseOpacity[index]
        }
    }
}

// MARK: - 便捷初始化方法
extension OnboardingButton {
    
    /// 下一步按钮
    static func next(action: @escaping () -> Void, isEnabled: Bool = true) -> OnboardingButton {
        OnboardingButton(title: "下一步", action: action, isEnabled: isEnabled)
    }
    
    /// 开始按钮
    static func start(action: @escaping () -> Void, isEnabled: Bool = true) -> OnboardingButton {
        OnboardingButton(title: "Start", action: action, isEnabled: isEnabled)
    }
    
    /// 完成按钮
    static func done(action: @escaping () -> Void, isEnabled: Bool = true) -> OnboardingButton {
        OnboardingButton(title: "Done", action: action, isEnabled: isEnabled)
    }
    
    /// 继续按钮
    static func continueButton(action: @escaping () -> Void, isEnabled: Bool = true) -> OnboardingButton {
        OnboardingButton(title: "Continue", action: action, isEnabled: isEnabled)
    }
}

// MARK: - Preview
#Preview {
    VStack(spacing: 20) {
        OnboardingButton(title: "Next", action: {})
        
        OnboardingButton.next(action: {})
        
        OnboardingButton.start(action: {})
        
        OnboardingButton(title: "Continue", action: {}, isEnabled: false)
        
        OnboardingButton(title: "Loading", action: {}, isLoading: true)
    }
    .padding(.horizontal, 24)
    .background(Color.gray.opacity(0.1))
}
