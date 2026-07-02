//
//  OSSUploadRequest.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// OSS上传请求模型
struct OSSUploadRequest: Codable {
    let fileName: String
    let contentType: String?
    
    enum CodingKeys: String, CodingKey {
        case fileName
        case contentType
    }
    
    init(fileName: String, contentType: String? = "image/jpeg") {
        self.fileName = fileName
        self.contentType = contentType
    }
}
