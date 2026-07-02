//
//  ChatMessageRequest.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 聊天消息请求模型
struct ChatMessageRequest: Codable {
    let petId: Int64
    let sessionId: String
    let content: String
    let messageType: String
    let metadata: String?
    
    enum CodingKeys: String, CodingKey {
        case petId
        case sessionId
        case content
        case messageType
        case metadata
    }
    
    init(petId: Int64, sessionId: String, content: String, messageType: MessageType = .TEXT, metadata: String? = nil) {
        self.petId = petId
        self.sessionId = sessionId
        self.content = content
        self.messageType = messageType.rawValue
        self.metadata = metadata
    }
    
    /// 消息类型枚举
    enum MessageType: String, Codable {
        case TEXT = "TEXT"
        case IMAGE = "IMAGE"
        case VOICE = "VOICE"
        case VIDEO = "VIDEO"
        case FILE = "FILE"
    }
}

