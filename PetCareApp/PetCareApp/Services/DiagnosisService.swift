//
//  DiagnosisService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 诊断服务 - 处理诊断会话和聊天的业务逻辑
@MainActor
class DiagnosisService: ObservableObject {
    static let shared = DiagnosisService()
    
    private let networkManager = NetworkManager.shared
    
    // MARK: - Initialization
    private init() {}
    
    // MARK: - Public Methods
    
    /// 创建诊断会话
    /// - Parameter petId: 宠物ID
    /// - Returns: 创建的会话响应
    func createSession() async throws -> DiagnosisSessionResponse {
        let response: APIResponse<DiagnosisSessionResponse> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions",
            method: .PUT,
            responseType: APIResponse<DiagnosisSessionResponse>.self
        )
        
        guard response.success, let session = response.data else {
            throw NetworkError.invalidResponse
        }
        
        return session
    }
    
    /// 获取宠物的诊断会话列表
    /// - Parameter petId: 宠物ID
    /// - Returns: 会话列表
    func getPetSessions(petId: Int64) async throws -> [DiagnosisSessionResponse] {
        let response: APIResponse<[DiagnosisSessionResponse]> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions/\(petId)",
            method: .GET,
            responseType: APIResponse<[DiagnosisSessionResponse]>.self
        )
        
        guard response.success, let sessions = response.data else {
            throw NetworkError.invalidResponse
        }
        
        return sessions
    }
    
    /// 根据会话ID获取会话详情
    /// - Parameter sessionId: 会话ID
    /// - Returns: 会话详情
    func getSessionById(sessionId: String) async throws -> DiagnosisSessionResponse {
        let response: APIResponse<DiagnosisSessionResponse> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions/\(sessionId)",
            method: .GET,
            responseType: APIResponse<DiagnosisSessionResponse>.self
        )
        
        guard response.success, let session = response.data else {
            throw NetworkError.invalidResponse
        }
        
        return session
    }
    
    /// 获取会话的聊天记录
    /// - Parameter sessionId: 会话ID
    /// - Returns: 聊天记录列表
    func getSessionChats(sessionId: String) async throws -> [ChatMessageResponse] {
        let response: APIResponse<[ChatMessageResponse]> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions/\(sessionId)/chats",
            method: .GET,
            responseType: APIResponse<[ChatMessageResponse]>.self
        )
        
        guard response.success, let chats = response.data else {
            throw NetworkError.invalidResponse
        }
        
        return chats
    }
    
    /// 完成会话
    /// - Parameters:
    ///   - sessionId: 会话ID
    ///   - summary: 诊断总结（可选）
    func completeSession(sessionId: String, summary: String? = nil) async throws {
        var endpoint = "/diagnosis/sessions/\(sessionId)/complete"
        if let summary = summary {
            endpoint += "?summary=\(summary.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? summary)"
        }
        
        let response: APIResponse<DiagnosisSessionResponse> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: endpoint,
            method: .PUT,
            responseType: APIResponse<DiagnosisSessionResponse>.self
        )
        
        guard response.success else {
            throw NetworkError.invalidResponse
        }
    }
    
    /// 取消会话
    /// - Parameter sessionId: 会话ID
    func cancelSession(sessionId: String) async throws {
        let response: APIResponse<DiagnosisSessionResponse> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions/\(sessionId)/cancel",
            method: .PUT,
            responseType: APIResponse<DiagnosisSessionResponse>.self
        )
        
        guard response.success else {
            throw NetworkError.invalidResponse
        }
    }
    
    /// 删除会话
    /// - Parameter sessionId: 会话ID
    func deleteSession(sessionId: String) async throws {
        let response: APIResponse<EmptyResponse> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/diagnosis/sessions/\(sessionId)",
            method: .DELETE,
            responseType: APIResponse<EmptyResponse>.self
        )
        
        guard response.success else {
            throw NetworkError.invalidResponse
        }
    }
}

