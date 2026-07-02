//
//  PetProfileView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

struct PetProfileView: View {
    @StateObject private var petModelView = PetModelView.createMockPetModelView()
    @State private var isLoading = false
    @State private var errorMessage: String?
    @Environment(\.dismiss) private var dismiss
    
    var body: some View {
        NavigationView {
            ZStack{
                Color.white
                    .ignoresSafeArea()
                
                ScrollView {
                    VStack(spacing: 24) {
                        // 顶部留出按钮空间
                        Spacer()
                            .frame(height: 16)
                        
                        // 宠物基本信息
                        petInfoSection
                        
                        // 照片区域
                        photosSection
                    }
                    .padding(.horizontal, 20)
                    .padding(.bottom, 40)
                }
            }.navigationTitle(petModelView.pet.name)
                .navigationBarTitleDisplayMode(.inline)
                .toolbar {
                    ToolbarItem(placement: .navigationBarTrailing) {
                        NavigationLink(destination: EditPetProfileView()) {
                            Image(systemName: "pencil")
                                .font(.system(size: 16, weight: .medium))
                        }
                    }
                }
        }
    }
    
    // MARK: - 宠物基本信息
    private var petInfoSection: some View {
        VStack(spacing: 20) {
            // 宠物头像
            ZStack {
                Circle()
                    .fill(Color.gray.opacity(0.2))
                    .frame(width: 120, height: 120)
                
                Group {
                    if let avatarUrl = petModelView.pet.avatarUrl, !avatarUrl.isEmpty {
                        AsyncImage(url: URL(string: avatarUrl)) { image in
                            image
                                .resizable()
                                .aspectRatio(contentMode: .fill)
                                .clipShape(Circle())
                        } placeholder: {
                            Image(systemName: "photo")
                                .font(.system(size: 40))
                                .foregroundColor(.gray)
                        }
                    } else {
                        Image(systemName: "photo")
                            .font(.system(size: 40))
                            .foregroundColor(.gray)
                    }
                }
            }
            
            // 宠物信息卡片
            VStack(spacing: 16) {
                // 第一行：生日和年龄
                HStack(spacing: 16) {
                    // 生日卡片
                    VStack(spacing: 8) {
                        Text("Birthday")
                            .font(.caption)
                            .foregroundColor(.gray)
                        
                        Text(petModelView.pet.birthday ?? "未知")
                            .font(.headline)
                            .fontWeight(.bold)
                            .foregroundColor(.black)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(Color.gray.opacity(0.05))
                    .cornerRadius(12)
                    
                    // 年龄卡片
                    VStack(spacing: 8) {
                        Text("Age")
                            .font(.caption)
                            .foregroundColor(.gray)
                        
                        Text(petModelView.pet.age ?? "未知")
                            .font(.headline)
                            .fontWeight(.bold)
                            .foregroundColor(.black)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(Color.gray.opacity(0.05))
                    .cornerRadius(12)
                }
                
                // 第二行：性别和绝育状态
                HStack(spacing: 16) {
                    // 性别卡片
                    VStack(spacing: 8) {
                        Text("Gender")
                            .font(.caption)
                            .foregroundColor(.gray)
                        
                        Text(petModelView.pet.genderDisplayText)
                            .font(.headline)
                            .fontWeight(.bold)
                            .foregroundColor(.black)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(Color.gray.opacity(0.05))
                    .cornerRadius(12)
                    
                    // 绝育状态卡片
                    VStack(spacing: 8) {
                        Text("Sterilization")
                            .font(.caption)
                            .foregroundColor(.gray)
                        
                        Text(petModelView.pet.sterilizationDisplayText)
                            .font(.headline)
                            .fontWeight(.bold)
                            .foregroundColor(.black)
                    }
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(Color.gray.opacity(0.05))
                    .cornerRadius(12)
                }
            }.padding(.top,30)
        }
    }
    
    // MARK: - 照片区域
    private var photosSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            Text("Photos")
                .font(.title3)
                .fontWeight(.bold)
                .foregroundColor(.black)
            
            LazyVGrid(columns: Array(repeating: GridItem(.flexible(), spacing: 12), count: 3), spacing: 12) {
                // 显示宠物头像
                if let avatarUrl = petModelView.pet.avatarUrl, !avatarUrl.isEmpty {
                    AsyncImage(url: URL(string: avatarUrl)) { image in
                        image
                            .resizable()
                            .aspectRatio(contentMode: .fill)
                            .frame(height: 100)
                            .clipShape(RoundedRectangle(cornerRadius: 12))
                    } placeholder: {
                        RoundedRectangle(cornerRadius: 12)
                            .fill(Color.gray.opacity(0.2))
                            .frame(height: 100)
                            .overlay(
                                Image(systemName: "photo")
                                    .font(.title2)
                                    .foregroundColor(.gray)
                            )
                    }
                }
                
                // 添加照片按钮
                Button(action: {
                    // 添加照片功能
                    print("添加照片功能")
                }) {
                    ZStack {
                        RoundedRectangle(cornerRadius: 12)
                            .fill(Color.gray.opacity(0.1))
                            .aspectRatio(1, contentMode: .fit)
                            .overlay(
                                RoundedRectangle(cornerRadius: 12)
                                    .stroke(Color.gray.opacity(0.3), style: StrokeStyle(lineWidth: 1, dash: [5]))
                            )
                        
                        Image(systemName: "plus")
                            .font(.title2)
                            .foregroundColor(.gray)
                    }
                }
                .buttonStyle(PlainButtonStyle())
            }
        }
    }

}

// MARK: - 照片缩略图组件
struct PhotoThumbnailView: View {
    let photoName: String
    let index: Int
    
    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 12)
                .fill(backgroundColor)
                .aspectRatio(1, contentMode: .fit)
                .overlay(
                    RoundedRectangle(cornerRadius: 12)
                        .stroke(Color.gray.opacity(0.3), lineWidth: 1)
                )
            
            Circle()
                .fill(photoColor)
                .frame(width: photoSize, height: photoSize)
        }
    }
    
    private var backgroundColor: Color {
        switch index {
        case 0: return .black
        case 1: return .white
        case 2: return .brown.opacity(0.3)
        default: return .gray.opacity(0.2)
        }
    }
    
    private var photoColor: Color {
        switch index {
        case 0: return .brown.opacity(0.8)
        case 1: return .brown.opacity(0.6)
        case 2: return .brown.opacity(0.8)
        default: return .brown.opacity(0.7)
        }
    }
    
    private var photoSize: CGFloat {
        switch index {
        case 0: return 60
        case 1: return 50
        case 2: return 40
        default: return 45
        }
    }
}

// MARK: - 设置行组件
struct SettingsRowView: View {
    let icon: String
    let title: String
    let action: () -> Void
    
    var body: some View {
        Button(action: action) {
            HStack(spacing: 16) {
                Image(systemName: icon)
                    .font(.system(size: 20))
                    .foregroundColor(.blue)
                    .frame(width: 24, height: 24)
                
                Text(title)
                    .font(.body)
                    .foregroundColor(.black)
                
                Spacer()
                
                Image(systemName: "chevron.right")
                    .font(.system(size: 14, weight: .medium))
                    .foregroundColor(.gray)
            }
            .padding(.horizontal, 16)
            .padding(.vertical, 16)
        }
        .buttonStyle(PlainButtonStyle())
    }
}

#Preview {
    PetProfileView()
}
