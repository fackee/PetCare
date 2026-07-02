//
//  CharacteristicHistoryRequest.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 特征历史查询请求模型
struct CharacteristicHistoryRequest: Codable {
    let petId: Int64
    let characteristicType: String
    
    enum CodingKeys: String, CodingKey {
        case petId
        case characteristicType
    }
}

/// 特征历史响应模型
struct CharacteristicHistoryResponse: Codable {
    let id: Int64
    let petId: Int64
    let petName: String?
    let characteristicType: String
    let imageUrl: String?
    let diagnosisInfo: String?
    let recordTime: String
    let gmtCreate: String?
    let gmtModified: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case petId
        case petName
        case characteristicType
        case imageUrl
        case diagnosisInfo
        case recordTime
        case gmtCreate
        case gmtModified
    }
    
    /// 转换为CharacteristicHistory模型
    func toCharacteristicHistory() -> CharacteristicHistory {
        return CharacteristicHistory(
            id: self.id,
            petId: self.petId,
            characteristicType: self.characteristicType,
            imageUrl: self.imageUrl,
            diagnosisInfo: self.diagnosisInfo,
            recordTime: self.recordTime,
            gmtCreate: self.gmtCreate,
            gmtModified: self.gmtModified
        )
    }
}
