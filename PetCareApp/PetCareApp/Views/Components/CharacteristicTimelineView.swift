//
//  CharacteristicTimelineView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

/// 特征时间线视图组件
struct CharacteristicTimelineView: View {
    let histories: [CharacteristicHistory]
    let characteristicType: CharacteristicTypeStyle
    
    @State private var selectedHistory: CharacteristicHistory?
    @State private var showingImageDetail = false
    
    // 时间线卡片的柔和背景色调
    private let cardColors: [Color] = [
        Color(red: 0.85, green: 0.78, blue: 0.95),  // 淡紫色
        Color(red: 0.78, green: 0.88, blue: 0.98),  // 淡蓝色
        Color(red: 0.80, green: 0.95, blue: 0.85),  // 淡绿色
        Color(red: 0.98, green: 0.90, blue: 0.78),  // 淡橙色
        Color(red: 0.95, green: 0.82, blue: 0.85),  // 淡粉色
    ]
    
    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: 0) {
                ForEach(Array(sortedHistories.enumerated()), id: \.element.id) { index, history in
                    TimelineCardView(
                        history: history,
                        characteristicType: characteristicType,
                        isFirst: index == 0,
                        isLast: index == sortedHistories.count - 1,
                        cardColor: cardColors[index % cardColors.count],
                        onTap: {
                            selectedHistory = history
                            if history.imageUrl != nil {
                                showingImageDetail = true
                            }
                        }
                    )
                }
            }
            .padding(.leading, 20)
            .padding(.trailing, 16)
            .padding(.vertical, 16)
        }
        .sheet(isPresented: $showingImageDetail) {
            if let history = selectedHistory {
                ImageDetailView(history: history)
            }
        }
    }
    
    /// 按时间排序的特征历史（最新在前）
    private var sortedHistories: [CharacteristicHistory] {
        histories.sorted { $0.recordTime > $1.recordTime }
    }
}

/// 时间线卡片视图
struct TimelineCardView: View {
    let history: CharacteristicHistory
    let characteristicType: CharacteristicTypeStyle
    let isFirst: Bool
    let isLast: Bool
    let cardColor: Color
    let onTap: () -> Void
    
    var body: some View {
        HStack(alignment: .top, spacing: 0) {
            // 左侧时间线
            TimelineIndicator(isFirst: isFirst, isLast: isLast, nodeColor: cardColor)
                .frame(width: 30)
            
            // 右侧卡片
            TimelineCardContent(
                history: history,
                characteristicType: characteristicType,
                cardColor: cardColor
            )
            .padding(.leading, 12)
            .padding(.bottom, isLast ? 0 : 12)
        }
        .contentShape(Rectangle())
        .onTapGesture {
            onTap()
        }
    }
}

/// 时间线指示器（左侧圆点和连接线）
struct TimelineIndicator: View {
    let isFirst: Bool
    let isLast: Bool
    let nodeColor: Color
    
    // 时间线颜色
    private let lineColor = Color(red: 0.3, green: 0.25, blue: 0.45)
    
    var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .top) {
                // 垂直连接线
                if !isLast {
                    Rectangle()
                        .fill(lineColor)
                        .frame(width: 2)
                        .offset(x: 0, y: isFirst ? 10 : 0)
                        .frame(maxHeight: .infinity)
                }
                
                // 顶部连接线（非首个节点）
                if !isFirst {
                    Rectangle()
                        .fill(lineColor)
                        .frame(width: 2, height: 10)
                        .offset(y: 0)
                }
                
                // 圆形节点 - 填充颜色与卡片一致
                Circle()
                    .fill(nodeColor)
                    .frame(width: 16, height: 16)
                    .overlay(
                        Circle()
                            .stroke(lineColor.opacity(0.5), lineWidth: 1)
                    )
                    .offset(y: 10)
            }
            .frame(width: 16)
            .frame(maxWidth: .infinity, alignment: .center)
        }
    }
}

/// 时间线卡片内容
struct TimelineCardContent: View {
    let history: CharacteristicHistory
    let characteristicType: CharacteristicTypeStyle
    let cardColor: Color
    
    var body: some View {
        HStack(alignment: .top, spacing: 12) {
            // 宠物图片/占位图
            petImageView
                .frame(width: 60, height: 60)
                .clipShape(RoundedRectangle(cornerRadius: 30))
            
            // 日期和描述
            VStack(alignment: .leading, spacing: 4) {
                Text(formattedDate)
                    .font(.system(size: 15, weight: .semibold))
                    .foregroundColor(.primary)
                
                Text(history.diagnosisInfo ?? "暂无描述")
                    .font(.system(size: 14))
                    .foregroundColor(.primary.opacity(0.8))
                    .lineLimit(2)
                    .multilineTextAlignment(.leading)
            }
            
            Spacer(minLength: 0)
        }
        .padding(.horizontal, 14)
        .padding(.vertical, 20)
        .background(cardColor)
        .clipShape(RoundedRectangle(cornerRadius: 20))
    }
    
