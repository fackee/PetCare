//
//  PetDetail.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import SwiftUI

/// 宠物详情模型 - 包含基础信息和特征列表
struct PetDetail: Codable, Identifiable {
    let baseInfo: Pet
    let characteristics: [PetCharacteristic]
    
    var id: Int64 {
        return baseInfo.id
    }
}

/// 特征类型枚举
enum CharacteristicTypeStyle: String, CaseIterable {
    case hair = "HAIR"
    case stool = "STOOL"
    case eye = "EYE"
    case nose = "NOSE"
    case ear = "EAR"
    case other = "OTHER"
    
    var title: String {
        switch self {
            case .hair: return "毛发"
            case .stool: return "便便"
            case .eye: return "眼角"
            case .nose: return "鼻子"
            case .ear: return "耳朵"
            case .other: return "其他"
        }
    }

    var icon: String {
        switch self {
            case .hair: return "dog.fill"
            case .stool: return "xmark.bin.fill"
            case .eye: return "eye.fill"
            case .nose: return "nose.fill"
            case .ear: return "ear.fill"
            case .other: return "questionmark.circle"
        }
    }

    var backgroundColor: Color {
        switch self {
            case .hair: return Color.appCardMain
            case .stool: return Color.appCardSecondary
            case .eye: return Color.appCardTertiary
            case .nose: return Color.appCardQuaternary
            case .ear: return Color.appCardQuinary
            case .other: return Color.appCardSenary
        }
    }
    var textColor: Color {
        switch self {
            case .hair: return Color.white
            case .stool: return Color.black
            case .eye: return Color.black
            case .nose: return Color.black
            case .ear: return Color.black
            case .other: return Color.black
        }
    }
}

/// 宠物特征模型
struct PetCharacteristic: Codable, Identifiable {
    let id: Int64
    let petId: Int64
    let characteristicType: String
    let imageUrl: String?
    let diagnosisInfo: String?
    let recordTime: String
    let gmtCreate: String?
    let gmtModified: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case petId
        case characteristicType
        case imageUrl
        case diagnosisInfo
        case recordTime
        case gmtCreate
        case gmtModified
    }
    
    /// 获取特征类型枚举
    var type: CharacteristicTypeStyle? {
        return CharacteristicTypeStyle(rawValue: characteristicType)
    }
}
