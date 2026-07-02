//
//  OnboardingView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import AuthenticationServices
import Network

struct OnboardingView: View {
    @StateObject private var viewModel = OnboardingViewModel()
    @State private var petPhoto: UIImage?
    @State private var showingDatePicker = false
    @State private var showingVaccinationDatePicker = false
    @State private var showingDewormingDatePicker = false
    @State private var showingImagePicker = false
    @State private var networkPermissionGranted = false
    @State private var showingNetworkAlert = false
    @State private var previousStep: Int = 1  // 用于追踪滑动方向
    @EnvironmentObject private var coordinator: AppCoordinator
    
    var body: some View {
        VStack(spacing: 0) {

            // 进度指示器
            progressIndicatorSection

            // 标题
            titleSection(title: viewModel.stepTitle(step: viewModel.currentStep), subtitleTop: viewModel.stepSubtitleTop(step: viewModel.currentStep),subtitleBottom: viewModel.stepSubtitleBottom(step: viewModel.currentStep))
            // 网络权限请求
            if !networkPermissionGranted {
                networkPermissionSection
            }

            // 使用 TabView 实现流畅的滑动切换
            TabView(selection: $viewModel.currentStep) {
                stepOneContent
                    .tag(1)
                
                stepTwoContent
                    .tag(2)
                
                stepThreeContent
                    .tag(3)
                
                stepFourContent
                    .tag(4)
                
                stepFiveContent
                    .tag(5)
            }
            .tabViewStyle(.page(indexDisplayMode: .never))
            .onChange(of: viewModel.currentStep) { oldValue, newValue in
                // 禁止左滑前进（只能通过按钮前进）
                // 允许右滑返回
                if newValue > previousStep {
                    // 尝试左滑前进 -> 阻止
                    viewModel.currentStep = previousStep
                } else {
                    // 右滑返回 -> 允许，更新 previousStep
                    previousStep = newValue
                }
            }

            HStack {
                // 底部按钮
                if viewModel.currentStep == 5 {
                    // Apple登录按钮 - 使用自定义组件
                    AppleSignInButton.black(
                        onRequest: { request in
                            // 配置Apple登录请求
                            request.requestedScopes = [.fullName, .email]
                        },
                        onCompletion: { result in
                            Task {
                                await viewModel.handleAppleSignInResult(result)
                            }
                        },
                        isLoading: viewModel.isLoading
                    )
                    .padding(.horizontal, 20)
                    .padding(.bottom, 30)
                } else {
                    // 普通下一步按钮
                    OnboardingButton.next(action: {
                        // 通过按钮前进时，同步更新 previousStep
                        previousStep = viewModel.currentStep + 1
                        viewModel.nextStep()
                    }, isEnabled: viewModel.canProceed)
                    .frame(maxWidth: 220)
                    .padding(.horizontal, 20)
                    .padding(.vertical, 12)
                }
                Spacer()
            }
            
            // 错误信息显示
            if let errorMessage = viewModel.errorMessage {
                Text(errorMessage)
                    .foregroundColor(.red)
                    .font(.system(size: 12, weight: .regular, design: .rounded))
                    .padding(.horizontal, 20)
                    .padding(.bottom, 10)
            }
        }
        .background(Color.white)
        .onAppear {
            viewModel.setCoordinator(coordinator)
            requestNetworkPermission()
            // 加载元数据
            Task {
                await viewModel.loadMetadata()
            }
        }
        .sheet(isPresented: $showingDatePicker) {
            DatePickerSheet(
                title: "选择生日",
                selectedDate: Binding(
                    get: { 
                        if let date = DateFormatter.birthdayFormatter.date(from: viewModel.pet.birthday ?? "") {
                            return date
                        }
                        return Date()
                    },
                    set: { date in
                        let formatter = DateFormatter.birthdayFormatter
                        viewModel.updatePetBirthday(formatter.string(from: date))
                    }
                )
            )
        }
        .sheet(isPresented: $showingVaccinationDatePicker) {
            DatePickerSheet(
                title: "选择接种时间",
                selectedDate: $viewModel.vaccinationDate
            )
        }
        .sheet(isPresented: $showingDewormingDatePicker) {
            DatePickerSheet(
                title: "选择驱虫时间",
                selectedDate: $viewModel.lastDewormingDate
            )
        }
        .sheet(isPresented: $showingImagePicker) {
            ImagePicker(
                selectedImage: $petPhoto,
                isPresented: $showingImagePicker,
                sourceType: .photoLibrary
            )
        }
        .onChange(of: petPhoto) { newImage in
            if let image = newImage {
                // 异步上传图片
                Task {
                    await viewModel.uploadPetPhoto(image)
                }
            }
        }
        .alert("网络连接问题", isPresented: $showingNetworkAlert) {
            Button("重试") {
                requestNetworkPermission()
            }
            Button("跳过", role: .cancel) {
                networkPermissionGranted = true
            }
        } message: {
            Text("无法连接到网络，请检查您的网络设置或WiFi连接。")
        }
    }

