//
//  OnboardingViewModel.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit
import Combine
import AuthenticationServices

@MainActor
class OnboardingViewModel: ObservableObject {
    // MARK: - Published Properties
    @Published var currentStep: Int = 1
    @Published var pet: Pet = PetModelView.createDefaultPet()
    @Published var isLoading: Bool = false
    @Published var errorMessage: String?
    
    // 第四步健康信息
    @Published var isVaccinated: Bool = false
    @Published var vaccinationDate: Date = Date()
    @Published var selectedVaccineName: String? = nil  // 选中的疫苗类型
    @Published var isDewormed: Bool = false
    @Published var lastDewormingDate: Date = Date()
    @Published var selectedDewormingType: String? = nil  // 选中的驱虫类型
    
    // 元数据服务
    @Published var metadataService = MetadataService.shared
    
    // MARK: - Private Properties
    private let maxSteps = 5
    private var coordinator: AppCoordinator?
    private let registrationService = RegistrationService.shared
    private let petService = PetService.shared
    
    // MARK: - Computed Properties
    var canProceed: Bool {
        switch currentStep {
        case 1:
            return !pet.name.isEmpty && !pet.petType.isEmpty
        case 2:
            return !pet.name.isEmpty  // 照片是可选的
        case 3:
            return !(pet.birthday?.isEmpty ?? true) && !(pet.breed?.isEmpty ?? true)
        case 4:
            return pet.isSpayedNeutered && isVaccinated && isDewormed
        case 5:
            return true
        default:
            return false
        }
    }
    
    var progressPercentage: Double {
        return Double(currentStep) / Double(maxSteps)
    }
    
    // MARK: - Public Methods


    func stepTitle(step: Int) -> String {
        switch step {
        case 1:
            return "初识毛孩子"
        case 2:
            return "毛孩子头像"
        case 3:
            return "毛孩子基础信息"
        case 4:
            return "毛孩子健康档案"
        case 5:
            return "最后一步"
        default:
            return ""
        }
    }

    func stepSubtitleTop(step: Int) -> String {
        switch step {
        case 1:
            return "选择"
        case 2:
            return "添加"
        case 3:
            return "帮助我们"
        case 4:
            return "记录"
        case 5:
            return "Apple"
        default:
            return ""
        }
    }
    
    func stepSubtitleBottom(step: Int) -> String {
        switch step {
        case 1:
            return "毛孩子类型"
        case 2:
            return "毛孩子照片"
        case 3:
            return "更好地了解毛孩子"
        case 4:
            return "毛孩子健康信息"
        case 5:
            return "登录并保存"
        default:
            return ""
        }
    }
    
    // MARK: - 元数据便捷访问
    
    /// 获取当前宠物类型对应的疫苗列表
    var availableVaccineTypes: [EnumItem] {
        metadataService.vaccineTypes(for: pet.petType)
    }
    
    /// 获取驱虫类型列表
    var availableDewormingTypes: [EnumItem] {
        metadataService.dewormingTypes
    }
    
    /// 获取宠物类型列表
    var availablePetTypes: [EnumItem] {
        metadataService.petTypes
    }
    
    /// 获取性别列表
    var availableGenders: [EnumItem] {
        metadataService.genders
    }
    
    // MARK: - 第四步健康信息更新方法
    func updateVaccinationStatus(_ isVaccinated: Bool) {
        self.isVaccinated = isVaccinated
        if !isVaccinated {
            self.selectedVaccineName = nil
        }
    }
    
    func updateVaccinationDate(_ date: Date) {
        self.vaccinationDate = date
    }
    
    func updateSelectedVaccineName(_ vaccineName: String?) {
        self.selectedVaccineName = vaccineName
    }
    
    func updateDewormingStatus(_ isDewormed: Bool) {
        self.isDewormed = isDewormed
        if !isDewormed {
            self.selectedDewormingType = nil
        }
    }
    
    func updateLastDewormingDate(_ date: Date) {
        self.lastDewormingDate = date
    }
    
    func updateSelectedDewormingType(_ dewormingType: String?) {
        self.selectedDewormingType = dewormingType
    }
    
    /// 加载元数据
    func loadMetadata() async {
        await metadataService.ensureLoaded()
    }
    
    /// 前进到下一步
    func nextStep() {
        guard currentStep < maxSteps else { return }
        currentStep += 1
    }
    
    /// 返回到上一步
    func previousStep() {
        guard currentStep > 1 else { return }
        currentStep -= 1
    }
    
    /// 跳过引导流程
    func skipOnboarding() {
        // 可以在这里添加跳过逻辑，比如设置默认值
        currentStep = maxSteps
    }
    
    /// 更新宠物信息
    func updatePetName(_ name: String) {
        pet = Pet(name: name, petType: pet.petType, avatarUrl: pet.avatarUrl, birthday: pet.birthday, breed: pet.breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: pet.isSterilized)
    }
    
