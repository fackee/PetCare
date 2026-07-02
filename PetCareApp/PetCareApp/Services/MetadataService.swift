//
//  MetadataService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/12/18.
//

import Foundation
import Combine

/// 元数据服务 - 获取和管理后端枚举数据
@MainActor
class MetadataService: ObservableObject {
    static let shared = MetadataService()
    
    // MARK: - Published Properties
    @Published private(set) var metadata: MetadataResponse
    @Published private(set) var isLoading = false
    @Published private(set) var lastError: Error?
    @Published private(set) var isLoaded = false
    
    // MARK: - Private Properties
    private let networkManager = NetworkManager.shared
    private let cacheKey = "cached_metadata"
    private let cacheTimestampKey = "metadata_cache_timestamp"
    private let cacheValidityDuration: TimeInterval = 24 * 60 * 60 // 24小时缓存有效期
    
    // MARK: - Initialization
    private init() {
        // 先初始化为默认值
        self.metadata = DefaultMetadata.buildDefaultResponse()
        
        // 然后尝试从缓存加载
        if let cachedMetadata = loadFromCache() {
            self.metadata = cachedMetadata
            self.isLoaded = true
        }
    }
    
    // MARK: - Public Methods
    
    /// 从服务器获取最新元数据
    func fetchMetadata() async {
        guard !isLoading else { return }
        
        isLoading = true
        lastError = nil
        
        do {
            let response: APIResponse<MetadataResponse> = try await networkManager.request(
                endpoint: "/metadata",
                method: .GET,
                responseType: APIResponse<MetadataResponse>.self
            )
            
            if response.success, let data = response.data {
                metadata = data
                isLoaded = true
                saveToCache(data)
                print("✅ 元数据加载成功")
            } else {
                throw MetadataError.serverError(response.message)
            }
        } catch {
            lastError = error
            print("⚠️ 元数据加载失败，使用默认值: \(error.localizedDescription)")
            // 如果之前没有加载过，使用默认值
            if !isLoaded {
                metadata = DefaultMetadata.buildDefaultResponse()
            }
        }
        
        isLoading = false
    }
    
    /// 强制刷新元数据
    func refreshMetadata() async {
        clearCache()
        await fetchMetadata()
    }
    
    /// 检查并加载元数据（如果需要）
    func ensureLoaded() async {
        if !isLoaded || isCacheExpired() {
            await fetchMetadata()
        }
    }
    
    // MARK: - 便捷访问方法
    
    /// 获取宠物类型列表
    var petTypes: [EnumItem] {
        metadata.petTypes.isEmpty ? DefaultMetadata.petTypes : metadata.petTypes
    }
    
    /// 获取性别列表
    var genders: [EnumItem] {
        metadata.genders.isEmpty ? DefaultMetadata.genders : metadata.genders
    }
    
    /// 获取指定宠物类型的疫苗列表
    func vaccineTypes(for petType: String) -> [EnumItem] {
        let vaccines = metadata.vaccineTypes[petType] ?? []
        if vaccines.isEmpty {
            return DefaultMetadata.vaccineTypes[petType] ?? []
        }
        return vaccines
    }
    
    /// 获取驱虫类型列表
    var dewormingTypes: [EnumItem] {
        metadata.dewormingTypes.isEmpty ? DefaultMetadata.dewormingTypes : metadata.dewormingTypes
    }
    
    /// 获取体貌特征类型列表
    var characteristicTypes: [EnumItem] {
        metadata.characteristicTypes.isEmpty ? DefaultMetadata.characteristicTypes : metadata.characteristicTypes
    }
    
    /// 获取事件类型列表
    var eventTypes: [String: [EnumItem]] {
        metadata.eventTypes.isEmpty ? DefaultMetadata.eventTypes : metadata.eventTypes
    }
    
    // MARK: - 查找方法
    
    /// 根据value查找宠物类型
    func findPetType(byValue value: String) -> EnumItem? {
        petTypes.first { $0.value == value }
    }
    
    /// 根据value查找性别
    func findGender(byValue value: String) -> EnumItem? {
        genders.first { $0.value == value }
    }
    
    /// 根据value查找疫苗类型
    func findVaccineType(byValue value: String, petType: String) -> EnumItem? {
        vaccineTypes(for: petType).first { $0.value == value }
    }
    
    /// 根据value查找驱虫类型
    func findDewormingType(byValue value: String) -> EnumItem? {
        dewormingTypes.first { $0.value == value }
    }
    
    // MARK: - Private Methods
    
    /// 从缓存加载元数据
    private func loadFromCache() -> MetadataResponse? {
        guard !isCacheExpired(),
              let data = UserDefaults.standard.data(forKey: cacheKey) else {
            return nil
        }
        
        do {
            let decoder = JSONDecoder()
            return try decoder.decode(MetadataResponse.self, from: data)
        } catch {
            print("⚠️ 缓存解析失败: \(error.localizedDescription)")
            return nil
        }
    }
    
    /// 保存元数据到缓存
    private func saveToCache(_ metadata: MetadataResponse) {
        do {
            let encoder = JSONEncoder()
            let data = try encoder.encode(metadata)
            UserDefaults.standard.set(data, forKey: cacheKey)
            UserDefaults.standard.set(Date().timeIntervalSince1970, forKey: cacheTimestampKey)
        } catch {
            print("⚠️ 缓存保存失败: \(error.localizedDescription)")
        }
    }
    
    /// 清除缓存
    private func clearCache() {
        UserDefaults.standard.removeObject(forKey: cacheKey)
        UserDefaults.standard.removeObject(forKey: cacheTimestampKey)
    }
    
    /// 检查缓存是否过期
    private func isCacheExpired() -> Bool {
        let timestamp = UserDefaults.standard.double(forKey: cacheTimestampKey)
        guard timestamp > 0 else { return true }
        
        let cacheAge = Date().timeIntervalSince1970 - timestamp
        return cacheAge > cacheValidityDuration
    }
}

// MARK: - Metadata Errors
enum MetadataError: LocalizedError {
    case serverError(String)
    case networkError(Error)
    
    var errorDescription: String? {
        switch self {
        case .serverError(let message):
            return "服务器错误: \(message)"
        case .networkError(let error):
            return "网络错误: \(error.localizedDescription)"
        }
    }
}

