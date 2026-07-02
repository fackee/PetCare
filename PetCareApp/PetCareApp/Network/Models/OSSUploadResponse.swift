//
//  OSSUploadResponse.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// OSS上传响应模型 - 处理服务器返回的预签名URL
struct OSSUploadResponse: Codable {
    let success: Bool
    let message: String
    let data: String // 预签名URL字符串
    let code: String
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
        case code
    }
}

/// 简化的OSS上传签名模型
struct SimpleOSSUploadSignature: Codable {
    let presignedUrl: String
    
    enum CodingKeys: String, CodingKey {
        case presignedUrl
    }
}
