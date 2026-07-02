//
//  PushNotificationService.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import Foundation
import UserNotifications
import ActivityKit
import BackgroundTasks
import Combine
import UIKit

/// 推送消息响应模型
struct RealtimeActivityResponse: Codable {
    let id: Int64?
    let activityType: String?
    let activityName: String?
    let title: String?
    let greeting: String?
    let activityTime: String?
    
    enum CodingKeys: String, CodingKey {
        case id
        case activityType
        case activityName
        case title
        case greeting
        case activityTime
    }
}

/// 推送通知服务
/// 仅支持后台任务调度 + 远程推送
@MainActor
class PushNotificationService: ObservableObject {
    static let shared = PushNotificationService()
    
    // MARK: - 后台任务标识符
    static let backgroundTaskIdentifier = "com.petcare.push.refresh"
    static let backgroundProcessingIdentifier = "com.petcare.push.processing"
    
    @Published var lastRealtimeActivityNotification: RealtimeActivityResponse?
    @Published var errorMessage: String?
    @Published var deviceToken: String?
    
    private let networkManager = NetworkManager.shared
    private let pollingInterval: TimeInterval = 600 // 10分钟 = 600秒
    private var backgroundTask: UIBackgroundTaskIdentifier = .invalid
    
    private init() {
        requestNotificationPermission()
        registerForRemotePush()
        setupBackgroundTaskHandlers()
        // 初始化时安排后台任务
        scheduleBackgroundRefresh()
        scheduleBackgroundProcessing()
    }
    
    // MARK: - 注册远程推送 (APNs)
    private func registerForRemotePush() {
        DispatchQueue.main.async {
            UIApplication.shared.registerForRemoteNotifications()
        }
    }
    
    // MARK: - 保存设备令牌
    func saveDeviceToken(_ deviceToken: Data) {
        let token = deviceToken.map { String(format: "%02.2hhx", $0) }.joined()
        self.deviceToken = token
        print("📱 设备推送令牌: \(token)")
        
        // 将令牌发送到后端服务器
        Task {
            await registerDeviceTokenToServer(token)
        }
    }
    
    // MARK: - 向服务器注册设备令牌
    private func registerDeviceTokenToServer(_ token: String) async {
        do {
            let body = ["deviceToken": token, "platform": "ios"]
            let bodyData = try JSONEncoder().encode(body)
            
            let _: APIResponse<EmptyResponse> = try await networkManager.authenticatedRequestWithRefresh(
                endpoint: "/device/register",
                method: .POST,
                body: bodyData,
                responseType: APIResponse<EmptyResponse>.self
            )
            print("✅ 设备令牌已注册到服务器")
        } catch {
            print("❌ 注册设备令牌失败: \(error.localizedDescription)")
        }
    }
    
    // MARK: - 设置后台任务处理器
    private func setupBackgroundTaskHandlers() {
        // 注册后台刷新任务
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: Self.backgroundTaskIdentifier,
            using: nil
        ) { task in
            self.handleBackgroundRefresh(task: task as! BGAppRefreshTask)
        }
        
