//
//  APIResponse.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 统一的API响应格式
struct APIResponse<T: Codable>: Codable {
    let success: Bool
    let message: String
    let data: T?
    let code: String
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
        case code
    }
}

/// 空响应类型 - 用于不需要返回数据的API调用
struct EmptyResponse: Codable {
    // 空结构体，仅用于表示API调用成功
}

/// 认证响应数据模型
struct AuthResponse: Codable {
    let accessToken: String
    let refreshToken: String
    let tokenType: String
    let expiresIn: Int64
    let userId: Int64
    let message: String
    
    enum CodingKeys: String, CodingKey {
        case accessToken
        case refreshToken
        case tokenType
        case expiresIn
        case userId
        case message
    }
}

/// 苹果认证请求模型
struct AppleAuthRequest: Codable {
    let identityToken: String
    let authorizationCode: String?
    
    enum CodingKeys: String, CodingKey {
        case identityToken
        case authorizationCode
    }
}

/// 宠物注册请求模型
/// 对应后端 PetRegistrationRequest
struct PetRegistrationRequest: Codable {
    // Apple认证信息（继承自AppleAuthRequest）
    let identityToken: String
    let authorizationCode: String?
    
    // 宠物基础信息
    let petType: String
    let petName: String
    let avatarUrl: String?
    let birthday: String?
    let breed: String?
    let gender: String?
    
    /// 是否绝育（true: 已绝育, false: 未绝育）
    let isSterilized: Bool?
    
    // 疫苗信息（可选）
    /// 疫苗名称
    let vaccineName: String?
    /// 最近疫苗时间
    let lastVaccinationDate: String?
    
    // 驱虫信息（可选）
    /// 驱虫类型（如：INTERNAL, EXTERNAL, BOTH）
    let dewormingType: String?
    /// 最近驱虫时间
    let lastDewormingDate: String?
    
    enum CodingKeys: String, CodingKey {
        case identityToken
        case authorizationCode
        case petType
        case petName
        case avatarUrl
        case birthday
        case breed
        case gender
        case isSterilized
        case vaccineName
        case lastVaccinationDate
        case dewormingType
        case lastDewormingDate
    }
}

/// 授权设备模型
struct AuthorizedDevice: Codable, Identifiable {
    let id: Int64?
    let userIdentity: String
    let traceId: String
    let deviceBrand: String?
    let deviceSerial: String?
    let deviceName: String?
    let channelNo: Int?
    let deviceTrustId: String?
    let gmtCreate: String?
    let gmtModified: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case userIdentity
        case traceId
        case deviceBrand
        case deviceSerial
        case deviceName
        case channelNo
        case deviceTrustId
        case gmtCreate
        case gmtModified
    }
}
