//
//  AIVetChatView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import Combine
import MarkdownUI

struct AIVetChatView: View {
    @StateObject private var petModelView = PetModelView.shared
    @StateObject private var chatViewModel = ChatViewModel()
    @Environment(\.dismiss) private var dismiss
    @State private var messageText = ""
    @State private var showingSessions = false
    @State private var selectedSession: ChatSession?
    @FocusState private var isFocused: Bool
    @State private var isLoading = false
    @State private var errorMessage: String?
    @State private var isAtBottom: Bool = true  // 是否在底部
    
    var body: some View {
        ZStack(alignment: .topTrailing) {
            Color.white
                .ignoresSafeArea()
            VStack(spacing: 0) {
                // 头部
                headerView
                
                // 错误提示
                if let errorMessage = errorMessage {
                    errorBanner(errorMessage)
                }
                
                // 聊天区域
                chatArea
                
                // 消息输入区域
                messageInputArea
            
            }
        }
        .onAppear {
            initializeChat()
        }
        .onDisappear {
            chatViewModel.disconnect()
        }
        .sheet(isPresented: $showingSessions) {
            ChatSessionsView(selectedSession: $selectedSession)
        }
        .onChange(of: selectedSession) { session in
            if let session = session {
                Task {
                    await loadSession(session)
                }
            }
        }
    }
    
