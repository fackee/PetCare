//
//  PetModelView.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit
import Combine

/// 宠物模型视图 - 单宠物状态管理
@MainActor
class PetModelView: ObservableObject {
    
    // MARK: - Singleton
    static let shared = PetModelView()
    
    // MARK: - Published Properties
    @Published var pet: Pet
    @Published var petDetail: PetDetail?
    @Published var isLoading = false
    @Published var errorMessage: String?
    
    // MARK: - Private Properties
    private let petService = PetService.shared
    
    // MARK: - Initialization
    
    /// 私有初始化器，确保单例模式
    private init() {
        self.pet = PetModelView.createDefaultPet()
    }
    
    // MARK: - Public Methods
    
    /// 更新宠物名称
    func updateName(_ name: String) {
        pet = createUpdatedPet(name: name)
    }
    
    /// 更新宠物类型
    func updatePetType(_ petType: String) {
        pet = createUpdatedPet(petType: petType)
    }
    
    /// 更新宠物头像URL
    func updateAvatarUrl(_ avatarUrl: String?) {
        pet = createUpdatedPet(avatarUrl: avatarUrl)
    }
    
    /// 更新宠物生日
    func updateBirthday(_ birthday: String?) {
        pet = createUpdatedPet(birthday: birthday)
    }
    
    /// 更新宠物品种
    func updateBreed(_ breed: String?) {
        pet = createUpdatedPet(breed: breed)
    }
    
    /// 更新宠物性别
    func updateGender(_ gender: String) {
        pet = createUpdatedPet(gender: gender)
    }
    
    /// 更新绝育状态（布尔值）
    func updateSterilizationStatus(_ isSterilized: Bool) {
        pet = createUpdatedPet(isSterilized: isSterilized)
    }
    
    /// 重置为默认值
    func resetToDefault() {
        pet = PetModelView.createDefaultPet()
        petDetail = nil
    }
    
    /// 检查宠物信息是否完整
    func isPetInfoComplete() -> Bool {
        return !pet.name.isEmpty &&
               !(pet.birthday?.isEmpty ?? true) &&
               !(pet.breed?.isEmpty ?? true)
    }
    
    /// 加载宠物数据
    func loadPet() async {
        isLoading = true
        errorMessage = nil
        
        do {
            pet = try await petService.fetchPet()
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    /// 加载宠物详情数据
    func loadPetDetail() async {
        isLoading = true
        errorMessage = nil
        
        do {
            let detail = try await petService.fetchPetDetail()
            petDetail = detail
            pet = detail.baseInfo
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    /// 保存宠物信息到服务器
    func savePet() async -> Bool {
        isLoading = true
        errorMessage = nil
        
        do {
            pet = try await petService.createPet(pet)
            isLoading = false
            return true
        } catch {
            errorMessage = error.localizedDescription
            isLoading = false
            return false
        }
    }
    
    /// 更新宠物信息到服务器
    func updatePetToServer() async -> Bool {
        isLoading = true
        errorMessage = nil
        
        do {
            pet = try await petService.updatePet(pet)
            isLoading = false
            return true
        } catch {
            errorMessage = error.localizedDescription
            isLoading = false
            return false
        }
    }
    
    /// 获取特征卡片
    func getCharacteristicCards() -> [CharacteristicCard] {
        guard let petDetail = petDetail else { return [] }
        
        var cards: [CharacteristicCard] = []
        
        // 按特征类型分组，获取每种类型的最新记录
        let groupedCharacteristics = Dictionary(grouping: petDetail.characteristics) { $0.characteristicType }
        
        for (type, characteristics) in groupedCharacteristics {
            guard let latest = characteristics.max(by: { $0.recordTime < $1.recordTime }) else { continue }
            
            let card = CharacteristicCard(
                type: type,
                imageUrl: latest.imageUrl,
                diagnosisInfo: latest.diagnosisInfo,
                recordTime: latest.recordTime
            )
            cards.append(card)
        }
        
        return cards.sorted { $0.type < $1.type }
    }
    
    // MARK: - Private Methods
    
    /// 创建更新后的Pet实例
    private func createUpdatedPet(
        name: String? = nil,
        petType: String? = nil,
        avatarUrl: String? = nil,
        birthday: String? = nil,
        breed: String? = nil,
        gender: String? = nil,
        isSterilized: Bool? = nil
    ) -> Pet {
        return Pet(
            name: name ?? pet.name,
            petType: petType ?? pet.petType,
            avatarUrl: avatarUrl ?? pet.avatarUrl,
            birthday: birthday ?? pet.birthday,
            breed: breed ?? pet.breed,
            gender: gender ?? pet.gender ?? DefaultMetadata.Gender.male,
            isSterilized: isSterilized ?? pet.isSterilized
        )
    }
    
    // MARK: - Static Methods
    
    /// 创建默认宠物实例
    static func createDefaultPet() -> Pet {
        return Pet(name: "")
    }

    static func createMockPetModelView() -> PetModelView {
        let petModelView = PetModelView()
        petModelView.pet = Pet(
            name: "小明",
            petType: DefaultMetadata.PetType.dog,
            avatarUrl: "https://www.google.com/images/branding/googlelogo/1x/googlelogo_color_272x92dp.png",
            birthday: "2020-01-01"
        )
        petModelView.petDetail = PetDetail(
            baseInfo: petModelView.pet, characteristics: []
        )
        return petModelView
    }
}


// MARK: - Pet Extensions
extension Pet {
    
    /// 获取显示用的性别文本
    var genderDisplayText: String {
        if let genderValue = gender {
            // 从默认元数据中查找显示名称
            return DefaultMetadata.genders.first { $0.value == genderValue }?.label ?? genderValue
        }
        return "未知"
    }
    
    /// 获取显示用的绝育状态文本
    var sterilizationDisplayText: String {
        switch isSterilized {
        case true: return "已绝育"
        case false: return "未绝育"
        case nil: return "未知"
        }
    }
    
    /// 获取显示用的类型文本
    var typeDisplayText: String {
        // 从默认元数据中查找显示名称
        return DefaultMetadata.petTypes.first { $0.value == petType }?.label ?? petType
    }
    
    /// 检查是否有头像
    var hasAvatar: Bool {
        return avatarUrl != nil && !(avatarUrl?.isEmpty ?? true)
    }
    
    /// 获取年龄（基于生日计算）
    var age: String? {
        guard let birthdayString = birthday,
              let birthday = DateFormatter.petBirthday.date(from: birthdayString) else {
            return nil
        }
        
        let calendar = Calendar.current
        let now = Date()
        let ageComponents = calendar.dateComponents([.year, .month], from: birthday, to: now)
        
        if let years = ageComponents.year, years > 0 {
            return "\(years)岁"
        } else if let months = ageComponents.month, months > 0 {
            return "\(months)个月"
        } else {
            return "不到1个月"
        }
    }
}

// MARK: - Characteristic Card Model
struct CharacteristicCard {
    let type: String
    let imageUrl: String?
    let diagnosisInfo: String?
    let recordTime: String
}
