//
//  PetCareAppApp.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/10/16.
//

import SwiftUI
import BackgroundTasks
import UserNotifications

// MARK: - AppDelegate
class AppDelegate: NSObject, UIApplicationDelegate, UNUserNotificationCenterDelegate {
    
    func application(_ application: UIApplication, didFinishLaunchingWithOptions launchOptions: [UIApplication.LaunchOptionsKey: Any]?) -> Bool {
        // 设置通知代理
        UNUserNotificationCenter.current().delegate = self
        
        // 安排后台任务
        Task { @MainActor in
            PushNotificationService.shared.scheduleBackgroundRefresh()
        }
        
        return true
    }
    
    // MARK: - 远程推送令牌
    func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
        Task { @MainActor in
            PushNotificationService.shared.saveDeviceToken(deviceToken)
        }
    }
    
    func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
        print("❌ 远程推送注册失败: \(error.localizedDescription)")
    }
    
    // MARK: - 处理远程推送（后台/静默推送）
    func application(_ application: UIApplication, didReceiveRemoteNotification userInfo: [AnyHashable: Any], fetchCompletionHandler completionHandler: @escaping (UIBackgroundFetchResult) -> Void) {
        Task { @MainActor in
            await PushNotificationService.shared.handleRemoteNotification(userInfo)
            completionHandler(.newData)
        }
    }
    
    // MARK: - 应用进入后台
    func applicationDidEnterBackground(_ application: UIApplication) {
        Task { @MainActor in
            PushNotificationService.shared.beginBackgroundTask()
            PushNotificationService.shared.scheduleBackgroundRefresh()
        }
    }
    
    // MARK: - 应用回到前台
    func applicationWillEnterForeground(_ application: UIApplication) {
        Task { @MainActor in
            PushNotificationService.shared.endBackgroundTask()
        }
    }
    
    // MARK: - UNUserNotificationCenterDelegate
    
    // 前台收到通知时显示
    func userNotificationCenter(_ center: UNUserNotificationCenter, willPresent notification: UNNotification, withCompletionHandler completionHandler: @escaping (UNNotificationPresentationOptions) -> Void) {
        completionHandler([.banner, .sound, .badge])
    }
    
    // 用户点击通知
    func userNotificationCenter(_ center: UNUserNotificationCenter, didReceive response: UNNotificationResponse, withCompletionHandler completionHandler: @escaping () -> Void) {
        let userInfo = response.notification.request.content.userInfo
        print("📱 用户点击了通知: \(userInfo)")
        // 可以在这里处理通知点击后的导航逻辑
        completionHandler()
    }
}

@main
struct PetCareAppApp: App {
    @UIApplicationDelegateAdaptor(AppDelegate.self) var appDelegate
    @StateObject private var coordinator = AppCoordinator()
    @Environment(\.scenePhase) private var scenePhase
    
    var body: some Scene {
        WindowGroup {
            Group {
                switch coordinator.currentView {
                case .onboarding:
                    OnboardingView()
                        .environmentObject(coordinator)
                case .main:
                    MainTabView()
                        .environmentObject(coordinator)
                case .chat:
                    AIVetChatView()
                        .environmentObject(coordinator)
                }
            }
            .onAppear {
                // 配置开发环境
                NetworkConfig.shared.configureForEnvironment(.development)
                checkOnboardingStatus()
            }
        }
        .onChange(of: scenePhase) { newPhase in
            handleScenePhaseChange(newPhase)
        }
    }
    
    private func checkOnboardingStatus() {
        let hasCompletedOnboarding = UserDefaults.standard.bool(forKey: "hasCompletedOnboarding")
        if hasCompletedOnboarding {
            coordinator.showMain()
        } else {
            coordinator.showOnboarding()
        }
    }
    
    private func handleScenePhaseChange(_ phase: ScenePhase) {
        switch phase {
        case .background:
            // 应用进入后台，安排后台任务
            Task { @MainActor in
                PushNotificationService.shared.scheduleBackgroundRefresh()
                PushNotificationService.shared.scheduleBackgroundProcessing()
            }
        case .active:
            // 应用回到前台，可以立即检查推送
            Task { @MainActor in
                await PushNotificationService.shared.fetchPushNotification()
            }
        case .inactive:
            break
        @unknown default:
            break
        }
    }
}