    // MARK: - 头部视图
    private var headerView: some View {
        HStack(alignment: .center) {
            Spacer()
            Text("AI Vet Diagnosis")
                .font(.headline)
                .fontWeight(.bold)
                .foregroundColor(.black)
            
            HStack(spacing: 2) {
                Circle()
                    .fill(chatViewModel.isConnected ? Color.green : Color.gray)
                    .frame(width: 8, height: 8)
                
                Text(chatViewModel.isConnected ? "在线" : chatViewModel.isConnecting ? "连接中..." : "离线")
                    .font(.caption)
                    .foregroundColor(chatViewModel.isConnected ? .green : .gray)
            }.padding(.leading,6)
            
            Spacer()
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .background(Color.white)
    }
    
    // MARK: - 错误横幅
    private func errorBanner(_ message: String) -> some View {
        HStack {
            Image(systemName: "exclamationmark.triangle")
                .foregroundColor(.orange)
            Text(message)
                .font(.caption)
                .foregroundColor(.orange)
            Spacer()
            Button(action: {
                errorMessage = nil
            }) {
                Image(systemName: "xmark")
                    .font(.caption)
                    .foregroundColor(.orange)
            }
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 8)
        .background(Color.orange.opacity(0.1))
    }
    
    // MARK: - 聊天区域
    private var chatArea: some View {
        ZStack(alignment: .bottom) {
            ScrollViewReader { proxy in
                ZStack(alignment: .bottom) {
                    ScrollViewWithScrollDetection(
                        isAtBottom: $isAtBottom,
                        onScroll: { bottomOffset in
                            print("🔍 ScrollView滚动: bottomOffset=\(bottomOffset)")
                            let threshold: CGFloat = 100
                            let newIsAtBottom = bottomOffset <= threshold
                            
                            if newIsAtBottom != isAtBottom {
                                let oldIsAtBottom = isAtBottom
                                isAtBottom = newIsAtBottom
                                print("✅ isAtBottom 状态变化 (ScrollView滚动): \(oldIsAtBottom) -> \(newIsAtBottom)")
                                
                                if !newIsAtBottom {
                                    print("⏹️ 不在底部，停止自动滚动")
                                }
                            }
                        }
                    ) {
                    ScrollView {
                        LazyVStack(spacing: 16) {
                            // 使用消息索引和内容的组合作为标识符，确保内容变化时视图更新
                            ForEach(chatViewModel.messages.indices, id: \.self) { index in
                                let message = chatViewModel.messages[index]
                                MessageBubbleView(message: message)
                                    // 使用索引+内容哈希作为视图ID，确保内容变化时SwiftUI重新渲染
                                    .id("msg-\(index)-\(message.content.hashValue)")
                            }
                            
                            // AI打字指示器
                            if chatViewModel.isTyping {
                                TypingIndicatorView()
                                    .id("typing-indicator")
                            }
                            
                        // 底部锚点，用于检测滚动位置
                        GeometryReader { geometry in
                            Color.clear
                                .preference(key: ScrollOffsetPreferenceKey.self, 
                                           value: geometry.frame(in: .named("scroll")).maxY)
                        }
                        .frame(height: 1)
                        .id("bottom-anchor")
                        }
                        .padding(.horizontal, 16)
                        .padding(.vertical, 8)
                    }
                    .coordinateSpace(name: "scroll")
                    }
                    .onPreferenceChange(ScrollOffsetPreferenceKey.self) { value in
                        // value 是底部锚点的 maxY 位置（相对于 coordinateSpace 的顶部）
                        // 获取可见区域高度
                        let screenHeight = UIScreen.main.bounds.height
                        let estimatedScrollViewHeight = screenHeight - 250  // 减去头部、输入框等高度
                        
                        // 判断逻辑：
                        // 1. 如果 value 很小（<= 可见区域高度），说明内容很短，在底部
                        // 2. 如果 value 接近可见区域高度（在阈值范围内），说明在底部
                        // 3. 如果 value 远大于可见区域高度，说明不在底部
                        let threshold: CGFloat = 150  // 允许的误差范围
                        let newIsAtBottom: Bool
                        
                        if value <= estimatedScrollViewHeight {
                            // 内容很短或底部锚点在可见区域内，在底部
                            newIsAtBottom = true
                        } else {
                            // 计算底部锚点距离可见区域底部的距离
                            let distanceFromBottom = value - estimatedScrollViewHeight
                            newIsAtBottom = distanceFromBottom <= threshold
                        }
                        
                        print("🔍 PreferenceChange: value=\(value), estimatedScrollViewHeight=\(estimatedScrollViewHeight), threshold=\(threshold), newIsAtBottom=\(newIsAtBottom), currentIsAtBottom=\(isAtBottom)")
                        
                        // 更新底部状态
                        if newIsAtBottom != isAtBottom {
                            let oldIsAtBottom = isAtBottom
                            isAtBottom = newIsAtBottom
                            print("✅ isAtBottom 状态变化 (PreferenceChange): \(oldIsAtBottom) -> \(newIsAtBottom)")
                            
                            // 如果滚动回底部且正在流式输出，确保继续跟随
                            if newIsAtBottom && chatViewModel.isStreaming {
                                print("🔄 滚动回底部，继续跟随流式输出 (PreferenceChange)")
                            }
                            // 如果不在底部，停止自动滚动
                            else if !newIsAtBottom {
                                print("⏹️ 不在底部，停止自动滚动 (PreferenceChange)")
                            }
                        }
                    }
                    .onChange(of: chatViewModel.messages.count) { count in
                        // 新消息添加时，如果在底部则滚动到底部
                        print("📨 消息数量变化: count=\(count), isAtBottom=\(isAtBottom)")
                        if count > 0 && isAtBottom {
                            print("📜 新消息添加，滚动到底部")
                            scrollToBottom(proxy: proxy, animated: true)
                        }
                    }
                    // 监听流式输出状态
                    .onChange(of: chatViewModel.isStreaming) { isStreaming in
                        print("📡 流式输出状态变化: isStreaming=\(isStreaming), isAtBottom=\(isAtBottom)")
                        if isStreaming {
                            // 开始流式输出时，如果在底部则滚动到底部
                            if isAtBottom {
                                print("🚀 开始流式输出，在底部，滚动到底部")
                                scrollToBottom(proxy: proxy, animated: true)
                            } else {
                                print("⚠️ 开始流式输出，但不在底部，不滚动")
                            }
                        } else {
                            // 停止流式输出时，如果在底部则滚动到底部
                            print("🛑 停止流式输出")
                            if !chatViewModel.messages.isEmpty && isAtBottom {
                                scrollToBottom(proxy: proxy, animated: true)
                            }
                        }
                    }
                    // 监听消息数组的变化（包括内容变化），确保流式更新时滚动
                    .onReceive(chatViewModel.$messages) { updatedMessages in
                        // 流式输出时，如果在底部则立即滚动到底部
                        if chatViewModel.isStreaming && !updatedMessages.isEmpty && isAtBottom {
                            print("📝 流式消息更新，滚动到底部")
                            scrollToBottom(proxy: proxy, animated: false)
                        } else if chatViewModel.isStreaming && !updatedMessages.isEmpty && !isAtBottom {
                            print("⚠️ 流式消息更新，但不在底部，不滚动")
                        }
                    }
                    
                    // 回到底部按钮（当不在底部时显示，底部居中）
                    if !isAtBottom {
                        ScrollToBottomButton {
                            // 点击按钮后，滚动到底部
                            print("🔘 点击回到底部按钮")
                            scrollToBottomButton(proxy: proxy)
                        }
                        .padding(.bottom, 0)  // 距离底部更远，避免遮挡输入框
                        .transition(.asymmetric(
                            insertion: .scale.combined(with: .opacity),
                            removal: .scale.combined(with: .opacity)
                        ))
                        .animation(.spring(response: 0.3, dampingFraction: 0.7), value: isAtBottom)
                    }
                }
            }
        }
    }
    
    /// 滚动到底部
    private func scrollToBottom(proxy: ScrollViewProxy, animated: Bool) {
        if chatViewModel.messages.isEmpty {
            print("⚠️ scrollToBottom: 消息为空，不滚动")
            return
        }
        
        let lastIndex = chatViewModel.messages.count - 1
        let lastMessage = chatViewModel.messages[lastIndex]
        let scrollId = "msg-\(lastIndex)-\(lastMessage.content.hashValue)"
        
        print("📜 scrollToBottom: scrollId=\(scrollId), animated=\(animated), isAtBottom=\(isAtBottom)")
        
        if animated {
            withAnimation(.easeOut(duration: 0.2)) {
                proxy.scrollTo(scrollId, anchor: .bottom)
            }
        } else {
            // 流式更新时使用无动画滚动，更平滑
            proxy.scrollTo(scrollId, anchor: .bottom)
        }
    }
    
    /// 点击回到底部按钮时的滚动
    private func scrollToBottomButton(proxy: ScrollViewProxy) {
        scrollToBottom(proxy: proxy, animated: true)
        // 滚动后标记为在底部（延迟一点确保滚动完成）
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) {
            isAtBottom = true
            print("✅ 点击按钮后，标记为在底部")
        }
    }
    
