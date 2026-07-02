//
//  ImageUploadService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit
import Combine

/// 图片上传服务 - 处理图片选择和阿里云OSS上传
@MainActor
class ImageUploadService: NSObject, ObservableObject {
    static let shared = ImageUploadService()
    
    // MARK: - Published Properties
    @Published var isUploading = false
    @Published var uploadProgress: Double = 0.0
    @Published var errorMessage: String?
    @Published var uploadedImageURL: String?
    
    // MARK: - Private Properties
    private let networkManager = NetworkManager.shared
    private var cancellables = Set<AnyCancellable>()
    
    // MARK: - Initialization
    private override init() {
        super.init()
    }
    
    // MARK: - Public Methods
    
    /// 上传图片到阿里云OSS
    func uploadImage(_ image: UIImage, fileName: String? = nil) async throws -> String {
        isUploading = true
        uploadProgress = 0.0
        errorMessage = nil
        
        defer { isUploading = false }
        
        do {
            // 1. 压缩图片
            guard let imageData = compressImage(image) else {
                throw ImageUploadError.imageCompressionFailed
            }
            
            // 2. 获取OSS预签名URL
            let finalFileName = fileName ?? generateFileName()
            let presignedUrl = try await getOSSUploadSignature(
                fileName: finalFileName,
                fileSize: Int64(imageData.count)
            )
            
            // 3. 使用预签名URL上传
            let imageURL = try await uploadWithPresignedURL(
                imageData: imageData,
                presignedUrl: presignedUrl
            )
            
            uploadedImageURL = imageURL
            return imageURL
            
        } catch {
            errorMessage = error.localizedDescription
            throw error
        }
    }
    
    /// 压缩图片
    private func compressImage(_ image: UIImage, maxSize: Int = 1024 * 1024) -> Data? {
        var compressionQuality: CGFloat = 0.8
        var imageData = image.jpegData(compressionQuality: compressionQuality)
        
        // 如果图片太大，逐步降低质量
        while let data = imageData, data.count > maxSize && compressionQuality > 0.1 {
            compressionQuality -= 0.1
            imageData = image.jpegData(compressionQuality: compressionQuality)
        }
        
        return imageData
    }
    
    /// 生成文件名
    private func generateFileName() -> String {
        let timestamp = Int(Date().timeIntervalSince1970)
        let randomString = UUID().uuidString.prefix(8)
        return "pet_photo_\(timestamp)_\(randomString).jpg"
    }
    
    /// 获取OSS上传签名
    private func getOSSUploadSignature(fileName: String, fileSize: Int64? = nil) async throws -> String {
        // 构建请求数据
        let requestData = OSSUploadRequest(
            fileName: fileName,
            contentType: "image/jpeg"
        )
        
        let response: OSSUploadResponse = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/file/aliyun/presignedUrl",
            method: .POST,
            body: try JSONEncoder().encode(requestData),
            responseType: OSSUploadResponse.self
        )
        
        guard response.success else {
            throw ImageUploadError.signatureFailed(response.message)
        }
        
        return response.data
    }
    
    /// 上传到OSS
    private func uploadToOSS(
        imageData: Data,
        signature: OSSUploadSignature,
        fileName: String
    ) async throws -> String {
        // 构建OSS上传URL
        let uploadURL = "\(signature.host)/\(signature.dir)\(fileName)"
        
        // 创建上传请求
        var request = URLRequest(url: URL(string: uploadURL)!)
        request.httpMethod = "PUT"
        request.httpBody = imageData
        request.setValue("image/jpeg", forHTTPHeaderField: "Content-Type")
        
        // 添加OSS签名头
        for (key, value) in signature.headers {
            request.setValue(value, forHTTPHeaderField: key)
        }
        
        // 执行上传
        let (_, response) = try await URLSession.shared.data(for: request)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw ImageUploadError.uploadFailed("无效的响应")
        }
        
        guard 200...299 ~= httpResponse.statusCode else {
            throw ImageUploadError.uploadFailed("上传失败，状态码: \(httpResponse.statusCode)")
        }
        
        // 返回完整的图片URL
        return "\(signature.host)/\(signature.dir)\(fileName)"
    }
    
    /// 使用预签名URL上传
    private func uploadWithPresignedURL(
        imageData: Data,
        presignedUrl: String
    ) async throws -> String {
        guard let url = URL(string: presignedUrl) else {
            throw ImageUploadError.uploadFailed("无效的预签名URL")
        }
        
        // 创建上传请求
        var request = URLRequest(url: url)
        request.httpMethod = "PUT"
        request.httpBody = imageData
        request.setValue("image/jpeg", forHTTPHeaderField: "Content-Type")
        
        // 执行上传
        let (_, response) = try await URLSession.shared.data(for: request)
        
        guard let httpResponse = response as? HTTPURLResponse else {
            throw ImageUploadError.uploadFailed("无效的响应")
        }
        
        guard 200...299 ~= httpResponse.statusCode else {
            throw ImageUploadError.uploadFailed("上传失败，状态码: \(httpResponse.statusCode)")
        }
        
        // 返回预签名URL（去掉查询参数）
        if let urlComponents = URLComponents(string: presignedUrl) {
            return "\(urlComponents.scheme ?? "https")://\(urlComponents.host ?? "")\(urlComponents.path)"
        }
        
        return presignedUrl
    }
}

// MARK: - OSS Upload Signature Model
struct OSSUploadSignature: Codable {
    let host: String
    let dir: String
    let headers: [String: String]
    let policy: String
    let signature: String
    let expire: Int64
    let presignedUrl: String? // 预签名URL字段
    
    enum CodingKeys: String, CodingKey {
        case host
        case dir
        case headers
        case policy
        case signature
        case expire
        case presignedUrl
    }
    
    // 自定义解码器，处理服务器返回的预签名URL字符串
    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        // 检查是否有host字段（完整签名对象）
        if container.contains(.host) {
            // 完整签名对象格式
            host = try container.decode(String.self, forKey: .host)
            dir = try container.decode(String.self, forKey: .dir)
            headers = try container.decode([String: String].self, forKey: .headers)
            policy = try container.decode(String.self, forKey: .policy)
            signature = try container.decode(String.self, forKey: .signature)
            expire = try container.decode(Int64.self, forKey: .expire)
            presignedUrl = nil
        } else {
            // 预签名URL字符串格式
            presignedUrl = try container.decode(String.self, forKey: .presignedUrl)
            
            // 从预签名URL中提取信息
            host = ""
            dir = ""
            headers = [:]
            policy = ""
            signature = ""
            expire = 0
        }
    }
}

// MARK: - Image Upload Errors
enum ImageUploadError: LocalizedError {
    case imageCompressionFailed
    case signatureFailed(String)
    case uploadFailed(String)
    case invalidImage
    
    var errorDescription: String? {
        switch self {
        case .imageCompressionFailed:
            return "图片压缩失败"
        case .signatureFailed(let message):
            return "获取上传签名失败: \(message)"
        case .uploadFailed(let message):
            return "上传失败: \(message)"
        case .invalidImage:
            return "无效的图片"
        }
    }
}
