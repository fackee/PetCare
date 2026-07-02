//
//  PetService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UIKit

/// 宠物服务 - 纯网络请求层，不持有状态
@MainActor
class PetService {
    static let shared = PetService()
    
    // MARK: - Private Properties
    private let networkManager = NetworkManager.shared
    private let imageUploadService = ImageUploadService.shared
    
    // MARK: - Initialization
    private init() {}
    
    // MARK: - Public Methods
    
    /// 获取用户的宠物列表
    func fetchPet() async throws -> Pet {
        let response: APIResponse<Pet> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/pets",
            method: .GET,
            responseType: APIResponse<Pet>.self
        )
        guard response.success, let pet = response.data else {
            throw PetServiceError.fetchFailed(response.message)
        }
        return pet
    }
    
    /// 获取用户的宠物详情列表
    func fetchPetDetail() async throws -> PetDetail {
       
        let response: APIResponse<PetDetail> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/pets/details",
            method: .GET,
            responseType: APIResponse<PetDetail>.self
        )
        guard response.success, let petDetail = response.data else {
            throw PetServiceError.fetchFailed(response.message)
        }
        return petDetail
    }
    
    /// 创建新宠物
    func createPet(_ pet: Pet) async throws -> Pet {
        let response: APIResponse<Pet> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/pets",
            method: .POST,
            body: try JSONEncoder().encode(pet),
            responseType: APIResponse<Pet>.self
        )
        guard response.success, let createdPet = response.data else {
            throw PetServiceError.createFailed(response.message)
        }
        return createdPet
    }
    
    /// 更新宠物信息
    func updatePet(_ pet: Pet) async throws -> Pet {
        let response: APIResponse<Pet> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/pets/\(pet.id)",
            method: .PUT,
            body: try JSONEncoder().encode(pet),
            responseType: APIResponse<Pet>.self
        )
        guard response.success, let updatedPet = response.data else {
            throw PetServiceError.updateFailed(response.message)
        }
        return updatedPet
    }
    
    /// 删除宠物
    func deletePet(id: Int64) async throws {
        let response: APIResponse<String> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/pets/\(id)",
            method: .DELETE,
            responseType: APIResponse<String>.self
        )
        guard response.success else {
            throw PetServiceError.deleteFailed(response.message)
        }
    }
    
    /// 上传宠物图片
    func uploadPetImage(_ image: UIImage) async throws -> String {
        let imageURL = try await imageUploadService.uploadImage(image)
        guard !imageURL.isEmpty else {
            throw PetServiceError.uploadFailed("上传宠物图片失败")
        }
        return imageURL
    }
    
    /// 验证宠物信息
    func validatePet(_ pet: Pet) -> ValidationResult {
        var errors: [String] = []
        
        if pet.name.isEmpty {
            errors.append("宠物名称不能为空")
        }
        
        if pet.birthday?.isEmpty ?? true {
            errors.append("请选择宠物生日")
        }
        
        if pet.breed?.isEmpty ?? true {
            errors.append("请输入宠物品种")
        }
        
        return ValidationResult(
            isValid: errors.isEmpty,
            errors: errors
        )
    }
    
    /// 格式化宠物年龄
    func formatPetAge(from birthday: String?) -> String? {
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
    
    /// 获取宠物类型显示文本（使用 MetadataService）
    func getPetTypeDisplayText(_ petType: String) -> String {
        return MetadataService.shared.findPetType(byValue: petType)?.label ?? petType
    }
    
    /// 获取性别显示文本（使用 MetadataService）
    func getGenderDisplayText(_ gender: String) -> String {
        return MetadataService.shared.findGender(byValue: gender)?.label ?? gender
    }
    
    /// 获取绝育状态显示文本
    func getSterilizationDisplayText(_ isSterilized: Bool?) -> String {
        switch isSterilized {
        case true: return "已绝育"
        case false: return "未绝育"
        case nil: return "未知"
        }
    }
    
    /// 检查宠物信息是否完整
    func isPetInfoComplete(_ pet: Pet) -> Bool {
        return !pet.name.isEmpty &&
               !(pet.birthday?.isEmpty ?? true) &&
               !(pet.breed?.isEmpty ?? true)
    }
    
    /// 生成宠物摘要信息
    func generatePetSummary(_ pet: Pet) -> String {
        var summary = "\(pet.name) (\(getPetTypeDisplayText(pet.petType)))"
        
        if let age = formatPetAge(from: pet.birthday) {
            summary += "，\(age)"
        }
        
        if let breed = pet.breed, !breed.isEmpty {
            summary += "，\(breed)"
        }
        
        if let gender = pet.gender {
            summary += "，\(getGenderDisplayText(gender))"
        }
        
        return summary
    }
}

// MARK: - Pet Service Errors
enum PetServiceError: LocalizedError {
    case fetchFailed(String)
    case createFailed(String)
    case updateFailed(String)
    case deleteFailed(String)
    case uploadFailed(String)
    var errorDescription: String? {
        switch self {
        case .fetchFailed(let message):
            return "获取宠物列表失败: \(message)"
        case .createFailed(let message):
            return "创建宠物失败: \(message)"
        case .updateFailed(let message):
            return "更新宠物失败: \(message)"
        case .deleteFailed(let message):
            return "删除宠物失败: \(message)"
        case .uploadFailed(let message):
            return "上传宠物图片失败: \(message)"
        }
    }
}

// MARK: - Date Formatter Extension
extension DateFormatter {
    static let petBirthday: DateFormatter = {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd"
        return formatter
    }()
}
