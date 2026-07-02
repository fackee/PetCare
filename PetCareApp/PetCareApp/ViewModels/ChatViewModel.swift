//
//  ChatViewModel.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import SwiftUI
import Combine

@MainActor
class ChatViewModel: ObservableObject {
    @Published var messages: [ChatMessage] = []
    @Published var currentSession: ChatSession?
    @Published var isConnected: Bool = false
    @Published var isConnecting: Bool = false
    @Published var errorMessage: String?
    @Published var isTyping: Bool = false  // 显示加载动画的状态（等待AI开始响应）
    @Published var isStreaming: Bool = false  // 流式输出状态（正在接收消息）
    
    private let webSocketManager = WebSocketManager.shared
    private let diagnosisService = DiagnosisService.shared
    private var cancellables = Set<AnyCancellable>()
    
    // 当前正在构建的AI消息（流式响应）
    private var currentAiMessageId: String?
    private var currentAiMessageContent: String = ""
    
    init() {
        // 监听WebSocket连接状态
        webSocketManager.$isConnected
            .assign(to: \.isConnected, on: self)
            .store(in: &cancellables)
        
        webSocketManager.$status
            .map { status in
                if case .connecting = status {
                    return true
                }
                return false
            }
            .assign(to: \.isConnecting, on: self)
            .store(in: &cancellables)
    }
    
    // MARK: - Session Management
    
    /// 创建新的诊断会话并连接WebSocket
    /// - Parameters:
    ///   - petId: 宠物ID
    ///   - petName: 宠物名称（可选）
    func startChat() async throws {
        do {
            // 创建诊断会话
            let sessionResponse = try await diagnosisService.createSession()
            
            // 创建ChatSession
            currentSession = ChatSession(from: sessionResponse, petId: sessionResponse.petId)
            
            // 连接WebSocket
            try await connectWebSocket(sessionId: sessionResponse.sessionId)
            
            // 加载历史聊天记录
            try await loadSessionChats(sessionId: sessionResponse.sessionId)
            
        } catch {
            errorMessage = "创建会话失败: \(error.localizedDescription)"
            throw error
        }
    }
    
    /// 加载已有会话
    /// - Parameter session: 会话对象
    func loadSession(_ session: ChatSession) async throws {
        currentSession = session
        
        // 如果会话有sessionId，加载历史消息并连接WebSocket
        if !session.sessionId.isEmpty {
            try await loadSessionChats(sessionId: session.sessionId)
            
            // 如果会话状态是ACTIVE，尝试连接WebSocket
            if session.status == "ACTIVE" {
                try await connectWebSocket(sessionId: session.sessionId)
            }
        } else {
            // 新会话，直接显示欢迎消息
            if messages.isEmpty {
                addWelcomeMessage()
            }
        }
    }
    
    /// 加载会话的聊天记录
    private func loadSessionChats(sessionId: String) async throws {
        let chats = try await diagnosisService.getSessionChats(sessionId: sessionId)
        messages = chats.map { ChatMessage(from: $0) }
        
        // 如果没有消息，添加欢迎消息
        if messages.isEmpty {
            addWelcomeMessage()
        }
    }
    
    // MARK: - WebSocket Management
    
    /// 连接WebSocket
    private func connectWebSocket(sessionId: String) async throws {
        try await webSocketManager.connect(sessionId: sessionId) { [weak self] messageText in
            Task { @MainActor [weak self] in
                self?.handleWebSocketMessage(messageText)
            }
        }
    }
    
    /// 断开WebSocket连接
    func disconnect() {
        webSocketManager.disconnect()
        isTyping = false
        isStreaming = false
        currentAiMessageId = nil
        currentAiMessageContent = ""
    }
    
    /// 处理WebSocket消息
    private func handleWebSocketMessage(_ messageText: String) {
        guard let data = messageText.data(using: .utf8) else {
            print("ChatViewModel: 无法将消息转换为Data: \(messageText)")
            return
        }
        
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        
        // 尝试解析为 JSON
        guard let response = try? decoder.decode(ChatMessageResponse.self, from: data) else {
            // 如果解析失败，可能是服务端返回的纯文本响应（onMessage的返回值）
            // 这种情况下，我们将其作为系统消息处理
            if !messageText.isEmpty {
                let systemMessage = ChatMessage(
                    content: messageText,
                    isFromUser: false,
                    role: "SYSTEM",
                    messageType: "TEXT"
                )
                if !messages.contains(where: { $0.content == messageText && $0.role == "SYSTEM" }) {
                    messages.append(systemMessage)
                }
            }
            return
        }
        
        // 处理系统消息
        if response.isSystemMessage {
            // 可以在这里处理系统消息，比如连接成功消息
            if messages.isEmpty {
                addWelcomeMessage()
            }
            return
        }
        
        // 处理AI流式响应
        if response.isFromAI {
            handleAiStreamingResponse(response)
        } else {
            // 用户消息（通常由sendMessage添加，这里主要处理历史消息）
            let message = ChatMessage(from: response)
            if !messages.contains(where: { $0.id == message.id }) {
                messages.append(message)
            }
        }
    }
    
