//
//  CharacteristicRequest.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 宠物特征信息请求模型
struct CharacteristicRequest: Codable {
    let petId: Int64
    let characteristicType: String
    let imageUrl: String?
    let diagnosisInfo: String?
    
    enum CodingKeys: String, CodingKey {
        case petId
        case characteristicType
        case imageUrl
        case diagnosisInfo
    }
    
    init(petId: Int64, characteristicType: String, imageUrl: String? = nil, diagnosisInfo: String? = nil) {
        self.petId = petId
        self.characteristicType = characteristicType
        self.imageUrl = imageUrl
        self.diagnosisInfo = diagnosisInfo
    }
}
