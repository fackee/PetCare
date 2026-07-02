//
//  CharacteristicHistoryView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import UIKit

/// 特征历史信息页面
struct CharacteristicHistoryView: View {
    let characteristicType: CharacteristicTypeStyle
    let petId: Int64
    
    @StateObject private var viewModel = CharacteristicHistoryViewModel()
    @Environment(\.dismiss) private var dismiss
    @State private var showingAddRecord = false
    
    var body: some View {
        ZStack {
            Color.white
                .ignoresSafeArea()
            
            if let errorMessage = viewModel.errorMessage {
                VStack(spacing: 16) {
                    Image(systemName: "exclamationmark.triangle")
                        .font(.largeTitle)
                        .foregroundColor(.red)
                    
                    Text("加载失败")
                        .font(.title2)
                        .fontWeight(.bold)
                    
                    Text(errorMessage)
                        .font(.body)
                        .foregroundColor(.gray)
                        .multilineTextAlignment(.center)
                        .padding(.horizontal)
                    
                    Button("重试") {
                        Task {
                            await viewModel.loadHistory(for: petId, characteristicType: characteristicType.rawValue)
                        }
                    }
                    .buttonStyle(.borderedProminent)
                }
            } else if viewModel.histories.isEmpty {
                emptyStateView
            } else {
                VStack(alignment: .leading, spacing: 0) {
                    // 统计信息头部
                    statsHeaderView
                    
                    // Timeline 标题
                    Text("历史记录")
                        .font(.system(size: 24, weight: .semibold, design: .rounded))
                        .foregroundColor(.primary)
                        .padding(.horizontal, 20)
                        .padding(.top, 16)
                        .padding(.bottom, 8)
                    
                    // 时间线内容
                    CharacteristicTimelineView(
                        histories: viewModel.histories,
                        characteristicType: characteristicType
                    )
                }
            }
        }
        .navigationTitle(characteristicType.title)
        .navigationBarTitleDisplayMode(.inline)
        .toolbar {
            ToolbarItem(placement: .navigationBarTrailing) {
                Button(action: {
                    showingAddRecord = true
                }) {
                    Image(systemName: "plus")
                        .font(.system(size: 16, weight: .medium))
                }
            }
        }
        .sheet(isPresented: $showingAddRecord) {
            AddCharacteristicRecordView(
                petId: petId,
                characteristicType: characteristicType,
                onRecordAdded: {
                    Task {
                        await viewModel.loadHistory(for: petId, characteristicType: characteristicType.rawValue)
                    }
                }
            )
        }
        .onAppear {
            Task {
                print("🔄 开始加载特征历史: \(characteristicType.rawValue), 宠物ID: \(petId)")
                await viewModel.loadHistory(for: petId, characteristicType: characteristicType.rawValue)
                print("✅ 特征历史加载完成，记录数: \(viewModel.histories.count)")
            }
        }
    }
    
