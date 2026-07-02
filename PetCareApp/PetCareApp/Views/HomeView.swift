//
//  HomeView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI

struct HomeView: View {
    @ObservedObject private var petModelView = PetModelView.shared
    @StateObject private var videoSurveillanceService = VideoSurveillanceService.shared
    @State private var showAuthorizationError = false
    
    var body: some View {
        NavigationView {
            ZStack {
                Color.white
                    .ignoresSafeArea()
                
                if let errorMessage = petModelView.errorMessage {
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
                                await petModelView.loadPetDetail()
                            }
                        }
                        .buttonStyle(.borderedProminent)
                    }
                } else if petModelView.petDetail != nil {
                    VStack(alignment: .leading, spacing: 20) {
                        // 宠物信息头部（新UI）
                        HStack {
                            // 宠物头像
                            Circle()
                                .fill(Color.avatarBackground)
                                .frame(width: 60, height: 60)
                                .overlay(
                                    Group {
                                        if let avatarUrl = petModelView.pet.avatarUrl, !avatarUrl.isEmpty {
                                            AsyncImage(url: URL(string: "avatarUrl")) { image in
                                                image
                                                    .resizable()
                                                    .aspectRatio(contentMode: .fill)
                                            } placeholder: {
                                                Image(systemName: "person.circle")
                                                    .font(.title2)
                                                    .foregroundColor(.gray)
                                            }
                                        } else {
                                            Image(systemName: "person.circle")
                                                .font(.title2)
                                                .foregroundColor(.gray)
                                        }
                                    }
                                )
                            
                            Spacer()
                        }
                        .padding(.horizontal)
                        
                        ScrollView(.vertical, showsIndicators: false) {
                            VStack(alignment: .leading, spacing: 20) {
                                // 活动日志（新UI）
                                Text("Notification")
                                    .font(.system(size: 24, design: .rounded))
                                    .fontWeight(.semibold)
                                    .foregroundColor(.appText)
                                    .padding(.horizontal, 20)
                                    .padding(.top, 20)
                                notificationSection
                                
                                // 特征卡片区域（新UI）
                                Text("Characteristics")
                                    .font(.system(size: 24, design: .rounded))
                                    .fontWeight(.semibold)
                                    .foregroundColor(.appText)
                                    .padding(.horizontal, 20)
                                    .padding(.top, 20)
                                characteristicGridSection
                                
                                // 摄像头设备列表（远程功能）
                                cameraDevicesSection
                                
                                Spacer()
                                    .frame(height: 100) // 留出底部导航栏空间
                            }
                        }
                    }
                    .padding(.top)
                } else {
                    VStack(spacing: 16) {
                        Image(systemName: "pawprint")
                            .font(.largeTitle)
                            .foregroundColor(.gray)
                        
                        Text("暂无宠物信息")
                            .font(.title2)
                            .fontWeight(.bold)
                        
                        Text("请先添加您的宠物")
                            .font(.body)
                            .foregroundColor(.gray)
                    }
                }
            }
            .navigationBarHidden(true)
        }
        .onAppear {
            Task {
                await petModelView.loadPetDetail()
                //try? await videoSurveillanceService.fetchDevices()
            }
        }
    }

    // MARK: - 通知区域（新UI）
    private var notificationSection: some View {
        HStack(alignment: .center, spacing: 20) {
            // 摄像头授权按钮
            Button(action: {
                Task {
                    do {
                        try await videoSurveillanceService.startAuthorization()
                        try? await videoSurveillanceService.fetchDevices()
                    } catch {
                        showAuthorizationError = true
                    }
                }
            }) {
                ZStack {
                    Circle()
                        .fill(Color.white)
                        .frame(width: 68, height: 68)
                
                    Image(systemName: videoSurveillanceService.isAuthorizing ? "web.camera.fill" : "web.camera.fill")
                        .font(.title2)
                        .foregroundColor(.black)
                }
            }
            .disabled(videoSurveillanceService.isAuthorizing)
            .opacity(videoSurveillanceService.isAuthorizing ? 0.6 : 1.0)
            
            Text("\(petModelView.pet.name) 今天状态良好，食欲正常，活动积极。")
                .font(.body)
                .fontWeight(.semibold)
                .foregroundColor(.appTextSecondary)
                
            Spacer()
        }
        .padding(.vertical,20)
        .frame(maxWidth: .infinity, minHeight: 120)
        .background(Color.appCardQuinary)
        .cornerRadius(32, corners: [.topLeft,.topRight])
        .alert("授权失败", isPresented: $showAuthorizationError) {
            Button("确定", role: .cancel) { }
        } message: {
            Text(videoSurveillanceService.errorMessage ?? "未知错误")
        }
    }

    // MARK: - 特征网格（新UI - 两列布局）
    @ViewBuilder
    private var characteristicGridSection: some View {
        LazyVGrid(columns: [GridItem(.flexible(), spacing: 16), GridItem(.flexible(), spacing: 16)], spacing: 16) {
            ForEach(petModelView.petDetail?.characteristics ?? [], id: \.characteristicType) { characteristic in
                if let characteristicTypeStyle = characteristic.type {
                    NavigationLink(destination: CharacteristicHistoryView(
                        characteristicType: characteristicTypeStyle,
                        petId: petModelView.petDetail?.baseInfo.id ?? 0
                    )) {
                        characteristicGridItem(characteristicTypeStyle: characteristicTypeStyle)
                    }
                    .buttonStyle(PlainButtonStyle())
                }
            }
        }
        .padding(.horizontal, 20)
    }

    private func characteristicGridItem(characteristicTypeStyle: CharacteristicTypeStyle) -> some View {
        return VStack(alignment: .center, spacing: 12) {
            Spacer()
            ZStack {
                Circle()
                    .fill(Color.white)
                    .frame(width: 68, height: 68)
                
                Image(systemName: characteristicTypeStyle.icon)
                    .font(.title2)
                    .foregroundColor(.black)
            }
            
            Text(characteristicTypeStyle.title)
                .font(.subheadline)
                .fontWeight(.semibold)
                .foregroundColor(characteristicTypeStyle.textColor)

            Spacer()
        }
        .frame(maxWidth: .infinity, minHeight: 140)
        .background(characteristicTypeStyle.backgroundColor)
        .cornerRadius(26)
    }
    
    // MARK: - 摄像头设备列表（远程功能）
    private var cameraDevicesSection: some View {
        VStack(alignment: .leading, spacing: 12) {
            HStack {
                Text("Camera Devices")
                    .font(.system(size: 24, design: .rounded))
                    .fontWeight(.semibold)
                    .foregroundColor(.appText)
                
                Spacer()
                
                if videoSurveillanceService.isLoadingDevices {
                    ProgressView()
                        .scaleEffect(0.8)
                }
            }
            .padding(.horizontal, 20)
            .padding(.top, 20)
            
            if videoSurveillanceService.devices.isEmpty {
                VStack(spacing: 8) {
                    Image(systemName: "camera.fill")
                        .font(.title2)
                        .foregroundColor(.gray.opacity(0.5))
                    Text("暂无授权设备")
                        .font(.body)
                        .foregroundColor(.gray)
                    Text("点击顶部摄像头图标添加设备")
                        .font(.caption)
                        .foregroundColor(.gray.opacity(0.7))
                }
                .frame(maxWidth: .infinity)
                .padding(.vertical, 20)
            } else {
                ScrollView(.horizontal, showsIndicators: false) {
                    HStack(spacing: 12) {
                        ForEach(videoSurveillanceService.devices) { device in
                            DeviceCardView(device: device)
                        }
                    }
                    .padding(.horizontal, 20)
                }
            }
        }
    }
}

