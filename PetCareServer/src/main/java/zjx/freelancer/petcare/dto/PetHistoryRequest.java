package zjx.freelancer.petcare.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

/**
 * 宠物历史记录请求DTO
 */
@Data
public class PetHistoryRequest {
    
    /**
     * 宠物ID
     */
    @NotNull(message = "宠物ID不能为空")
    private Long petId;
    
    /**
     * 事件类型
     */
    @NotNull(message = "事件类型不能为空")
    private String eventType;
    
    /**
     * 事件日期
     */
    @NotNull(message = "事件日期不能为空")
    private LocalDate eventDate;
    
    /**
     * 事件名称/标题（可选）
     */
    private String eventName;
    
    /**
     * 备注信息（可选）
     */
    private String remark;
    
    /**
     * 下次提醒日期（可选）
     */
    private LocalDate nextReminderDate;
}
