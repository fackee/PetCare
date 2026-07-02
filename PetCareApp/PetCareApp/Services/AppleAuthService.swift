//
//  AppleAuthService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import AuthenticationServices
import Combine

/// Apple登录服务 - 处理Apple Sign In集成
@MainActor
class AppleAuthService: NSObject, ObservableObject {
    static let shared = AppleAuthService()
    
    // MARK: - Published Properties
    @Published var isSigningIn = false
    @Published var errorMessage: String?
    
    // MARK: - Private Properties
    private var currentNonce: String?
    private var completionHandler: ((Result<AppleAuthResult, Error>) -> Void)?
    
    // MARK: - Initialization
    private override init() {
        super.init()
    }
    
    // MARK: - Public Methods
    
    /// 开始Apple登录流程
    func signInWithApple() async throws -> AppleAuthResult {
        return try await withCheckedThrowingContinuation { continuation in
            self.completionHandler = { result in
                continuation.resume(with: result)
            }
            
            self.performAppleSignIn()
        }
    }
    
    // MARK: - Private Methods
    
    private func performAppleSignIn() {
        let nonce = randomNonceString()
        currentNonce = nonce
        
        let appleIDProvider = ASAuthorizationAppleIDProvider()
        let request = appleIDProvider.createRequest()
        request.requestedScopes = [.fullName, .email]
        request.nonce = sha256(nonce)
        
        let authorizationController = ASAuthorizationController(authorizationRequests: [request])
        authorizationController.delegate = self
        authorizationController.presentationContextProvider = self
        authorizationController.performRequests()
    }
    
    private func randomNonceString(length: Int = 32) -> String {
        precondition(length > 0)
        let charset: [Character] = Array("0123456789ABCDEFGHIJKLMNOPQRSTUVXYZabcdefghijklmnopqrstuvwxyz-._")
        var result = ""
        var remainingLength = length
        
        while remainingLength > 0 {
            let randoms: [UInt8] = (0 ..< 16).map { _ in
                var random: UInt8 = 0
                let errorCode = SecRandomCopyBytes(kSecRandomDefault, 1, &random)
                if errorCode != errSecSuccess {
                    fatalError("Unable to generate nonce. SecRandomCopyBytes failed with OSStatus \(errorCode)")
                }
                return random
            }
            
            randoms.forEach { random in
                if remainingLength == 0 {
                    return
                }
                
                if random < charset.count {
                    result.append(charset[Int(random)])
                    remainingLength -= 1
                }
            }
        }
        
        return result
    }
    
    private func sha256(_ input: String) -> String {
        let inputData = Data(input.utf8)
        let hashedData = SHA256.hash(data: inputData)
        let hashString = hashedData.compactMap {
            String(format: "%02x", $0)
        }.joined()
        
        return hashString
    }
}

// MARK: - ASAuthorizationControllerDelegate
extension AppleAuthService: ASAuthorizationControllerDelegate {
    func authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization authorization: ASAuthorization) {
        if let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential {
            guard let nonce = currentNonce else {
                completionHandler?(.failure(AppleAuthError.invalidNonce))
                return
            }
            
            guard let appleIDToken = appleIDCredential.identityToken else {
                completionHandler?(.failure(AppleAuthError.invalidToken))
                return
            }
            
            guard let idTokenString = String(data: appleIDToken, encoding: .utf8) else {
                completionHandler?(.failure(AppleAuthError.tokenConversionFailed))
                return
            }
            
            let result = AppleAuthResult(
                identityToken: idTokenString,
                authorizationCode: appleIDCredential.authorizationCode != nil ? String(data: appleIDCredential.authorizationCode!, encoding: .utf8) : nil,
                user: appleIDCredential.user,
                fullName: appleIDCredential.fullName,
                email: appleIDCredential.email
            )
            
            completionHandler?(.success(result))
        }
    }
    
    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        completionHandler?(.failure(error))
    }
}

// MARK: - ASAuthorizationControllerPresentationContextProviding
extension AppleAuthService: ASAuthorizationControllerPresentationContextProviding {
    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        guard let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene,
              let window = windowScene.windows.first else {
            fatalError("No window found")
        }
        return window
    }
}

// MARK: - Supporting Types
struct AppleAuthResult {
    let identityToken: String
    let authorizationCode: String?
    let user: String
    let fullName: PersonNameComponents?
    let email: String?
}

enum AppleAuthError: LocalizedError {
    case invalidNonce
    case invalidToken
    case tokenConversionFailed
    
    var errorDescription: String? {
        switch self {
        case .invalidNonce:
            return "无效的nonce"
        case .invalidToken:
            return "无效的token"
        case .tokenConversionFailed:
            return "Token转换失败"
        }
    }
}

// MARK: - SHA256 Extension
import CryptoKit

private func SHA256(data: Data) -> SHA256Digest {
    return SHA256.hash(data: data)
}
