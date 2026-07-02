package zjx.freelancer.petcare.dto;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 元数据响应 DTO
 * 打包所有客户端需要的枚举数据
 */
@Data
public class MetadataResponse {
    
    /**
     * 宠物类型列表
     */
    private List<EnumItemDTO> petTypes;
    
    /**
     * 性别列表
     */
    private List<EnumItemDTO> genders;
    
    /**
     * 疫苗类型（按宠物类型分组）
     * key: CAT/DOG
     */
    private Map<String, List<EnumItemDTO>> vaccineTypes;
    
    /**
     * 驱虫类型列表
     */
    private List<EnumItemDTO> dewormingTypes;
    
    /**
     * 体貌特征类型列表
     */
    private List<EnumItemDTO> characteristicTypes;
    
    /**
     * 重要事件类型列表（按分类分组）
     * key: 日常护理/医疗健康/健康监测/其他
     */
    private Map<String, List<EnumItemDTO>> eventTypes;
}
