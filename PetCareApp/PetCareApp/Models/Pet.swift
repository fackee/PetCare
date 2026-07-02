//
//  Pet.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit

// MARK: - Pet 模型
/// 宠物模型 - petType 和 gender 使用 String 类型，支持动态扩展
/// 显示名称和选项列表从 MetadataService 获取
/// 常量定义在 DefaultMetadata.PetType 和 DefaultMetadata.Gender 中
struct Pet: Identifiable, Codable {
    let id: Int64
    let userIdentity: String
    let petType: String
    let petName: String
    let avatarUrl: String?
    let birthday: String?
    let breed: String?
    let gender: String?
    /// 是否绝育（对应后端 isSterilized 字段）
    let isSterilized: Bool?
    let latestTemperature: Double?
    let gmtCreate: String?
    let gmtModified: String?
    
    // 计算属性，用于兼容现有代码
    var name: String { petName }
    var isSpayedNeutered: Bool { isSterilized ?? false }
    
    // 便利初始化器，用于创建新宠物
    init(name: String, petType: String = DefaultMetadata.PetType.dog, avatarUrl: String? = nil, birthday: String? = nil, breed: String? = nil, gender: String = DefaultMetadata.Gender.male, isSterilized: Bool? = nil) {
        self.id = 0 // 新宠物ID为0，服务器会分配
        self.userIdentity = ""
        self.petType = petType
        self.petName = name
        self.avatarUrl = avatarUrl
        self.birthday = birthday
        self.breed = breed
        self.gender = gender
        self.isSterilized = isSterilized
        self.latestTemperature = nil
        self.gmtCreate = nil
        self.gmtModified = nil
    }
}
