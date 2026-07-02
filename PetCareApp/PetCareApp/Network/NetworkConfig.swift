//
//  NetworkConfig.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 网络配置管理器
class NetworkConfig {
    static let shared = NetworkConfig()
    
    // MARK: - Properties
    private let baseURLKey = "base_url"
    private let defaultBaseURL = "https://foodie-insight.tinypig.fun/pet-care/api"
    
    // MARK: - Initialization
    private init() {}
    
    // MARK: - Public Methods
    
    /// 获取基础URL
    var baseURL: String {
        return UserDefaults.standard.string(forKey: baseURLKey) ?? defaultBaseURL
    }
    
    /// 设置基础URL
    func setBaseURL(_ url: String) {
        UserDefaults.standard.set(url, forKey: baseURLKey)
    }
    
    /// 重置为默认URL
    func resetToDefault() {
        UserDefaults.standard.removeObject(forKey: baseURLKey)
    }
    
    /// 获取完整的API端点URL
    func fullURL(for endpoint: String) -> String {
        let cleanEndpoint = endpoint.hasPrefix("/") ? String(endpoint.dropFirst()) : endpoint
        return "\(baseURL)/\(cleanEndpoint)"
    }
}

// MARK: - Environment Configuration
extension NetworkConfig {
    
    /// 开发环境配置
    var developmentConfig: String {
        return "https://foodie-insight.tinypig.fun/pet-care/api"
    }
    
    /// 生产环境配置
    var productionConfig: String {
        return "https://foodie-insight.tinypig.fun/pet-care/api"
    }
    
    /// 根据环境设置URL
    func configureForEnvironment(_ environment: AppEnvironment) {
        switch environment {
        case .development:
            setBaseURL(developmentConfig)
        case .production:
            setBaseURL(productionConfig)
        }
    }
}

// MARK: - App Environment Enum
enum AppEnvironment {
    case development
    case production
}
