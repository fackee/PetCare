//
//  CharacteristicHistory.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation

/// 特征历史记录模型
struct CharacteristicHistory: Codable, Identifiable {
    let id: Int64
    let petId: Int64
    let characteristicType: String
    let imageUrl: String?
    let diagnosisInfo: String?
    let recordTime: String
    let gmtCreate: String?
    let gmtModified: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case petId
        case characteristicType
        case imageUrl
        case diagnosisInfo
        case recordTime
        case gmtCreate
        case gmtModified
    }
    
    /// 格式化记录时间
    var formattedRecordTime: String {
        // 尝试多种时间格式
        let formatters = [
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        ]
        
        for format in formatters {
            let formatter = DateFormatter()
            formatter.dateFormat = format
            
            if let date = formatter.date(from: recordTime) {
                let displayFormatter = DateFormatter()
                displayFormatter.dateFormat = "MM月dd日 HH:mm"
                return displayFormatter.string(from: date)
            }
        }
        
        return recordTime
    }
    
    /// 获取相对时间描述
    var relativeTimeDescription: String {
        // 尝试多种时间格式
        let formatters = [
            "yyyy-MM-dd'T'HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        ]
        
        for format in formatters {
            let formatter = DateFormatter()
            formatter.dateFormat = format
            
            if let recordDate = formatter.date(from: recordTime) {
                let now = Date()
                let timeInterval = now.timeIntervalSince(recordDate)
                
                if timeInterval < 60 {
                    return "刚刚"
                } else if timeInterval < 3600 {
                    let minutes = Int(timeInterval / 60)
                    return "\(minutes)分钟前"
                } else if timeInterval < 86400 {
                    let hours = Int(timeInterval / 3600)
                    return "\(hours)小时前"
                } else if timeInterval < 604800 {
                    let days = Int(timeInterval / 86400)
                    return "\(days)天前"
                } else {
                    let displayFormatter = DateFormatter()
                    displayFormatter.dateFormat = "MM月dd日"
                    return displayFormatter.string(from: recordDate)
                }
            }
        }
        
        return "未知时间"
    }
}

/// 特征历史分组模型
struct CharacteristicHistoryGroup: Identifiable {
    let id: String
    let date: Date
    let histories: [CharacteristicHistory]
    
    var formattedDate: String {
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy年MM月dd日"
        return formatter.string(from: date)
    }
    
    var relativeDateDescription: String {
        let calendar = Calendar.current
        let now = Date()
        
        if calendar.isDateInToday(date) {
            return "今天"
        } else if calendar.isDateInYesterday(date) {
            return "昨天"
        } else if calendar.isDate(date, equalTo: now, toGranularity: .weekOfYear) {
            let weekday = calendar.component(.weekday, from: date)
            let weekdays = ["", "周日", "周一", "周二", "周三", "周四", "周五", "周六"]
            return weekdays[weekday]
        } else {
            let formatter = DateFormatter()
            formatter.dateFormat = "MM月dd日"
            return formatter.string(from: date)
        }
    }
}

/// 特征历史统计模型
struct CharacteristicHistoryStats {
    let totalRecords: Int
    let latestRecord: CharacteristicHistory?
    let oldestRecord: CharacteristicHistory?
    let averageRecordsPerDay: Double
    let mostActiveDay: String?
    
    var hasRecords: Bool {
        return totalRecords > 0
    }
    
    var timeSpan: String? {
        guard let latest = latestRecord,
              let oldest = oldestRecord else {
            return nil
        }
        
        let formatter = DateFormatter()
        formatter.dateFormat = "yyyy-MM-dd HH:mm:ss"
        
        guard let latestDate = formatter.date(from: latest.recordTime),
              let oldestDate = formatter.date(from: oldest.recordTime) else {
            return nil
        }
        
        let timeInterval = latestDate.timeIntervalSince(oldestDate)
        let days = Int(timeInterval / 86400)
        
        if days == 0 {
            return "同一天"
        } else if days < 30 {
            return "\(days)天"
        } else if days < 365 {
            let months = days / 30
            return "\(months)个月"
        } else {
            let years = days / 365
            return "\(years)年"
        }
    }
}