    private var progressIndicatorSection: some View {
        HStack(alignment: .top, spacing: 8) {
            ForEach(1...5, id: \.self) { step in
                Rectangle()
                    .fill(step <= viewModel.currentStep ? Color.progressIndicator : Color.progressIndicatorSecondary)
                    .frame(width: step == viewModel.currentStep ? 48 : 24, height: 8)
                    .cornerRadius(4)
                    .animation(.spring(response: 0.35, dampingFraction: 0.7), value: viewModel.currentStep)
            }
            Spacer()
        }
        .padding(.vertical, 20)
        .padding(.horizontal, 20)
    }

    private func titleSection(title: String, subtitleTop: String,subtitleBottom: String) -> some View {
        HStack {
            VStack(alignment: .leading, spacing: 0) {
                Text(title)
                    .font(.system(size: 24, weight: .semibold, design: .rounded))
                    .fontWeight(.semibold)
                    .foregroundColor(Color.appTextSecondary)
                Text(subtitleTop)
                    .font(.system(size: 42, weight: .bold, design: .rounded))
                    .foregroundColor(Color.appText)
                    .multilineTextAlignment(.leading)
                    .padding(.top,20)
                Text(subtitleBottom)
                    .font(.system(size: 42, weight: .bold, design: .rounded))
                    .foregroundColor(Color.appText)
                    .multilineTextAlignment(.leading)
                    .padding(.top,4)
            }
            Spacer()
        }
        .padding(.horizontal, 20)
        .padding(.vertical, 38)
    }
    
    // 第一步内容
    private var stepOneContent: some View {
        VStack(spacing: 40) {
             Spacer()
            // 宠物类型选择和名称输入（仅在网络权限授权后显示）
            if networkPermissionGranted {
                // 宠物类型选择 - 圆形图标样式
                PetTypeSelector(
                    selectedType: Binding(
                        get: { viewModel.pet.petType },
                        set: { _ in }
                    )
                ) { petType in
                    viewModel.updatePetType(petType)
                }
                .padding(.top, 20)
            }
            Spacer()
        }
        .padding(.horizontal, 20)
    }
    
    // 第二步内容 - 添加照片
    private var stepTwoContent: some View {
        VStack(spacing: 30) {  
            Spacer()

            HStack {
                TextField("毛孩子昵称", text: Binding(
                    get: { viewModel.pet.name },
                    set: { viewModel.updatePetName($0) }
                ))
                .font(.system(size: 20, weight: .semibold, design: .rounded))
                .padding(.horizontal, 28)
                .frame(height: 62)
                .background(Color.gray.opacity(0.1))
                .cornerRadius(20)
                .overlay(
                    RoundedRectangle(cornerRadius: 20)
                        .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                ) 
            }.padding(.horizontal, 48)
            // 照片上传区域
            Button(action: {
                showingImagePicker = true
            }) {
                VStack(spacing: 16) {
                    ZStack {
                        Circle()
                            .stroke(Color.progressIndicator, style: StrokeStyle(lineWidth: 6, dash: [8]))
                            .frame(width: 128, height: 128)
                        
                        if let photo = petPhoto {
                            ZStack {
                                Image(uiImage: photo)
                                    .resizable()
                                    .aspectRatio(contentMode: .fill)
                                    .frame(width: 128, height: 128)
                                    .clipShape(Circle())
                                
                                // 上传状态指示器
                                if viewModel.isLoading {
                                    Circle()
                                        .fill(Color.progressIndicatorSecondary)
                                        .frame(width: 128, height: 128)
                                        .overlay(
                                            ProgressView()
                                                .progressViewStyle(CircularProgressViewStyle(tint: .white))
                                                .scaleEffect(0.8)
                                        )
                                }
                            }
                        } else {
                            VStack(spacing: 8) {
                                Image(systemName: "camera.fill")
                                    .font(.system(size: 60, weight: .regular, design: .rounded))
                                    .foregroundColor(Color.progressIndicator)
                                
                                Image(systemName: "plus.circle.fill")
                                    .font(.system(size: 20,weight: .bold, design: .rounded))
                                    .foregroundColor(Color.progressIndicator)
                                    .offset(x: 20, y: -20)
                            }
                        }
                    }
                    
                    Text(viewModel.isLoading ? "上传中..." : "上传照片")
                        .font(.system(size: 20,weight: .bold, design: .rounded))
                        .foregroundColor(Color.progressIndicator)
                }
            }.padding(.top, 20)
            Spacer()
        }
        .padding(.horizontal, 20)
    }
    
