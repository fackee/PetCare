//
//  ChatMessageResponse.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 聊天消息响应模型
struct ChatMessageResponse: Codable {
    let id: String?
    let sessionId: String?
    let role: String
    let content: String
    let messageType: String?
    let metadata: String?
    let gmtCreate: String?
    let gmtModified: String?
    
    /// 角色枚举
    enum Role: String, Codable {
        case USER = "USER"
        case AI = "AI"
        case SYSTEM = "SYSTEM"
    }
    
    /// 判断是否为AI消息
    var isFromAI: Bool {
        return role == Role.AI.rawValue
    }
    
    /// 判断是否为系统消息
    var isSystemMessage: Bool {
        return role == Role.SYSTEM.rawValue
    }
    
    /// 判断消息是否完成（流式响应完成标记）
    var isComplete: Bool {
        guard let metadata = metadata,
              let data = metadata.data(using: .utf8),
              let json = try? JSONSerialization.jsonObject(with: data) as? [String: Any] else {
            return false
        }
        return json["complete"] as? Bool ?? false
    }
}

