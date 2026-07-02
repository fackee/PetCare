//
//  DiagnosisSessionResponse.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 诊断会话响应模型
struct DiagnosisSessionResponse: Codable {
    let id: Int64
    let petId: Int64
    let sessionId: String
    let title: String?
    let status: String
    let gmtCreate: String?
    let gmtModified: String?
    
    /// 会话状态枚举
    enum SessionStatus: String, Codable {
        case ACTIVE = "ACTIVE"
        case COMPLETED = "COMPLETED"
        case CANCELLED = "CANCELLED"
        case EXPIRED = "EXPIRED"
    }
    
    /// 判断会话是否活跃
    var isActive: Bool {
        return status == SessionStatus.ACTIVE.rawValue
    }
}