    // MARK: - 空状态视图
    private var emptyStateView: some View {
        VStack(spacing: 20) {
            Image(systemName: characteristicType.icon)
                .font(.system(size: 60))
                .foregroundColor(characteristicColor.opacity(0.5))
            
            Text("暂无\(characteristicType.title)记录")
                .font(.title2)
                .fontWeight(.bold)
                .foregroundColor(.primary)
            
            Text("点击右上角的 + 按钮添加第一条记录")
                .font(.body)
                .foregroundColor(.secondary)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 40)
            
            Button(action: {
                showingAddRecord = true
            }) {
                HStack {
                    Image(systemName: "plus")
                    Text("添加记录")
                }
                .font(.headline)
                .foregroundColor(.white)
                .padding(.horizontal, 24)
                .padding(.vertical, 12)
                .background(characteristicColor)
                .cornerRadius(8)
            }
        }
    }
    
    // MARK: - 告警提示头部
    private var statsHeaderView: some View {
        VStack(spacing: 0) {
            // 获取最新记录的诊断信息
            if let latestHistory = viewModel.histories.first,
               let diagnosisInfo = latestHistory.diagnosisInfo,
               !diagnosisInfo.isEmpty {
                // 告警提示卡片
                HStack(spacing: 12) {
                    // 告警图标
                    ZStack {
                        Circle()
                            .fill(alertColor.opacity(0.15))
                            .frame(width: 44, height: 44)
                        
                        Image(systemName: alertIcon)
                            .font(.system(size: 20, weight: .semibold, design: .rounded))
                            .foregroundColor(alertColor)
                    }
                    
                    // 告警内容
                    VStack(alignment: .leading, spacing: 4) {
                        HStack(spacing: 6) {
                            Text(alertTitle)
                                .font(.system(size: 15, weight: .semibold, design: .rounded))
                                .foregroundColor(alertColor)
                            
                            Text("· \(latestHistory.relativeTimeDescription)")
                                .font(.system(size: 12, weight: .medium, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                        
                        Text(diagnosisInfo)
                            .font(.system(size: 14, weight: .regular, design: .rounded))
                            .foregroundColor(.primary.opacity(0.8))
                            .lineLimit(2)
                            .fixedSize(horizontal: false, vertical: true)
                    }
                    
                    Spacer()
                }
                .padding(16)
                .background(
                    RoundedRectangle(cornerRadius: 16)
                        .fill(alertColor.opacity(0.08))
                        .overlay(
                            RoundedRectangle(cornerRadius: 16)
                                .stroke(alertColor.opacity(0.2), lineWidth: 1)
                        )
                )
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
            } else {
                // 无告警时显示正常状态
                HStack(spacing: 12) {
                    ZStack {
                        Circle()
                            .fill(Color.green.opacity(0.15))
                            .frame(width: 44, height: 44)
                        
                        Image(systemName: "checkmark.circle.fill")
                            .font(.system(size: 20, weight: .semibold, design: .rounded))
                            .foregroundColor(.green)
                    }
                    
                    VStack(alignment: .leading, spacing: 4) {
                        Text("\(characteristicType.title)状态正常")
                            .font(.system(size: 15, weight: .semibold, design: .rounded))
                            .foregroundColor(.green)
                        
                        if let stats = viewModel.stats {
                            Text("共\(stats.totalRecords)条记录")
                                .font(.system(size: 12, weight: .medium, design: .rounded))
                                .foregroundColor(.secondary)
                        }
                    }
                    
                    Spacer()
                }
                .padding(16)
                .background(
                    RoundedRectangle(cornerRadius: 16)
                        .fill(Color.green.opacity(0.08))
                        .overlay(
                            RoundedRectangle(cornerRadius: 16)
                                .stroke(Color.green.opacity(0.2), lineWidth: 1)
                        )
                )
                .padding(.horizontal, 16)
                .padding(.vertical, 12)
            }
        }
    }
    
    // MARK: - 告警样式计算属性
    private var alertColor: Color {
        // 根据诊断信息内容判断告警级别
        if let diagnosisInfo = viewModel.histories.first?.diagnosisInfo?.lowercased() {
            if diagnosisInfo.contains("严重") || diagnosisInfo.contains("紧急") || diagnosisInfo.contains("危险") {
                return .red
            } else if diagnosisInfo.contains("异常") || diagnosisInfo.contains("注意") || diagnosisInfo.contains("警告") {
                return .orange
            }
        }
        return .orange
    }
    
    private var alertIcon: String {
        if let diagnosisInfo = viewModel.histories.first?.diagnosisInfo?.lowercased() {
            if diagnosisInfo.contains("严重") || diagnosisInfo.contains("紧急") || diagnosisInfo.contains("危险") {
                return "exclamationmark.triangle.fill"
            }
        }
        return "exclamationmark.circle.fill"
    }
    
    private var alertTitle: String {
        if let diagnosisInfo = viewModel.histories.first?.diagnosisInfo?.lowercased() {
            if diagnosisInfo.contains("严重") || diagnosisInfo.contains("紧急") || diagnosisInfo.contains("危险") {
                return "紧急告警"
            } else if diagnosisInfo.contains("异常") || diagnosisInfo.contains("注意") {
                return "健康提醒"
            }
        }
        return "诊断提示"
    }
    
    private var characteristicColor: Color {
        switch characteristicType {
        case .hair: return .brown
        case .stool: return .brown
        case .eye: return .blue
        case .nose: return .pink
        case .ear: return .orange
        case .other: return .gray
        }
    }
}

/// 统计卡片视图
struct StatCardView: View {
    let title: String
    let value: String
    let icon: String
    
    var body: some View {
        VStack(spacing: 8) {
            Image(systemName: icon)
                .font(.title3)
                .foregroundColor(.blue)
            
            Text(value)
                .font(.headline)
                .fontWeight(.bold)
                .foregroundColor(.primary)
            
            Text(title)
                .font(.caption)
                .foregroundColor(.secondary)
        }
        .frame(maxWidth: .infinity)
        .padding(.vertical, 12)
        .background(Color.white)
        .cornerRadius(8)
        .shadow(color: .black.opacity(0.05), radius: 2, x: 0, y: 1)
    }
}

/// 添加特征记录视图
struct AddCharacteristicRecordView: View {
    let petId: Int64
    let characteristicType: CharacteristicTypeStyle
    let onRecordAdded: () -> Void
    
    @Environment(\.dismiss) private var dismiss
    @State private var selectedImage: UIImage?
    @State private var diagnosisInfo = ""
    @State private var isUploading = false
    @State private var errorMessage: String?
    @State private var showingImagePicker = false
    @State private var showingActionSheet = false
    @StateObject private var imageUploadService = ImageUploadService.shared
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 24) {
                    // 特征类型信息
                    HStack(spacing: 12) {
                        ZStack {
                            Circle()
                                .fill(characteristicColor.opacity(0.2))
                                .frame(width: 50, height: 50)
                            
                            Image(systemName: characteristicType.icon)
                                .font(.title2)
                                .foregroundColor(characteristicColor)
                        }
                        
                        VStack(alignment: .leading, spacing: 4) {
                            Text("添加\(characteristicType.title)记录")
                                .font(.title2)
                                .fontWeight(.bold)
                                .foregroundColor(.primary)
                            
                            Text("记录当前状态和观察结果")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        
                        Spacer()
                    }
                    .padding(.horizontal, 16)
                    
                    // 图片选择区域
                    VStack(spacing: 16) {
                        Text("添加照片（可选）")
                            .font(.headline)
                            .foregroundColor(.primary)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        
                        if let selectedImage = selectedImage {
                            Image(uiImage: selectedImage)
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                                .frame(height: 200)
                                .clipShape(RoundedRectangle(cornerRadius: 12))
                                .overlay(
                                    Button(action: {
                                        self.selectedImage = nil
                                    }) {
                                        Image(systemName: "xmark.circle.fill")
                                            .font(.title2)
                                            .foregroundColor(.white)
                                            .background(Color.black.opacity(0.5))
                                            .clipShape(Circle())
                                    }
                                    .padding(8),
                                    alignment: .topTrailing
                                )
                        } else {
                            Button(action: {
                                showingActionSheet = true
                            }) {
                                RoundedRectangle(cornerRadius: 12)
                                    .fill(Color.gray.opacity(0.1))
                                    .frame(height: 200)
                                    .overlay(
                                        VStack(spacing: 8) {
                                            Image(systemName: "camera")
                                                .font(.title)
                                                .foregroundColor(.gray)
                                            Text("点击添加照片")
                                                .font(.body)
                                                .foregroundColor(.gray)
                                        }
                                    )
                            }
                        }
                    }
                    .padding(.horizontal, 16)
                    
                    // 诊断信息输入
                    VStack(spacing: 16) {
                        Text("观察记录")
                            .font(.headline)
                            .foregroundColor(.primary)
                            .frame(maxWidth: .infinity, alignment: .leading)
                        
                        TextEditor(text: $diagnosisInfo)
                            .frame(minHeight: 120)
                            .padding(12)
                            .background(Color.gray.opacity(0.1))
                            .cornerRadius(8)
                            .overlay(
                                RoundedRectangle(cornerRadius: 8)
                                    .stroke(Color.gray.opacity(0.3), lineWidth: 1)
                            )
                    }
                    .padding(.horizontal, 16)
                    
                    // 上传进度
                    if imageUploadService.isUploading {
                        VStack(spacing: 8) {
                            ProgressView(value: imageUploadService.uploadProgress, total: 1.0)
                                .progressViewStyle(LinearProgressViewStyle())
                            
                            Text("正在上传图片... \(Int(imageUploadService.uploadProgress * 100))%")
                                .font(.caption)
                                .foregroundColor(.secondary)
                        }
                        .padding(.horizontal, 16)
                    }
                    
                    // 错误信息
                    if let errorMessage = errorMessage ?? imageUploadService.errorMessage {
                        Text(errorMessage)
                            .font(.caption)
                            .foregroundColor(.red)
                            .padding(.horizontal, 16)
                    }
                    
                    Spacer(minLength: 100)
                }
            }
            .navigationTitle("添加记录")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("取消") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("保存") {
                        saveRecord()
                    }
                    .disabled(isUploading || imageUploadService.isUploading || diagnosisInfo.isEmpty)
                }
            }
        }
        .sheet(isPresented: $showingImagePicker) {
            ImagePicker(
                selectedImage: $selectedImage,
                isPresented: $showingImagePicker,
                sourceType: .photoLibrary
            )
        }
        .actionSheet(isPresented: $showingActionSheet) {
            ActionSheet(
                title: Text("选择图片来源"),
                buttons: [
                    .default(Text("相册")) {
                        showingImagePicker = true
                    },
                    .cancel()
                ]
            )
        }
    }
    
    private var characteristicColor: Color {
        switch characteristicType {
        case .hair: return .brown
        case .stool: return .brown
        case .eye: return .blue
        case .nose: return .pink
        case .ear: return .orange
        case .other: return .gray
        }
    }
    
    private func saveRecord() {
        Task {
            await performSaveRecord()
        }
    }
    
    @MainActor
    private func performSaveRecord() async {
        isUploading = true
        errorMessage = nil
        
        do {
            var imageURL: String?
            
            // 如果有选择的图片，先上传图片
            if let image = selectedImage {
                imageURL = try await imageUploadService.uploadImage(image)
            }
            
            // 调用后端API保存特征历史记录
            try await saveCharacteristicHistory(imageURL: imageURL)
            
            // 保存成功，关闭页面并刷新列表
            onRecordAdded()
            dismiss()
            
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isUploading = false
    }
    
    private func saveCharacteristicHistory(imageURL: String?) async throws {
        let request = CharacteristicRequest(
            petId: petId,
            characteristicType: characteristicType.rawValue,
            imageUrl: imageURL,
            diagnosisInfo: diagnosisInfo.isEmpty ? nil : diagnosisInfo
        )
        
        let response: APIResponse<CharacteristicHistory> = try await NetworkManager.shared.authenticatedRequestWithRefresh(
            endpoint: "/characteristics",
            method: .POST,
            body: try JSONEncoder().encode(request),
            responseType: APIResponse<CharacteristicHistory>.self
        )
        
        guard response.success else {
            throw NSError(domain: "CharacteristicError", code: -1, userInfo: [NSLocalizedDescriptionKey: response.message])
        }
        
        print("✅ 特征历史记录保存成功: \(String(describing: response.data))")
    }
}

#Preview {
    CharacteristicHistoryView(
        characteristicType: .hair,
        petId: 1
    )
}