// MARK: - Device Card View（远程功能）
struct DeviceCardView: View {
    let device: AuthorizedDevice
    
    var body: some View {
        VStack(alignment: .leading, spacing: 8) {
            HStack {
                Image(systemName: "camera.fill")
                    .font(.title3)
                    .foregroundColor(.blue)
                
                Spacer()
            }
            
            VStack(alignment: .leading, spacing: 4) {
                Text(device.deviceName ?? "未命名设备")
                    .font(.body)
                    .fontWeight(.semibold)
                    .foregroundColor(.black)
                    .lineLimit(1)
                
                if let deviceBrand = device.deviceBrand, !deviceBrand.isEmpty {
                    Text(deviceBrand)
                        .font(.caption)
                        .foregroundColor(.gray)
                }
                
                if let deviceSerial = device.deviceSerial, !deviceSerial.isEmpty {
                    Text("序列号: \(deviceSerial)")
                        .font(.caption2)
                        .foregroundColor(.gray.opacity(0.8))
                        .lineLimit(1)
                }
            }
        }
        .padding(12)
        .frame(width: 160, height: 120)
        .background(Color.white)
        .cornerRadius(12)
        .overlay(
            RoundedRectangle(cornerRadius: 12)
                .stroke(Color.gray.opacity(0.2), lineWidth: 1)
        )
        .shadow(color: .black.opacity(0.05), radius: 4, x: 0, y: 2)
    }
}

#Preview {
    HomeView()
}
