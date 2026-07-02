//
//  MetadataModels.swift
//  PetCareApp
//
//  Created by 朱剑鑫 on 2025/12/18.
//

import Foundation

// MARK: - 枚举项模型
/// 对应后端 EnumItemDTO
struct EnumItem: Codable, Identifiable, Hashable {
    /// 枚举值（英文key）
    let value: String
    /// 显示名称（中文描述）
    let label: String
    /// 提示信息（可选）
    let tips: String?
    /// 分类（可选，用于分组）
    let category: String?
    /// 图片URL（可选）
    let imageUrl: String?
    
    var id: String { value }
    
    enum CodingKeys: String, CodingKey {
        case value
        case label
        case tips
        case category
        case imageUrl
    }
    
    init(value: String, label: String, tips: String? = nil, category: String? = nil, imageUrl: String? = nil) {
        self.value = value
        self.label = label
        self.tips = tips
        self.category = category
        self.imageUrl = imageUrl
    }
}

// MARK: - 元数据响应模型
/// 对应后端 MetadataResponse
struct MetadataResponse: Codable {
    /// 宠物类型列表
    let petTypes: [EnumItem]
    /// 性别列表
    let genders: [EnumItem]
    /// 疫苗类型（按宠物类型分组: CAT/DOG）
    let vaccineTypes: [String: [EnumItem]]
    /// 驱虫类型列表
    let dewormingTypes: [EnumItem]
    /// 体貌特征类型列表
    let characteristicTypes: [EnumItem]
    /// 重要事件类型列表（按分类分组）
    let eventTypes: [String: [EnumItem]]
    
    enum CodingKeys: String, CodingKey {
        case petTypes
        case genders
        case vaccineTypes
        case dewormingTypes
        case characteristicTypes
        case eventTypes
    }
}

// MARK: - 默认元数据
/// 客户端默认元数据（当网络请求失败时使用）
struct DefaultMetadata {
    
    // MARK: - 常量定义（用于默认值和代码中的硬编码引用）
    
    /// 宠物类型常量
    enum PetType {
        static let dog = "DOG"
        static let cat = "CAT"
    }
    
    /// 性别常量
    enum Gender {
        static let male = "MALE"
        static let female = "FEMALE"
    }
    
    // MARK: - 默认枚举列表
    
    /// 默认宠物类型
    static let petTypes: [EnumItem] = [
        EnumItem(value: PetType.dog, label: "狗"),
        EnumItem(value: PetType.cat, label: "猫")
    ]
    
    /// 默认性别
    static let genders: [EnumItem] = [
        EnumItem(value: Gender.male, label: "公"),
        EnumItem(value: Gender.female, label: "母")
    ]
    
    /// 默认猫疫苗类型
    static let catVaccineTypes: [EnumItem] = [
        EnumItem(value: "CAT_TRIPLE", label: "猫三联", tips: "预防猫瘟、猫鼻支、猫杯状病毒"),
        EnumItem(value: "CAT_RABIES", label: "猫狂犬", tips: "预防狂犬病"),
        EnumItem(value: "CAT_FIP", label: "猫传腹疫苗", tips: "预防猫传染性腹膜炎"),
        EnumItem(value: "CAT_FELINE_LEUKEMIA", label: "猫白血病疫苗", tips: "预防猫白血病病毒感染"),
        EnumItem(value: "OTHER", label: "其他疫苗", tips: "其他类型疫苗")
    ]
    
    /// 默认狗疫苗类型
    static let dogVaccineTypes: [EnumItem] = [
        EnumItem(value: "DOG_DOUBLE", label: "犬二联", tips: "预防犬瘟热、犬细小病毒"),
        EnumItem(value: "DOG_QUADRUPLE", label: "犬四联", tips: "预防犬瘟热、犬细小、犬副流感、犬腺病毒"),
        EnumItem(value: "DOG_SEXTUPLE", label: "犬六联", tips: "预防犬瘟热、犬细小、犬副流感、犬腺病毒I型II型、犬钩端螺旋体"),
        EnumItem(value: "DOG_OCTUPLE", label: "犬八联", tips: "预防犬瘟热、犬细小、犬副流感、犬腺病毒I型II型、犬钩端螺旋体、犬冠状病毒"),
        EnumItem(value: "DOG_RABIES", label: "犬狂犬", tips: "预防狂犬病"),
        EnumItem(value: "OTHER", label: "其他疫苗", tips: "其他类型疫苗")
    ]
    
    /// 默认疫苗类型（按宠物类型分组）
    static let vaccineTypes: [String: [EnumItem]] = [
        PetType.cat: catVaccineTypes,
        PetType.dog: dogVaccineTypes
    ]
    
    /// 默认驱虫类型
    static let dewormingTypes: [EnumItem] = [
        EnumItem(value: "INTERNAL", label: "体内驱虫", tips: "针对肠道寄生虫，如蛔虫、绦虫、钩虫等", category: "INTERNAL"),
        EnumItem(value: "EXTERNAL", label: "体外驱虫", tips: "针对皮肤寄生虫，如跳蚤、蜱虫、虱子等", category: "EXTERNAL"),
        EnumItem(value: "BOTH", label: "内外同驱", tips: "同时针对体内和体外寄生虫", category: "BOTH"),
        EnumItem(value: "OTHER", label: "其他", tips: "其他驱虫方式", category: "OTHER")
    ]
    
    /// 默认体貌特征类型
    static let characteristicTypes: [EnumItem] = [
        EnumItem(value: "WEIGHT", label: "体重", tips: "记录宠物体重变化"),
        EnumItem(value: "TEMPERATURE", label: "体温", tips: "记录宠物体温变化"),
        EnumItem(value: "HEART_RATE", label: "心率", tips: "记录宠物心率变化"),
        EnumItem(value: "RESPIRATORY_RATE", label: "呼吸频率", tips: "记录宠物呼吸频率变化")
    ]
    
    /// 默认事件类型
    static let eventTypes: [String: [EnumItem]] = [
        "日常护理": [
            EnumItem(value: "FEEDING", label: "喂食"),
            EnumItem(value: "WALKING", label: "遛狗"),
            EnumItem(value: "GROOMING", label: "美容")
        ],
        "医疗健康": [
            EnumItem(value: "VACCINATION", label: "疫苗接种"),
            EnumItem(value: "DEWORMING", label: "驱虫"),
            EnumItem(value: "CHECKUP", label: "体检")
        ]
    ]
    
    /// 构建默认的完整元数据响应
    static func buildDefaultResponse() -> MetadataResponse {
        return MetadataResponse(
            petTypes: petTypes,
            genders: genders,
            vaccineTypes: vaccineTypes,
            dewormingTypes: dewormingTypes,
            characteristicTypes: characteristicTypes,
            eventTypes: eventTypes
        )
    }
}

