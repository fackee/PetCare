package zjx.freelancer.petcare.entity;

import lombok.Getter;

import java.util.stream.Stream;

/**
 * 驱虫类型枚举
 */
@Getter
public enum DewormingType {
    
    // 体内驱虫
    INTERNAL("体内驱虫", "INTERNAL", "针对肠道寄生虫，如蛔虫、绦虫、钩虫等"),
    
    // 体外驱虫
    EXTERNAL("体外驱虫", "EXTERNAL", "针对皮肤寄生虫，如跳蚤、蜱虫、虱子等"),
    
    // 内外同驱
    BOTH("内外同驱", "BOTH", "同时针对体内和体外寄生虫"),
    
    // 其他
    OTHER("其他", "OTHER", "其他驱虫方式");
    
    private final String description;
    private final String category;
    private final String tips;
    
    DewormingType(String description, String category, String tips) {
        this.description = description;
        this.category = category;
        this.tips = tips;
    }
    
    public static DewormingType fromString(String value) {
        if (value == null) return null;
        return Stream.of(values())
                .filter(type -> type.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid deworming type: " + value));
    }
    
    public static boolean isValid(String value) {
        if (value == null) return false;
        return Stream.of(values())
                .anyMatch(type -> type.name().equalsIgnoreCase(value));
    }
}
