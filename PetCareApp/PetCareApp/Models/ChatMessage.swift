//
//  ChatMessage.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

struct ChatMessage: Identifiable, Codable, Equatable {
    let id: String
    let content: String
    let isFromUser: Bool
    let timestamp: Date
    let isTyping: Bool
    let role: String?
    let messageType: String?
    
    // 用于兼容现有代码
    init(id: String = UUID().uuidString, content: String, isFromUser: Bool, isTyping: Bool = false, role: String? = nil, messageType: String? = nil, timestamp: Date = Date()) {
        self.id = id
        self.content = content
        self.isFromUser = isFromUser
        self.timestamp = timestamp
        self.isTyping = isTyping
        self.role = role
        self.messageType = messageType
    }
    
    /// 从 ChatMessageResponse 创建 ChatMessage
    init(from response: ChatMessageResponse) {
        self.id = response.id?.description ?? UUID().uuidString
        self.content = response.content
        self.isFromUser = response.role == ChatMessageResponse.Role.USER.rawValue
        self.timestamp = ChatMessage.parseDate(response.gmtCreate) ?? Date()
        self.isTyping = false
        self.role = response.role
        self.messageType = response.messageType
    }
    
    /// 解析日期字符串
    private static func parseDate(_ dateString: String?) -> Date? {
        guard let dateString = dateString else { return nil }
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return formatter.date(from: dateString) ?? ISO8601DateFormatter().date(from: dateString)
    }
    
    /// 实现Equatable
    static func == (lhs: ChatMessage, rhs: ChatMessage) -> Bool {
        return lhs.id == rhs.id
    }
}

// 聊天会话模型
struct ChatSession: Identifiable, Codable, Equatable {
    let id: String
    let sessionId: String
    var messages: [ChatMessage]
    let createdAt: Date
    var title: String
    var petId: Int64?
    var status: String?
    
    init(sessionId: String, title: String = "AI Vet Diagnosis", petId: Int64? = nil, status: String? = nil) {
        self.id = sessionId
        self.sessionId = sessionId
        self.messages = []
        self.createdAt = Date()
        self.title = title
        self.petId = petId
        self.status = status
    }
    
    /// 从 DiagnosisSessionResponse 创建 ChatSession
    init(from session: DiagnosisSessionResponse, petId: Int64? = nil) {
        self.id = session.sessionId
        self.sessionId = session.sessionId
        self.messages = []
        self.createdAt = ChatSession.parseDate(session.gmtCreate) ?? Date()
        self.title = session.title ?? "AI Vet Diagnosis"
        self.petId = petId
        self.status = session.status
    }
    
    /// 解析日期字符串
    private static func parseDate(_ dateString: String?) -> Date? {
        guard let dateString = dateString else { return nil }
        let formatter = ISO8601DateFormatter()
        formatter.formatOptions = [.withInternetDateTime, .withFractionalSeconds]
        return formatter.date(from: dateString) ?? ISO8601DateFormatter().date(from: dateString)
    }
    
    // 实现Equatable协议
    static func == (lhs: ChatSession, rhs: ChatSession) -> Bool {
        return lhs.sessionId == rhs.sessionId
    }
}
