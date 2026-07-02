//
//  AuthenticatedRequest.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 带认证的网络请求扩展
extension NetworkManager {
    
    /// 发送带认证头的请求
    func authenticatedRequest<T: Codable>(
        endpoint: String,
        method: HTTPMethod = .GET,
        body: Data? = nil,
        headers: [String: String] = [:],
        responseType: T.Type
    ) async throws -> T {
        var authHeaders = headers
        
        // 添加认证头
        if let accessToken = await AuthService.shared.getAccessToken() {
            authHeaders["Authorization"] = "Bearer \(accessToken)"
        }
        
        return try await request(
            endpoint: endpoint,
            method: method,
            body: body,
            headers: authHeaders,
            responseType: responseType
        )
    }
    
    /// 发送带认证头的请求（自动处理token刷新）
    func authenticatedRequestWithRefresh<T: Codable>(
        endpoint: String,
        method: HTTPMethod = .GET,
        body: Data? = nil,
        headers: [String: String] = [:],
        responseType: T.Type
    ) async throws -> T {
        do {
            // 尝试发送带认证的请求
            return try await authenticatedRequest(
                endpoint: endpoint,
                method: method,
                body: body,
                headers: headers,
                responseType: responseType
            )
        } catch NetworkError.httpError(401) {
            // Token过期，尝试刷新
            do {
                _ = try await AuthService.shared.refreshToken()
                // 刷新成功后重试请求
                return try await authenticatedRequest(
                    endpoint: endpoint,
                    method: method,
                    body: body,
                    headers: headers,
                    responseType: responseType
                )
            } catch {
                // 刷新失败，用户需要重新登录
                await AuthService.shared.logout()
                throw AuthError.tokenRefreshFailed("Token已过期，请重新登录")
            }
        }
    }
}
