//
//  VideoSurveillanceService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit

/// 视频监控服务 - 处理摄像头设备授权相关功能
@MainActor
class VideoSurveillanceService: ObservableObject {
    static let shared = VideoSurveillanceService()
    
    private let networkManager = NetworkManager.shared
    private let authorizationURLTemplate = "https://open.ys7.com/oauth2/trust/device?client_id=f95db8ce392b4e31ae8c6a25b9b91903&traceability={traceId}"
    
    // MARK: - Published Properties
    @Published var isAuthorizing = false
    @Published var errorMessage: String?
    @Published var devices: [AuthorizedDevice] = []
    @Published var isLoadingDevices = false
    
    // MARK: - Initialization
    private init() {}
    
    // MARK: - Public Methods
    
    /// 开始摄像头设备授权流程
    /// 1. 调用API获取traceId
    /// 2. 打开授权链接
    func startAuthorization() async throws {
        isAuthorizing = true
        errorMessage = nil
        
        defer { isAuthorizing = false }
        
        do {
            // 调用API获取traceId
            let response: APIResponse<String> = try await networkManager.authenticatedRequestWithRefresh(
                endpoint: "/video-surveillance//auth/ys/traceability",
                method: .GET,
                responseType: APIResponse<String>.self
            )
            
            guard response.success, let traceability = response.data else {
                throw VideoSurveillanceError.authorizationFailed(response.message)
            }
            
            // 替换链接中的占位符
            let authorizationURL = authorizationURLTemplate.replacingOccurrences(
                of: "{traceId}",
                with: traceability
            )
            
            // 打开授权链接
            guard let url = URL(string: authorizationURL) else {
                throw VideoSurveillanceError.invalidURL
            }
            
            await UIApplication.shared.open(url)
            
        } catch {
            if error is VideoSurveillanceError {
                errorMessage = error.localizedDescription
                throw error
            } else {
                let videoError = VideoSurveillanceError.networkError(error.localizedDescription)
                errorMessage = videoError.localizedDescription
                throw videoError
            }
        }
    }
    
    /// 获取授权的设备列表
    func fetchDevices() async throws {
        isLoadingDevices = true
        errorMessage = nil
        
        defer { isLoadingDevices = false }
        
        do {
            let response: APIResponse<[AuthorizedDevice]> = try await networkManager.authenticatedRequestWithRefresh(
                endpoint: "/video-surveillance/devices",
                method: .GET,
                responseType: APIResponse<[AuthorizedDevice]>.self
            )
            
            guard response.success, let deviceList = response.data else {
                throw VideoSurveillanceError.authorizationFailed(response.message)
            }
            
            self.devices = deviceList
            
        } catch {
            if error is VideoSurveillanceError {
                errorMessage = error.localizedDescription
                throw error
            } else {
                let videoError = VideoSurveillanceError.networkError(error.localizedDescription)
                errorMessage = videoError.localizedDescription
                throw videoError
            }
        }
    }
}

// MARK: - Video Surveillance Errors
enum VideoSurveillanceError: LocalizedError {
    case authorizationFailed(String)
    case invalidURL
    case networkError(String)
    
    var errorDescription: String? {
        switch self {
        case .authorizationFailed(let message):
            return "授权失败: \(message)"
        case .invalidURL:
            return "无效的授权链接"
        case .networkError(let message):
            return "网络错误: \(message)"
        }
    }
}

