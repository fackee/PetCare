//
//  User.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 用户模型
struct User: Identifiable, Codable {
    let id: Int64
    let userIdentity: String
    let email: String?
    let name: String?
    let createdAt: Date?
    let updatedAt: Date?
    
    enum CodingKeys: String, CodingKey {
        case id
        case userIdentity
        case email
        case name
        case createdAt
        case updatedAt
    }
}