    // MARK: - 消息输入区域
    private var messageInputArea: some View {
        HStack(spacing: 12) {
            // 消息输入框
            TextField("\(petModelView.petDetail?.baseInfo.name ?? "宠物")怎么啦?", text: $messageText)
                .textFieldStyle(PlainTextFieldStyle())
                .focused($isFocused)
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
                .background(Color.gray.opacity(0.1))
                .cornerRadius(20)
            
            // 发送按钮
            Button(action: {
                sendMessage()
                isFocused = false
            }) {
                ZStack {
                    Circle()
                        .fill(Color.orange)
                        .frame(width: 36, height: 36)
                    
                    Image(systemName: "paperplane.fill")
                        .font(.system(size: 16))
                        .foregroundColor(.white)
                }
            }
            .disabled(messageText.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty)
        }
        .padding(.horizontal, 16)
        .padding(.vertical, 12)
        .padding(.bottom, 42) // TabBar 高度
        .background(Color.white)
    }
    
    // MARK: - 初始化聊天
    private func initializeChat() {

        isLoading = true
        errorMessage = nil
        
        Task {
            do {
                try await chatViewModel.startChat()
                isLoading = false
            } catch {
                errorMessage = error.localizedDescription
                isLoading = false
            }
        }
    }
    
    // MARK: - 发送消息
    private func sendMessage() {
        let trimmedMessage = messageText.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmedMessage.isEmpty else { return }
        
        messageText = ""
        
        Task {
            do {
                try await chatViewModel.sendMessage(trimmedMessage)
            } catch {
                errorMessage = "发送消息失败: \(error.localizedDescription)"
            }
        }
    }
    