        // 注册后台处理任务（可执行更长时间）
        BGTaskScheduler.shared.register(
            forTaskWithIdentifier: Self.backgroundProcessingIdentifier,
            using: nil
        ) { task in
            self.handleBackgroundProcessing(task: task as! BGProcessingTask)
        }
    }
    
    // MARK: - 处理后台刷新任务
    private func handleBackgroundRefresh(task: BGAppRefreshTask) {
        print("🔄 后台刷新任务开始执行")
        
        // 安排下一次后台刷新
        scheduleBackgroundRefresh()
        
        let fetchTask = Task {
            await fetchPushNotification()
        }
        
        task.expirationHandler = {
            fetchTask.cancel()
        }
        
        Task {
            await fetchTask.value
            task.setTaskCompleted(success: true)
            print("✅ 后台刷新任务完成")
        }
    }
    
    // MARK: - 处理后台处理任务
    private func handleBackgroundProcessing(task: BGProcessingTask) {
        print("🔄 后台处理任务开始执行")
        
        // 安排下一次后台处理
        scheduleBackgroundProcessing()
        
        let processingTask = Task {
            await fetchPushNotification()
        }
        
        task.expirationHandler = {
            processingTask.cancel()
        }
        
        Task {
            await processingTask.value
            task.setTaskCompleted(success: true)
            print("✅ 后台处理任务完成")
        }
    }
    
    // MARK: - 安排后台刷新任务
    func scheduleBackgroundRefresh() {
        let request = BGAppRefreshTaskRequest(identifier: Self.backgroundTaskIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: pollingInterval)
        
        do {
            try BGTaskScheduler.shared.submit(request)
            print("📅 后台刷新任务已安排，将在 \(pollingInterval/60) 分钟后执行")
        } catch {
            print("❌ 安排后台刷新任务失败: \(error.localizedDescription)")
        }
    }
    
    // MARK: - 安排后台处理任务
    func scheduleBackgroundProcessing() {
        let request = BGProcessingTaskRequest(identifier: Self.backgroundProcessingIdentifier)
        request.earliestBeginDate = Date(timeIntervalSinceNow: pollingInterval)
        request.requiresNetworkConnectivity = true
        
        do {
            try BGTaskScheduler.shared.submit(request)
            print("📅 后台处理任务已安排")
        } catch {
            print("❌ 安排后台处理任务失败: \(error.localizedDescription)")
        }
    }
    
    // MARK: - 处理远程推送通知
    func handleRemoteNotification(_ userInfo: [AnyHashable: Any]) async {
        print("📬 收到远程推送，开始请求后端获取完整数据...")
        
        // 收到远程推送后，请求后端获取完整的活动数据
        await fetchPushNotification()
    }
    
    // MARK: - 开始后台任务（应用进入后台时调用）
    func beginBackgroundTask() {
        backgroundTask = UIApplication.shared.beginBackgroundTask { [weak self] in
            self?.endBackgroundTask()
        }
        print("🔒 后台任务已开始，剩余时间: \(UIApplication.shared.backgroundTimeRemaining)")
    }
    
    // MARK: - 结束后台任务
    func endBackgroundTask() {
        if backgroundTask != .invalid {
            UIApplication.shared.endBackgroundTask(backgroundTask)
            backgroundTask = .invalid
            print("🔓 后台任务已结束")
        }
    }
    
    // MARK: - 请求通知权限
    func requestNotificationPermission() {
        UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .badge, .sound]) { granted, error in
            if granted {
                print("✅ 通知权限已授权")
            } else if let error = error {
                print("❌ 通知权限请求失败: \(error.localizedDescription)")
            }
        }
    }
    
    // MARK: - 请求后端推送接口
    func fetchPushNotification() async {
        do {
            print("📡 正在请求推送消息...")
            
            let response: APIResponse<RealtimeActivityResponse> = try await networkManager.authenticatedRequestWithRefresh(
                endpoint: "/notify/activity",
                method: .GET,
                body: nil,
                responseType: APIResponse<RealtimeActivityResponse>.self
            )
            
            if response.success, let notification = response.data {
                print("📬 收到推送消息: \(String(describing: notification))")
                lastRealtimeActivityNotification = notification
                
                // 根据活动类型选择通知方式（苹果最佳实践：避免重复通知）
                let activityType = notification.activityType?.uppercased() ?? ""
                
                switch activityType {
                case "SLEEPING", "EATING", "PLAYING", "RESTING":
                    // 持续性状态 → 只更新灵动岛（不打扰用户）
                    await updateLiveActivity(notification)
                    
                case "ALERT", "WARNING", "EMERGENCY", "HEALTH":
                    // 重要警告 → 只发送通知（需要用户注意）
                    await sendLocalNotification(notification)
                    
                case "FEEDING_TIME", "WALK_TIME", "MEDICINE_TIME":
                    // 提醒类 → 发送通知 + 开启灵动岛追踪
                    await sendLocalNotification(notification)
                    await updateLiveActivity(notification)
                    
                default:
                    // 默认：普通活动只更新灵动岛
                    await updateLiveActivity(notification)
                }
            } else {
                print("📭 无新推送消息")
            }
            
            errorMessage = nil
            
        } catch {
            print("❌ 获取推送消息失败: \(error.localizedDescription)")
            errorMessage = error.localizedDescription
        }
    }
    
    // MARK: - 发送本地通知
    private func sendLocalNotification(_ notification: RealtimeActivityResponse) async {
        let content = UNMutableNotificationContent()
        content.title = notification.title ?? ""
        content.body = notification.greeting ?? ""
        content.sound = .default
        content.badge = 1
        
        // 添加自定义数据
//        var userInfo: [String: Any] = [:]
//        if let petName = notification.petName {
//            userInfo["petName"] = petName
//        }
//        if let activityType = notification.activityType {
//            userInfo["activityType"] = activityType
//        }
//        content.userInfo = userInfo
        
        // 设置通知类别
        content.categoryIdentifier = "PET_ACTIVITY"
        
        // 立即触发
        let trigger = UNTimeIntervalNotificationTrigger(timeInterval: 1, repeats: false)
        
        let request = UNNotificationRequest(
            identifier: UUID().uuidString,
            content: content,
            trigger: trigger
        )
        
        do {
            try await UNUserNotificationCenter.current().add(request)
            print("✅ 本地通知已发送: \(String(describing: notification))")
        } catch {
            print("❌ 发送本地通知失败: \(error.localizedDescription)")
        }
    }
    
    // MARK: - 更新灵动岛 (Live Activity)
    private func updateLiveActivity(_ notification: RealtimeActivityResponse) async {
        // 检查设备是否支持 Live Activities
        guard ActivityAuthorizationInfo().areActivitiesEnabled else {
            print("⚠️ 设备不支持灵动岛")
            return
        }
        
        // 创建或更新 Live Activity
        let attributes = PetActivityAttributes()
        let contentState = PetActivityAttributes.ContentState(
            activityTitle: notification.title ?? "",
            activityBody: notification.greeting ?? "",
            activityType: notification.activityType ?? "SLEEPING",
            activityTime: Date()
        )
        
        // 查找现有的 Live Activity
        for activity in Activity<PetActivityAttributes>.activities {
            do {
                await activity.update(
                    ActivityContent(state: contentState, staleDate: Date().addingTimeInterval(600))
                )
                print("✅ 灵动岛已更新")
                return
            }
        }
        
        // 如果没有现有的 Live Activity，创建新的
        do {
            let activity = try Activity.request(
                attributes: attributes,
                content: ActivityContent(state: contentState, staleDate: Date().addingTimeInterval(600)),
                pushType: nil
            )
            print("✅ 灵动岛 Live Activity 已创建: \(activity.id)")
        } catch {
            print("❌ 创建灵动岛失败: \(error.localizedDescription)")
        }
    }
    
    // MARK: - 结束灵动岛
    func endLiveActivity() async {
        for activity in Activity<PetActivityAttributes>.activities {
            await activity.end(nil, dismissalPolicy: .immediate)
        }
        print("🛑 所有灵动岛已结束")
    }
}