    // 第三步内容 - 宠物详细信息
    private var stepThreeContent: some View {
        VStack(spacing: 30) {
            // 输入字段
            VStack(spacing: 20) {
                stepThreeBirthdaySection
                stepThreeBreedSection
                stepThreeGenderSection
            }
        }
        .padding(.horizontal, 20)
    }
    
    // MARK: - 第四步内容 - 健康档案
    private var stepFourContent: some View {
        ScrollView {
            VStack(spacing: 12) {
                Spacer()
                // 绝育状态
                stepFourSpayedSection
                Spacer()
                // 疫苗接种
                stepFourVaccinationSection
                Spacer()
                // 驱虫记录
                stepFourDewormingSection
                Spacer()
            }
            .padding(.horizontal, 20)
        }
    }
    
    // 第四步 - 疫苗接种部分
    private var stepFourVaccinationSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            // 是否接种疫苗
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text("是否接种疫苗")
                        .font(.system(size: 17, weight: .semibold, design: .rounded))
                        .foregroundColor(.black)
                }
                
                Spacer()
                
                Toggle("", isOn: $viewModel.isVaccinated)
                    .toggleStyle(SwitchToggleStyle(tint: Color.progressIndicator))
            }
            
            // 疫苗详情（仅在已接种时显示）
            if viewModel.isVaccinated {
                VStack(alignment: .leading, spacing: 12) {
                    // 疫苗类型选择
                    VStack(alignment: .leading, spacing: 8) {
                        Text("疫苗类型")
                            .font(.system(size: 15, weight: .medium, design: .rounded))
                            .foregroundColor(.gray)
                        
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(viewModel.availableVaccineTypes, id: \.value) { vaccine in
                                    VaccineTypeChip(
                                        vaccine: vaccine,
                                        isSelected: viewModel.selectedVaccineName == vaccine.value,
                                        onTap: {
                                            viewModel.updateSelectedVaccineName(vaccine.value)
                                        }
                                    )
                                }
                            }
                            .padding(.horizontal, 2)
                        }
                    }
                    
                    // 最近接种时间
                    VStack(alignment: .leading, spacing: 8) {
                        Text("最近接种时间")
                            .font(.system(size: 15, weight: .medium, design: .rounded))
                            .foregroundColor(.gray)
                        
                        Button(action: {
                            showingVaccinationDatePicker = true
                        }) {
                            HStack {
                                let dateText = DateFormatter.birthdayFormatter.string(from: viewModel.vaccinationDate)
                                
                                Text(dateText)
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .foregroundColor(.black)
                                
                                Spacer()
                                
                                Image(systemName: "calendar")
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .foregroundColor(.gray)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 10)
                            .background(
                                RoundedRectangle(cornerRadius: 10)
                                    .fill(Color.gray.opacity(0.1))
                            )
                            .overlay(
                                RoundedRectangle(cornerRadius: 10)
                                    .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                            )
                        }
                    }
                }
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .animation(.easeInOut(duration: 0.3), value: viewModel.isVaccinated)
    }
    
    // 第四步 - 驱虫记录部分
    private var stepFourDewormingSection: some View {
        VStack(alignment: .leading, spacing: 16) {
            // 是否驱虫
            HStack {
                VStack(alignment: .leading, spacing: 4) {
                    Text("是否驱虫")
                        .font(.system(size: 17, weight: .semibold, design: .rounded))
                        .foregroundColor(.black)
                }
                
                Spacer()
                
                Toggle("", isOn: $viewModel.isDewormed)
                    .toggleStyle(SwitchToggleStyle(tint: Color.progressIndicator))
            }
            
            // 驱虫详情（仅在已驱虫时显示）
            if viewModel.isDewormed {
                VStack(alignment: .leading, spacing: 12) {
                    // 驱虫类型选择
                    VStack(alignment: .leading, spacing: 8) {
                        Text("驱虫类型")
                            .font(.system(size: 15, weight: .medium, design: .rounded))
                            .foregroundColor(.gray)
                        
                        ScrollView(.horizontal, showsIndicators: false) {
                            HStack(spacing: 8) {
                                ForEach(viewModel.availableDewormingTypes, id: \.value) { deworming in
                                    DewormingTypeChip(
                                        deworming: deworming,
                                        isSelected: viewModel.selectedDewormingType == deworming.value,
                                        onTap: {
                                            viewModel.updateSelectedDewormingType(deworming.value)
                                        }
                                    )
                                }
                            }
                            .padding(.horizontal, 2)
                        }
                    }
                    
                    // 最近驱虫时间
                    VStack(alignment: .leading, spacing: 8) {
                        Text("最近驱虫时间")
                            .font(.system(size: 20, weight: .bold, design: .rounded))
                            .fontWeight(.medium)
                            .foregroundColor(.gray)
                        
                        Button(action: {
                            showingDewormingDatePicker = true
                        }) {
                            HStack {
                                let dateText = DateFormatter.birthdayFormatter.string(from: viewModel.lastDewormingDate)
                                
                                Text(dateText)
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .foregroundColor(.black)
                                
                                Spacer()
                                
                                Image(systemName: "calendar")
                                    .font(.system(size: 14, weight: .medium, design: .rounded))
                                    .foregroundColor(.gray)
                            }
                            .padding(.horizontal, 12)
                            .padding(.vertical, 10)
                            .background(
                                RoundedRectangle(cornerRadius: 10)
                                    .fill(Color.gray.opacity(0.1))
                            )
                            .overlay(
                                RoundedRectangle(cornerRadius: 10)
                                    .stroke(Color.gray.opacity(0.2), lineWidth: 1)
                            )
                        }
                    }
                }
                .transition(.opacity.combined(with: .move(edge: .top)))
            }
        }
        .animation(.easeInOut(duration: 0.3), value: viewModel.isDewormed)
    }
    
    // MARK: - 第五步内容 - Apple 登录
    private var stepFiveContent: some View {
        VStack(spacing: 30) {
            Spacer()
            
            // 图标
            Image(systemName: "checkmark.seal.fill")
                .font(.system(size: 80, weight: .regular, design: .rounded))
                .foregroundColor(Color.progressIndicator)
            
            // 提示文字
            VStack(spacing: 12) {
                Text("信息已准备就绪")
                    .font(.system(size: 22, weight: .bold, design: .rounded))
                    .foregroundColor(.black)
                
                Text("使用 Apple 账号登录，安全保存您的宠物信息")
                    .font(.system(size: 17, weight: .regular, design: .rounded))
                    .foregroundColor(.gray)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 20)
            }
            
            Spacer()
        }
        .padding(.horizontal, 20)
    }
    
    // 第三步生日输入部分
    private var stepThreeBirthdaySection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("生日")
                .font(.system(size: 20,weight: .bold, design: .rounded))
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            Button(action: {
                showingDatePicker = true
            }) {
                HStack {
                    let birthdayText = viewModel.pet.birthday ?? "2025-10-01"
                    let textColor: Color = viewModel.pet.birthday != nil ? .black : .gray
                    
                    Text(birthdayText)
                        .font(.system(size: 20,weight: .semibold, design: .rounded))
                        .foregroundColor(textColor)
                    
                    Spacer()
                    
                    Image(systemName: "calendar")
                        .font(.system(size: 20,weight: .bold, design: .rounded))
                        .foregroundColor(.gray)
                }
                .padding(.horizontal, 28)
                .frame(height: 56)
                .background(buttonBackground)
            }
        }
    }
    
    // 第三步品种输入部分
    private var stepThreeBreedSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("品种")
                .font(.system(size: 20,weight: .bold, design: .rounded))
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            TextField("e.g., Golden Retriever", text: Binding(
                get: { viewModel.pet.breed ?? ""},
                set: { viewModel.updatePetBreed($0) }
            ))
            .font(.system(size: 20,weight: .semibold, design: .rounded))
            .padding(.horizontal,28)
            .frame(height:56)
            .background(buttonBackground)
        }
    }
    
    // 第三步性别选择部分
    @Namespace private var genderAnimation
    
    private var stepThreeGenderSection: some View {
        VStack(alignment: .leading, spacing: 8) {
            Text("性别")
                .font(.system(size: 20,weight: .bold, design: .rounded))
                .fontWeight(.medium)
                .foregroundColor(.black)
            
            HStack(spacing: 0) {
                ForEach(viewModel.availableGenders, id: \.value) { gender in
                    genderButton(for: gender)
                }
            }
            .padding(4)
            .background(
                RoundedRectangle(cornerRadius: 12)
                    .fill(Color.gray.opacity(0.2))
            )
        }
    }
    
    // 性别选择按钮
    private func genderButton(for gender: EnumItem) -> some View {
        let isSelected = viewModel.pet.gender == gender.value
        
        return Button(action: {
            withAnimation(.spring(response: 0.35, dampingFraction: 0.7)) {
                viewModel.updatePetGender(gender.value)
            }
        }) {
            Text(gender.label)
                .font(.system(size: 20, weight: .bold, design: .rounded))
                .foregroundColor(isSelected ? .white : .black)
                .frame(maxWidth: .infinity)
                .padding(.vertical, 14)
                .background(
                    ZStack {
                        if isSelected {
                            RoundedRectangle(cornerRadius: 14)
                                .fill(Color.progressIndicator)
                                .matchedGeometryEffect(id: "genderSelector", in: genderAnimation)
                        }
                    }
                )
        }
        .buttonStyle(PlainButtonStyle())
    }
    
    // 第四步绝育状态部分
    private var stepFourSpayedSection: some View {
        HStack {
            VStack(alignment: .leading, spacing: 4) {
                Text("是否已绝育")
                    .font(.system(size: 17, weight: .semibold, design: .rounded))
                    .foregroundColor(.black)
            }
            
            Spacer()
            
            Toggle("", isOn: Binding(
                get: { viewModel.pet.isSpayedNeutered },
                set: { viewModel.updateSpayedNeuteredStatus($0) }
            ))
            .toggleStyle(SwitchToggleStyle(tint: Color.progressIndicator))
        }
    }
    
    // 网络权限请求部分
    private var networkPermissionSection: some View {
        VStack(spacing: 20) {
            // 图标
            Image(systemName: "wifi")
                .font(.system(size: 60, weight: .regular, design: .rounded))
                .foregroundColor(.orange)
            
            // 标题
            Text("网络权限")
                .font(.system(size: 22, weight: .bold, design: .rounded))
                .foregroundColor(.black)
            
            // 描述
            Text("为了提供更好的服务，我们需要访问网络权限来同步您的宠物信息。")
                .font(.system(size: 17, weight: .regular, design: .rounded))
                .foregroundColor(.gray)
                .multilineTextAlignment(.center)
                .padding(.horizontal, 20)
            
            // 权限说明
            VStack(alignment: .leading, spacing: 8) {
                HStack {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(.green)
                    Text("同步宠物健康数据")
                        .font(.system(size: 17, weight: .regular, design: .rounded))
                }
                
                HStack {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(.green)
                    Text("获取AI兽医建议")
                        .font(.system(size: 17, weight: .regular, design: .rounded))
                }
                
                HStack {
                    Image(systemName: "checkmark.circle.fill")
                        .foregroundColor(.green)
                    Text("云端备份宠物档案")
                        .font(.system(size: 17, weight: .regular, design: .rounded))
                }
            }
            .padding(.horizontal, 20)
            
            // 授权按钮
            Button(action: {
                requestNetworkPermission()
            }) {
                Text("允许网络访问")
                    .font(.system(size: 17, weight: .semibold, design: .rounded))
                    .foregroundColor(.white)
                    .frame(maxWidth: .infinity)
                    .padding(.vertical, 16)
                    .background(Color.orange)
                    .cornerRadius(12)
            }
            .padding(.horizontal, 20)
        }
    }
    
    // 请求网络权限
    private func requestNetworkPermission() {
        // 检查网络状态
        let monitor = NWPathMonitor()
        let queue = DispatchQueue(label: "NetworkMonitor")
        
        monitor.pathUpdateHandler = { path in
            DispatchQueue.main.async {
                if path.status == .satisfied {
                    self.networkPermissionGranted = true
                } else {
                    self.showingNetworkAlert = true
                }
                monitor.cancel()
            }
        }
        
        monitor.start(queue: queue)
    }
    
    // MARK: - Computed Properties
    
    private var buttonBackground: some View {
        RoundedRectangle(cornerRadius: 28)
            .fill(Color.gray.opacity(0.1))
            .overlay(
                RoundedRectangle(cornerRadius: 28)
                    .stroke(Color.gray.opacity(0.2), lineWidth: 1)
            )
    }
}