    // MARK: - 加载会话
    private func loadSession(_ session: ChatSession) async {
        do {
            try await chatViewModel.loadSession(session)
        } catch {
            errorMessage = "加载会话失败: \(error.localizedDescription)"
        }
    }
}

// MARK: - 消息气泡组件
struct MessageBubbleView: View {
    let message: ChatMessage
    
    // 使用计算属性确保视图能够响应内容变化
    private var messageContent: String {
        message.content
    }
    
    var body: some View {
        HStack {
            if message.isFromUser {
                Spacer()
                
                VStack(alignment: .trailing, spacing: 4) {
                    HStack(alignment: .top) {
                        Markdown(messageContent)
                            .fixedSize(horizontal: false, vertical: true)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 12)
                            .foregroundColor(.white)
                            .background(Color.orange)
                            .cornerRadius(16)
                        
                        // 用户头像
                        Circle()
                            .fill(Color.orange.opacity(0.3))
                            .frame(width: 32, height: 32)
                            .overlay(
                                Image(systemName: "person.fill")
                                    .font(.caption)
                                    .foregroundColor(.white)
                            )
                    }
                }
            } else {
                VStack(alignment: .leading, spacing: 4) {
                    HStack(alignment: .top) {
                        // AI头像
                        Circle()
                            .fill(Color.blue.opacity(0.3))
                            .frame(width: 32, height: 32)
                            .overlay(
                                Image(systemName: "pawprint.fill")
                                    .font(.caption)
                                    .foregroundColor(.white)
                            )
                        
                        Markdown(messageContent)
                            .fixedSize(horizontal: false, vertical: true)
                            .padding(.horizontal, 16)
                            .padding(.vertical, 12)
                            .background(Color.gray.opacity(0.1))
                            .cornerRadius(16)
                    }
                }
                
                Spacer()
            }
        }
    }
}

// MARK: - 滚动位置检测
struct ScrollOffsetPreferenceKey: PreferenceKey {
    static var defaultValue: CGFloat = 0
    static func reduce(value: inout CGFloat, nextValue: () -> CGFloat) {
        value = nextValue()
    }
}


// MARK: - 回到底部按钮
struct ScrollToBottomButton: View {
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            ZStack {
                Circle()
                    .fill(Color.orange)
                    .frame(width: 28, height: 28)
                
                Image(systemName: "arrow.down")
                    .font(.system(size: 12, weight: .semibold))
                    .foregroundColor(.white)
            }
            .shadow(color: .black.opacity(0.3), radius: 8, x: 0, y: 4)
        }
    }
}

// MARK: - 打字指示器
struct TypingIndicatorView: View {
    @State private var animationOffset: CGFloat = 0
    
    var body: some View {
        HStack {
            Circle()
                .fill(Color.blue.opacity(0.3))
                .frame(width: 32, height: 32)
                .overlay(
                    HStack(spacing: 2) {
                        ForEach(0..<3) { index in
                            Circle()
                                .fill(Color.white)
                                .frame(width: 4, height: 4)
                                .offset(y: animationOffset)
                                .animation(
                                    Animation.easeInOut(duration: 0.6)
                                        .repeatForever()
                                        .delay(Double(index) * 0.2),
                                    value: animationOffset
                                )
                        }
                    }
                )
            
            RoundedRectangle(cornerRadius: 16)
                .fill(Color.gray.opacity(0.1))
                .frame(width: 60, height: 32)
                .overlay(
                    HStack(spacing: 2) {
                        ForEach(0..<3) { index in
                            Circle()
                                .fill(Color.gray.opacity(0.5))
                                .frame(width: 4, height: 4)
                                .offset(y: animationOffset)
                                .animation(
                                    Animation.easeInOut(duration: 0.6)
                                        .repeatForever()
                                        .delay(Double(index) * 0.2),
                                    value: animationOffset
                                )
                        }
                    }
                )
            
            Spacer()
        }
        .onAppear {
            animationOffset = -2
        }
    }
}

#Preview {
    AIVetChatView()
}
