package zjx.freelancer.petcare.entity;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * 宠物事件类型枚举
 * 记录宠物的各类带时间线的事件
 */
@Getter
public enum PetEventType {
    
    // 日常护理类
    BATH("洗澡", "日常护理"),
    GROOMING("美容", "日常护理"),
    NAIL_TRIM("剪指甲", "日常护理"),
    EAR_CLEANING("清洁耳朵", "日常护理"),
    TEETH_CLEANING("清洁牙齿", "日常护理"),
    
    // 医疗健康类
    VACCINATION("疫苗", "医疗健康"),
    DEWORMING("驱虫", "医疗健康"),
    HEALTH_CHECK("体检", "医疗健康"),
    STERILIZATION("绝育手术", "医疗健康"),
    TREATMENT("治疗", "医疗健康"),
    MEDICATION("用药", "医疗健康"),
    
    // 体重记录类
    WEIGHT_RECORD("体重记录", "健康监测"),
    TEMPERATURE_RECORD("体温记录", "健康监测"),
    
    // 其他
    OTHER("其他", "其他");
    
    private final String description;
    private final String category;
    
    PetEventType(String description, String category) {
        this.description = description;
        this.category = category;
    }
    
    public static PetEventType fromString(String value) {
        if (value == null) return null;
        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid pet event type: " + value));
    }
    
    public static boolean isValid(String value) {
        if (value == null) return false;
        return Stream.of(values())
                .anyMatch(type -> type.name().equalsIgnoreCase(value));
    }
}
