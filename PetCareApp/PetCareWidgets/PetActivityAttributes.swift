//
//  PetActivityAttributes.swift
//  PetCareWidgets
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import ActivityKit
import SwiftUI

/// 宠物活动灵动岛配置
struct PetActivityAttributes: ActivityAttributes {
    
    /// 动态内容状态
    public struct ContentState: Codable, Hashable {
        var activityTitle: String
        var activityBody: String
        var activityType: String
        var activityTime: Date
        
        /// 获取活动图标
        var activityIcon: String {
            switch activityType.uppercased() {
            case "EATING", "FEED", "FEEDING":
                return "fork.knife"
            case "WALKING", "WALK":
                return "figure.walk"
            case "PLAYING", "PLAY":
                return "gamecontroller.fill"
            case "SLEEPING", "SLEEP":
                return "moon.zzz.fill"
            case "HEALTH", "MEDICAL":
                return "heart.fill"
            case "GROOMING", "GROOM":
                return "scissors"
            case "TRAINING", "TRAIN":
                return "star.fill"
            default:
                return "pawprint.fill"
            }
        }
        
        /// 获取活动颜色
        var activityColor: Color {
            switch activityType.uppercased() {
            case "EATING", "FEED", "FEEDING":
                return .orange
            case "WALKING", "WALK":
                return .green
            case "PLAYING", "PLAY":
                return .purple
            case "SLEEPING", "SLEEP":
                return .blue
            case "HEALTH", "MEDICAL":
                return .red
            case "GROOMING", "GROOM":
                return .pink
            case "TRAINING", "TRAIN":
                return .yellow
            default:
                return .brown
            }
        }
        
        /// 格式化时间
        var formattedTime: String {
            let formatter = DateFormatter()
            formatter.dateFormat = "HH:mm"
            return formatter.string(from: activityTime)
        }
    }
}

