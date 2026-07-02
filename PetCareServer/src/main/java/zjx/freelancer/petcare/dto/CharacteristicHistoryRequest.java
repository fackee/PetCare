package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 宠物特征历史查询请求DTO
 */
@Data
public class CharacteristicHistoryRequest {
    
    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    @NotNull(message = "特征类型不能为空")
    private String characteristicType;
}
