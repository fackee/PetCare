//
//  AuthService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import Combine
import AuthenticationServices

/// 认证服务 - 处理用户登录、注册等认证相关操作
@MainActor
class AuthService: ObservableObject {
    static let shared = AuthService()
    
    // MARK: - Published Properties
    @Published var isAuthenticated = false
    @Published var currentUser: User?
    @Published var isLoading = false
    @Published var errorMessage: String?
    
    // MARK: - Private Properties
    private let networkManager = NetworkManager.shared
    private var cancellables = Set<AnyCancellable>()
    
    // Token存储
    private let tokenKey = "access_token"
    private let refreshTokenKey = "refresh_token"
    private let userIdKey = "user_id"
    
    // MARK: - Initialization
    private init() {
        // 检查本地存储的token
        checkStoredToken()
    }
    
    // MARK: - Public Methods
    
    /// 苹果登录注册
    /// - Parameters:
    ///   - identityToken: Apple 身份 token
    ///   - authorizationCode: Apple 授权码（可选）
    ///   - petInfo: 宠物基础信息
    ///   - vaccineName: 疫苗名称（可选）
    ///   - lastVaccinationDate: 最近疫苗时间（可选）
    ///   - dewormingType: 驱虫类型（可选）
    ///   - lastDewormingDate: 最近驱虫时间（可选）
    func appleLoginRegister(
        identityToken: String,
        authorizationCode: String?,
        petInfo: Pet,
        vaccineName: String? = nil,
        lastVaccinationDate: String? = nil,
        dewormingType: String? = nil,
        lastDewormingDate: String? = nil
    ) async throws -> AuthResponse {
        isLoading = true
        errorMessage = nil
        
        defer { isLoading = false }
        
        do {
            // 构建请求数据 - 使用后端 PetRegistrationRequest 格式
            let request = PetRegistrationRequest(
                identityToken: identityToken,
                authorizationCode: authorizationCode,
                petType: petInfo.petType,
                petName: petInfo.name,
                avatarUrl: petInfo.avatarUrl,
                birthday: petInfo.birthday,
                breed: petInfo.breed,
                gender: petInfo.gender,
                isSterilized: petInfo.isSterilized,
                vaccineName: vaccineName,
                lastVaccinationDate: lastVaccinationDate,
                dewormingType: dewormingType,
                lastDewormingDate: lastDewormingDate
            )
            
            // 发送网络请求
            let response: APIResponse<AuthResponse> = try await networkManager.request(
                endpoint: "/auth/apple/register",
                method: .POST,
                body: try JSONEncoder().encode(request),
                responseType: APIResponse<AuthResponse>.self
            )
            
            guard response.success, let authData = response.data else {
                throw AuthError.registrationFailed(response.message)
            }
            
            // 保存认证信息
            await saveAuthData(authData)
            
            return authData
            
        } catch {
            errorMessage = error.localizedDescription
            throw error
        }
    }
    
    /// 苹果登录（已注册用户）
    func appleLogin(
        identityToken: String,
        authorizationCode: String?
    ) async throws -> AuthResponse {
        isLoading = true
        errorMessage = nil
        
        defer { isLoading = false }
        
        do {
            // 构建请求数据
            let request = AppleAuthRequest(
                identityToken: identityToken,
                authorizationCode: authorizationCode
            )
            
            // 发送网络请求
            let response: APIResponse<AuthResponse> = try await networkManager.request(
                endpoint: "/auth/apple/login",
                method: .POST,
                body: try JSONEncoder().encode(request),
                responseType: APIResponse<AuthResponse>.self
            )
            
            guard response.success, let authData = response.data else {
                throw AuthError.loginFailed(response.message)
            }
            
            // 保存认证信息
            await saveAuthData(authData)
            
            return authData
            
        } catch {
            errorMessage = error.localizedDescription
            throw error
        }
    }
    
    /// 刷新Token
    func refreshToken() async throws -> AuthResponse {
        guard let refreshToken = getRefreshToken() else {
            throw AuthError.noRefreshToken
        }
        
        do {
            let response: APIResponse<AuthResponse> = try await networkManager.request(
                endpoint: "/auth/refresh?refresh_token=\(refreshToken)",
                method: .POST,
                responseType: APIResponse<AuthResponse>.self
            )
            
            guard response.success, let authData = response.data else {
                throw AuthError.tokenRefreshFailed(response.message)
            }
            
            // 保存新的认证信息
            await saveAuthData(authData)
            
            return authData
            
        } catch {
            // Token刷新失败，清除本地认证信息
            await logout()
            throw error
        }
    }
    
    /// 登出
    func logout() async {
        // 清除本地存储的认证信息
        UserDefaults.standard.removeObject(forKey: tokenKey)
        UserDefaults.standard.removeObject(forKey: refreshTokenKey)
        UserDefaults.standard.removeObject(forKey: userIdKey)
        
        // 更新状态
        isAuthenticated = false
        currentUser = nil
    }
    
    /// 获取当前访问Token
    func getAccessToken() -> String? {
        return UserDefaults.standard.string(forKey: tokenKey)
    }
    
    /// 获取刷新Token
    func getRefreshToken() -> String? {
        return UserDefaults.standard.string(forKey: refreshTokenKey)
    }
    
    // MARK: - Private Methods
    
    /// 保存认证数据
    private func saveAuthData(_ authData: AuthResponse) async {
        UserDefaults.standard.set(authData.accessToken, forKey: tokenKey)
        UserDefaults.standard.set(authData.refreshToken, forKey: refreshTokenKey)
        UserDefaults.standard.set(authData.userId, forKey: userIdKey)
        
        // 更新认证状态
        isAuthenticated = true
        
        // 这里可以添加获取用户详细信息的逻辑
        // currentUser = await fetchUserDetails(authData.userId)
    }
    
    /// 检查本地存储的Token
    private func checkStoredToken() {
        if let _ = getAccessToken() {
            isAuthenticated = true
            // 可以在这里验证token是否仍然有效
        }
    }
}

// MARK: - Auth Errors
enum AuthError: LocalizedError {
    case registrationFailed(String)
    case loginFailed(String)
    case tokenRefreshFailed(String)
    case noRefreshToken
    case invalidCredentials
    
    var errorDescription: String? {
        switch self {
        case .registrationFailed(let message):
            return "注册失败: \(message)"
        case .loginFailed(let message):
            return "登录失败: \(message)"
        case .tokenRefreshFailed(let message):
            return "Token刷新失败: \(message)"
        case .noRefreshToken:
            return "没有刷新Token"
        case .invalidCredentials:
            return "无效的认证信息"
        }
    }
}