    // 宠物图片视图
    @ViewBuilder
    private var petImageView: some View {
        if let imageUrl = history.imageUrl, !imageUrl.isEmpty {
            AsyncImage(url: URL(string: imageUrl)) { phase in
                switch phase {
                case .success(let image):
                    image
                        .resizable()
                        .aspectRatio(contentMode: .fill)
                case .failure:
                    placeholderImage
                case .empty:
                    ProgressView()
                        .frame(width: 44, height: 44)
                        .background(Color.white.opacity(0.5))
                @unknown default:
                    placeholderImage
                }
            }
        } else {
            placeholderImage
        }
    }
    
    // 占位图
    private var placeholderImage: some View {
        ZStack {
            Color.white.opacity(0.6)
            Image(systemName: characteristicType.icon)
                .font(.system(size: 20))
                .foregroundColor(characteristicColor.opacity(0.7))
        }
    }
    
    // 格式化日期
    private var formattedDate: String {
        let formatters = [
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        ]
        
        for format in formatters {
            let inputFormatter = DateFormatter()
            inputFormatter.dateFormat = format
            
            if let date = inputFormatter.date(from: history.recordTime) {
                let outputFormatter = DateFormatter()
                outputFormatter.locale = Locale(identifier: "en_US")
                outputFormatter.dateFormat = "MMM d, yyyy"
                return outputFormatter.string(from: date)
            }
        }
        
        return history.recordTime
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

/// 图片详情视图
struct ImageDetailView: View {
    let history: CharacteristicHistory
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        NavigationView {
            ScrollView {
                VStack(spacing: 20) {
                    // 图片
                    if let imageUrl = history.imageUrl, !imageUrl.isEmpty {
                        AsyncImage(url: URL(string: imageUrl)) { image in
                            image
                                .resizable()
                                .aspectRatio(contentMode: .fit)
                                .cornerRadius(12)
                        } placeholder: {
                            RoundedRectangle(cornerRadius: 12)
                                .fill(Color.gray.opacity(0.2))
                                .aspectRatio(1, contentMode: .fit)
                                .overlay(
                                    ProgressView()
                                        .scaleEffect(1.5)
                                )
                        }
                    }
                    
                    // 详细信息
                    VStack(alignment: .leading, spacing: 12) {
                        // 记录时间
                        HStack {
                            Image(systemName: "clock")
                                .foregroundColor(.secondary)
                            Text(history.formattedRecordTime)
                                .font(.body)
                                .foregroundColor(.primary)
                        }
                        
                        // 特征类型
                        HStack {
                            Image(systemName: CharacteristicTypeStyle(rawValue: history.characteristicType)?.icon ?? "questionmark.circle")
                                .foregroundColor(.secondary)
                            Text(CharacteristicTypeStyle(rawValue: history.characteristicType)?.title ?? "未知")
                                .font(.body)
                                .foregroundColor(.primary)
                        }
                        
                        // 诊断信息
                        if let diagnosisInfo = history.diagnosisInfo, !diagnosisInfo.isEmpty {
                            VStack(alignment: .leading, spacing: 8) {
                                Text("诊断信息")
                                    .font(.headline)
                                    .foregroundColor(.primary)
                                
                                Text(diagnosisInfo)
                                    .font(.body)
                                    .foregroundColor(.primary)
                                    .multilineTextAlignment(.leading)
                            }
                        }
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding()
                    .background(Color.gray.opacity(0.1))
                    .cornerRadius(12)
                }
                .padding()
            }
            .navigationTitle("特征详情")
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("完成") {
                        dismiss()
                    }
                }
            }
        }
    }
}

#Preview {
    let sampleHistories = [
        CharacteristicHistory(
            id: 1,
            petId: 1,
            characteristicType: "HAIR",
            imageUrl: nil,
            diagnosisInfo: "First check-up completed.",
            recordTime: "2024-10-25 10:30:00",
            gmtCreate: nil,
            gmtModified: nil
        ),
        CharacteristicHistory(
            id: 2,
            petId: 1,
            characteristicType: "HAIR",
            imageUrl: nil,
            diagnosisInfo: "Vaccination scheduled.",
            recordTime: "2024-11-01 15:20:00",
            gmtCreate: nil,
            gmtModified: nil
        ),
        CharacteristicHistory(
            id: 3,
            petId: 1,
            characteristicType: "HAIR",
            imageUrl: nil,
            diagnosisInfo: "A vacation complete in options.",
            recordTime: "2024-10-10 09:00:00",
            gmtCreate: nil,
            gmtModified: nil
        ),
        CharacteristicHistory(
            id: 4,
            petId: 1,
            characteristicType: "HAIR",
            imageUrl: nil,
            diagnosisInfo: "Medical checkup, surgical passons.",
            recordTime: "2024-11-01 08:00:00",
            gmtCreate: nil,
            gmtModified: nil
        )
    ]
    
    VStack(alignment: .leading) {
        Text("历史记录")
            .font(.system(size: 24, weight: .semibold, design: .rounded))
            .padding(.horizontal, 20)
            .padding(.top, 16)
        
        CharacteristicTimelineView(
            histories: sampleHistories,
            characteristicType: .hair
        )
    }
}
