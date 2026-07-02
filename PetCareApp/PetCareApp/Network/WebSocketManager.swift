//
//  WebSocketManager.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import Combine

/// WebSocket连接状态
enum WebSocketStatus {
    case disconnected
    case connecting
    case connected
    case error(Error)
}

/// WebSocket管理器 - 负责WebSocket连接的建立、消息收发和重连
@MainActor
class WebSocketManager: ObservableObject {
    static let shared = WebSocketManager()
    
    // MARK: - Published Properties
    @Published var status: WebSocketStatus = .disconnected
    @Published var isConnected: Bool = false
    
    // MARK: - Private Properties
    private var webSocketTask: URLSessionWebSocketTask?
    private var urlSession: URLSession
    private var reconnectAttempts = 0
    private let maxReconnectAttempts = 5
    private var reconnectTimer: Timer?
    private var messageHandlers: [(String) -> Void] = []
    private var networkConfig = NetworkConfig.shared
    private let authService = AuthService.shared
    
    // MARK: - Initialization
    private init() {
        let config = URLSessionConfiguration.default
        self.urlSession = URLSession(configuration: config)
    }
    
    // MARK: - Public Methods
    
    /// 连接到WebSocket
    /// - Parameters:
    ///   - sessionId: 诊断会话ID
    ///   - onMessage: 接收消息的回调
    func connect(sessionId: String, onMessage: @escaping (String) -> Void) async throws {
        // 断开现有连接
        disconnect()
        
        // 构建WebSocket URL
        guard let baseURL = URL(string: networkConfig.baseURL) else {
            throw NetworkError.invalidURL
        }
        
        // 将 http:// 或 https:// 转换为 ws:// 或 wss://
        let wsScheme = baseURL.scheme == "https" ? "wss" : "ws"
        let wsHost = baseURL.host ?? ""
        let wsPort = baseURL.port != nil ? ":\(baseURL.port!)" : ""
        
        let wsURLString = "\(wsScheme)://\(wsHost)\(wsPort)/ws/diagnosis/\(sessionId)"
        
        guard let wsURL = URL(string: wsURLString) else {
            throw NetworkError.invalidURL
        }
        
        // 创建请求
        var request = URLRequest(url: wsURL)
        
        // 添加认证头
        if let accessToken = authService.getAccessToken() {
            request.setValue("Bearer \(accessToken)", forHTTPHeaderField: "Authorization")
        }
        
        // 更新状态
        status = .connecting
        isConnected = false
        
        // 创建WebSocket任务
        webSocketTask = urlSession.webSocketTask(with: request)
        print("WebSocket: 创建任务，URL: \(wsURLString)")
        webSocketTask?.resume()
        
        // 保存消息处理器
        messageHandlers.append(onMessage)
        print("WebSocket: 已添加消息处理器，当前处理器数量: \(messageHandlers.count)")
        
        // 等待一小段时间后再开始接收消息，确保连接已建立
        try await Task.sleep(nanoseconds: 200_000_000) // 0.2秒
        
        // 开始接收消息
        receiveMessages()
        
        // 等待连接建立（通过检查任务状态）
        var retries = 0
        while retries < 10 {
            if webSocketTask?.state == .running {
                break
            }
            try await Task.sleep(nanoseconds: 100_000_000) // 0.1秒
            retries += 1
        }
        
        // 更新状态
        if webSocketTask?.state == .running {
            status = .connected
            isConnected = true
            reconnectAttempts = 0
        } else {
            throw NetworkError.networkError(NSError(domain: "WebSocket", code: -1, userInfo: [NSLocalizedDescriptionKey: "WebSocket连接超时"]))
        }
    }
    
    /// 发送消息
    /// - Parameter message: 要发送的消息字符串
    func send(_ message: String) throws {
        guard let webSocketTask = webSocketTask,
              webSocketTask.state == .running else {
            throw NetworkError.networkError(NSError(domain: "WebSocket", code: -1, userInfo: [NSLocalizedDescriptionKey: "WebSocket未连接"]))
        }
        
        let message = URLSessionWebSocketTask.Message.string(message)
        webSocketTask.send(message) { error in
            if let error = error {
                print("WebSocket发送消息失败: \(error.localizedDescription)")
            }
        }
    }
    
    /// 断开连接
    func disconnect() {
        reconnectTimer?.invalidate()
        reconnectTimer = nil
        
        webSocketTask?.cancel(with: .goingAway, reason: nil)
        webSocketTask = nil
        
        status = .disconnected
        isConnected = false
        messageHandlers.removeAll()
    }
    
    // MARK: - Private Methods
    
    /// 接收消息
    private func receiveMessages() {
        guard let webSocketTask = webSocketTask else {
            print("WebSocket: receiveMessages - webSocketTask 为 nil")
            return
        }
        
        webSocketTask.receive { [weak self] result in
            guard let self = self else {
                print("WebSocket: self 已释放")
                return
            }
            
            switch result {
            case .success(let message):
                switch message {
                case .string(let text):
                    // 调用所有消息处理器（在主线程执行）
                    Task { @MainActor [weak self] in
                        guard let self = self else { return }
                        for handler in self.messageHandlers {
                            handler(text)
                        }
                    }
                case .data(let data):
                    print("WebSocket: 收到二进制数据")
                    if let text = String(data: data, encoding: .utf8) {
                        Task { @MainActor [weak self] in
                            guard let self = self else { return }
                            for handler in self.messageHandlers {
                                handler(text)
                            }
                        }
                    } else {
                        print("WebSocket: 无法将二进制数据转换为文本")
                    }
                @unknown default:
                    print("WebSocket: 未知消息类型")
                    break
                }
                
                // 继续接收下一条消息（递归调用）
                self.receiveMessages()
                
            case .failure(let error):
                print("WebSocket接收消息失败: \(error.localizedDescription)")
                print("WebSocket错误详情: \(error)")
                Task { @MainActor in
                    self.status = .error(error)
                    self.isConnected = false
                }
                
                // 只有在连接关闭错误时不继续接收，其他错误尝试重连
                if let urlError = error as? URLError {
                    if urlError.code == .networkConnectionLost || urlError.code == .notConnectedToInternet {
                        print("WebSocket: 网络连接丢失，尝试重连")
                        if self.reconnectAttempts < self.maxReconnectAttempts {
                            self.scheduleReconnect()
                        }
                    }
                }
            }
        }
    }
    
    /// 安排重连
    private func scheduleReconnect() {
        reconnectAttempts += 1
        let delay = min(Double(reconnectAttempts) * 2.0, 30.0) // 指数退避，最长30秒
        
        reconnectTimer = Timer.scheduledTimer(withTimeInterval: delay, repeats: false) { [weak self] _ in
            Task { @MainActor in
                // 这里需要保存sessionId以便重连，实际实现中可能需要改进
                // 暂时不自动重连，需要用户手动重连或改进设计
            }
        }
    }
}

