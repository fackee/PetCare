//
//  NetworkDebugConfig.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 网络调试配置
struct NetworkDebugConfig {
    static let shared = NetworkDebugConfig()
    
    // MARK: - Debug Settings
    var isDebugEnabled: Bool {
        #if DEBUG
        return true
        #else
        return false
        #endif
    }
    
    var shouldLogRequests: Bool {
        return isDebugEnabled
    }
    
    var shouldLogResponses: Bool {
        return isDebugEnabled
    }
    
    var shouldLogJSONErrors: Bool {
        return isDebugEnabled
    }
    
    // MARK: - Debug Methods
    func logRequest(_ request: URLRequest) {
        guard shouldLogRequests else { return }
        
        print("🌐 网络请求:")
        print("   URL: \(request.url?.absoluteString ?? "未知")")
        print("   方法: \(request.httpMethod ?? "未知")")
        print("   请求头: \(request.allHTTPHeaderFields ?? [:])")
        if let body = request.httpBody {
            print("   请求体: \(String(data: body, encoding: .utf8) ?? "无法解析")")
        }
    }
    
    func logResponse(_ response: HTTPURLResponse, data: Data) {
        guard shouldLogResponses else { return }
        
        print("📡 网络响应:")
        print("   状态码: \(response.statusCode)")
        print("   响应头: \(response.allHeaderFields)")
        print("   响应体: \(String(data: data, encoding: .utf8) ?? "无法解析")")
    }
    
    func logDecodingError(_ error: Error, data: Data) {
        guard shouldLogJSONErrors else { return }
        
        print("❌ JSON解析错误: \(error)")
        print("   原始数据: \(String(data: data, encoding: .utf8) ?? "无法解析")")
        
        // 尝试解析为JSON对象以获取更多信息
        if let jsonObject = try? JSONSerialization.jsonObject(with: data, options: []) {
            print("   JSON对象: \(jsonObject)")
        }
    }
    
    func logSuccess() {
        guard shouldLogResponses else { return }
        print("✅ JSON解析成功")
    }
}
