//
//  NetworkDebug.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 网络调试工具
class NetworkDebug {
    static let shared = NetworkDebug()
    
    private init() {}
    
    /// 打印请求信息
    static func logRequest(_ request: URLRequest) {
        print("🌐 网络请求:")
        print("   URL: \(request.url?.absoluteString ?? "未知")")
        print("   方法: \(request.httpMethod ?? "未知")")
        print("   请求头: \(request.allHTTPHeaderFields ?? [:])")
        if let body = request.httpBody {
            print("   请求体: \(String(data: body, encoding: .utf8) ?? "无法解析")")
        }
    }
    
    /// 打印响应信息
    static func logResponse(_ response: HTTPURLResponse, data: Data) {
        print("📡 网络响应:")
        print("   状态码: \(response.statusCode)")
        print("   响应头: \(response.allHeaderFields)")
        print("   响应体: \(String(data: data, encoding: .utf8) ?? "无法解析")")
    }
    
    /// 打印JSON解析错误
    static func logDecodingError(_ error: Error, data: Data) {
        print("❌ JSON解析错误: \(error)")
        print("   原始数据: \(String(data: data, encoding: .utf8) ?? "无法解析")")
        
        // 尝试解析为JSON对象以获取更多信息
        if let jsonObject = try? JSONSerialization.jsonObject(with: data, options: []) {
            print("   JSON对象: \(jsonObject)")
        }
    }
    
    /// 打印成功信息
    static func logSuccess() {
        print("✅ JSON解析成功")
    }
}

/// 灵活的API响应处理
struct FlexibleAPIResponse<T: Codable>: Codable {
    let success: Bool
    let message: String
    let data: T?
    let code: String?
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
        case code
    }
    
    init(from decoder: Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        
        success = try container.decode(Bool.self, forKey: .success)
        message = try container.decode(String.self, forKey: .message)
        code = try container.decodeIfPresent(String.self, forKey: .code)
        
        // 尝试解析data字段，处理不同的数据类型
        if let dataValue = try? container.decode(T.self, forKey: .data) {
            data = dataValue
        } else {
            // 如果直接解析失败，尝试其他方式
            data = nil
        }
    }
}
