package zjx.freelancer.petcare.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 枚举项 DTO
 * 用于向客户端传递枚举信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EnumItemDTO {
    
    /**
     * 枚举值（英文key）
     */
    private String value;
    
    /**
     * 显示名称（中文描述）
     */
    private String label;
    
    /**
     * 提示信息（可选）
     */
    private String tips;
    
    /**
     * 分类（可选，用于分组）
     */
    private String category;
    
    /**
     * 图片URL（可选）
     */
    private String imageUrl;
    
    public EnumItemDTO(String value, String label) {
        this.value = value;
        this.label = label;
    }
    
    public EnumItemDTO(String value, String label, String tips) {
        this.value = value;
        this.label = label;
        this.tips = tips;
    }
}
