//
//  AppleSignInButton.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import AuthenticationServices

/// 自定义Apple登录按钮组件 - 与 OnboardingButton 样式一致
struct AppleSignInButton: View {
    let onRequest: (ASAuthorizationAppleIDRequest) -> Void
    let onCompletion: (Result<ASAuthorization, Error>) -> Void
    let isLoading: Bool
    let title: String
    
    init(
        title: String = "Sign in with Apple",
        onRequest: @escaping (ASAuthorizationAppleIDRequest) -> Void,
        onCompletion: @escaping (Result<ASAuthorization, Error>) -> Void,
        isLoading: Bool = false
    ) {
        self.title = title
        self.onRequest = onRequest
        self.onCompletion = onCompletion
        self.isLoading = isLoading
    }
    
    var body: some View {
        // 自定义外观（与 OnboardingButton 一致）
        HStack(spacing: 12) {
            // Apple Logo
            Image(systemName: "apple.logo")
                .font(.system(size: 24, weight: .medium))
                .foregroundColor(.white)
            
            // 左侧文字
            Text(title)
                .font(.system(size: 22, weight: .semibold))
                .foregroundColor(.white)
            
            Spacer()
            
            // 右侧渐变箭头或加载指示器
            if isLoading {
                ProgressView()
                    .progressViewStyle(CircularProgressViewStyle(tint: .white))
                    .scaleEffect(0.8)
            } else {
                AppleSignInArrowIndicator()
            }
        }
        .padding(.horizontal, 24)
        .frame(height: 82)
        .frame(maxWidth: .infinity)
        .background(Color.appBackgroundSecondary)
        .cornerRadius(28)
        .overlay(
            // Apple 官方登录按钮覆盖在最上层（用于触发登录流程）
            SignInWithAppleButton(
                onRequest: onRequest,
                onCompletion: onCompletion
            )
            .signInWithAppleButtonStyle(.white)
            .frame(height: 82)
            .cornerRadius(28)
            //.blendMode(.overlay)
            .opacity(0.1) // 最小可点击透明度
            //.disabled(isLoading)
        )
    }
}

// MARK: - 箭头指示器（带动画）
private struct AppleSignInArrowIndicator: View {
    @State private var animationPhase: Int = 0
    
    private let timer = Timer.publish(every: 0.4, on: .main, in: .common).autoconnect()
    
    var body: some View {
        HStack(spacing: 2) {
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(Color.white.opacity(opacityForArrow(index: 0)))
            
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(Color.white.opacity(opacityForArrow(index: 1)))
            
            Image(systemName: "chevron.right")
                .font(.system(size: 14, weight: .bold))
                .foregroundColor(Color.white.opacity(opacityForArrow(index: 2)))
        }
        .onReceive(timer) { _ in
            withAnimation(.easeInOut(duration: 0.3)) {
                animationPhase = (animationPhase + 1) % 4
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

/// Apple登录按钮样式扩展
extension AppleSignInButton {
    
    /// 黑色样式（默认）- 与 OnboardingButton 一致
    static func black(
        title: String = "Continue with Apple",
        onRequest: @escaping (ASAuthorizationAppleIDRequest) -> Void,
        onCompletion: @escaping (Result<ASAuthorization, Error>) -> Void,
        isLoading: Bool = false
    ) -> AppleSignInButton {
        AppleSignInButton(
            title: title,
            onRequest: onRequest,
            onCompletion: onCompletion,
            isLoading: isLoading
        )
    }
}

// MARK: - Preview
#Preview {
    VStack(spacing: 20) {
        AppleSignInButton.black(
            onRequest: { _ in },
            onCompletion: { _ in }
        )
        
        AppleSignInButton.black(
            title: "Continue with Apple",
            onRequest: { _ in },
            onCompletion: { _ in }
        )
        
        AppleSignInButton.black(
            onRequest: { _ in },
            onCompletion: { _ in },
            isLoading: true
        )
        
        // 对比 OnboardingButton
        OnboardingButton.next(action: {})
    }
    .padding(.horizontal, 24)
    .background(Color.gray.opacity(0.1))
}
