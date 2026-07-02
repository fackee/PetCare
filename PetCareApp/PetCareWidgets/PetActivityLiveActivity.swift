//
//  PetActivityLiveActivity.swift
//  PetCareWidgets
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import WidgetKit
import ActivityKit

/// 宠物活动灵动岛 Widget
struct PetActivityLiveActivity: Widget {
    var body: some WidgetConfiguration {
        ActivityConfiguration(for: PetActivityAttributes.self) { context in
            // 锁屏/通知中心视图
            LockScreenLiveActivityView(context: context)
        } dynamicIsland: { context in
            DynamicIsland {
                // 展开后的区域
                DynamicIslandExpandedRegion(.leading) {
                    HStack(spacing: 8) {
                        Image(systemName: context.state.activityIcon)
                            .font(.title2)
                            .foregroundColor(context.state.activityColor)
                        
                        Text("宠物")
                            .font(.system(size: 14, weight: .semibold, design: .rounded))
                            .foregroundColor(.primary)
                    }
                }
                
                DynamicIslandExpandedRegion(.trailing) {
                    Text(context.state.formattedTime)
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                }
                
                DynamicIslandExpandedRegion(.center) {
                    Text(context.state.activityTitle)
                        .font(.system(size: 16, weight: .bold, design: .rounded))
                        .foregroundColor(.primary)
                        .lineLimit(1)
                }
                
                DynamicIslandExpandedRegion(.bottom) {
                    Text(context.state.activityBody)
                        .font(.system(size: 13, weight: .regular, design: .rounded))
                        .foregroundColor(.secondary)
                        .lineLimit(2)
                        .padding(.horizontal, 8)
                }
            } compactLeading: {
                // 紧凑模式 - 左侧
                Image(systemName: context.state.activityIcon)
                    .font(.system(size: 14))
                    .foregroundColor(context.state.activityColor)
            } compactTrailing: {
                // 紧凑模式 - 右侧
                Text(context.state.activityTitle)
                    .font(.system(size: 12, weight: .medium, design: .rounded))
                    .foregroundColor(.primary)
                    .lineLimit(1)
            } minimal: {
                // 最小模式
                Image(systemName: "pawprint.fill")
                    .font(.system(size: 12))
                    .foregroundColor(.brown)
            }
        }
    }
}

/// 锁屏/通知中心 Live Activity 视图
struct LockScreenLiveActivityView: View {
    let context: ActivityViewContext<PetActivityAttributes>
    
    var body: some View {
        HStack(spacing: 12) {
            // 左侧图标
            ZStack {
                Circle()
                    .fill(context.state.activityColor.opacity(0.2))
                    .frame(width: 44, height: 44)
                
                Image(systemName: context.state.activityIcon)
                    .font(.system(size: 20, weight: .semibold))
                    .foregroundColor(context.state.activityColor)
            }
            
            // 中间内容
            VStack(alignment: .leading, spacing: 4) {
                HStack {
                    Text("宠物动态")
                        .font(.system(size: 14, weight: .bold, design: .rounded))
                        .foregroundColor(.primary)
                    
                    Text("·")
                        .foregroundColor(.secondary)
                    
                    Text(context.state.formattedTime)
                        .font(.system(size: 12, weight: .medium, design: .rounded))
                        .foregroundColor(.secondary)
                }
                
                Text(context.state.activityTitle)
                    .font(.system(size: 15, weight: .semibold, design: .rounded))
                    .foregroundColor(.primary)
                    .lineLimit(1)
                
                Text(context.state.activityBody)
                    .font(.system(size: 13, weight: .regular, design: .rounded))
                    .foregroundColor(.secondary)
                    .lineLimit(2)
            }
            
            Spacer()
            
            // 右侧爪印图标
            Image(systemName: "pawprint.fill")
                .font(.title2)
                .foregroundColor(.brown.opacity(0.5))
        }
        .padding(16)
        .background(Color(UIColor.secondarySystemBackground))
    }
}

