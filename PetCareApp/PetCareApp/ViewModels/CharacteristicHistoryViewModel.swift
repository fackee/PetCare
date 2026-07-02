//
//  CharacteristicHistoryViewModel.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import Combine

/// 特征历史视图模型
@MainActor
class CharacteristicHistoryViewModel: ObservableObject {
    
    // MARK: - Published Properties
    @Published var histories: [CharacteristicHistory] = []
    @Published var stats: CharacteristicHistoryStats?
    @Published var isLoading = false
    @Published var errorMessage: String?
    
    // MARK: - Private Properties
    private let petService = PetService.shared
    private let networkManager = NetworkManager.shared
    private var cancellables = Set<AnyCancellable>()
    
    // MARK: - Public Methods
    
    /// 加载指定宠物的特征历史
    func loadHistory(for petId: Int64, characteristicType: String) async {
        isLoading = true
        errorMessage = nil
        
        do {
            // 调用真实API获取特征历史数据
            let histories = try await fetchCharacteristicHistory(petId: petId, characteristicType: characteristicType)
            
            self.histories = histories
            self.stats = calculateStats(from: histories)
            
        } catch {
            errorMessage = error.localizedDescription
        }
        
        isLoading = false
    }
    
    /// 刷新数据
    func refresh() async {
        // 重新加载当前数据
        if let firstHistory = histories.first {
            await loadHistory(for: firstHistory.petId, characteristicType: firstHistory.characteristicType)
        }
    }
    
    /// 添加新的特征记录
    func addRecord(_ record: CharacteristicHistory) {
        histories.insert(record, at: 0)
        stats = calculateStats(from: histories)
    }
    
    /// 删除特征记录
    func deleteRecord(id: Int64) {
        histories.removeAll { $0.id == id }
        stats = calculateStats(from: histories)
    }
    
    // MARK: - Private Methods
    
    /// 获取特征历史数据
    private func fetchCharacteristicHistory(petId: Int64, characteristicType: String) async throws -> [CharacteristicHistory] {
        print("🌐 准备调用API获取特征历史")
        print("📋 请求参数: petId=\(petId), characteristicType=\(characteristicType)")
        
        let request = CharacteristicHistoryRequest(
            petId: petId,
            characteristicType: characteristicType
        )
        
        let requestData = try JSONEncoder().encode(request)
        print("📤 请求数据: \(String(data: requestData, encoding: .utf8) ?? "无法解析")")
        
        let response: APIResponse<[CharacteristicHistoryResponse]> = try await networkManager.authenticatedRequestWithRefresh(
            endpoint: "/characteristics/history",
            method: .POST,
            body: requestData,
            responseType: APIResponse<[CharacteristicHistoryResponse]>.self
        )
        
        print("📥 API响应: success=\(response.success), message=\(response.message)")
        print("📊 响应数据条数: \(response.data?.count ?? 0)")
        
        guard response.success, let historyResponses = response.data else {
            print("❌ API调用失败: \(response.message)")
            throw CharacteristicHistoryError.fetchFailed(response.message)
        }
        
        let histories = historyResponses.map { $0.toCharacteristicHistory() }
        print("✅ 成功转换 \(histories.count) 条历史记录")
        
        return histories
    }
    
    /// 计算统计信息
    private func calculateStats(from histories: [CharacteristicHistory]) -> CharacteristicHistoryStats {
        guard !histories.isEmpty else {
            return CharacteristicHistoryStats(
                totalRecords: 0,
                latestRecord: nil,
                oldestRecord: nil,
                averageRecordsPerDay: 0,
                mostActiveDay: nil
            )
        }
        
        let sortedHistories = histories.sorted { $0.recordTime > $1.recordTime }
        let latestRecord = sortedHistories.first
        let oldestRecord = sortedHistories.last
        
        // 计算时间跨度
        let formatters = [
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        ]
        
        var timeSpan: TimeInterval = 0
        if let latest = latestRecord,
           let oldest = oldestRecord {
            
            var latestDate: Date?
            var oldestDate: Date?
            
            for format in formatters {
                let formatter = DateFormatter()
                formatter.dateFormat = format
                
                if latestDate == nil, let date = formatter.date(from: latest.recordTime) {
                    latestDate = date
                }
                if oldestDate == nil, let date = formatter.date(from: oldest.recordTime) {
                    oldestDate = date
                }
            }
            
            if let latest = latestDate, let oldest = oldestDate {
                timeSpan = latest.timeIntervalSince(oldest)
            }
        }
        
        let days = max(1, timeSpan / 86400)
        let averageRecordsPerDay = Double(histories.count) / days
        
        // 计算最活跃的日期
        let dateFormatter = DateFormatter()
        dateFormatter.dateFormat = "yyyy-MM-dd"
        
        let dateCounts = Dictionary(grouping: histories) { history in
            for format in formatters {
                let formatter = DateFormatter()
                formatter.dateFormat = format
                
                if let date = formatter.date(from: history.recordTime) {
                    return dateFormatter.string(from: date)
                }
            }
            return ""
        }.mapValues { $0.count }
        
        let mostActiveDay = dateCounts.max { $0.value < $1.value }?.key
        
        return CharacteristicHistoryStats(
            totalRecords: histories.count,
            latestRecord: latestRecord,
            oldestRecord: oldestRecord,
            averageRecordsPerDay: averageRecordsPerDay,
            mostActiveDay: mostActiveDay
        )
    }
    
}

/// 特征历史服务错误
enum CharacteristicHistoryError: LocalizedError {
    case fetchFailed(String)
    case addFailed(String)
    case deleteFailed(String)
    
    var errorDescription: String? {
        switch self {
        case .fetchFailed(let message):
            return "获取特征历史失败: \(message)"
        case .addFailed(let message):
            return "添加特征记录失败: \(message)"
        case .deleteFailed(let message):
            return "删除特征记录失败: \(message)"
        }
    }
}
