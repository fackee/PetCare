//
//  RegistrationService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit
import Combine
import AuthenticationServices

/// 注册服务 - 处理用户注册相关功能，可在多个场景复用
@MainActor
class RegistrationService: ObservableObject {
    static let shared = RegistrationService()
    
    // MARK: - Published Properties
    @Published var isLoading = false
    @Published var errorMessage: String?
    @Published var registrationState: RegistrationState = .idle
    
    // MARK: - Private Properties
    private let authService = AuthService.shared
    private let petService = PetService.shared
    private let imageUploadService = ImageUploadService.shared
    private let appleAuthService = AppleAuthService.shared
    
    // MARK: - Initialization
    private init() {}
    
    // MARK: - Public Methods
    
    /// 完成用户注册（带宠物信息和健康记录）
    /// - Parameters:
    ///   - pet: 宠物基础信息
    ///   - identityToken: Apple 身份 token
    ///   - authorizationCode: Apple 授权码（可选）
    ///   - vaccineName: 疫苗名称（可选）
    ///   - lastVaccinationDate: 最近疫苗时间（可选）
    ///   - dewormingType: 驱虫类型（可选）
    ///   - lastDewormingDate: 最近驱虫时间（可选）
    func registerUserWithPet(
        pet: Pet,
        identityToken: String,
        authorizationCode: String?,
        vaccineName: String? = nil,
        lastVaccinationDate: String? = nil,
        dewormingType: String? = nil,
        lastDewormingDate: String? = nil
    ) async throws -> AuthResponse {
        isLoading = true
        errorMessage = nil
        registrationState = .registering
        
        defer { 
            isLoading = false 
        }
        
        do {
            // 使用Apple登录注册，同时创建宠物
            let authResponse = try await authService.appleLoginRegister(
                identityToken: identityToken,
                authorizationCode: authorizationCode,
                petInfo: pet,
                vaccineName: vaccineName,
                lastVaccinationDate: lastVaccinationDate,
                dewormingType: dewormingType,
                lastDewormingDate: lastDewormingDate
            )
            
            registrationState = .completed
            return authResponse
            
        } catch {
            errorMessage = error.localizedDescription
            registrationState = .failed
            throw error
        }
    }
    
    /// 处理Apple登录结果（用于注册）
    /// - Parameters:
    ///   - result: Apple 授权结果
    ///   - pet: 宠物基础信息
    ///   - vaccineName: 疫苗名称（可选）
    ///   - lastVaccinationDate: 最近疫苗时间（可选）
    ///   - dewormingType: 驱虫类型（可选）
    ///   - lastDewormingDate: 最近驱虫时间（可选）
    func handleAppleSignInForRegistration(
        _ result: Result<ASAuthorization, Error>,
        pet: Pet,
        vaccineName: String? = nil,
        lastVaccinationDate: String? = nil,
        dewormingType: String? = nil,
        lastDewormingDate: String? = nil
    ) async throws -> AuthResponse {
        isLoading = true
        errorMessage = nil
        
        defer { isLoading = false }
        
        switch result {
        case .success(let authorization):
            return try await handleAppleAuthorization(
                authorization,
                pet: pet,
                vaccineName: vaccineName,
                lastVaccinationDate: lastVaccinationDate,
                dewormingType: dewormingType,
                lastDewormingDate: lastDewormingDate
            )
        case .failure(let error):
            errorMessage = error.localizedDescription
            throw error
        }
    }
    
    /// 验证注册信息
    func validateRegistrationInfo(_ pet: Pet) -> ValidationResult {
        var errors: [String] = []
        
        if pet.name.isEmpty {
            errors.append("宠物名称不能为空")
        }
        
        if pet.birthday?.isEmpty ?? true {
            errors.append("请选择宠物生日")
        }
        
        if pet.breed?.isEmpty ?? true {
            errors.append("请输入宠物品种")
        }
        
        return ValidationResult(
            isValid: errors.isEmpty,
            errors: errors
        )
    }
    
    /// 重置注册状态
    func resetRegistration() {
        registrationState = .idle
        errorMessage = nil
        isLoading = false
    }
    
    // MARK: - Private Methods
    
    /// 处理Apple授权结果
    private func handleAppleAuthorization(
        _ authorization: ASAuthorization,
        pet: Pet,
        vaccineName: String? = nil,
        lastVaccinationDate: String? = nil,
        dewormingType: String? = nil,
        lastDewormingDate: String? = nil
    ) async throws -> AuthResponse {
        guard let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential else {
            throw RegistrationError.invalidAppleCredential
        }
        
        // 获取身份token
        guard let identityToken = appleIDCredential.identityToken,
              let identityTokenString = String(data: identityToken, encoding: .utf8) else {
            throw RegistrationError.missingIdentityToken
        }
        
        // 获取授权码（可选）
        let authorizationCode: String?
        if let authCode = appleIDCredential.authorizationCode {
            authorizationCode = String(data: authCode, encoding: .utf8)
        } else {
            authorizationCode = nil
        }
        
        // 完成注册
        return try await registerUserWithPet(
            pet: pet,
            identityToken: identityTokenString,
            authorizationCode: authorizationCode,
            vaccineName: vaccineName,
            lastVaccinationDate: lastVaccinationDate,
            dewormingType: dewormingType,
            lastDewormingDate: lastDewormingDate
        )
    }
}

// MARK: - Registration State
enum RegistrationState {
    case idle
    case registering
    case completed
    case failed
}

// MARK: - Validation Result
struct ValidationResult {
    let isValid: Bool
    let errors: [String]
    
    var errorMessage: String? {
        return errors.isEmpty ? nil : errors.joined(separator: ", ")
    }
}

// MARK: - Registration Errors
enum RegistrationError: LocalizedError {
    case invalidAppleCredential
    case missingIdentityToken
    case registrationFailed(String)
    
    var errorDescription: String? {
        switch self {
        case .invalidAppleCredential:
            return "无法获取Apple登录凭据"
        case .missingIdentityToken:
            return "无法获取身份token"
        case .registrationFailed(let message):
            return "注册失败: \(message)"
        }
    }
}