    func updatePetType(_ petType: String) {
        pet = Pet(name: pet.name, petType: petType, avatarUrl: pet.avatarUrl, birthday: pet.birthday, breed: pet.breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: pet.isSterilized)
        // 更换宠物类型时，清空已选择的疫苗（因为不同宠物疫苗不同）
        selectedVaccineName = nil
    }
    
    func updatePetPhoto(_ image: UIImage?) {
        // 由于Pet模型不再有photo属性，我们需要上传图片并设置avatarUrl
        if let image = image {
            Task {
                await uploadPetPhoto(image)
            }
        }
    }
    
    /// 上传宠物照片
    func uploadPetPhoto(_ image: UIImage) async {
        do {
            let imageURL = try await petService.uploadPetImage(image)
            pet = Pet(name: pet.name, petType: pet.petType, avatarUrl: imageURL, birthday: pet.birthday, breed: pet.breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: pet.isSterilized)
            print("图片上传成功: \(imageURL)")
        } catch {
            errorMessage = error.localizedDescription
        }
    }
    
    func updatePetBirthday(_ birthday: String) {
        pet = Pet(name: pet.name, petType: pet.petType, avatarUrl: pet.avatarUrl, birthday: birthday, breed: pet.breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: pet.isSterilized)
    }
    
    func updatePetBreed(_ breed: String) {
        pet = Pet(name: pet.name, petType: pet.petType, avatarUrl: pet.avatarUrl, birthday: pet.birthday, breed: breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: pet.isSterilized)
    }
    
    func updatePetGender(_ gender: String) {
        pet = Pet(name: pet.name, petType: pet.petType, avatarUrl: pet.avatarUrl, birthday: pet.birthday, breed: pet.breed, gender: gender, isSterilized: pet.isSterilized)
    }
    
    func updateSpayedNeuteredStatus(_ isSpayedNeutered: Bool) {
        pet = Pet(name: pet.name, petType: pet.petType, avatarUrl: pet.avatarUrl, birthday: pet.birthday, breed: pet.breed, gender: pet.gender ?? DefaultMetadata.Gender.male, isSterilized: isSpayedNeutered)
    }
    
    /// 设置协调器
    func setCoordinator(_ coordinator: AppCoordinator) {
        self.coordinator = coordinator
    }
    
    /// 完成引导流程 - 使用注册服务
    func completeOnboarding() async {
        isLoading = true
        errorMessage = nil
        
        // 验证宠物信息
        let validation = registrationService.validateRegistrationInfo(pet)
        guard validation.isValid else {
            errorMessage = validation.errorMessage
            isLoading = false
            return
        }
        
        do {
            // 这里需要Apple登录，实际使用时需要传入identityToken和authorizationCode
            // 暂时跳过注册，直接导航到主界面
            print("宠物信息验证通过: \(pet.name)")
            
            // 导航到主界面
            coordinator?.completeOnboarding()
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    /// 处理Apple登录结果
    func handleAppleSignInResult(_ result: Result<ASAuthorization, Error>) async {
        isLoading = true
        errorMessage = nil
        
        switch result {
        case .success(let authorization):
            await handleAppleAuthorization(authorization)
        case .failure(let error):
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    /// 处理Apple授权结果
    private func handleAppleAuthorization(_ authorization: ASAuthorization) async {
        guard let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential else {
            errorMessage = "无法获取Apple登录凭据"
            return
        }
        
        do {
            // 获取身份token
            guard let identityToken = appleIDCredential.identityToken,
                  let identityTokenString = String(data: identityToken, encoding: .utf8) else {
                errorMessage = "无法获取身份token"
                return
            }
            
            // 获取授权码（可选）
            let authorizationCode: String?
            if let authCode = appleIDCredential.authorizationCode {
                authorizationCode = String(data: authCode, encoding: .utf8)
            } else {
                authorizationCode = nil
            }
            
            // 格式化疫苗日期（如果已接种）
            let vaccineDateString: String? = isVaccinated ? formatDateForAPI(vaccinationDate) : nil
            
            // 格式化驱虫日期（如果已驱虫）
            let dewormingDateString: String? = isDewormed ? formatDateForAPI(lastDewormingDate) : nil
            
            // 尝试使用Apple登录信息进行注册
            _ = try await registrationService.registerUserWithPet(
                pet: pet,
                identityToken: identityTokenString,
                authorizationCode: authorizationCode,
                vaccineName: isVaccinated ? selectedVaccineName : nil,
                lastVaccinationDate: vaccineDateString,
                dewormingType: isDewormed ? selectedDewormingType : nil,
                lastDewormingDate: dewormingDateString
            )
            
            // 登录成功，完成引导流程
            await completeOnboarding()
            
        } catch {
            errorMessage = error.localizedDescription
        }
    }
    
    /// 格式化日期为API需要的格式（yyyy-MM-dd）
    private func formatDateForAPI(_ date: Date) -> String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter.string(from: date)
    }
}
