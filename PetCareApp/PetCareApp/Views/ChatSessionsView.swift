//
//  ChatSessionsView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

struct ChatSessionsView: View {
    @StateObject private var sessionsViewModel = ChatSessionsViewModel()
    @Environment(\.presentationMode) var presentationMode
    @Binding var selectedSession: ChatSession?
    
    var body: some View {
        NavigationView {
            VStack(spacing: 0) {
                // 头部
                HStack {
                    Text("Recent Sessions")
                        .font(.title2)
                        .fontWeight(.bold)
                        .foregroundColor(.black)
                    
                    Spacer()
                    
                    Button("Done") {
                        presentationMode.wrappedValue.dismiss()
                    }
                    .foregroundColor(.blue)
                }
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
                .background(Color.white)
                
                Divider()
                
                // 会话列表
                if sessionsViewModel.sessions.isEmpty {
                    VStack(spacing: 16) {
                        Spacer()
                        
                        Image(systemName: "bubble.left.and.bubble.right")
                            .font(.system(size: 60))
                            .foregroundColor(.gray.opacity(0.5))
                        
                        Text("No Recent Sessions")
                            .font(.title3)
                            .foregroundColor(.gray)
                        
                        Text("Start a new conversation with AI Vet")
                            .font(.body)
                            .foregroundColor(.gray)
                            .multilineTextAlignment(.center)
                        
                        Spacer()
                    }
                    .padding()
                } else {
                    List {
                        ForEach(sessionsViewModel.sessions) { session in
                            ChatSessionRowView(session: session) {
                                selectedSession = session
                                presentationMode.wrappedValue.dismiss()
                            }
                        }
                        .onDelete(perform: deleteSession)
                    }
                    .listStyle(PlainListStyle())
                }
            }
            .navigationBarHidden(true)
        }
        .onAppear {
            sessionsViewModel.loadSessions()
        }
    }
    
    private func deleteSession(at offsets: IndexSet) {
        sessionsViewModel.deleteSession(at: offsets)
    }
}

// MARK: - 会话行视图
struct ChatSessionRowView: View {
    let session: ChatSession
    let onTap: () -> Void
    
    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Text(session.title)
                        .font(.headline)
                        .foregroundColor(.black)
                    
                    Spacer()
                    
                    Text(session.createdAt, style: .relative)
                        .font(.caption)
                        .foregroundColor(.gray)
                }
                
                if let lastMessage = session.messages.last {
                    Text(lastMessage.content)
                        .font(.body)
                        .foregroundColor(.gray)
                        .lineLimit(2)
                        .multilineTextAlignment(.leading)
                }
                
                HStack {
                    Text("\(session.messages.count) messages")
                        .font(.caption)
                        .foregroundColor(.blue)
                    
                    Spacer()
                    
                    if session.messages.contains(where: { !$0.isFromUser }) {
                        HStack(spacing: 4) {
                            Circle()
                                .fill(Color.green)
                                .frame(width: 6, height: 6)
                            
                            Text("AI Responded")
                                .font(.caption)
                                .foregroundColor(.green)
                        }
                    }
                }
            }
            .padding(.vertical, 8)
        }
        .buttonStyle(PlainButtonStyle())
    }
}

// MARK: - 会话管理视图模型
@MainActor
class ChatSessionsViewModel: ObservableObject {
    @Published var sessions: [ChatSession] = []
    
    init() {
        loadSessions()
    }
    
    func loadSessions() {
        // 模拟加载会话数据（暂时使用UUID作为sessionId）
        let sampleSessions = [
            ChatSession(sessionId: UUID().uuidString, title: "Buddy's Ear Problem"),
            ChatSession(sessionId: UUID().uuidString, title: "Muffin's Appetite Issue"),
            ChatSession(sessionId: UUID().uuidString, title: "General Health Check")
        ]
        
        // 为每个会话添加示例消息
        var updatedSessions = sampleSessions
        for i in 0..<updatedSessions.count {
            updatedSessions[i].messages = [
                ChatMessage(content: "Hello! I'm your AI Pet Doctor. How can I help you and your furry friend today?", isFromUser: false),
                ChatMessage(content: "My dog has been scratching his ears a lot.", isFromUser: true),
                ChatMessage(content: "I understand your concern. Frequent ear scratching can indicate several issues.", isFromUser: false)
            ]
        }
        
        sessions = updatedSessions
    }
    
    func deleteSession(at offsets: IndexSet) {
        sessions.remove(atOffsets: offsets)
    }
    
    func createNewSession() -> ChatSession {
        let newSession = ChatSession(sessionId: UUID().uuidString, title: "New Consultation")
        sessions.insert(newSession, at: 0)
        return newSession
    }
}

#Preview {
    ChatSessionsView(selectedSession: .constant(nil))
}
