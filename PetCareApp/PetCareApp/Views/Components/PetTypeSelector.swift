//
//  PetTypeSelector.swift
//  PetCareApp
//
//  Created on 2025/12/11.
//

import SwiftUI

/// 宠物类型选择器组件
/// 使用 String 类型支持动态宠物类型扩展
struct PetTypeSelector: View {
    @Binding var selectedType: String
    let onSelect: (String) -> Void
    
    /// 获取宠物类型对应的图片名称
    private func imageName(for petType: String) -> String {
        switch petType {
        case DefaultMetadata.PetType.dog: return "dog"
        case DefaultMetadata.PetType.cat: return "cat"
        default: return "pawprint.fill" // 默认图标
        }
    }
    
    /// 获取宠物类型对应的背景色
    private func backgroundColor(for petType: String) -> Color {
        switch petType {
        case DefaultMetadata.PetType.dog: return Color.appCardSecondary
        case DefaultMetadata.PetType.cat: return Color.appCardTertiary
        default: return Color.gray.opacity(0.2)
        }
    }
    
    var body: some View {
        HStack(spacing: 32) {
            // 狗狗选择
            PetTypeButton(
                petType: DefaultMetadata.PetType.dog,
                isSelected: selectedType == DefaultMetadata.PetType.dog,
                imageName: "dog",
                backgroundColor: Color.appCardSecondary,
                label: MetadataService.shared.findPetType(byValue: DefaultMetadata.PetType.dog)?.label ?? "狗狗"
            ) {
                onSelect(DefaultMetadata.PetType.dog)
            }
            
            // 猫咪选择
            PetTypeButton(
                petType: DefaultMetadata.PetType.cat,
                isSelected: selectedType == DefaultMetadata.PetType.cat,
                imageName: "cat",
                backgroundColor: Color.appCardTertiary,
                label: MetadataService.shared.findPetType(byValue: DefaultMetadata.PetType.cat)?.label ?? "猫咪"
            ) {
                onSelect(DefaultMetadata.PetType.cat)
            }
        }
    }
}

// MARK: - 单个宠物类型按钮
private struct PetTypeButton: View {
    let petType: String
    let isSelected: Bool
    let imageName: String
    let backgroundColor: Color
    let label: String
    let action: () -> Void
    
    // 选中时的缩放效果
    private var scale: CGFloat {
        isSelected ? 1.0 : 0.9
    }
    
    // 选中时的透明度
    private var opacity: Double {
        isSelected ? 1.0 : 0.6
    }
    
    var body: some View {
        Button(action: action) {
            VStack(spacing: 12) {
                // 圆形底色 + 图像
                ZStack {
                    Circle()
                        .stroke(isSelected ? Color.progressIndicator : Color.gray.opacity(0.1), lineWidth: 6)
                        .frame(width: 142, height: 142) 
                        
                    // 圆形底色
                    Circle()
                        .fill(backgroundColor)
                        .frame(width: 142, height: 142)

                    // 宠物图像
                    Image(imageName)
                        .resizable()
                        .aspectRatio(contentMode: .fit)
                        .frame(width: 120, height: 120)
                }
            }
            .scaleEffect(scale)
            .opacity(opacity)
            .animation(.spring(response: 0.3, dampingFraction: 0.7), value: isSelected)
        }
        .buttonStyle(PlainButtonStyle())
    }
}

// MARK: - Preview
#Preview {
    struct PreviewWrapper: View {
        @State private var selectedType: String = DefaultMetadata.PetType.dog
        
        var body: some View {
            VStack(spacing: 40) {
                PetTypeSelector(selectedType: $selectedType) { type in
                    selectedType = type
                }
                
                Text("选中: \(selectedType)")
                    .font(.headline)
            }
            .padding()
            .background(Color.white)
        }
    }
    
    return PreviewWrapper()
}