    /// 处理AI流式响应
    private func handleAiStreamingResponse(_ response: ChatMessageResponse) {
        // 获取消息ID（统一使用字符串格式）
        guard let responseId = response.id, !responseId.isEmpty else {
            print("ChatViewModel: 警告 - 收到AI消息但ID为空，忽略此消息")
            return
        }
        
        let messageId = responseId
        
        // 检查是否已经有相同ID的消息存在
        if let existingIndex = messages.firstIndex(where: { $0.id == messageId }) {
            // 消息已存在，更新其内容
            // 如果这是新的流式响应开始（currentAiMessageId为nil），需要初始化累积内容
            if currentAiMessageId == nil {
                // 流式响应开始，使用现有消息内容作为基础
                currentAiMessageId = messageId
                currentAiMessageContent = messages[existingIndex].content + response.content
            } else if currentAiMessageId == messageId {
                // 继续流式追加同一消息
                currentAiMessageContent += response.content
            } else {
                // 前一条消息未完成就收到了新消息，重置状态
                currentAiMessageId = messageId
                currentAiMessageContent = messages[existingIndex].content + response.content
            }
            
            // 更新消息内容 - 创建新数组实例以确保SwiftUI检测到变化
            let updatedMessage = ChatMessage(
                id: messageId,
                content: currentAiMessageContent,
                isFromUser: false,
                role: response.role,
                messageType: response.messageType
            )
            // 通过重新赋值整个数组来触发@Published更新
            // 这样可以确保SwiftUI检测到数组的变化并刷新视图
            var updatedMessages = messages
            updatedMessages[existingIndex] = updatedMessage
            messages = updatedMessages
            // 手动触发更新以确保视图刷新（双重保险）
            objectWillChange.send()
            // 消息已存在，说明已经开始流式输出，关闭加载动画，开启流式状态
            isTyping = false
            isStreaming = true
        } else {
            // 新消息，需要创建
            // 如果currentAiMessageId不为nil且与当前消息ID不同，说明前一条消息未完成
            if let currentId = currentAiMessageId, currentId != messageId {
                print("ChatViewModel: 警告 - 前一条消息未完成就收到新消息，前一条ID: \(currentId), 新消息ID: \(messageId)")
            }
            
            // 初始化流式状态
            currentAiMessageId = messageId
            currentAiMessageContent = response.content
            
            // 创建新的AI消息
            let message = ChatMessage(
                id: messageId,
                content: response.content,
                isFromUser: false,
                role: response.role,
                messageType: response.messageType
            )
            messages.append(message)
            // 收到第一条消息片段，从加载状态切换到流式输出状态
            isTyping = false  // 关闭加载动画（已经有内容显示了）
            isStreaming = true  // 开启流式输出状态
        }
        
        // 检查是否完成
        if response.isComplete {
            let finalContentLength = currentAiMessageContent.count
            // 流式输出完成，关闭所有状态
            isTyping = false
            isStreaming = false
            currentAiMessageId = nil
            currentAiMessageContent = ""
        }
        // 注意：流式输出状态已经在上面设置了，不需要在 else 中再次设置
    }
    
    // MARK: - Message Management
    
    /// 发送消息
    /// - Parameter content: 消息内容
    func sendMessage(_ content: String) async throws {
        guard let session = currentSession,
              let petId = session.petId else {
            throw ChatError.noSession
        }
        
        let trimmedContent = content.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedContent.isEmpty else { return }
        
        // 添加用户消息到界面
        let userMessage = ChatMessage(
            content: trimmedContent,
            isFromUser: true,
            role: "USER",
            messageType: "TEXT"
        )
        messages.append(userMessage)
        
        // 通过WebSocket发送消息
        let request = ChatMessageRequest(
            petId: petId,
            sessionId: session.sessionId,
            content: trimmedContent,
            messageType: .TEXT
        )
        
        guard let jsonData = try? JSONEncoder().encode(request),
              let jsonString = String(data: jsonData, encoding: .utf8) else {
            throw ChatError.messageEncodingFailed
        }
        
        try webSocketManager.send(jsonString)
        
        // 设置等待状态（显示加载动画）
        isTyping = true
        isStreaming = false
    }
    
    /// 添加欢迎消息
    private func addWelcomeMessage() {
        let welcomeMessage = ChatMessage(
            content: "你好！我是你的AI宠物医生。我可以帮助你了解宠物的健康问题。请描述你观察到的症状。",
            isFromUser: false,
            role: "SYSTEM",
            messageType: "TEXT"
        )
        messages.append(welcomeMessage)
    }
    
    /// 添加消息（用于兼容旧代码）
    func addMessage(content: String, isFromUser: Bool) {
        let message = ChatMessage(content: content, isFromUser: isFromUser)
        messages.append(message)
        currentSession?.messages.append(message)
    }
    
    // MARK: - Chat Actions
    
    func saveChat() {
        // 保存聊天记录到本地存储
        if let session = currentSession {
            // 这里可以实现保存到UserDefaults或Core Data
            print("保存聊天记录: \(session.title)")
        }
    }
    
    func shareWithVet() {
        // 分享聊天记录给兽医
        let chatText = messages.map { message in
            let sender = message.isFromUser ? "用户" : "AI兽医"
            return "\(sender): \(message.content)"
        }.joined(separator: "\n\n")
        
        // 这里可以实现分享功能
        print("分享聊天记录给兽医:\n\(chatText)")
    }
    
    func clearChat() {
        disconnect()
        messages.removeAll()
        currentSession = nil
    }
}

// MARK: - Chat Errors
enum ChatError: LocalizedError {
    case noSession
    case messageEncodingFailed
    case connectionFailed
    
    var errorDescription: String? {
        switch self {
        case .noSession:
            return "没有活动的会话"
        case .messageEncodingFailed:
            return "消息编码失败"
        case .connectionFailed:
            return "连接失败"
        }
    }
}
