//
//  Color+Hex.swift
//  PetCareApp
//
//  Created on 2025/12/11.
//

import SwiftUI

extension Color {
    
    /// 使用十六进制字符串初始化颜色
    /// - Parameters:
    ///   - hex: 十六进制颜色字符串，支持格式: "FF5733", "#FF5733", "0xFF5733"
    ///   - alpha: 透明度 (0.0 - 1.0)，默认为 1.0
    init(hex: String, alpha: Double = 1.0) {
        var hexSanitized = hex.trimmingCharacters(in: .whitespacesAndNewlines)
        hexSanitized = hexSanitized.replacingOccurrences(of: "#", with: "")
        hexSanitized = hexSanitized.replacingOccurrences(of: "0x", with: "")
        hexSanitized = hexSanitized.replacingOccurrences(of: "0X", with: "")
        
        var rgb: UInt64 = 0
        Scanner(string: hexSanitized).scanHexInt64(&rgb)
        
        let red = Double((rgb >> 16) & 0xFF) / 255.0
        let green = Double((rgb >> 8) & 0xFF) / 255.0
        let blue = Double(rgb & 0xFF) / 255.0
        
        self.init(red: red, green: green, blue: blue, opacity: alpha)
    }
    
    /// 使用十六进制整数初始化颜色
    /// - Parameters:
    ///   - hex: 十六进制整数，如 0xFF5733
    ///   - alpha: 透明度 (0.0 - 1.0)，默认为 1.0
    init(hex: Int, alpha: Double = 1.0) {
        let red = Double((hex >> 16) & 0xFF) / 255.0
        let green = Double((hex >> 8) & 0xFF) / 255.0
        let blue = Double(hex & 0xFF) / 255.0
        
        self.init(red: red, green: green, blue: blue, opacity: alpha)
    }
    
    /// 使用带透明度的十六进制字符串初始化颜色 (ARGB 或 RGBA 格式)
    /// - Parameters:
    ///   - hexWithAlpha: 8位十六进制颜色字符串，支持 ARGB 格式如 "80FF5733"
    ///   - format: 透明度位置格式，默认 .argb
    init(hexWithAlpha: String, format: HexAlphaFormat = .argb) {
        var hexSanitized = hexWithAlpha.trimmingCharacters(in: .whitespacesAndNewlines)
        hexSanitized = hexSanitized.replacingOccurrences(of: "#", with: "")
        hexSanitized = hexSanitized.replacingOccurrences(of: "0x", with: "")
        hexSanitized = hexSanitized.replacingOccurrences(of: "0X", with: "")
        
        var rgba: UInt64 = 0
        Scanner(string: hexSanitized).scanHexInt64(&rgba)
        
        let red: Double
        let green: Double
        let blue: Double
        let alpha: Double
        
        switch format {
        case .argb:
            alpha = Double((rgba >> 24) & 0xFF) / 255.0
            red = Double((rgba >> 16) & 0xFF) / 255.0
            green = Double((rgba >> 8) & 0xFF) / 255.0
            blue = Double(rgba & 0xFF) / 255.0
        case .rgba:
            red = Double((rgba >> 24) & 0xFF) / 255.0
            green = Double((rgba >> 16) & 0xFF) / 255.0
            blue = Double((rgba >> 8) & 0xFF) / 255.0
            alpha = Double(rgba & 0xFF) / 255.0
        }
        
        self.init(red: red, green: green, blue: blue, opacity: alpha)
    }
    
    /// 透明度格式枚举
    enum HexAlphaFormat {
        case argb  // Alpha 在前，如 0x80FF5733
        case rgba  // Alpha 在后，如 0xFF573380
    }
}

// MARK: - 常用颜色定义
extension Color {
    
    /// 应用背景色
    static let appBackground = Color.white
    static let appBackgroundSecondary = Color.black
    static let loadingBackground = Color.gray

    static let progressIndicator = Color(hex: "#582bba")
    static let progressIndicatorSecondary = Color(hex: "#d4d4d4")

    /// 应用按钮颜色
    static let appCardMain = Color(hex: "#582bba")
    static let appCardSecondary = Color(hex: "#e8f2fc")
    static let appCardTertiary = Color(hex: "#e3fae5")
    static let appCardQuaternary = Color(hex: "#fcf5e8")
    static let appCardQuinary = Color(hex: "#fff8f5")
    static let appCardSenary = Color(hex: "#faacd6")
    static let appCardSeptenary = Color(hex: "#f7f7f7")

    
    /// 应用文字色
    static let appText = Color.black
    
    /// 应用次要文字色
    static let appTextSecondary = Color.gray

    static let avatarBackground = Color(hex: "#f2f1f0")
}