// MARK: - DatePickerSheet
struct DatePickerSheet: View {
    let title: String
    @Binding var selectedDate: Date
    @Environment(\.dismiss) private var dismiss
    
    init(title: String = "选择日期", selectedDate: Binding<Date>) {
        self.title = title
        self._selectedDate = selectedDate
    }
    
    var body: some View {
        NavigationView {
            VStack {
                DatePicker(title, selection: $selectedDate, in: ...Date(), displayedComponents: .date)
                    .datePickerStyle(WheelDatePickerStyle())
                    .labelsHidden()
                    .padding()
                
                Spacer()
            }
            .navigationTitle(title)
            .navigationBarTitleDisplayMode(.inline)
            .toolbar {
                ToolbarItem(placement: .navigationBarLeading) {
                    Button("取消") {
                        dismiss()
                    }
                }
                
                ToolbarItem(placement: .navigationBarTrailing) {
                    Button("确定") {
                        dismiss()
                    }
                    .fontWeight(.semibold)
                }
            }
        }
    }
}

// MARK: - VaccineTypeChip
/// 疫苗类型选择标签
struct VaccineTypeChip: View {
    let vaccine: EnumItem
    let isSelected: Bool
    let onTap: () -> Void
    
    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: 4) {
                Text(vaccine.label)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
                    .foregroundColor(isSelected ? .white : .black)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(
                RoundedRectangle(cornerRadius: 10)
                    .fill(isSelected ? Color.progressIndicator : Color.gray.opacity(0.1))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 10)
                    .stroke(isSelected ? Color.progressIndicator : Color.gray.opacity(0.2), lineWidth: 1)
            )
        }
        .buttonStyle(PlainButtonStyle())
    }
}

// MARK: - DewormingTypeChip
/// 驱虫类型选择标签
struct DewormingTypeChip: View {
    let deworming: EnumItem
    let isSelected: Bool
    let onTap: () -> Void
    
    var body: some View {
        Button(action: onTap) {
            VStack(alignment: .leading, spacing: 4) {
                Text(deworming.label)
                    .font(.system(size: 14, weight: .medium, design: .rounded))
                    .foregroundColor(isSelected ? .white : .black)
            }
            .padding(.horizontal, 12)
            .padding(.vertical, 8)
            .background(
                RoundedRectangle(cornerRadius: 10)
                    .fill(isSelected ? Color.progressIndicator : Color.gray.opacity(0.1))
            )
            .overlay(
                RoundedRectangle(cornerRadius: 10)
                    .stroke(isSelected ? Color.progressIndicator : Color.gray.opacity(0.2), lineWidth: 1)
            )
        }
        .buttonStyle(PlainButtonStyle())
    }
}

// MARK: - DateFormatter Extension
extension DateFormatter {
    static let birthdayFormatter: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter
    }()
}

#Preview {
    OnboardingView()
        .environmentObject(AppCoordinator())
}
